package com.example.rainbowmod.client;

import com.example.rainbowmod.HeartsData;
import com.example.rainbowmod.network.ApplyHeartsPacket;
import com.example.rainbowmod.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;

import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;

/** Экран, который открывается по ПКМ с предметом «Сердца». */
public class HeartsScreen extends Screen {
    private static final String[] NAME_KEYS = {
            "gui.rainbowmod.hearts.normal", "gui.rainbowmod.hearts.rainbow",
            "gui.rainbowmod.hearts.half", "gui.rainbowmod.hearts.many"};

    private final InteractionHand hand;
    private int variant;
    private int count;
    private int lastCount;
    private CountSlider slider;
    private Button minus;
    private Button plus;

    public HeartsScreen(InteractionHand hand, int variant, int count) {
        super(Component.translatable("gui.rainbowmod.hearts.title"));
        this.hand = hand;
        this.variant = HeartsData.clampVariant(variant);
        this.count = HeartsData.normalizeCount(this.variant, count);
        this.lastCount = this.variant == HeartsData.HALF ? 10 : this.count;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int bw = 70, bh = 50, gap = 4;
        int startX = cx - (4 * bw + 3 * gap) / 2;
        int y = this.height / 2 - 50;

        for (int i = 0; i < 4; i++) {
            final int index = i;
            this.addRenderableWidget(new VariantButton(startX + i * (bw + gap), y, bw, bh, index,
                    () -> this.variant == index,
                    b -> selectVariant(index)));
        }

        int sy = y + bh + 12;
        this.slider = this.addRenderableWidget(new CountSlider(cx - 90, sy, 180, 20, this.count, c -> this.count = c));
        this.minus = this.addRenderableWidget(Button.builder(Component.literal("-"),
                b -> this.slider.setCount(this.count - 1)).bounds(cx - 114, sy, 20, 20).build());
        this.plus = this.addRenderableWidget(Button.builder(Component.literal("+"),
                b -> this.slider.setCount(this.count + 1)).bounds(cx + 94, sy, 20, 20).build());

        int by = sy + 30;
        this.addRenderableWidget(Button.builder(Component.translatable("gui.rainbowmod.hearts.apply"),
                b -> applyAndClose()).bounds(cx - 102, by, 100, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL,
                b -> this.onClose()).bounds(cx + 2, by, 100, 20).build());
        refreshCountControls();
    }

    private void selectVariant(int index) {
        int previous = this.variant;
        if (previous != HeartsData.HALF) this.lastCount = this.count;
        this.variant = index;
        if (index == HeartsData.HALF) {
            this.slider.setCount(1);                 // у «полсердца» выбора нет: одно
        } else if (index == HeartsData.MANY) {
            this.slider.setCount(HeartsData.MAX_COUNT);
        } else if (previous == HeartsData.HALF || previous == HeartsData.MANY) {
            this.slider.setCount(Math.max(this.lastCount, HeartsData.MIN_COUNT));
        }
        refreshCountControls();
    }

    private void refreshCountControls() {
        boolean enabled = this.variant != HeartsData.HALF;
        this.slider.active = enabled;
        this.minus.active = enabled;
        this.plus.active = enabled;
    }

    private void applyAndClose() {
        int c = HeartsData.normalizeCount(variant, count);
        ModNetwork.CHANNEL.sendToServer(new ApplyHeartsPacket(variant, c, hand == InteractionHand.OFF_HAND));
        this.onClose();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        g.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 72, 0xFFFFFF);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ------------------------------------------------------------------

    /** Кнопка-вариация: иконка сердец сверху и подпись снизу. */
    private static class VariantButton extends Button {
        private final int index;
        private final BooleanSupplier selected;

        VariantButton(int x, int y, int w, int h, int index, BooleanSupplier selected, OnPress onPress) {
            super(x, y, w, h, Component.empty(), onPress, DEFAULT_NARRATION);
            this.index = index;
            this.selected = selected;
        }

        @Override
        public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            super.renderWidget(g, mouseX, mouseY, partialTick);
            int cx = getX() + width / 2;
            int iy = getY() + 12;

            switch (index) {
                case HeartsData.NORMAL -> {
                    HeartRender.container(g, cx - 4, iy);
                    HeartRender.red(g, cx - 4, iy, false);
                }
                case HeartsData.RAINBOW -> {
                    for (int k = 0; k < 3; k++) {
                        int hx = cx - 13 + k * 9;
                        HeartRender.container(g, hx, iy);
                        HeartRender.tinted(g, hx, iy, false, HeartRender.rainbow(k * 0.15f));
                    }
                }
                case HeartsData.HALF -> {
                    HeartRender.container(g, cx - 4, iy);
                    HeartRender.red(g, cx - 4, iy, true);
                }
                default -> {
                    for (int k = 0; k < 5; k++) {
                        int hx = cx - 22 + k * 8;
                        HeartRender.container(g, hx, iy);
                        HeartRender.red(g, hx, iy, false);
                    }
                }
            }

            g.drawCenteredString(Minecraft.getInstance().font, Component.translatable(NAME_KEYS[index]),
                    cx, getY() + height - 14, 0xFFFFFF);

            if (selected.getAsBoolean()) {
                int c = 0xFFFFD83A;
                g.fill(getX(), getY(), getX() + width, getY() + 2, c);
                g.fill(getX(), getY() + height - 2, getX() + width, getY() + height, c);
                g.fill(getX(), getY(), getX() + 2, getY() + height, c);
                g.fill(getX() + width - 2, getY(), getX() + width, getY() + height, c);
            }
        }
    }

    /** Ползунок количества от 1 до 50. */
    private static class CountSlider extends AbstractSliderButton {
        private final IntConsumer onChange;

        CountSlider(int x, int y, int w, int h, int count, IntConsumer onChange) {
            super(x, y, w, h, Component.empty(), (count - HeartsData.MIN_COUNT) / 49.0);
            this.onChange = onChange;
            updateMessage();
        }

        private int getCount() {
            return HeartsData.MIN_COUNT + (int) Math.round(this.value * (HeartsData.MAX_COUNT - HeartsData.MIN_COUNT));
        }

        void setCount(int c) {
            c = HeartsData.clampCount(c);
            this.value = (c - HeartsData.MIN_COUNT) / 49.0;
            updateMessage();
            applyValue();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("gui.rainbowmod.hearts.count", getCount()));
        }

        @Override
        protected void applyValue() {
            onChange.accept(getCount());
        }
    }
}
