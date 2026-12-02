package com.example.rainbowmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Предмет с основным действием на ЛКМ (ПКМ у таких предметов меняет режим). */
public interface LeftClickItem {
    void onLeftClick(ServerPlayer player, ItemStack stack);
}
