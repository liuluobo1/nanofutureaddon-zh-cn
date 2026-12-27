package dev.nanomango.zhcn.mixin;

import dev.nanomango.zhcn.ZhText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** 展开后的枚举选项（WMeteorDropdown 的私有内部类）。 */
@Mixin(targets = "meteordevelopment.meteorclient.gui.themes.meteor.widgets.input.WMeteorDropdown$WValue")
public abstract class WMeteorDropdownValueMixin {
    @ModifyArg(
        method = "onCalculateSize",
        at = @At(value = "INVOKE",
            target = "Lmeteordevelopment/meteorclient/gui/GuiTheme;textWidth(Ljava/lang/String;)D"),
        index = 0
    )
    private String zh$optionWidth(String text) {
        return ZhText.enumLabel(text);
    }

    @ModifyArg(
        method = "onRender",
        at = @At(value = "INVOKE",
            target = "Lmeteordevelopment/meteorclient/gui/themes/meteor/MeteorGuiTheme;textWidth(Ljava/lang/String;)D"),
        index = 0
    )
    private String zh$optionWidthAgain(String text) {
        return ZhText.enumLabel(text);
    }

    @ModifyArg(
        method = "onRender",
        at = @At(value = "INVOKE",
            target = "Lmeteordevelopment/meteorclient/gui/renderer/GuiRenderer;text(Ljava/lang/String;DDLmeteordevelopment/meteorclient/utils/render/color/Color;Z)V"),
        index = 0
    )
    private String zh$optionText(String text) {
        return ZhText.enumLabel(text);
    }
}
