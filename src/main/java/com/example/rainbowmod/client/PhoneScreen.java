package com.example.rainbowmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Телефон: плавно выезжает снизу, приложения выбираются стрелками. Работают мессенджер и темы. */
public class PhoneScreen extends Screen {
    private static final String[] APPS = {"calendar", "gallery", "map", "tiktok", "youtube", "instagram",
            "twitter", "messenger", "themes"};
    private static final int[] APP_COLORS = {0xFFE8564A, 0xFF8E5CD9, 0xFF3DAA6B, 0xFF222222, 0xFFD62222,
            0xFFC13584, 0xFF2AA3EF, 0xFF2F8CFF, 0xFFF0A020};
    private static final int[] APP_GLYPH = {'К', 'Г', 'М', 'T', 'Y', 'I', 'X', 'С', 'Т'};
    public static final int THEMES = 5;
    private static final int OPEN_TICKS = 12;
    private static final int HOME = 0;
    private static final int CHAT = 1;
    private static final int THEME_PICK = 2;

    private int state = HOME;
    private int selected = 7;
    private int themePreview;
    private int age;
    private int pendingReply;
    private int toast;
    private EditBox input;

    public PhoneScreen() {
        super(Component.translatable("item.rainbowmod.phone"));
        themePreview = PhoneData.get().theme;
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new PhoneScreen());
    }

    private int phoneH() {
        return Math.min(height - 12, 250);
    }

    private int phoneW() {
        return phoneH() * 11 / 20;
    }

    private float slide(float pt) {
        float t = Mth.clamp((age + pt) / OPEN_TICKS, 0.0f, 1.0f);
        return 1.0f - (1.0f - t) * (1.0f - t) * (1.0f - t);
    }

    @Override
    protected void init() {
        int pw = phoneW();
        input = new EditBox(font, (width - pw) / 2 + 12, height / 2 + phoneH() / 2 - 30, pw - 24, 14, Component.empty());
        input.setMaxLength(80);
        input.setVisible(false);
        addRenderableWidget(input);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        age++;
        if (toast > 0) toast--;
        if (pendingReply > 0 && --pendingReply == 0) {
            String reply = PhoneData.get().randomReply();
            if (reply != null) PhoneData.get().history.add(new String[]{"them", reply});
        }
    }

    private void setState(int newState) {
        state = newState;
        input.setVisible(newState == CHAT);
        input.setFocused(newState == CHAT);
        setFocused(newState == CHAT ? input : null);
        if (newState == THEME_PICK) themePreview = PhoneData.get().theme;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            if (state != HOME) {
                setState(HOME);
                return true;
            }
            return super.keyPressed(key, scan, mods);
        }
        boolean enter = key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER;
        if (state == CHAT) {
            if (enter) {
                String text = input.getValue().trim();
                if (!text.isEmpty()) {
                    PhoneData.get().history.add(new String[]{"me", text});
                    input.setValue("");
                    pendingReply = 20 + (int) (Math.random() * 25);
                }
                return true;
            }
            return super.keyPressed(key, scan, mods);
        }
        if (state == THEME_PICK) {
            if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_UP) themePreview = Math.floorMod(themePreview - 1, THEMES);
            else if (key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_DOWN) themePreview = Math.floorMod(themePreview + 1, THEMES);
            else if (enter) {
                PhoneData.get().theme = themePreview;
                PhoneData.get().save();
                setState(HOME);
            }
            return true;
        }
        int col = selected % 3;
        int row = selected / 3;
        if (key == GLFW.GLFW_KEY_LEFT) col = Math.floorMod(col - 1, 3);
        else if (key == GLFW.GLFW_KEY_RIGHT) col = Math.floorMod(col + 1, 3);
        else if (key == GLFW.GLFW_KEY_UP) row = Math.floorMod(row - 1, 3);
        else if (key == GLFW.GLFW_KEY_DOWN) row = Math.floorMod(row + 1, 3);
        else if (enter) {
            activate(selected);
            return true;
        } else {
            return super.keyPressed(key, scan, mods);
        }
        selected = row * 3 + col;
        toast = 0;
        return true;
    }

    private void activate(int app) {
        if (app == 7) setState(CHAT);
        else if (app == 8) setState(THEME_PICK);
        else toast = 50;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (state == HOME) {
            int[] r = gridOrigin();
            for (int i = 0; i < 9; i++) {
                int x = r[0] + (i % 3) * r[2];
                int y = r[1] + (i / 3) * r[3];
                if (mx >= x && mx < x + r[2] && my >= y && my < y + r[3]) {
                    selected = i;
                    activate(i);
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    /** x, y, ширина ячейки, высота ячейки. */
    private int[] gridOrigin() {
        int pw = phoneW();
        int ph = phoneH();
        float p = slide(0);
        int top = (int) ((height - ph) / 2 + (1.0f - p) * (ph + height / 2));
        int cw = (pw - 20) / 3;
        return new int[]{(width - pw) / 2 + 10, top + 44, cw, (ph - 100) / 3};
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float pt) {
        renderBackground(g);
        int pw = phoneW();
        int ph = phoneH();
        float p = slide(pt);
        int x = (width - pw) / 2;
        int y = (int) ((height - ph) / 2 + (1.0f - p) * (ph + height / 2));

        g.fill(x - 4, y - 4, x + pw + 4, y + ph + 4, 0xFF111114);
        g.fill(x - 2, y - 2, x + pw + 2, y + ph + 2, 0xFF3A3A44);
        int sx = x + 3;
        int sy = y + 3;
        int sw = pw - 6;
        int sh = ph - 6;
        PhoneThemes.draw(g, state == THEME_PICK ? themePreview : PhoneData.get().theme, sx, sy, sw, sh);
        g.fill(x + pw / 2 - 14, y + 4, x + pw / 2 + 14, y + 9, 0xFF000000);
        long clock = Minecraft.getInstance().level != null ? Minecraft.getInstance().level.getDayTime() : 0;
        int hours = (int) ((clock / 1000 + 6) % 24);
        int mins = (int) (clock % 1000 * 60 / 1000);
        g.drawString(font, String.format("%02d:%02d", hours, mins), sx + 6, sy + 8, 0xFFFFFF, true);

        if (state == HOME) renderHome(g, x, y, pw, ph);
        else if (state == CHAT) renderChat(g, x, y, pw, ph);
        else renderThemes(g, x, y, pw, ph);
        super.render(g, mouseX, mouseY, pt);
    }

    private void renderHome(GuiGraphics g, int x, int y, int pw, int ph) {
        int cw = (pw - 20) / 3;
        int ch = (ph - 100) / 3;
        int gx = x + 10;
        int gy = y + 44;
        for (int i = 0; i < 9; i++) {
            int cx = gx + (i % 3) * cw;
            int cy = gy + (i / 3) * ch;
            boolean works = i >= 7;
            int icon = Math.min(cw - 12, ch - 16);
            int ix = cx + (cw - icon) / 2;
            if (i == selected) g.renderOutline(ix - 3, cy - 3, icon + 6, icon + 6, 0xFFFFFFFF);
            g.fill(ix, cy, ix + icon, cy + icon, works ? APP_COLORS[i] : (APP_COLORS[i] & 0xFFFFFF) | 0xA0000000);
            g.drawCenteredString(font, String.valueOf((char) APP_GLYPH[i]), ix + icon / 2, cy + icon / 2 - 4, 0xFFFFFF);
            g.drawCenteredString(font, Component.translatable("app.rainbowmod." + APPS[i]), cx + cw / 2,
                    cy + icon + 3, works ? 0xFFFFFF : 0xFF5555);
        }
        if (toast > 0) {
            int by = y + ph - 40;
            g.fill(x + 10, by, x + pw - 10, by + 18, 0xE0300808);
            g.drawCenteredString(font, Component.translatable("phone.rainbowmod.unavailable"), x + pw / 2, by + 5, 0xFF5555);
        } else {
            g.drawCenteredString(font, Component.translatable("phone.rainbowmod.hint"), x + pw / 2, y + ph - 22, 0xDDDDDD);
        }
    }

    private void renderThemes(GuiGraphics g, int x, int y, int pw, int ph) {
        g.fill(x + 8, y + ph - 56, x + pw - 8, y + ph - 12, 0xB0000000);
        g.drawCenteredString(font, Component.translatable("theme.rainbowmod." + themePreview), x + pw / 2, y + ph - 50, 0xFFFFFF);
        g.drawCenteredString(font, Component.literal("< " + (themePreview + 1) + " / " + THEMES + " >"), x + pw / 2, y + ph - 38, 0xFFD84A);
        g.drawCenteredString(font, Component.translatable("phone.rainbowmod.theme_hint"), x + pw / 2, y + ph - 26, 0xCCCCCC);
    }

    private void renderChat(GuiGraphics g, int x, int y, int pw, int ph) {
        PhoneData data = PhoneData.get();
        g.fill(x + 3, y + 20, x + pw - 3, y + 40, 0xE0101018);
        g.drawString(font, data.nick, x + 12, y + 26, 0xFFFFFF, false);
        int areaTop = y + 42;
        int areaBottom = y + ph - 36;
        g.fill(x + 3, areaTop, x + pw - 3, areaBottom, 0xA0000000);
        int maxW = pw - 40;
        int cursor = areaBottom - 4;
        if (pendingReply > 0) {
            cursor -= 12;
            g.drawString(font, Component.translatable("phone.rainbowmod.typing"), x + 10, cursor + 2, 0xAAAAAA, false);
        }
        for (int i = data.history.size() - 1; i >= 0 && cursor > areaTop; i--) {
            String[] msg = data.history.get(i);
            boolean me = msg[0].equals("me");
            List<FormattedCharSequence> lines = font.split(Component.literal(msg[1]), maxW);
            int bubbleH = lines.size() * 10 + 6;
            cursor -= bubbleH + 3;
            if (cursor < areaTop) break;
            int widest = 0;
            for (FormattedCharSequence l : lines) widest = Math.max(widest, font.width(l));
            int bx = me ? x + pw - 10 - widest - 8 : x + 10;
            g.fill(bx, cursor, bx + widest + 8, cursor + bubbleH, me ? 0xFF2F8CFF : 0xFF4A4A55);
            for (int l = 0; l < lines.size(); l++) {
                g.drawString(font, lines.get(l), bx + 4, cursor + 3 + l * 10, 0xFFFFFF, false);
            }
        }
        g.fill(x + 6, y + ph - 34, x + pw - 6, y + ph - 10, 0xE0101018);
        if (data.history.isEmpty() && pendingReply == 0) {
            g.drawCenteredString(font, Component.translatable("phone.rainbowmod.chat_empty"), x + pw / 2, (areaTop + areaBottom) / 2, 0x999999);
        }
    }
}
