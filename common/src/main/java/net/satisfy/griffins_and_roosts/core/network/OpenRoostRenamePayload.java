package net.satisfy.griffins_and_roosts.core.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import org.jetbrains.annotations.NotNull;

public record OpenRoostRenamePayload(BlockPos pos, String name) implements CustomPacketPayload {
    public static final Type<OpenRoostRenamePayload> TYPE = new Type<>(GriffinRoosts.identifier("open_roost_rename"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenRoostRenamePayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, OpenRoostRenamePayload::pos,
            ByteBufCodecs.STRING_UTF8, OpenRoostRenamePayload::name,
            OpenRoostRenamePayload::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
