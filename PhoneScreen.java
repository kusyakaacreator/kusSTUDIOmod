package com.example.rainbowmod.client;

import com.example.rainbowmod.RainbowMod;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

/** Экран телефона: главный экран с приложениями, мессенджер и выбор темы. */
public class PhoneScreen extends Screen {
    private enum Page { HOME, MSG_LIST, CHAT, THEMES, SOON }

    static final String[] THEME_IDS = {"dark", "light", "corn", "ocean", "sunset"};
    static final int[] TEXT_COLORS = {0xFFFFFFFF, 0xFF222222, 0xFF3B2A00, 0xFFFFFFFF, 0xFFFFFFFF};

    private static final int PW = 136, PH = 228, SW = 128, SH = 216;

    private final PhoneConfig cfg = PhoneConfig.get();
    private final Random rnd = new Random();
    private Page page = Page.HOME;
    private Component soonTitle = Component.empty();
    private int chatIndex = 0;
    private EditBox input;
    private String pendingReply = null;
    private int pendingTicks = 0;
    private int px, py;

    public PhoneScreen() {
        super(Component.empty());
    }

    static ResourceLocation wall(int i) {
        return new ResourceLocation(RainbowMod.MODID, "textures/gui/phone/wall_" + THEME_IDS[i] + ".png");
    }

    private int textColor() {
        return TEXT_COLORS[cfg.theme];
    }

    private PhoneConfig.Contact current() {
        if (chatIndex < 0 || chatIndex >= cfg.contacts.size()) return null;
        return cfg.contacts.get(chatIndex);
    }

    @Override
    protected void init() {
        px = (this.width - PW) / 2;
        py = Math.max(2, (this.height - PH) / 2);
        if (page == Page.CHAT) {
            int iy = py + 6 + SH - 22;
            input = new EditBox(this.font, px + 8, iy, 90, 16, Component.empty());
            input.setMaxLength(120);
            input.setHint(Component.translatable("gui.rainbowmod.phone.message"));
            this.addRenderableWidget(input);
            this.setInitialFocus(input);
            this.addRenderableWidget(Button.builder(Component.literal(">"), b -> send())
                    .bounds(px + 100, iy, 22, 16).build());
        }
    }

    // ------------------------------------------------------------------ messenger logic

    private void send() {
        PhoneConfig.Contact c = current();
        if (input == null || c == null) return;
        String text = input.getValue().trim();
        if (text.isEmpty()) return;
        flushPending();
        c.history.add(new PhoneConfig.Msg(true, text));
        input.setValue("");
        String reply = cfg.findReply(c, text);
        if (reply != null) {
            pendingReply = reply;
            pendingTicks = 15 + rnd.nextInt(25);
        }
        trimHistory(c);
        cfg.save();
    }

    private void flushPending() {
        if (pendingReply != null) {
            PhoneConfig.Contact c = current();
            if (c != null) {
                c.history.add(new PhoneConfig.Msg(false, pendingReply));
                trimHistory(c);
                cfg.save();
            }
            pendingReply = null;
            pendingTicks = 0;
        }
    }

    private static void trimHistory(PhoneConfig.Contact c) {
        while (c.history.size() > 60) c.history.remove(0);
    }

    @Override
    public void tick() {
        super.tick();
        if (pendingReply != null) {
            if (pendingTicks > 0) pendingTicks--;
            else flushPending();
        }
    }

