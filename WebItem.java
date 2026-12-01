package com.example.rainbowmod;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Паутина: ЛКМ — выбор режима (выстрел / полёт), ПКМ — само действие. */
public class WebItem extends Item {
    public static final String MODE = "Mode"; // 0 = выстрел, 1 = полёт

    public WebItem(Properties properties) {
        super(properties);
    }

    public static int getMode(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getInt(MODE) : 0;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer sp) {
            if (getMode(stack) == 0) {
                if (WebManager.shoot(sp)) player.getCooldowns().addCooldown(this, 15);
            } else {
                WebManager.toggleSwing(sp);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getMode(stack) == 0
                ? "gui.rainbowmod.web.shoot" : "gui.rainbowmod.web.swing"));
    }
}
