package org.hp.treasure_map_tweaks;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(Treasure_map_tweaks.MODID)
public final class Treasure_map_tweaks {
    public static final String MODID = "treasure_map_tweaks";

    // 注册公共配置并分别监听加载与重载事件，避免卸载事件读取已失效配置。
    public Treasure_map_tweaks(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        modEventBus.addListener(Config::onLoad);
        modEventBus.addListener(Config::onReload);
    }
}
