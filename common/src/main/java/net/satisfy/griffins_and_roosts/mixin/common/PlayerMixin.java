package net.satisfy.griffins_and_roosts.mixin.common;

import net.minecraft.world.entity.player.Player;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "wantsToStopRiding", at = @At("HEAD"), cancellable = true)
    private void griffins_and_roosts$stayOnTaxi(CallbackInfoReturnable<Boolean> cir) {
        Player player = (Player) (Object) this;
        if (player.getVehicle() instanceof Griffin griffin && griffin.getState() == Griffin.CARRYING) {
            if (player.isShiftKeyDown()) {
                griffin.dismountRefused(player);
            }
            cir.setReturnValue(false);
        }
    }
}
