package net.satisfy.griffins_and_roosts.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.griffins_and_roosts.core.registry.EntityTypeRegistry;
import net.satisfy.griffins_and_roosts.core.world.RoostData;
import org.jetbrains.annotations.Nullable;

public class GriffinRoostBlockEntity extends BlockEntity {
    private static final int SYNC_INTERVAL = 10;
    private boolean occupied;
    private int variant;

    public GriffinRoostBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.GRIFFIN_ROOST.get(), pos, state);
    }

    public boolean isOccupied() {
        return occupied;
    }

    public int getVariant() {
        return variant;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GriffinRoostBlockEntity roost) {
        if (!(level instanceof ServerLevel serverLevel) || level.getGameTime() % SYNC_INTERVAL != 0) {
            return;
        }
        RoostData data = RoostData.get(serverLevel.getServer());
        GlobalPos global = GlobalPos.of(level.dimension(), pos);
        boolean home = data.griffinState(global) == RoostData.GRIFFIN_HOME;
        CompoundTag griffin = home ? data.griffinTag(global) : null;
        int variant = griffin != null ? griffin.getInt("Variant") : 0;
        if (home != roost.occupied || variant != roost.variant) {
            roost.occupied = home;
            roost.variant = variant;
            roost.setChanged();
            level.sendBlockUpdated(pos, state, state, 3);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        occupied = tag.getBoolean("Occupied");
        variant = tag.getInt("Variant");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Occupied", occupied);
        tag.putInt("Variant", variant);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
