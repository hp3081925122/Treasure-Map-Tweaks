package org.hp.treasure_map_tweaks;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class Config {
    // 保留 Forge 基线的配置文件名和公共配置键。
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("treasure_map_tweaks-common.toml");

    // 配置文件缺失时写入与基线含义一致的默认值。
    private static final String DEFAULT_CONFIG = """
            # 是否显示玩家到藏宝地点的距离
            enableDistanceDisplay = true
            # 是否在地图外显示玩家朝向箭头
            enableOffMapDirection = true
            # 是否让同一玩家的藏宝图避开已记录的藏宝地点
            enableUniqueTreasureMaps = true
            # 玩家级去重搜索使用的最大结构搜索环数，范围为1至128
            treasureMapSearchRadius = 50
            """;

    public static boolean enableDistanceDisplay = true;
    public static boolean enableOffMapDirection = true;
    public static boolean enableUniqueTreasureMaps = true;
    public static int treasureMapSearchRadius = 50;

    private Config() {
    }

    // 在模组初始化时读取配置；非法值保持安全默认值。
    public static void load() {
        enableDistanceDisplay = true;
        enableOffMapDirection = true;
        enableUniqueTreasureMaps = true;
        treasureMapSearchRadius = 50;

        try {
            Files.createDirectories(FILE.getParent());
            if (Files.notExists(FILE)) {
                Files.writeString(FILE, DEFAULT_CONFIG, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
                return;
            }

            for (String rawLine : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                int separator = line.indexOf('=');
                if (separator < 0) {
                    continue;
                }

                String key = line.substring(0, separator).trim();
                String value = line.substring(separator + 1).split("#", 2)[0].trim();
                if (key.equals("enableDistanceDisplay")) {
                    if (value.equalsIgnoreCase("true")) {
                        enableDistanceDisplay = true;
                    } else if (value.equalsIgnoreCase("false")) {
                        enableDistanceDisplay = false;
                    }
                } else if (key.equals("enableOffMapDirection")) {
                    if (value.equalsIgnoreCase("true")) {
                        enableOffMapDirection = true;
                    } else if (value.equalsIgnoreCase("false")) {
                        enableOffMapDirection = false;
                    }
                } else if (key.equals("enableUniqueTreasureMaps")) {
                    if (value.equalsIgnoreCase("true")) {
                        enableUniqueTreasureMaps = true;
                    } else if (value.equalsIgnoreCase("false")) {
                        enableUniqueTreasureMaps = false;
                    }
                } else if (key.equals("treasureMapSearchRadius")) {
                    try {
                        int parsed = Integer.parseInt(value);
                        treasureMapSearchRadius = Math.max(1, Math.min(128, parsed));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        } catch (IOException ignored) {
        }
    }
}
