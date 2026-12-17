package com.stal111.forbidden_arcanus.common.block;

import com.stal111.forbidden_arcanus.common.block.properties.ModBlockStateProperties;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import com.stal111.forbidden_arcanus.core.init.ModItems;
import com.stal111.forbidden_arcanus.util.ModTags;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.ItemAbilities;
import org.jspecify.annotations.Nullable;

import java.util.Map;

/**
 * @author stal111
 */
public class EdelwoodLogBlock extends RotatedPillarBlock implements SimpleWaterloggedBlock {

    public static final BooleanProperty OILY = ModBlockStateProperties.OILY;
    public static final BooleanProperty LEAVES = ModBlockStateProperties.LEAVES;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public static final BooleanProperty CARVED_0 = ModBlockStateProperties.CARVED_0;
    public static final BooleanProperty CARVED_1 = ModBlockStateProperties.CARVED_1;
    public static final BooleanProperty CARVED_2 = ModBlockStateProperties.CARVED_2;
    public static final BooleanProperty CARVED_3 = ModBlockStateProperties.CARVED_3;
    public static final BooleanProperty[] CARVED_SIDES = {CARVED_0, CARVED_1, CARVED_2, CARVED_3};

    private static final Direction[] Y_SIDES = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
    private static final Direction[] Z_SIDES = {Direction.UP, Direction.EAST, Direction.DOWN, Direction.WEST};
    private static final Direction[] X_SIDES = {Direction.UP, Direction.SOUTH, Direction.DOWN, Direction.NORTH};

    protected static final Map<Direction.Axis, VoxelShape> SHAPES = Shapes.rotateAllAxis(
            Shapes.join(Shapes.block(), Block.boxZ(12.0, 0.0, 16.0), BooleanOp.ONLY_FIRST)
    );

    private static final float RAIN_FILL_CHANCE = 0.15F;
    private static final float OILY_CHANCE = 0.025F;

