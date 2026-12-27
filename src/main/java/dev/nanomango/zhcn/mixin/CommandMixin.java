package dev.nanomango.zhcn.mixin;

import dev.nanomango.zhcn.ZhText;
import meteordevelopment.meteorclient.commands.Command;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 目标拓展命令的聊天提示、帮助输出与命令说明。 */
@Mixin(Command.class)
public abstract class CommandMixin {
    @Inject(method = "info(Ljava/lang/String;[Ljava/lang/Object;)V", at = @At("HEAD"), cancellable = true)
    private void zh$info(String message, Object[] args, CallbackInfo ci) {
        Command self = (Command) (Object) this;
        if (ZhText.isTargetCommand(self)) {
            ZhText.sendCommandInfo(self, message, args);
            ci.cancel();
        }
    }

    @Inject(method = "warning(Ljava/lang/String;[Ljava/lang/Object;)V", at = @At("HEAD"), cancellable = true)
    private void zh$warning(String message, Object[] args, CallbackInfo ci) {
        Command self = (Command) (Object) this;
        if (ZhText.isTargetCommand(self)) {
            ZhText.sendCommandWarning(self, message, args);
            ci.cancel();
        }
    }

    @Inject(method = "error(Ljava/lang/String;[Ljava/lang/Object;)V", at = @At("HEAD"), cancellable = true)
    private void zh$error(String message, Object[] args, CallbackInfo ci) {
        Command self = (Command) (Object) this;
        if (ZhText.isTargetCommand(self)) {
            ZhText.sendCommandError(self, message, args);
            ci.cancel();
        }
    }

    @Inject(method = "getDescription", at = @At("RETURN"), cancellable = true)
    private void zh$description(CallbackInfoReturnable<String> cir) {
        Command self = (Command) (Object) this;
        if (ZhText.isTargetCommand(self)) {
            cir.setReturnValue(ZhText.commandDescription(cir.getReturnValue()));
        }
    }
}
