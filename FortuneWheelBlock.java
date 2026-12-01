package com.example.rainbowmod;

import com.example.rainbowmod.client.ClientProxy;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

/** Колесо фортуны: ПКМ — настройка, ЛКМ (обрабатывается на клиенте) — запустить вращение. */
public class FortuneWheelBlock extends Block {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    // Приближённая форма колеса: плоскость диска, центральная стойка и основание.
    private static final VoxelShape NORTH_SHAPE = Shapes.or(
            Block.box(1, 1, 6, 15, 15, 8),
            Block.box(7.5, 1, 8, 8.5, 8, 9.5),
            Block.box(3, 0, 5, 13, 1, 13));

    public FortuneWheelBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, net.minecraft.core.Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        if (facing == Direction.NORTH) return NORTH_SHAPE;

        VoxelShape[] rotated = {Shapes.empty()};
        NORTH_SHAPE.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> {
            double x1, z1, x2, z2;
            switch (facing) {
                case EAST -> {
                    x1 = 16 - maxZ; x2 = 16 - minZ;
                    z1 = minX; z2 = maxX;
                }
                case SOUTH -> {
                    x1 = 16 - maxX; x2 = 16 - minX;
                    z1 = 16 - maxZ; z2 = 16 - minZ;
                }
                case WEST -> {
                    x1 = minZ; x2 = maxZ;
                    z1 = 16 - maxX; z2 = 16 - minX;
                }
                default -> {
                    x1 = minX; x2 = maxX; z1 = minZ; z2 = maxZ;
                }
            }
            rotated[0] = Shapes.or(rotated[0], Block.box(x1, minY, z1, x2, maxY, z2));
        });
        return rotated[0];
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide()) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientProxy.openWheelConfig(pos));
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
