package net.satisfy.griffins_and_roosts.core.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import net.satisfy.griffins_and_roosts.core.world.RoostData;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record OpenRoostMapPayload(BlockPos origin, int flags, List<RoostData.Roost> roosts, List<BlockPos> available, List<RoostData.TerrainChunk> terrain, float flightSpeed) implements CustomPacketPayload {
    public static final int HAS_GRIFFIN = 1;
    public static final int CAN_SEND = 2;
    public static final int IS_OWNER = 4;
    public static final int SADDLED = 8;
    public static final int TWO_SEATS = 16;
    public static final Type<OpenRoostMapPayload> TYPE = new Type<>(GriffinRoosts.identifier("open_roost_map"));
    private static final StreamCodec<RegistryFriendlyByteBuf, RoostData.Roost> ROOST_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, RoostData.Roost::pos,
            ByteBufCodecs.STRING_UTF8, RoostData.Roost::name,
            RoostData.Roost::new);
    private static final StreamCodec<RegistryFriendlyByteBuf, RoostData.TerrainChunk> TERRAIN_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, RoostData.TerrainChunk::pos,
            ByteBufCodecs.BYTE_ARRAY, RoostData.TerrainChunk::colors,
            RoostData.TerrainChunk::new);
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenRoostMapPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, OpenRoostMapPayload::origin,
            ByteBufCodecs.VAR_INT, OpenRoostMapPayload::flags,
            ROOST_CODEC.apply(ByteBufCodecs.list()), OpenRoostMapPayload::roosts,
            BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list()), OpenRoostMapPayload::available,
            TERRAIN_CODEC.apply(ByteBufCodecs.list()), OpenRoostMapPayload::terrain,
            ByteBufCodecs.FLOAT, OpenRoostMapPayload::flightSpeed,
            OpenRoostMapPayload::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
