package dev.nanomango.zhcn.mixin;

import dev.nanomango.zhcn.ZhText;
import meteordevelopment.meteorclient.gui.DefaultSettingsWidgetFactory;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.settings.Settings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DefaultSettingsWidgetFactory.class)
public abstract class DefaultSettingsWidgetFactoryMixin {
    @Inject(method = "create", at = @At("HEAD"))
    private void zh$enterSettings(GuiTheme theme, Settings settings, String filter,
                                  CallbackInfoReturnable<WWidget> cir) {
        ZhText.enterSettings(settings);
    }

    @Inject(method = "create", at = @At("RETURN"))
    private void zh$exitSettings(GuiTheme theme, Settings settings, String filter,
                                 CallbackInfoReturnable<WWidget> cir) {
        ZhText.exitSettings(settings);
    }
}
