package net.satisfy.griffins_and_roosts.core.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import org.jetbrains.annotations.NotNull;

public record SelectRoostPayload(BlockPos origin, BlockPos target, int mode) implements CustomPacketPayload {
    public static final int FLY_ALONE = 0;
    public static final int FLY_TOGETHER = 1;
    public static final int SEND_ITEMS = 2;
    public static final int CALL_GRIFFIN = 3;
    public static final int TAKE_OUT = 4;
    public static final Type<SelectRoostPayload> TYPE = new Type<>(GriffinRoosts.identifier("select_roost"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SelectRoostPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, SelectRoostPayload::origin,
            BlockPos.STREAM_CODEC, SelectRoostPayload::target,
            ByteBufCodecs.VAR_INT, SelectRoostPayload::mode,
            SelectRoostPayload::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
