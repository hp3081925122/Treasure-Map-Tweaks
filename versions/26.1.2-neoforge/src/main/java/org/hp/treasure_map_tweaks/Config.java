package org.hp.treasure_map_tweaks;

import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    // 使用同一个构建器声明模组的 COMMON 配置项。
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // 控制是否在藏宝图上显示玩家到目标的距离。
    private static final ModConfigSpec.BooleanValue ENABLE_DISTANCE_DISPLAY = BUILDER
            .comment("是否显示玩家到藏宝地点的距离。", "Whether to display the distance from the player to the treasure.")
            .define("enableDistanceDisplay", true);

    // 控制玩家位于地图外时是否把位置标记改为朝向箭头。
    private static final ModConfigSpec.BooleanValue ENABLE_OFF_MAP_DIRECTION = BUILDER
            .comment("是否在地图外显示玩家朝向箭头。", "Whether to show the player's facing direction arrow while outside the map.")
            .define("enableOffMapDirection", true);

    // 控制同一玩家后续获得的藏宝图是否避开已经记录的目标。
    private static final ModConfigSpec.BooleanValue ENABLE_UNIQUE_TREASURE_MAPS = BUILDER
            .comment("是否让同一玩家的藏宝图避开已记录的藏宝地点。", "Whether treasure maps should avoid locations already recorded for the same player.")
            .define("enableUniqueTreasureMaps", true);

    // 控制藏宝图去重搜索的最大结构搜索环数。
    private static final ModConfigSpec.IntValue TREASURE_MAP_SEARCH_RADIUS = BUILDER
            .comment("玩家级去重搜索使用的最大结构搜索环数，范围为1至128。数值越大，生成地图时的服务器开销越高。", "Maximum structure search rings used for per-player uniqueness, from 1 to 128. Larger values increase server work when generating a map.")
            .defineInRange("treasureMapSearchRadius", 50, 1, 128);

    // 保存配置规范供 NeoForge 创建 COMMON 配置文件。
    public static final ModConfigSpec SPEC = BUILDER.build();

    // 保存已经加载的配置值供地图逻辑快速读取。
    public static boolean enableDistanceDisplay = true;
    public static boolean enableOffMapDirection = true;
    public static boolean enableUniqueTreasureMaps = true;
    public static int treasureMapSearchRadius = 50;

    private Config() {
    }

    // 在 NeoForge 加载或重新加载配置后同步运行时配置值。
    public static void onLoad(final ModConfigEvent event) {
        if (event.getConfig().getSpec() != SPEC || event.getConfig().getType() != ModConfig.Type.COMMON) {
            return;
        }

        enableDistanceDisplay = ENABLE_DISTANCE_DISPLAY.get();
        enableOffMapDirection = ENABLE_OFF_MAP_DIRECTION.get();
        enableUniqueTreasureMaps = ENABLE_UNIQUE_TREASURE_MAPS.get();
        treasureMapSearchRadius = TREASURE_MAP_SEARCH_RADIUS.get();
    }
}
