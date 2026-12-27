package dev.nanomango.zhcn.mixin;

import meteordevelopment.meteorclient.systems.modules.Module;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Module.class)
public interface ModuleAccessor {
    @Mutable
    @Accessor("title")
    void zh$setTitle(String value);

    @Mutable
    @Accessor("description")
    void zh$setDescription(String value);
}
