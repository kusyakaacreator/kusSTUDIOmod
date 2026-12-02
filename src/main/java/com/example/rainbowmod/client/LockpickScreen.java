package com.example.rainbowmod.client;

import com.example.rainbowmod.network.LockpickAttemptPacket;
import com.example.rainbowmod.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class LockpickScreen extends Screen {
    private int phase;
    private int attempts;
    private int elapsed;
    private boolean waiting;

    public LockpickScreen(int phase, int attempts) {
        super(Component.translatable("gui.rainbowmod.lockpick.title"));
        this.phase = phase;
        this.attempts = attempts;
    }

    public void update(int newPhase, int newAttempts) {
        phase = newPhase;
        attempts = newAttempts;
        elapsed = 0;
        waiting = false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        if (!waiting) elapsed++;
    }

    private void attempt() {
        if (waiting || attempts <= 0) return;
        waiting = true;
        ModNetwork.CHANNEL.sendToServer(new LockpickAttemptPacket());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            attempt();
            return true;
        }
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_SPACE || keyCode == GLFW.GLFW_KEY_ENTER) {
            attempt();
            return true;
        }
        return keyCode != GLFW.GLFW_KEY_ESCAPE;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xFF090D13);
        int center = width / 2;
        graphics.drawCenteredString(font, title, center, height / 5, 0xFFFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("gui.rainbowmod.lockpick.help"),
                center, height / 5 + 28, 0xFFB9C9D7);
        graphics.drawCenteredString(font,
                Component.translatable("gui.rainbowmod.lockpick.attempts", attempts),
                center, height / 5 + 58, 0xFFFFD66E);

        int left = center - 150;
        int top = height / 2 - 12;
        int barWidth = 300;
        graphics.fill(left, top, left + barWidth, top + 24, 0xFF252D36);
        int targetStart = 60;
        int targetWidth = Math.max(8, barWidth * 10 / 80);
        int targetX = left + barWidth * targetStart / 80;
        if (targetX + targetWidth > left + barWidth) targetWidth = left + barWidth - targetX;
        graphics.fill(targetX, top, targetX + targetWidth, top + 24, 0xFF4A9A62);
        int marker = Math.floorMod(elapsed + phase, 80);
        int markerX = left + barWidth * marker / 80;
        graphics.fill(markerX - 2, top - 8, markerX + 3, top + 32, 0xFFFF5555);
        graphics.drawCenteredString(font, Component.translatable("gui.rainbowmod.lockpick.click"),
                center, top + 34, waiting ? 0xFF8A8A8A : 0xFFFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
