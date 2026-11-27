package net.satisfy.griffins_and_roosts.mixin.client;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.satisfy.griffins_and_roosts.client.flight.AerobaticFlight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void griffins_and_roosts$aerobaticTurn(double yaw, double pitch, CallbackInfo ci) {
        if ((Object) this instanceof LocalPlayer player && AerobaticFlight.handleMouse(player, yaw, pitch)) {
            ci.cancel();
        }
    }
}
