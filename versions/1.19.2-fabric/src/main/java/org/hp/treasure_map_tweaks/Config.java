package org.hp.treasure_map_tweaks;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Config {
    private static final Logger LOGGER = LoggerFactory.getLogger(Treasure_map_tweaks.MODID);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String PERSISTED_CONFIG_FILE = "treasure_map_tweaks.json";

    public static boolean enableDistanceDisplay = true;
    public static boolean enableOffMapDirection = true;
    public static boolean enableUniqueTreasureMaps = true;
    public static int treasureMapSearchRadius = 50;

    private Config() {
    }

    // 从 Fabric 配置目录读取配置，缺少文件时写入带默认值的配置。
    public static void load() {
        Path configFile = FabricLoader.getInstance().getConfigDir().resolve(PERSISTED_CONFIG_FILE);
        boolean writeDefaults = false;

        try {
            if (Files.exists(configFile)) {
                try (BufferedReader reader = Files.newBufferedReader(configFile, StandardCharsets.UTF_8)) {
                    JsonElement element = JsonParser.parseReader(reader);
                    if (!element.isJsonObject()) {
                        throw new JsonParseException("Root value must be a JSON object");
                    }
                    JsonObject root = element.getAsJsonObject();
                    enableDistanceDisplay = readBoolean(root, "enableDistanceDisplay", true);
                    enableOffMapDirection = readBoolean(root, "enableOffMapDirection", true);
                    enableUniqueTreasureMaps = readBoolean(root, "enableUniqueTreasureMaps", true);
                    treasureMapSearchRadius = readInteger(root, "treasureMapSearchRadius", 50, 1, 128);
                }
            } else {
                writeDefaults = true;
            }
        } catch (IOException | JsonParseException | IllegalStateException exception) {
            LOGGER.error("Failed to load configuration from {}", configFile, exception);
            enableDistanceDisplay = true;
            enableOffMapDirection = true;
            enableUniqueTreasureMaps = true;
            treasureMapSearchRadius = 50;
            writeDefaults = true;
        }

        if (writeDefaults) {
            save(configFile);
        }
        LOGGER.info(
                "Loaded configuration: distanceDisplay={}, offMapDirection={}, uniqueTreasureMaps={}, searchRadius={}",
                enableDistanceDisplay,
                enableOffMapDirection,
                enableUniqueTreasureMaps,
                treasureMapSearchRadius
        );
    }

    // 读取布尔配置并在缺少或类型错误时回退到默认值。
    private static boolean readBoolean(JsonObject root, String key, boolean defaultValue) {
        JsonElement value = root.get(key);
        return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()
                ? value.getAsBoolean()
                : defaultValue;
    }

    // 读取并限制结构搜索半径，避免配置值导致异常的服务器开销。
    private static int readInteger(JsonObject root, String key, int defaultValue, int minimum, int maximum) {
        JsonElement value = root.get(key);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            return defaultValue;
        }
        return Math.max(minimum, Math.min(maximum, value.getAsInt()));
    }

    // 将当前配置按稳定的 JSON 键写回 Fabric 配置目录。
    private static void save(Path configFile) {
        JsonObject root = new JsonObject();
        root.addProperty("enableDistanceDisplay", enableDistanceDisplay);
        root.addProperty("enableOffMapDirection", enableOffMapDirection);
        root.addProperty("enableUniqueTreasureMaps", enableUniqueTreasureMaps);
        root.addProperty("treasureMapSearchRadius", treasureMapSearchRadius);

        try {
            Files.createDirectories(configFile.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(configFile, StandardCharsets.UTF_8)) {
                GSON.toJson(root, writer);
            }
        } catch (IOException exception) {
            LOGGER.error("Failed to save configuration to {}", configFile, exception);
        }
    }
}
