package com.example.rainbowmod.client;

import com.example.rainbowmod.BoxingGloveItem;
import com.example.rainbowmod.FallenKingSwordItem;
import com.example.rainbowmod.JesterStaffItem;
import com.example.rainbowmod.RainbowMod;
import com.example.rainbowmod.SnowShooterItem;
import com.example.rainbowmod.SpiderWebItem;
import com.example.rainbowmod.network.ModNetwork;
import com.example.rainbowmod.network.SetModePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Окно выбора варианта действия предмета (открывается на ПКМ). */
public class ModeSelectScreen extends Screen {
    private record Option(String icon, Component label, int value) {}

    private static final int CELL = 56;
    private static final int GAP = 6;
    private static final int ICON = 32;

    private final int kind;
    private final List<Option> options = new ArrayList<>();
    private int current;

    public ModeSelectScreen(int kind) {
        super(Component.translatable("screen.rainbowmod.mode.title"));
        this.kind = kind;
        ItemStack stack = Minecraft.getInstance().player.getMainHandItem();
        if (kind == SetModePacket.WEB) {
            options.add(new Option("web_shoot", Component.translatable("mode.rainbowmod.web_shoot"), 0));
            options.add(new Option("web_swing", Component.translatable("mode.rainbowmod.web_swing"), 1));
            current = SpiderWebItem.getMode(stack);
        } else if (kind == SetModePacket.SNOW) {
            options.add(new Option("snow_single", Component.translatable("mode.rainbowmod.snow_single"), 0));
            options.add(new Option("snow_ice", Component.translatable("mode.rainbowmod.snow_ice"), 1));
            options.add(new Option("snow_queue", Component.translatable("mode.rainbowmod.snow_queue"), 2));
            current = SnowShooterItem.getMode(stack);
        } else if (kind == SetModePacket.FALLEN) {
            options.add(new Option("fallen_summon", Component.translatable("mode.rainbowmod.fallen_summon"), 0));
            options.add(new Option("fallen_infect", Component.translatable("mode.rainbowmod.fallen_infect"), 1));
            current = FallenKingSwordItem.getMode(stack);
        } else if (kind == SetModePacket.JESTER) {
            options.add(new Option("jester_minions", Component.translatable("mode.rainbowmod.jester_0"), 0));
            options.add(new Option("jester_confetti", Component.translatable("mode.rainbowmod.jester_1"), 1));
            options.add(new Option("jester_joke", Component.translatable("mode.rainbowmod.jester_2"), 2));
            current = JesterStaffItem.getMode(stack);
        } else {
            for (int range : new int[]{1, 5, 10, 15, 20, 30}) {
                options.add(new Option("glove_" + range,
                        Component.translatable("mode.rainbowmod.glove_range", range), range));
            }
            current = BoxingGloveItem.getRange(stack);
        }
    }

    public static void open(int kind) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.setScreen(new ModeSelectScreen(kind));
    }

    private int left() {
        return (width - (options.size() * CELL + (options.size() - 1) * GAP)) / 2;
    }

    private int top() {
        return height / 2 - CELL / 2;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int l = left();
        int t = top();
        int panelW = options.size() * CELL + (options.size() - 1) * GAP + 24;
        g.fill(l - 12, t - 34, l - 12 + panelW, t + CELL + 30, 0xE0181820);
        g.renderOutline(l - 12, t - 34, panelW, CELL + 64, 0xFF6A6AFF);
        g.drawCenteredString(font, title, width / 2, t - 24, 0xFFFFFF);

        for (int i = 0; i < options.size(); i++) {
            Option option = options.get(i);
            int x = l + i * (CELL + GAP);
            boolean hover = mouseX >= x && mouseX < x + CELL && mouseY >= t && mouseY < t + CELL;
            boolean selected = option.value() == current;
            g.fill(x, t, x + CELL, t + CELL, hover ? 0xFF3A3A5A : 0xFF26263A);
            if (selected) g.renderOutline(x - 1, t - 1, CELL + 2, CELL + 2, 0xFFFFD84A);
            ResourceLocation icon = new ResourceLocation(RainbowMod.MODID, "textures/gui/mode/" + option.icon() + ".png");
            g.blit(icon, x + (CELL - ICON) / 2, t + 6, 0, 0, ICON, ICON, ICON, ICON);
            g.drawCenteredString(font, option.label(), x + CELL / 2, t + CELL - 14, selected ? 0xFFD84A : 0xFFFFFF);
        }
        g.drawCenteredString(font, Component.translatable("screen.rainbowmod.mode.hint"),
                width / 2, t + CELL + 14, 0xAAAAAA);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int l = left();
        int t = top();
        for (int i = 0; i < options.size(); i++) {
            int x = l + i * (CELL + GAP);
            if (mouseX >= x && mouseX < x + CELL && mouseY >= t && mouseY < t + CELL) {
                ModNetwork.CHANNEL.sendToServer(new SetModePacket(kind, options.get(i).value()));
                onClose();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
