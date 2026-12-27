package dev.nanomango.zhcn.mixin;

import dev.nanomango.zhcn.ZhText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 在目标拓展注册完所有模块后立即应用汉化，早于 Meteor 读取并激活存档中的模块。 */
@Mixin(targets = "dev.nanomango.NanoFutureAddon")
public abstract class AddonInitMixin {
    @Inject(method = "onInitialize", at = @At("RETURN"))
    private void zh$applyTranslations(CallbackInfo ci) {
        ZhText.applyAll();
    }
}
