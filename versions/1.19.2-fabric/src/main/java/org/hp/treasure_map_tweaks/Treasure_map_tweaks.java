package org.hp.treasure_map_tweaks;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import org.hp.treasure_map_tweaks.command.TreasureMapTweaksCommands;

public final class Treasure_map_tweaks implements ModInitializer {
    public static final String MODID = "treasure_map_tweaks";

    // 加载独立配置并注册用于验证藏宝图逻辑的服务端指令。
    @Override
    public void onInitialize() {
        Config.load();
        CommandRegistrationCallback.EVENT.register(TreasureMapTweaksCommands::register);
    }
}
