package com.example.rainbowmod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Табличка для протестов. Картинка (0..4): 0 жители, 1 Корн, 2-4 Хорёк (RU / EN / FR).
 * ЛКМ по табличке — следующая картинка.
 */
public class ProtestSignBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty IMAGE = IntegerProperty.create("image", 0, 4);

    private static final VoxelShape SHAPE_NS = Shapes.or(
            Block.box(7, 0, 7, 9, 16, 9), Block.box(0, 10, 7, 16, 24, 9));
    private static final VoxelShape SHAPE_EW = Shapes.or(
            Block.box(7, 0, 7, 9, 16, 9), Block.box(7, 10, 0, 9, 24, 16));

    public ProtestSignBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(IMAGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, IMAGE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction d = state.getValue(FACING);
        return (d == Direction.NORTH || d == Direction.SOUTH) ? SHAPE_NS : SHAPE_EW;
    }

    private void nextImage(BlockState state, Level level, BlockPos pos) {
        level.setBlock(pos, state.cycle(IMAGE), 3);
        level.playSound(null, pos, SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.8f, 1.2f);
    }

    /** ЛКМ — сменить картинку. */
    @Override
    @SuppressWarnings("deprecation")
    public void attack(BlockState state, Level level, BlockPos pos, Player player) {
        if (!level.isClientSide()) {
            nextImage(state, level, pos);
        }
    }

    /** ПКМ пустой рукой — то же самое (нужно в творческом режиме, где ЛКМ ломает блок сразу). */
    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!player.getItemInHand(hand).isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            nextImage(state, level, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
