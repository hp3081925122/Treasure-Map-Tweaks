package org.hp.treasure_map_tweaks;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(Treasure_map_tweaks.MODID)
public final class Treasure_map_tweaks {
    public static final String MODID = "treasure_map_tweaks";

    // 注册配置加载监听器，并把 COMMON 配置交给 NeoForge 管理。
    public Treasure_map_tweaks(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(Config::onLoad);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
}
