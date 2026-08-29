package org.hp.treasure_map_tweaks;

import net.fabricmc.api.ModInitializer;
import org.hp.treasure_map_tweaks.command.TreasureMapTweaksCommands;

// 注册 Fabric 模组入口，并初始化配置与测试命令。
public final class Treasure_map_tweaks implements ModInitializer {
    public static final String MODID = "treasure_map_tweaks";

    // 加载配置并挂载仅用于验证藏宝图功能的命令注册回调。
    @Override
    public void onInitialize() {
        Config.load();
        TreasureMapTweaksCommands.register();
    }
}
