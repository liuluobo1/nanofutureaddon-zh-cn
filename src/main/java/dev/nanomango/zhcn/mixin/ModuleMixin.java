package dev.nanomango.zhcn.mixin;

import dev.nanomango.zhcn.ZhText;
import meteordevelopment.meteorclient.systems.modules.Module;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 只接管目标拓展模块的聊天前缀、消息和开关提示。 */
@Mixin(Module.class)
public abstract class ModuleMixin {
    @Inject(method = "info(Ljava/lang/String;[Ljava/lang/Object;)V", at = @At("HEAD"), cancellable = true)
    private void zh$info(String message, Object[] args, CallbackInfo ci) {
        Module self = (Module) (Object) this;
        if (ZhText.isTargetModule(self)) {
            ZhText.sendInfo(self, message, args);
            ci.cancel();
        }
    }

    @Inject(method = "warning(Ljava/lang/String;[Ljava/lang/Object;)V", at = @At("HEAD"), cancellable = true)
    private void zh$warning(String message, Object[] args, CallbackInfo ci) {
        Module self = (Module) (Object) this;
        if (ZhText.isTargetModule(self)) {
            ZhText.sendWarning(self, message, args);
            ci.cancel();
        }
    }

    @Inject(method = "error(Ljava/lang/String;[Ljava/lang/Object;)V", at = @At("HEAD"), cancellable = true)
    private void zh$error(String message, Object[] args, CallbackInfo ci) {
        Module self = (Module) (Object) this;
        if (ZhText.isTargetModule(self)) {
            ZhText.sendError(self, message, args);
            ci.cancel();
        }
    }

    @Inject(method = "sendToggledMsg", at = @At("HEAD"), cancellable = true)
    private void zh$toggleMessage(CallbackInfo ci) {
        Module self = (Module) (Object) this;
        if (ZhText.isTargetModule(self)) {
            ZhText.sendToggle(self);
            ci.cancel();
        }
    }
}
