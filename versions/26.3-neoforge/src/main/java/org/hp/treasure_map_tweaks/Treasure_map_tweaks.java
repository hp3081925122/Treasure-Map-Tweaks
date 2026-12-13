package org.hp.treasure_map_tweaks;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(Treasure_map_tweaks.MODID)
public final class Treasure_map_tweaks {
    public static final String MODID = "treasure_map_tweaks";

    // 分别注册配置加载与重载监听器，避免卸载事件读取已失效配置。
    public Treasure_map_tweaks(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(Config::onLoad);
        modEventBus.addListener(Config::onReload);
        modContainer.registerConfig(ModConfig.Type.LOCAL, Config.SPEC, "treasure_map_tweaks-common.toml");
    }
}
