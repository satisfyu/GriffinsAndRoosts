package net.satisfy.griffins_and_roosts.core.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;

public record GriffinOrientationPayload(Quaternionf orientation) implements CustomPacketPayload {
    public static final Type<GriffinOrientationPayload> TYPE = new Type<>(GriffinRoosts.identifier("griffin_orientation"));
    public static final StreamCodec<RegistryFriendlyByteBuf, GriffinOrientationPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.QUATERNIONF, GriffinOrientationPayload::orientation,
            GriffinOrientationPayload::new);

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
