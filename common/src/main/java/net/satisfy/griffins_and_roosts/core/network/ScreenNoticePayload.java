package net.satisfy.griffins_and_roosts.core.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import org.jetbrains.annotations.NotNull;

public record ScreenNoticePayload(Component title) implements CustomPacketPayload {
    public static final Type<ScreenNoticePayload> TYPE = new Type<>(GriffinRoosts.identifier("screen_notice"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ScreenNoticePayload> CODEC = StreamCodec.composite(
            ComponentSerialization.STREAM_CODEC, ScreenNoticePayload::title,
            ScreenNoticePayload::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
