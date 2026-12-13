package org.hp.treasure_map_tweaks;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// 读取并维护 Fabric 环境下与基线一致的 TOML 配置文件。
public final class Config {
    private static final Logger LOGGER = LoggerFactory.getLogger(Treasure_map_tweaks.MODID);
    private static final String CONFIG_FILE_NAME = "treasure_map_tweaks-common.toml";
    private static final String DEFAULT_CONFIG = """
            # 是否在藏宝图上显示玩家到藏宝地点的距离（仅客户端生效）。
            # Whether to display the distance from the player to the treasure on the map (client-side only).
            enableDistanceDisplay = true

            # 是否在地图外显示玩家朝向箭头。
            # Whether to show the player's facing direction arrow while outside the map.
            enableOffMapDirection = true

            # 是否让同一玩家的藏宝图避开已记录的藏宝地点。
            # Whether treasure maps should avoid locations already recorded for the same player.
            enableUniqueTreasureMaps = true

            # 玩家级去重搜索使用的最大结构搜索环数，范围为1至128。数值越大，生成地图时的服务器开销越高。
            # Maximum structure search rings used for per-player uniqueness, from 1 to 128.
            treasureMapSearchRadius = 50
            """;

    public static boolean enableDistanceDisplay = true;
    public static boolean enableOffMapDirection = true;
    public static boolean enableUniqueTreasureMaps = true;
    public static int treasureMapSearchRadius = 50;

    private Config() {
    }

    // 读取 Fabric 配置目录下的 TOML 配置，单键非法时仅回退该键默认值并记录警告。
    public static void load() {
        Path configPath = FabricLoader.getInstance().getConfigDir().resolve(CONFIG_FILE_NAME);
        enableDistanceDisplay = true;
        enableOffMapDirection = true;
        enableUniqueTreasureMaps = true;
        treasureMapSearchRadius = 50;

        try {
            Files.createDirectories(configPath.getParent());
            if (Files.notExists(configPath)) {
                Files.writeString(configPath, DEFAULT_CONFIG, StandardCharsets.UTF_8);
                LOGGER.info("Created default configuration at {}", configPath);
                return;
            }

            for (String rawLine : Files.readAllLines(configPath, StandardCharsets.UTF_8)) {
                int commentIndex = rawLine.indexOf('#');
                String entry = (commentIndex >= 0 ? rawLine.substring(0, commentIndex) : rawLine).trim();
                int separatorIndex = entry.indexOf('=');
                if (separatorIndex <= 0) {
                    continue;
                }

                String key = entry.substring(0, separatorIndex).trim();
                String value = entry.substring(separatorIndex + 1).trim();
                switch (key) {
                    case "enableDistanceDisplay" -> enableDistanceDisplay = parseBoolean(key, value, true);
                    case "enableOffMapDirection" -> enableOffMapDirection = parseBoolean(key, value, true);
                    case "enableUniqueTreasureMaps" -> enableUniqueTreasureMaps = parseBoolean(key, value, true);
                    case "treasureMapSearchRadius" -> treasureMapSearchRadius = parseIntInRange(key, value, 50, 1, 128);
                    default -> {
                    }
                }
            }
        } catch (IOException exception) {
            LOGGER.error("Failed to load configuration from {}; using defaults", configPath, exception);
        }
    }

    private static boolean parseBoolean(String key, String value, boolean defaultValue) {
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        LOGGER.warn("Invalid boolean value '{}' for config key '{}'; using default {}", value, key, defaultValue);
        return defaultValue;
    }

    private static int parseIntInRange(String key, String value, int defaultValue, int min, int max) {
        try {
            int parsed = Integer.parseInt(value);
            if (parsed < min || parsed > max) {
                int clamped = Math.max(min, Math.min(max, parsed));
                LOGGER.warn("Config key '{}' value {} out of range [{}..{}]; clamped to {}", key, parsed, min, max, clamped);
                return clamped;
            }
            return parsed;
        } catch (NumberFormatException exception) {
            LOGGER.warn("Invalid integer value '{}' for config key '{}'; using default {}", value, key, defaultValue);
            return defaultValue;
        }
    }
}
