package net.satisfy.griffins_and_roosts.core.block;

import com.mojang.serialization.MapCodec;
import dev.architectury.networking.NetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.foundation.overlay.BlockNotice;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import net.satisfy.griffins_and_roosts.core.network.OpenRoostMapPayload;
import net.satisfy.griffins_and_roosts.core.network.OpenRoostRenamePayload;
import net.satisfy.griffins_and_roosts.core.registry.EntityTypeRegistry;
import net.satisfy.griffins_and_roosts.core.world.RoostData;
import net.satisfy.griffins_and_roosts.core.world.TerrainSampler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class GriffinRoostBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<GriffinRoostBlock> CODEC = simpleCodec(GriffinRoostBlock::new);
    public static final EnumProperty<RoostPart> PART = EnumProperty.create("part", RoostPart.class);
    private static final int EXPLORE_RADIUS = 4;
    private static final int TERRAIN_MARGIN = 24;
    private static final int MAX_TERRAIN_CHUNKS = 6000;
    private static final VoxelShape LOWER_NS = Block.box(0.0, 0.0, 4.0, 16.0, 16.0, 12.0);
    private static final VoxelShape LOWER_EW = Block.box(4.0, 0.0, 0.0, 12.0, 16.0, 16.0);
    private static final VoxelShape UPPER_NS = Block.box(0.0, 0.0, 2.0, 16.0, 5.0, 14.0);
    private static final VoxelShape UPPER_EW = Block.box(2.0, 0.0, 0.0, 14.0, 5.0, 16.0);

    public GriffinRoostBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, RoostPart.MAIN));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    public static BlockPos mainPos(BlockState state, BlockPos pos) {
        return state.getValue(PART).toMain(pos, state.getValue(FACING));
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockPos main = context.getClickedPos();
        Level level = context.getLevel();
        for (RoostPart part : RoostPart.values()) {
            BlockPos pos = part.fromMain(main, facing);
            if (pos.getY() >= level.getMaxBuildHeight() || !level.getBlockState(pos).canBeReplaced(context)) {
                return null;
            }
        }
        return defaultBlockState().setValue(FACING, facing).setValue(PART, RoostPart.MAIN);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        Direction facing = state.getValue(FACING);
        for (RoostPart part : RoostPart.values()) {
            if (part != RoostPart.MAIN) {
                level.setBlock(part.fromMain(pos, facing), state.setValue(PART, part), 3);
            }
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        String name = stack.has(DataComponents.CUSTOM_NAME) ? stack.getHoverName().getString() : "";
        RoostData data = RoostData.get(serverLevel.getServer());
        GlobalPos global = GlobalPos.of(level.dimension(), pos);
        data.add(global, name);
        if (placer instanceof ServerPlayer player) {
            data.discover(player.getUUID(), global);
        }
        TerrainSampler.explore(serverLevel, pos, EXPLORE_RADIUS, true);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        BlockPos main = mainPos(state, pos);
        Direction facing = state.getValue(FACING);
        for (RoostPart part : RoostPart.values()) {
            BlockPos other = part.fromMain(main, facing);
            if (!other.equals(pos) && level.getBlockState(other).is(this)) {
                level.setBlock(other, Blocks.AIR.defaultBlockState(), 35);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            BlockPos main = mainPos(state, pos);
            Direction facing = state.getValue(FACING);
            for (RoostPart part : RoostPart.values()) {
                BlockPos other = part.fromMain(main, facing);
                if (!other.equals(pos) && level.getBlockState(other).is(this)) {
                    level.setBlock(other, Blocks.AIR.defaultBlockState(), 35);
                }
            }
            if (state.getValue(PART) == RoostPart.MAIN && level instanceof ServerLevel serverLevel) {
                Griffin griffin = RoostData.spawnGriffin(serverLevel, main);
                if (griffin != null) {
                    griffin.release(serverLevel);
                }
                RoostData.get(serverLevel.getServer()).remove(GlobalPos.of(level.dimension(), main));
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean northSouth = state.getValue(FACING).getAxis() == Direction.Axis.Z;
        if (state.getValue(PART).isTop()) {
            return northSouth ? UPPER_NS : UPPER_EW;
        }
        return northSouth ? LOWER_NS : LOWER_EW;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return state.getValue(PART) == RoostPart.MAIN ? RenderShape.MODEL : RenderShape.INVISIBLE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == RoostPart.MAIN ? new GriffinRoostBlockEntity(pos, state) : null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != EntityTypeRegistry.GRIFFIN_ROOST.get()) {
            return null;
        }
        return (lvl, pos, st, be) -> GriffinRoostBlockEntity.serverTick(lvl, pos, st, (GriffinRoostBlockEntity) be);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos clicked, Player player, BlockHitResult hit) {
        if (!(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        BlockPos pos = mainPos(state, clicked);
        RoostData data = RoostData.get(serverLevel.getServer());
        GlobalPos global = GlobalPos.of(level.dimension(), pos);
        if (!data.isRoost(global)) {
            data.add(global, "");
        }
        if (serverPlayer.getVehicle() instanceof Griffin griffin && griffin.isTamed() && griffin.isOwnedBy(serverPlayer)) {
            data.discover(serverPlayer.getUUID(), global);
            if (data.griffinState(global) != RoostData.NO_GRIFFIN) {
                BlockNotice.send(serverPlayer, pos, Component.translatable("notice.griffins_and_roosts.roost.occupied"));
                return InteractionResult.CONSUME;
            }
            serverPlayer.stopRiding();
            griffin.storeInRoost(serverLevel, pos);
            BlockNotice.send(serverPlayer, pos, Component.translatable("notice.griffins_and_roosts.roost.stationed"));
            return InteractionResult.CONSUME;
        }
        if (player.isSecondaryUseActive() && data.hasDiscovered(serverPlayer.getUUID(), global)) {
            NetworkManager.sendToPlayer(serverPlayer, new OpenRoostRenamePayload(pos, data.name(global)));
            return InteractionResult.CONSUME;
        }
        if (data.discover(serverPlayer.getUUID(), global)) {
            BlockNotice.send(serverPlayer, pos, Component.translatable("notice.griffins_and_roosts.roost.discovered"));
        }
        TerrainSampler.explore(serverLevel, pos, EXPLORE_RADIUS, true);
        List<RoostData.Roost> roosts = data.discoveredIn(serverPlayer.getUUID(), level.dimension());
        int minX = pos.getX();
        int minZ = pos.getZ();
        int maxX = pos.getX();
        int maxZ = pos.getZ();
        List<BlockPos> available = new ArrayList<>();
        for (RoostData.Roost roost : roosts) {
            minX = Math.min(minX, roost.pos().getX());
            minZ = Math.min(minZ, roost.pos().getZ());
            maxX = Math.max(maxX, roost.pos().getX());
            maxZ = Math.max(maxZ, roost.pos().getZ());
            if (data.griffinState(GlobalPos.of(level.dimension(), roost.pos())) == RoostData.GRIFFIN_HOME) {
                available.add(roost.pos());
            }
        }
        List<RoostData.TerrainChunk> terrain = data.terrainWithin(level.dimension(), (minX >> 4) - TERRAIN_MARGIN, (minZ >> 4) - TERRAIN_MARGIN, (maxX >> 4) + TERRAIN_MARGIN, (maxZ >> 4) + TERRAIN_MARGIN, MAX_TERRAIN_CHUNKS);
        CompoundTag griffin = data.griffinTag(global);
        int flags = 0;
        if (griffin != null) {
            flags |= OpenRoostMapPayload.HAS_GRIFFIN;
            if (griffin.getBoolean(Griffin.CHEST_KEY)) {
                flags |= OpenRoostMapPayload.CAN_SEND;
            }
            if (Griffin.isSaddled(griffin)) {
                flags |= OpenRoostMapPayload.SADDLED;
            }
            if (Griffin.hasTwoSeats(griffin)) {
                flags |= OpenRoostMapPayload.TWO_SEATS;
            }
            if (griffin.hasUUID("Owner") && griffin.getUUID("Owner").equals(serverPlayer.getUUID())) {
                flags |= OpenRoostMapPayload.IS_OWNER;
            }
        }
        NetworkManager.sendToPlayer(serverPlayer, new OpenRoostMapPayload(pos, flags, roosts, available, terrain, (float) Griffin.estimatedFlightSpeed(serverPlayer)));
        return InteractionResult.CONSUME;
    }
}
