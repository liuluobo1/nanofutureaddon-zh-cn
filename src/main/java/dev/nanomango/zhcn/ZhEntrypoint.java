package dev.nanomango.zhcn;

import net.fabricmc.api.ClientModInitializer;

/** Fabric 客户端入口；目标拓展初始化结束时还会由 AddonInitMixin 再触发一次。 */
public final class ZhEntrypoint implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ZhText.applyAll();
    }
}
