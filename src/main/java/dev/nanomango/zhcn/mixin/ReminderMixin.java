package dev.nanomango.zhcn.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Reminder 的默认文本与通知标题。 */
@Mixin(targets = "dev.nanomango.modules.Reminder")
public abstract class ReminderMixin {
    @ModifyConstant(method = "<init>", constant = @Constant(stringValue = "Reminder"))
    private String zh$defaultMessage(String original) {
        return "提醒";
    }

    @ModifyConstant(method = "onTick", constant = @Constant(stringValue = "Reminder"))
    private String zh$toastTitle(String original) {
        return "提醒";
    }
}
