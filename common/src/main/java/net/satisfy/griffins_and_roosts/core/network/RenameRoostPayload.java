package net.satisfy.griffins_and_roosts.core.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import org.jetbrains.annotations.NotNull;

public record RenameRoostPayload(BlockPos pos, String name) implements CustomPacketPayload {
    public static final int MAX_LENGTH = 32;
    public static final Type<RenameRoostPayload> TYPE = new Type<>(GriffinRoosts.identifier("rename_roost"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RenameRoostPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, RenameRoostPayload::pos,
            ByteBufCodecs.stringUtf8(MAX_LENGTH), RenameRoostPayload::name,
            RenameRoostPayload::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
