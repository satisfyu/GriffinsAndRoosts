package net.satisfy.griffins_and_roosts.core.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import org.jetbrains.annotations.NotNull;

public record GriffinGadgetPayload() implements CustomPacketPayload {
    public static final Type<GriffinGadgetPayload> TYPE = new Type<>(GriffinRoosts.identifier("griffin_gadget"));
    public static final StreamCodec<RegistryFriendlyByteBuf, GriffinGadgetPayload> CODEC = StreamCodec.unit(new GriffinGadgetPayload());

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
