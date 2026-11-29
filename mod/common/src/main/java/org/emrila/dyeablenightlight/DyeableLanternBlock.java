package org.emrila.dyeablenightlight;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.function.Function;

public class DyeableLanternBlock extends Block implements SimpleWaterloggedBlock {

    //Faces awaay from the supporting block, UP = standing, DOWN = hanging.
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final VoxelShape STANDING_SHAPE = Block.box(5, 0, 5, 11, 6, 11);
    private static final VoxelShape HANGING_SHAPE = Block.box(5, 10, 5, 11, 16, 11);
    private static final Map<Direction, VoxelShape> WALL_SHAPES = Shapes.rotateHorizontal(Block.box(5, 5, 10, 11, 11, 16));

    private final DyeColor color;
    private final Function<DyeColor, DyeableLanternBlock> variants;

    public DyeableLanternBlock(DyeColor color, BlockBehaviour.Properties properties, Function<DyeColor, DyeableLanternBlock> variants) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP).setValue(WATERLOGGED, false));
        this.color = color;
        this.variants = variants;
    }

    public DyeColor color() {
        return color;
    }

    public static Properties properties(DyeColor color) {
        return Properties.ofFullCopy(Blocks.LANTERN).mapColor(color);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, WATERLOGGED);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = defaultBlockState().setValue(WATERLOGGED, level.getFluidState(pos).is(Fluids.WATER));

        for (Direction direction : context.getNearestLookingDirections()) {
            if(hasSupport(level, pos, direction) && (direction.getAxis() == Direction.Axis.Y || direction.getAxis().isHorizontal() )){
                return state.setValue(FACING, direction.getOpposite());
            }
        }

        return null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return hasSupport(level, pos, state.getValue(FACING).getOpposite());
    }

    private static boolean hasSupport(LevelReader level, BlockPos pos, Direction directionToSupport) {
        return true;
       /* BlockPos supportPos = pos.relative(directionToSupport);
        Direction supportFace = directionToSupport.getOpposite();

        return directionToSupport.getAxis() == Direction.Axis.Y
                ? Block.canSupportCenter(level, supportPos, supportFace)
                : level.getBlockState(supportPos).isFaceSturdy(level, supportPos, supportFace);*/
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction directionToNeighbour, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        return directionToNeighbour == state.getValue(FACING).getOpposite() && !state.canSurvive(level, pos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        return switch (facing) {
            case UP -> STANDING_SHAPE;
            case DOWN -> HANGING_SHAPE;
            default -> WALL_SHAPES.get(facing);
        };
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED)
                ? Fluids.WATER.getSource(false)
                : super.getFluidState(state);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        DyeColor dye = stack.get(DataComponents.DYE);
        if (dye == null) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }

        if (dye == color) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide()) {
            BlockState recolored = variants.apply(dye).withPropertiesOf(state);
            if (!level.setBlock(pos, recolored, Block.UPDATE_ALL)) {
                return InteractionResult.FAIL;
            }
            stack.consume(1, player);
        }

        return InteractionResult.SUCCESS_SERVER;
    }

}
