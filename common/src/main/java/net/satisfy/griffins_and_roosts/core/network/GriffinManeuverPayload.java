package net.satisfy.griffins_and_roosts.core.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import org.jetbrains.annotations.NotNull;

public record GriffinManeuverPayload(int maneuver) implements CustomPacketPayload {
    public static final Type<GriffinManeuverPayload> TYPE = new Type<>(GriffinRoosts.identifier("griffin_maneuver"));
    public static final StreamCodec<RegistryFriendlyByteBuf, GriffinManeuverPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, GriffinManeuverPayload::maneuver,
            GriffinManeuverPayload::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