    public EdelwoodLogBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any()
                .setValue(AXIS, Direction.Axis.Y)
                .setValue(OILY, false)
                .setValue(LEAVES, false)
                .setValue(WATERLOGGED, false)
                .setValue(CARVED_0, false)
                .setValue(CARVED_1, false)
                .setValue(CARVED_2, false)
                .setValue(CARVED_3, false));
    }

    public static Direction[] getSideDirections(Direction.Axis axis) {
        return switch (axis) {
            case Y -> Y_SIDES;
            case Z -> Z_SIDES;
            case X -> X_SIDES;
        };
    }

    public static Direction getSideDirection(Direction.Axis axis, int index) {
        return getSideDirections(axis)[index];
    }

    public static @Nullable BooleanProperty getCarvedProperty(Direction.Axis axis, Direction direction) {
        Direction[] sides = getSideDirections(axis);

        for (int i = 0; i < sides.length; i++) {
            if (sides[i] == direction) {
                return CARVED_SIDES[i];
            }
        }
        return null;
    }

    public static BlockState setCarved(BlockState state, Direction direction, boolean carved) {
        BooleanProperty property = getCarvedProperty(state.getValue(AXIS), direction);

        return property != null ? state.setValue(property, carved) : state;
    }

    public static boolean areAllSidesCarved(BlockState state) {
        for (BooleanProperty property : CARVED_SIDES) {
            if (!state.getValue(property)) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return context.isHoldingItem(ModBlocks.EDELWOOD_LOG.get().asItem()) ? Shapes.block() : SHAPES.get(state.getValue(AXIS));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(AXIS));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean waterlogged = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
        return this.defaultBlockState()
                .setValue(AXIS, context.getClickedFace().getAxis())
                .setValue(WATERLOGGED, waterlogged);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextFloat() < OILY_CHANCE) {
            level.setBlock(pos, state.setValue(OILY, true), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return !state.getValue(OILY);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult result) {
        if (stack.is(Items.GLASS_BOTTLE) && state.getValue(OILY)) {
            ItemStack oil = new ItemStack(ModItems.EDELWOOD_OIL.get());

            stack.consume(1, player);

            level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);

            if (stack.isEmpty()) {
                player.setItemInHand(hand, oil);
            } else if (!player.getInventory().add(oil)) {
                player.drop(oil, false, Prediction.PREDICTED);
            }

            level.setBlockAndUpdate(pos, state.setValue(OILY, false));

            return InteractionResult.SUCCESS;
        } else if (stack.is(ItemTags.AXES)) {
            Direction.Axis axis = state.getValue(AXIS);
            Direction face = result.getDirection();

            if (face.getAxis() == axis) {
                Direction horizontal = player.getDirection().getOpposite();
                if (horizontal.getAxis() != axis) {
                    face = horizontal;
                }
            }

            BooleanProperty carvedProperty = getCarvedProperty(axis, face);

            if (carvedProperty != null && !state.getValue(carvedProperty)) {
                stack.hurtAndBreak(1, player, hand.asEquipmentSlot());

                if (player instanceof ServerPlayer serverPlayer) {
                    CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
                }

                level.playSound(player, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);

                BlockState updated = state.setValue(carvedProperty, true);

                if (updated.getValue(LEAVES) && areAllSidesCarved(updated)) {
                    updated = updated.setValue(LEAVES, false);
                }
                level.setBlockAndUpdate(pos, updated);

                return InteractionResult.SUCCESS;
            }
        } else if (stack.canPerformAction(ItemAbilities.SHEARS_HARVEST) && state.getValue(LEAVES)) {
            stack.hurtAndBreak(1, player, hand.asEquipmentSlot());

            level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(player, GameEvent.SHEAR, pos);

            level.setBlockAndUpdate(pos, state.setValue(LEAVES, false));

            return InteractionResult.SUCCESS;
        } else if (stack.getItem() instanceof BoneMealItem && !state.getValue(LEAVES) && !areAllSidesCarved(state)) {
            stack.consume(1, player);

            level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);

            level.setBlockAndUpdate(pos, state.setValue(LEAVES, true));

            return InteractionResult.SUCCESS;
        }

        return super.useItemOn(stack, state, level, pos, player, hand, result);
    }

    protected boolean shouldHandlePrecipitation(BlockState state, Level level, Biome.Precipitation precipitation) {
        return !state.getValue(WATERLOGGED)
                && state.getValue(AXIS) == Direction.Axis.Y
                && precipitation == Biome.Precipitation.RAIN
                && level.getRandom().nextFloat() < RAIN_FILL_CHANCE;
    }

    @Override
    public void handlePrecipitation(BlockState state, Level level, BlockPos pos, Biome.Precipitation precipitation) {
        if (!this.shouldHandlePrecipitation(state, level, precipitation)) {
            return;
        }

        BlockPos.MutableBlockPos targetPos = pos.mutable();
        BlockState targetState = state;

        while (true) {
            targetPos.move(Direction.DOWN);
            BlockState belowState = level.getBlockState(targetPos);

            if (!belowState.is(ModTags.Blocks.EDELWOOD_LOGS) || belowState.getValue(AXIS) != Direction.Axis.Y || belowState.getValue(WATERLOGGED)) {
                targetPos.move(Direction.UP);
                break;
            }

            targetState = belowState;
        }

        level.setBlockAndUpdate(targetPos, targetState.setValue(WATERLOGGED, true));
        level.gameEvent(null, GameEvent.FLUID_PLACE, targetPos);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        Direction.Axis oldAxis = state.getValue(AXIS);
        Direction.Axis newAxis = switch (rotation) {
            case COUNTERCLOCKWISE_90, CLOCKWISE_90 -> switch (oldAxis) {
                case X -> Direction.Axis.Z;
                case Z -> Direction.Axis.X;
                case Y -> Direction.Axis.Y;
            };
            default -> oldAxis;
        };

        BlockState result = state.setValue(AXIS, newAxis);

        for (int i = 0; i < CARVED_SIDES.length; i++) {
            Direction newDir = rotation.rotate(getSideDirection(oldAxis, i));
            result = setCarved(result, newDir, state.getValue(CARVED_SIDES[i]));
        }
        return result;
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        Direction.Axis axis = state.getValue(AXIS);
        BlockState result = state;

        for (int i = 0; i < CARVED_SIDES.length; i++) {
            Direction newDir = mirror.mirror(getSideDirection(axis, i));
            result = setCarved(result, newDir, state.getValue(CARVED_SIDES[i]));
        }
        return result;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, OILY, LEAVES, WATERLOGGED, CARVED_0, CARVED_1, CARVED_2, CARVED_3);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(state);
    }
}
