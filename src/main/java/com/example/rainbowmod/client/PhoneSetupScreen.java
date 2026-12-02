package com.example.rainbowmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** ЛКМ с телефоном: ник собеседника и заготовленные сообщения мессенджера. */
public class PhoneSetupScreen extends Screen {
    private EditBox nickBox;
    private final List<EditBox> replyBoxes = new ArrayList<>();

    public PhoneSetupScreen() {
        super(Component.translatable("phone.rainbowmod.setup_title"));
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new PhoneSetupScreen());
    }

    @Override
    protected void init() {
        PhoneData data = PhoneData.get();
        int w = 220;
        int x = (width - w) / 2;
        int y = height / 2 - 82;
        nickBox = new EditBox(font, x, y + 14, w, 18, Component.empty());
        nickBox.setMaxLength(24);
        nickBox.setValue(data.nick);
        addRenderableWidget(nickBox);
        replyBoxes.clear();
        for (int i = 0; i < PhoneData.REPLY_SLOTS; i++) {
            EditBox box = new EditBox(font, x, y + 50 + i * 22, w, 18, Component.empty());
            box.setMaxLength(80);
            box.setValue(data.replies.get(i));
            replyBoxes.add(box);
            addRenderableWidget(box);
        }
        addRenderableWidget(Button.builder(Component.translatable("phone.rainbowmod.save"), b -> {
            data.nick = nickBox.getValue().isBlank() ? "Друг" : nickBox.getValue();
            for (int i = 0; i < PhoneData.REPLY_SLOTS; i++) data.replies.set(i, replyBoxes.get(i).getValue());
            data.save();
            onClose();
        }).bounds(x, y + 50 + PhoneData.REPLY_SLOTS * 22 + 4, w, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int x = (width - 220) / 2;
        int y = height / 2 - 82;
        g.drawCenteredString(font, title, width / 2, y - 12, 0xFFFFFF);
        g.drawString(font, Component.translatable("phone.rainbowmod.nick"), x, y + 3, 0xBBBBBB);
        g.drawString(font, Component.translatable("phone.rainbowmod.replies"), x, y + 39, 0xBBBBBB);
        super.render(g, mouseX, mouseY, partialTick);
    }
}
