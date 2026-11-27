package net.satisfy.griffins_and_roosts.core.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import org.jetbrains.annotations.NotNull;

public record RequestRoostFlightsPayload() implements CustomPacketPayload {
    public static final RequestRoostFlightsPayload INSTANCE = new RequestRoostFlightsPayload();
    public static final Type<RequestRoostFlightsPayload> TYPE = new Type<>(GriffinRoosts.identifier("request_roost_flights"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RequestRoostFlightsPayload> CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
