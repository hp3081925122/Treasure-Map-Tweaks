package org.hp.treasure_map_tweaks;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import org.hp.treasure_map_tweaks.command.TreasureMapTweaksCommands;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Treasure_map_tweaks implements ModInitializer {
    public static final String MODID = "treasure_map_tweaks";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    // 加载公共配置并注册用于验证藏宝图逻辑的服务端指令。
    @Override
    public void onInitialize() {
        Config.load();
        CommandRegistrationCallback.EVENT.register(TreasureMapTweaksCommands::register);
        LOGGER.info("Treasure Map Tweaks initialized for Fabric 1.21.1");
    }
}
