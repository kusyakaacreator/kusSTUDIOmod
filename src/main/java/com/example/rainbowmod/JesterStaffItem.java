package com.example.rainbowmod;

import com.example.rainbowmod.network.JesterLaughPacket;
import com.example.rainbowmod.network.ModNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Посох Джестера: приспешники, залп конфетти, смертельная шутка. ПКМ — выбор, ЛКМ — применение. */
public class JesterStaffItem extends Item implements LeftClickItem {
    public static final String MODE_TAG = "JesterMode";
    public static final int MINIONS = 0;
    public static final int CONFETTI = 1;
    public static final int JOKE = 2;
    public static final int JOKE_COUNT = 20;
    public static final int CONFETTI_CHARGE = 40;
    public static final int JOKE_TOTAL = 100;

    public JesterStaffItem(Properties properties) {
        super(properties);
    }

    public static int getMode(ItemStack stack) {
        return stack.hasTag() ? Math.floorMod(stack.getTag().getInt(MODE_TAG), 3) : 0;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> com.example.rainbowmod.client.ModeSelectScreen.open(4));
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }

    @Override
    public void onLeftClick(ServerPlayer player, ItemStack stack) {
        if (player.getCooldowns().isOnCooldown(this) || JesterEvents.isBusy(player)) return;
        switch (getMode(stack)) {
            case MINIONS -> spawnMinions(player);
            case CONFETTI -> {
                JesterEvents.start(player, JesterEvents.CONFETTI, CONFETTI_CHARGE);
                player.getCooldowns().addCooldown(this, 20 * 6);
                player.displayClientMessage(Component.translatable("message.rainbowmod.confetti_charging"), true);
            }
            default -> {
                JesterEvents.start(player, JesterEvents.JOKE, JOKE_TOTAL);
                player.getCooldowns().addCooldown(this, 20 * 20);
            }
        }
    }

    private void spawnMinions(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = player.getLookAngle();
        for (int i = 0; i < 3; i++) {
            JesterMinion minion = new JesterMinion(RainbowMod.JESTER_MINION.get(), level);
            double angle = Math.toRadians(player.getYRot() + (i - 1) * 50.0);
            double x = player.getX() - Math.sin(angle) * 1.8;
            double z = player.getZ() + Math.cos(angle) * 1.8;
            minion.moveTo(x, player.getY(), z, player.getYRot(), 0.0f);
            minion.setVariant(i);
            minion.setOwner(player);
            minion.setPersistenceRequired();
            level.addFreshEntity(minion);
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.FIREWORK, x, player.getY() + 0.6, z,
                    14, 0.25, 0.4, 0.25, 0.05);
        }
        player.getCooldowns().addCooldown(this, 20 * 12);
        level.playSound(null, player.blockPosition(), SoundEvents.WITCH_CELEBRATE, SoundSource.PLAYERS, 1.0f, 1.3f);
        player.displayClientMessage(Component.translatable("message.rainbowmod.minions_called"), true);
    }

    /** Десять случайных шуток в чат. */
    public static void sendJoke(ServerPlayer player, List<Integer> order, int index) {
        if (index < order.size()) {
            player.sendSystemMessage(Component.translatable("joke.rainbowmod." + order.get(index)));
        }
    }

    public static List<Integer> randomJokes() {
        List<Integer> all = new ArrayList<>();
        for (int i = 0; i < JOKE_COUNT; i++) all.add(i);
        Collections.shuffle(all);
        return all.subList(0, 10);
    }

    public static void laugh(ServerPlayer player) {
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new JesterLaughPacket(70));
        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.WITCH_CELEBRATE,
                SoundSource.PLAYERS, 1.5f, 0.6f);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.rainbowmod.jester_staff"));
        tooltip.add(Component.translatable("mode.rainbowmod.jester_" + getMode(stack)));
    }
}
