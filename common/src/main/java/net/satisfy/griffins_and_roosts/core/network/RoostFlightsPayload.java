package net.satisfy.griffins_and_roosts.core.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record RoostFlightsPayload(List<Flight> flights) implements CustomPacketPayload {
    public static final Type<RoostFlightsPayload> TYPE = new Type<>(GriffinRoosts.identifier("roost_flights"));

    public record Flight(int id, double x, double z, BlockPos target, int state, String name) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Flight> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Flight::id,
                ByteBufCodecs.DOUBLE, Flight::x,
                ByteBufCodecs.DOUBLE, Flight::z,
                BlockPos.STREAM_CODEC, Flight::target,
                ByteBufCodecs.VAR_INT, Flight::state,
                ByteBufCodecs.STRING_UTF8, Flight::name,
                Flight::new);
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, RoostFlightsPayload> CODEC = StreamCodec.composite(
            Flight.CODEC.apply(ByteBufCodecs.list()), RoostFlightsPayload::flights,
            RoostFlightsPayload::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