    @Override
    public void onClose() {
        flushPending();
        cfg.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (page == Page.CHAT && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)) {
            send();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    // ------------------------------------------------------------------ input

    private int tileX(int col) { return px + 4 + 12 + col * 40; }
    private int tileY(int row) { return py + 6 + 30 + row * 52; }

    private void goTo(Page p) {
        flushPending();
        this.page = p;
        this.rebuildWidgets();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        if (button != 0) return false;

        // «домой» внизу
        if (mx >= px + 40 && mx <= px + PW - 40 && my >= py + PH - 14 && my <= py + PH - 2) {
            goTo(Page.HOME);
            return true;
        }
        switch (page) {
            case HOME -> {
                for (int id = 0; id < 8; id++) {
                    int x = tileX(id % 3), y = tileY(id / 3);
                    if (mx >= x && mx <= x + 32 && my >= y && my <= y + 32) {
                        openApp(id);
                        return true;
                    }
                }
            }
            case MSG_LIST -> {
                for (int i = 0; i < Math.min(cfg.contacts.size(), 7); i++) {
                    int y = py + 6 + 30 + i * 24;
                    if (mx >= px + 8 && mx <= px + 4 + SW - 4 && my >= y && my <= y + 22) {
                        chatIndex = i;
                        goTo(Page.CHAT);
                        return true;
                    }
                }
            }
            case CHAT -> {
                if (mx >= px + 6 && mx <= px + 24 && my >= py + 6 + 8 && my <= py + 6 + 22) {
                    goTo(Page.MSG_LIST);
                    return true;
                }
            }
            case THEMES -> {
                for (int i = 0; i < 5; i++) {
                    int y = py + 6 + 28 + i * 36;
                    if (mx >= px + 8 && mx <= px + 4 + SW - 4 && my >= y && my <= y + 34) {
                        cfg.theme = i;
                        cfg.save();
                        return true;
                    }
                }
            }
            default -> { }
        }
        return false;
    }

    private void openApp(int id) {
        switch (id) {
            case 6 -> goTo(Page.MSG_LIST);
            case 7 -> goTo(Page.THEMES);
            default -> {
                soonTitle = switch (id) {
                    case 0 -> Component.translatable("gui.rainbowmod.phone.cal");
                    case 1 -> Component.translatable("gui.rainbowmod.phone.map");
                    case 2 -> Component.literal("TikTok");
                    case 3 -> Component.literal("YouTube");
                    case 4 -> Component.literal("Instagram");
                    default -> Component.literal("Twitter");
                };
                goTo(Page.SOON);
            }
        }
    }

    // ------------------------------------------------------------------ drawing

    private void drawScaled(GuiGraphics g, Component text, int cx, int y, float scale, int color) {
        g.pose().pushPose();
        g.pose().translate(cx, y, 0);
        g.pose().scale(scale, scale, 1f);
        g.drawCenteredString(this.font, text, 0, 0, color);
        g.pose().popPose();
    }

    private void drawFit(GuiGraphics g, Component text, int cx, int y, int maxW, int color) {
        int tw = this.font.width(text);
        float s = tw > maxW ? (float) maxW / tw : 1f;
        drawScaled(g, text, cx, y, s, color);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        px = (this.width - PW) / 2;
        py = Math.max(2, (this.height - PH) / 2);

        // корпус и обои
        g.fill(px, py, px + PW, py + PH, 0xFF0E0E10);
        g.fill(px + 1, py + 1, px + PW - 1, py + PH - 1, 0xFF2A2A30);
        g.fill(px + 3, py + 5, px + PW - 3, py + 6 + SH + 1, 0xFF000000);
        g.blit(wall(cfg.theme), px + 4, py + 6, SW, SH, 0f, 0f, 64, 108, 64, 108);
        g.fill(px + PW / 2 - 14, py + 1, px + PW / 2 + 14, py + 5, 0xFF0E0E10);

        int tc = textColor();
        // строка состояния
        g.drawString(this.font, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), px + 9, py + 9, tc, false);
        g.fill(px + PW - 22, py + 10, px + PW - 10, py + 15, tc);
        g.fill(px + PW - 10, py + 11, px + PW - 9, py + 14, tc);

        switch (page) {
            case HOME -> drawHome(g, tc);
            case MSG_LIST -> drawMsgList(g, tc);
            case CHAT -> drawChat(g, tc);
            case THEMES -> drawThemes(g, tc);
            case SOON -> drawSoon(g, tc);
        }

        // полоска «домой»
        g.fill(px + PW / 2 - 14, py + PH - 9, px + PW / 2 + 14, py + PH - 7, 0xFFCCCCCC);

        super.render(g, mouseX, mouseY, partialTick);
    }

    private void drawHome(GuiGraphics g, int tc) {
        int[] colors = {0xFFEF5350, 0xFF29B6F6, 0xFF212121, 0xFFE53935, 0xFFC2185B, 0xFF1DA1F2, 0xFF0084FF, 0xFF7E57C2};
        String[] glyphs = {String.valueOf(LocalDate.now().getDayOfMonth()), "M", "Tt", ">", "Ig", "t", "m", "*"};
        Component[] names = {
                Component.translatable("gui.rainbowmod.phone.cal"), Component.translatable("gui.rainbowmod.phone.map"),
                Component.literal("TikTok"), Component.literal("YouTube"), Component.literal("Instagram"),
                Component.literal("Twitter"), Component.translatable("gui.rainbowmod.phone.messenger"),
                Component.translatable("gui.rainbowmod.phone.themes")};
        for (int id = 0; id < 8; id++) {
            int x = tileX(id % 3), y = tileY(id / 3);
            g.fill(x, y, x + 32, y + 32, colors[id]);
            g.fill(x, y, x + 32, y + 1, 0x55FFFFFF);
            drawScaled(g, Component.literal(glyphs[id]), x + 16, y + 11, 1.6f, 0xFFFFFFFF);
            drawFit(g, names[id], x + 16, y + 35, 38, tc);
        }
    }

