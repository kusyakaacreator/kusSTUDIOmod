package com.example.rainbowmod;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class CageTrapBlock extends Block {
    public CageTrapBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!(player instanceof ServerPlayer serverPlayer) || level.isClientSide()) return InteractionResult.SUCCESS;
        if (PrisonManager.isTrapped(serverPlayer)) return InteractionResult.CONSUME;
        if (PrisonManager.capture(serverPlayer, pos)) {
            return InteractionResult.CONSUME;
        }
        serverPlayer.displayClientMessage(
                net.minecraft.network.chat.Component.translatable("message.rainbowmod.cage_no_space"), true);
        return InteractionResult.CONSUME;
    }
}
