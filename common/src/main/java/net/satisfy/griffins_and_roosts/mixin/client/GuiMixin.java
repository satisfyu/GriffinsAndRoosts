package net.satisfy.griffins_and_roosts.mixin.client;

import net.minecraft.client.gui.Gui;
import net.satisfy.griffins_and_roosts.client.effect.MomentumBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Gui.class)
public abstract class GuiMixin {
    @Inject(method = "isExperienceBarVisible", at = @At("HEAD"), cancellable = true)
    private void griffins_and_roosts$hideForMomentum(CallbackInfoReturnable<Boolean> cir) {
        if (MomentumBar.isVisible()) {
            cir.setReturnValue(false);
        }
    }
}