    private void drawMsgList(GuiGraphics g, int tc) {
        drawScaled(g, Component.translatable("gui.rainbowmod.phone.messenger"), px + PW / 2, py + 22, 1.2f, tc);
        if (cfg.contacts.isEmpty()) {
            List<FormattedCharSequence> lines = this.font.split(
                    Component.translatable("gui.rainbowmod.phone.nocontacts"), SW - 24);
            for (int i = 0; i < lines.size(); i++) {
                g.drawString(this.font, lines.get(i), px + 16, py + 50 + i * 10, tc, false);
            }
            return;
        }
        for (int i = 0; i < Math.min(cfg.contacts.size(), 7); i++) {
            PhoneConfig.Contact c = cfg.contacts.get(i);
            int y = py + 6 + 30 + i * 24;
            g.fill(px + 8, y, px + 4 + SW - 4, y + 22, 0x88000000);
            int av = Mth.hsvToRgb((c.nick.hashCode() & 0xFFFF) / 65535f, 0.55f, 0.85f) | 0xFF000000;
            g.fill(px + 11, y + 3, px + 27, y + 19, av);
            String first = c.nick.isEmpty() ? "?" : c.nick.substring(0, 1).toUpperCase();
            g.drawCenteredString(this.font, first, px + 19, y + 7, 0xFFFFFFFF);
            g.drawString(this.font, this.font.plainSubstrByWidth(c.nick, 84), px + 31, y + 3, 0xFFFFFFFF, false);
            String last = c.history.isEmpty() ? "" : c.history.get(c.history.size() - 1).text;
            g.drawString(this.font, this.font.plainSubstrByWidth(last, 84), px + 31, y + 12, 0xFFBBBBBB, false);
        }
    }

    private void drawChat(GuiGraphics g, int tc) {
        PhoneConfig.Contact c = current();
        g.fill(px + 4, py + 6 + 8, px + 4 + SW, py + 6 + 22, 0xAA000000);
        g.drawString(this.font, "<", px + 10, py + 6 + 12, 0xFFFFFFFF, false);
        if (c == null) return;
        g.drawCenteredString(this.font, this.font.plainSubstrByWidth(c.nick, 90), px + PW / 2, py + 6 + 12, 0xFFFFFFFF);

        int left = px + 4 + 6, right = px + 4 + SW - 6;
        int top = py + 6 + 26, bottom = py + 6 + SH - 26;
        int maxW = 84;
        int y = bottom;

        if (pendingReply != null) {
            y = drawBubble(g, Component.literal("..."), false, left, right, y, top, maxW);
        }
        for (int i = c.history.size() - 1; i >= 0 && y > top; i--) {
            PhoneConfig.Msg m = c.history.get(i);
            y = drawBubble(g, Component.literal(m.text), m.mine, left, right, y, top, maxW);
        }
    }

    /** Рисует «пузырь» сообщения над линией bottom, возвращает новую верхнюю границу. */
    private int drawBubble(GuiGraphics g, Component text, boolean mine, int left, int right, int bottom, int top, int maxW) {
        List<FormattedCharSequence> lines = this.font.split(text, maxW);
        int widest = 0;
        for (FormattedCharSequence l : lines) widest = Math.max(widest, this.font.width(l));
        int bw = widest + 8;
        int bh = lines.size() * 9 + 6;
        int y1 = bottom;
        int y0 = y1 - bh;
        if (y0 < top) return top;
        int x0 = mine ? right - bw : left;
        g.fill(x0, y0, x0 + bw, y1, mine ? 0xFF2E7D32 : 0xFFEEEEEE);
        int col = mine ? 0xFFFFFFFF : 0xFF111111;
        for (int i = 0; i < lines.size(); i++) {
            g.drawString(this.font, lines.get(i), x0 + 4, y0 + 3 + i * 9, col, false);
        }
        return y0 - 4;
    }

    private void drawThemes(GuiGraphics g, int tc) {
        drawScaled(g, Component.translatable("gui.rainbowmod.phone.themes"), px + PW / 2, py + 22, 1.2f, tc);
        for (int i = 0; i < 5; i++) {
            int y = py + 6 + 28 + i * 36;
            g.fill(px + 8, y, px + 4 + SW - 4, y + 34, 0x88000000);
            g.blit(wall(i), px + 12, y + 2, 20, 30, 0f, 0f, 64, 108, 64, 108);
            g.drawString(this.font, Component.translatable("gui.rainbowmod.theme." + THEME_IDS[i]), px + 38, y + 13, 0xFFFFFFFF, false);
            if (cfg.theme == i) {
                int c = 0xFFFFD83A;
                g.fill(px + 8, y, px + 4 + SW - 4, y + 1, c);
                g.fill(px + 8, y + 33, px + 4 + SW - 4, y + 34, c);
                g.fill(px + 8, y, px + 9, y + 34, c);
                g.fill(px + 4 + SW - 5, y, px + 4 + SW - 4, y + 34, c);
            }
        }
    }

    private void drawSoon(GuiGraphics g, int tc) {
        drawScaled(g, soonTitle, px + PW / 2, py + 80, 1.6f, tc);
        drawFit(g, Component.translatable("gui.rainbowmod.phone.soon"), px + PW / 2, py + 104, SW - 16, tc);
    }
}
