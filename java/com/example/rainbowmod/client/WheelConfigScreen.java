package com.example.rainbowmod.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** ПКМ по колесу: выбор темы и 5 вариантов (по одному на каждый цвет). */
public class WheelConfigScreen extends Screen {
    private final WheelData.Entry entry;

    public WheelConfigScreen(String key) {
        super(Component.translatable("block.rainbowmod.fortune_wheel"));
        this.entry = WheelData.get(key);
    }

    private int top() {
        return Math.max(4, (this.height - 210) / 2);
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int top = top();

        this.addRenderableWidget(Button.builder(Component.translatable("gui.rainbowmod.wheel.heroes"),
                b -> setTheme(0)).bounds(cx - 112, top + 34, 110, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.rainbowmod.wheel.mobs"),
                b -> setTheme(1)).bounds(cx + 2, top + 34, 110, 20).build());

        for (int i = 0; i < 5; i++) {
            final int slot = i;
            int y = top + 66 + i * 26;
            this.addRenderableWidget(Button.builder(Component.literal("<"), b -> cycle(slot, -1))
                    .bounds(cx + 70, y, 20, 20).build());
            this.addRenderableWidget(Button.builder(Component.literal(">"), b -> cycle(slot, 1))
                    .bounds(cx + 94, y, 20, 20).build());
        }
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose())
                .bounds(cx - 50, top + 66 + 5 * 26 + 4, 100, 20).build());
    }

    private void setTheme(int theme) {
        if (entry.theme == theme) return;
        entry.theme = theme;
        entry.slots = new int[]{0, 1, 2, 3, 4};
        WheelData.save();
    }

    /** Листает вариант в слоте; если он уже занят другим слотом — меняет их местами. */
    private void cycle(int slot, int dir) {
        int n = WheelData.OPTIONS[entry.theme].length;
        int cur = entry.slots[slot];
        int next = (cur + dir + n) % n;
        for (int j = 0; j < 5; j++) {
            if (j != slot && entry.slots[j] == next) entry.slots[j] = cur;
        }
        entry.slots[slot] = next;
        WheelData.save();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        int cx = this.width / 2;
        int top = top();
        g.drawCenteredString(this.font, this.title, cx, top + 8, 0xFFFFFF);
        g.drawCenteredString(this.font, Component.translatable("gui.rainbowmod.wheel.theme"), cx, top + 22, 0xFFAAAAAA);

        // подсветка выбранной темы
        int hx = entry.theme == 0 ? cx - 112 : cx + 2;
        int hy = top + 34;
        int c = 0xFFFFD83A;
        g.fill(hx - 1, hy - 1, hx + 111, hy, c);
        g.fill(hx - 1, hy + 20, hx + 111, hy + 21, c);
        g.fill(hx - 1, hy - 1, hx, hy + 21, c);
        g.fill(hx + 110, hy - 1, hx + 111, hy + 21, c);

        for (int i = 0; i < 5; i++) {
            int y = top + 66 + i * 26;
            g.fill(cx - 130, y, cx - 112, y + 20, WheelData.COLORS[i]);
            String id = WheelData.optionId(entry, i);
            g.blit(WheelData.head(id), cx - 108, y, 20, 20, 0f, 0f, 16, 16, 16, 16);
            g.drawString(this.font, WheelData.name(id), cx - 82, y + 6, 0xFFFFFFFF, false);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
