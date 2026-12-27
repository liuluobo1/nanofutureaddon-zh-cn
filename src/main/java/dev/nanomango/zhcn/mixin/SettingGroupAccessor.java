package dev.nanomango.zhcn.mixin;

import meteordevelopment.meteorclient.settings.SettingGroup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SettingGroup.class)
public interface SettingGroupAccessor {
    @Mutable
    @Accessor("name")
    void zh$setName(String value);
}
