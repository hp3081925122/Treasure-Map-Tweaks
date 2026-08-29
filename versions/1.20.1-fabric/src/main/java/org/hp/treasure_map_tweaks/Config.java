package org.hp.treasure_map_tweaks;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

// 读取并维护 Fabric 环境下与 Forge 基线同名的配置键。
public final class Config {
    private static final String CONFIG_FILE_NAME = "treasure_map_tweaks-common.toml";
    private static final String DEFAULT_CONFIG = "# 是否显示玩家到藏宝地点的距离。\n"
            + "enableDistanceDisplay = true\n"
            + "# 是否在地图外显示玩家朝向箭头。\n"
            + "enableOffMapDirection = true\n"
            + "# 是否让同一玩家的藏宝图避开已记录的藏宝地点。\n"
            + "enableUniqueTreasureMaps = true\n"
            + "# 玩家级去重搜索使用的最大结构搜索环数，范围为1至128。\n"
            + "treasureMapSearchRadius = 50\n";

    private static final Logger LOGGER = LoggerFactory.getLogger(Config.class);

    public static boolean enableDistanceDisplay = true;
    public static boolean enableOffMapDirection = true;
    public static boolean enableUniqueTreasureMaps = true;
    public static int treasureMapSearchRadius = 50;

    // 防止配置类被意外实例化。
    private Config() {
    }

    // 从配置目录读取配置，并在首次运行时创建默认文件。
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

            for (String line : Files.readAllLines(configPath, StandardCharsets.UTF_8)) {
                int commentIndex = line.indexOf('#');
                String entry = (commentIndex >= 0 ? line.substring(0, commentIndex) : line).trim();
                int separatorIndex = entry.indexOf('=');
                if (separatorIndex <= 0) {
                    continue;
                }

                String key = entry.substring(0, separatorIndex).trim();
                String value = entry.substring(separatorIndex + 1).trim();
                switch (key) {
                    case "enableDistanceDisplay" -> {
                        if ("true".equalsIgnoreCase(value)) {
                            enableDistanceDisplay = true;
                        } else if ("false".equalsIgnoreCase(value)) {
                            enableDistanceDisplay = false;
                        } else {
                            throw new IllegalArgumentException("Invalid enableDistanceDisplay value: " + value);
                        }
                    }
                    case "enableOffMapDirection" -> {
                        if ("true".equalsIgnoreCase(value)) {
                            enableOffMapDirection = true;
                        } else if ("false".equalsIgnoreCase(value)) {
                            enableOffMapDirection = false;
                        } else {
                            throw new IllegalArgumentException("Invalid enableOffMapDirection value: " + value);
                        }
                    }
                    case "enableUniqueTreasureMaps" -> {
                        if ("true".equalsIgnoreCase(value)) {
                            enableUniqueTreasureMaps = true;
                        } else if ("false".equalsIgnoreCase(value)) {
                            enableUniqueTreasureMaps = false;
                        } else {
                            throw new IllegalArgumentException("Invalid enableUniqueTreasureMaps value: " + value);
                        }
                    }
                    case "treasureMapSearchRadius" -> {
                        int parsedRadius = Integer.parseInt(value);
                        if (parsedRadius < 1 || parsedRadius > 128) {
                            throw new IllegalArgumentException("treasureMapSearchRadius is outside the range 1..128: " + value);
                        }
                        treasureMapSearchRadius = parsedRadius;
                    }
                    default -> {
                    }
                }
            }
            LOGGER.info(
                    "Loaded configuration: distanceDisplay={}, offMapDirection={}, uniqueTreasureMaps={}, searchRadius={}",
                    enableDistanceDisplay,
                    enableOffMapDirection,
                    enableUniqueTreasureMaps,
                    treasureMapSearchRadius
            );
        } catch (IOException | RuntimeException exception) {
            enableDistanceDisplay = true;
            enableOffMapDirection = true;
            enableUniqueTreasureMaps = true;
            treasureMapSearchRadius = 50;
            LOGGER.error("Failed to load treasure_map_tweaks-common.toml; using defaults", exception);
        }
    }
}
