package dev.nanomango.zhcn.mixin;

import meteordevelopment.meteorclient.settings.Setting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Setting.class)
public interface SettingAccessor {
    @Mutable
    @Accessor("title")
    void zh$setTitle(String value);

    @Mutable
    @Accessor("description")
    void zh$setDescription(String value);
}
