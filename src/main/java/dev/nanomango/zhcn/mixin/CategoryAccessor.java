package dev.nanomango.zhcn.mixin;

import meteordevelopment.meteorclient.systems.modules.Category;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Category.class)
public interface CategoryAccessor {
    @Mutable
    @Accessor("name")
    void zh$setCategoryName(String value);
}
