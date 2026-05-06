package koff.clickignoring.mixin.client;

import koff.clickignoring.Config;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class SneakingCancelsInteractionMixin {

    @Inject(method = "isSecondaryUseActive", at = @At("HEAD"), cancellable = true)
    private void clickignoring$noCancelWhenDyeing(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof LocalPlayer && Config.isDyeOnSign) {
            cir.setReturnValue(false);
            Config.isDyeOnSign = false;
        }
    }
}
