package dev.nanomango.zhcn.mixin;

import dev.nanomango.zhcn.ZhText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** SpawnOverlay 的 HUD 计数字符串（不 Redirect Meteor 的公共 HUD 方法）。 */
@Mixin(targets = "dev.nanomango.modules.SpawnOverlay")
public abstract class SpawnOverlayMixin {
    @Inject(method = "getInfoString", at = @At("RETURN"), cancellable = true)
    private void zh$infoString(CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(ZhText.moduleInfo(cir.getReturnValue()));
    }
}
