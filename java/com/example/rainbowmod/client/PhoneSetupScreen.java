package com.example.rainbowmod.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** ЛКМ с телефоном: настройка собеседника (ник) и заготовленных ответов. */
public class PhoneSetupScreen extends Screen {
    private static final int ROWS = 5, PAGES = 6;

    private final PhoneConfig cfg = PhoneConfig.get();
    private int ci = 0;
    private int pg = 0;

    public PhoneSetupScreen() {
        super(Component.translatable("gui.rainbowmod.phone.setup"));
    }

    private PhoneConfig.Contact contact() {
        if (ci < 0 || ci >= cfg.contacts.size()) return null;
        return cfg.contacts.get(ci);
    }

    private int top() {
        return Math.max(4, (this.height - 232) / 2);
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int top = top();

        // ряд контактов: [<] ник [>] [+] [x]
        int cy = top + 22;
        this.addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            if (!cfg.contacts.isEmpty()) {
                ci = (ci - 1 + cfg.contacts.size()) % cfg.contacts.size();
                pg = 0;
                this.rebuildWidgets();
            }
        }).bounds(cx - 150, cy, 20, 20).build());

        PhoneConfig.Contact c = contact();
        if (c != null) {
            EditBox nick = new EditBox(this.font, cx - 126, cy + 1, 160, 18, Component.empty());
            nick.setMaxLength(24);
            nick.setHint(Component.translatable("gui.rainbowmod.phone.nickname"));
            nick.setValue(c.nick);
            nick.setResponder(s -> c.nick = s);
            this.addRenderableWidget(nick);
        }

        this.addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            if (!cfg.contacts.isEmpty()) {
                ci = (ci + 1) % cfg.contacts.size();
                pg = 0;
                this.rebuildWidgets();
            }
        }).bounds(cx + 38, cy, 20, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("+"), b -> {
            PhoneConfig.Contact nc = new PhoneConfig.Contact();
            nc.nick = "Friend " + (cfg.contacts.size() + 1);
            cfg.contacts.add(nc);
            ci = cfg.contacts.size() - 1;
            pg = 0;
            this.rebuildWidgets();
        }).bounds(cx + 62, cy, 20, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("x"), b -> {
            if (c != null) {
                cfg.contacts.remove(c);
                ci = Math.max(0, Math.min(ci, cfg.contacts.size() - 1));
                pg = 0;
                this.rebuildWidgets();
            }
        }).bounds(cx + 86, cy, 20, 20).build());

        if (c != null) {
            // строки: «если ты пишешь» -> «он отвечает»
            for (int r = 0; r < ROWS; r++) {
                final int idx = pg * ROWS + r;
                int y = top + 64 + r * 22;
                EditBox trig = new EditBox(this.font, cx - 150, y, 142, 18, Component.empty());
                trig.setMaxLength(80);
                trig.setHint(Component.translatable("gui.rainbowmod.phone.you_say"));
                EditBox rep = new EditBox(this.font, cx + 8, y, 142, 18, Component.empty());
                rep.setMaxLength(120);
                rep.setHint(Component.translatable("gui.rainbowmod.phone.they_reply"));
                if (idx < c.rules.size()) {
                    trig.setValue(c.rules.get(idx).trigger);
                    rep.setValue(c.rules.get(idx).reply);
                }
                trig.setResponder(s -> ruleAt(c, idx).trigger = s);
                rep.setResponder(s -> ruleAt(c, idx).reply = s);
                this.addRenderableWidget(trig);
                this.addRenderableWidget(rep);
            }
        }

        int py = top + 64 + ROWS * 22 + 4;
        this.addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            pg = Math.max(0, pg - 1);
            this.rebuildWidgets();
        }).bounds(cx - 50, py, 20, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            pg = Math.min(PAGES - 1, pg + 1);
            this.rebuildWidgets();
        }).bounds(cx + 30, py, 20, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose())
                .bounds(cx - 50, py + 26, 100, 20).build());
    }

    private static PhoneConfig.Rule ruleAt(PhoneConfig.Contact c, int idx) {
        while (c.rules.size() <= idx) c.rules.add(new PhoneConfig.Rule());
        return c.rules.get(idx);
    }

    @Override
    public void onClose() {
        for (PhoneConfig.Contact c : cfg.contacts) {
            c.rules.removeIf(r -> (r.trigger == null || r.trigger.isEmpty()) && (r.reply == null || r.reply.isEmpty()));
        }
        cfg.save();
        super.onClose();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        int cx = this.width / 2;
        int top = top();
        g.drawCenteredString(this.font, this.title, cx, top + 6, 0xFFFFFF);
        g.drawString(this.font, Component.translatable("gui.rainbowmod.phone.you_say"), cx - 150, top + 52, 0xFFAAAAAA, false);
        g.drawString(this.font, Component.translatable("gui.rainbowmod.phone.they_reply"), cx + 8, top + 52, 0xFFAAAAAA, false);
        int py = top + 64 + ROWS * 22 + 4;
        g.drawCenteredString(this.font, (pg + 1) + "/" + PAGES, cx, py + 6, 0xFFFFFF);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
