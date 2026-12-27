package dev.nanomango.zhcn.mixin;

import dev.nanomango.zhcn.ZhText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** 当前选中的下拉框值：宽度测量与绘制文字一起替换。 */
@Mixin(targets = "meteordevelopment.meteorclient.gui.themes.meteor.widgets.input.WMeteorDropdown")
public abstract class WMeteorDropdownMixin {
    @ModifyArg(
        method = "onRender",
        at = @At(value = "INVOKE",
            target = "Lmeteordevelopment/meteorclient/gui/themes/meteor/MeteorGuiTheme;textWidth(Ljava/lang/String;)D"),
        index = 0
    )
    private String zh$labelWidth(String text) {
        return ZhText.enumLabel(text);
    }

    @ModifyArg(
        method = "onRender",
        at = @At(value = "INVOKE",
            target = "Lmeteordevelopment/meteorclient/gui/renderer/GuiRenderer;text(Ljava/lang/String;DDLmeteordevelopment/meteorclient/utils/render/color/Color;Z)V"),
        index = 0
    )
    private String zh$labelText(String text) {
        return ZhText.enumLabel(text);
    }
}
