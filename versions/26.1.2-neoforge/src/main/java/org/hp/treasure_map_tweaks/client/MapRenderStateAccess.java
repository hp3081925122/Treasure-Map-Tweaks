package org.hp.treasure_map_tweaks.client;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.hp.treasure_map_tweaks.common.TreasureMapTarget;
import org.jspecify.annotations.Nullable;

public interface MapRenderStateAccess {
    // 写入当前地图渲染状态对应的藏宝目标。
    void treasureMapTweaks$setTarget(@Nullable TreasureMapTarget target);

    // 读取当前地图渲染状态对应的藏宝目标。
    @Nullable
    TreasureMapTarget treasureMapTweaks$getTarget();

    // 写入当前地图所属维度，用于客户端距离渲染前做维度匹配检查。
    void treasureMapTweaks$setDimension(@Nullable ResourceKey<Level> dimension);

    // 读取当前地图所属维度。
    @Nullable
    ResourceKey<Level> treasureMapTweaks$getDimension();
}
