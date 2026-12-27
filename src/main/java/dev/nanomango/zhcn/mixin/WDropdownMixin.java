package dev.nanomango.zhcn.mixin;

import dev.nanomango.zhcn.ZhText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** 只用 ModifyArg 翻译下拉框的文字，不抢占其他汉化模组对 Enum.toString 的 Redirect。 */
@Mixin(targets = "meteordevelopment.meteorclient.gui.widgets.input.WDropdown")
public abstract class WDropdownMixin {
    @ModifyArg(
        method = "onCalculateSize",
        at = @At(value = "INVOKE",
            target = "Lmeteordevelopment/meteorclient/gui/GuiTheme;textWidth(Ljava/lang/String;)D"),
        index = 0
    )
    private String zh$enumLabelWidth(String text) {
        return ZhText.enumLabel(text);
    }
}
