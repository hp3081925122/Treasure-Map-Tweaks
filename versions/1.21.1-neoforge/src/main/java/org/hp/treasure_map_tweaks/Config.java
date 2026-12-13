package org.hp.treasure_map_tweaks;

import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

// 定义藏宝图功能的 NeoForge 通用配置。
public final class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.BooleanValue ENABLE_DISTANCE_DISPLAY = BUILDER
            .comment("是否在藏宝图上显示玩家到藏宝地点的距离（仅客户端生效）。\nWhether to display the distance from the player to the treasure on the map (client-side only).")
            .define("enableDistanceDisplay", true);
    private static final ModConfigSpec.BooleanValue ENABLE_OFF_MAP_DIRECTION = BUILDER
            .comment("是否在地图外显示玩家朝向箭头。\nWhether to show the player's facing direction arrow while outside the map.")
            .define("enableOffMapDirection", true);
    private static final ModConfigSpec.BooleanValue ENABLE_UNIQUE_TREASURE_MAPS = BUILDER
            .comment("是否让同一玩家的藏宝图避开已记录的藏宝地点。\nWhether treasure maps should avoid locations already recorded for the same player.")
            .define("enableUniqueTreasureMaps", true);
    private static final ModConfigSpec.IntValue TREASURE_MAP_SEARCH_RADIUS = BUILDER
            .comment("玩家级去重搜索使用的最大结构搜索环数，范围为1至128。数值越大，生成地图时的服务器开销越高。\nMaximum structure search rings used for per-player uniqueness, from 1 to 128. Larger values increase server work when generating a map.")
            .defineInRange("treasureMapSearchRadius", 50, 1, 128);

    static final ModConfigSpec SPEC = BUILDER.build();

    public static boolean enableDistanceDisplay = true;
    public static boolean enableOffMapDirection = true;
    public static boolean enableUniqueTreasureMaps = true;
    public static int treasureMapSearchRadius = 50;

    private Config() {
    }

    // 配置首次加载时同步运行时开关与搜索半径。
    static void onLoad(final ModConfigEvent.Loading event) {
        sync(event);
    }

    // 配置热重载时同步运行时开关与搜索半径。
    static void onReload(final ModConfigEvent.Reloading event) {
        sync(event);
    }

    private static void sync(final ModConfigEvent event) {
        if (event.getConfig().getSpec() != SPEC || event.getConfig().getType() != ModConfig.Type.COMMON) {
            return;
        }
        enableDistanceDisplay = ENABLE_DISTANCE_DISPLAY.get();
        enableOffMapDirection = ENABLE_OFF_MAP_DIRECTION.get();
        enableUniqueTreasureMaps = ENABLE_UNIQUE_TREASURE_MAPS.get();
        treasureMapSearchRadius = TREASURE_MAP_SEARCH_RADIUS.get();
    }
}
