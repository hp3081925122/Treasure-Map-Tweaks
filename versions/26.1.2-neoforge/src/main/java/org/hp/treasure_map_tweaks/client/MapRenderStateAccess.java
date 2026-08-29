package org.hp.treasure_map_tweaks.client;

import org.hp.treasure_map_tweaks.common.TreasureMapTarget;

public interface MapRenderStateAccess {
    // 写入当前地图渲染状态对应的藏宝目标。
    void treasureMapTweaks$setTarget(TreasureMapTarget target);

    // 读取当前地图渲染状态对应的藏宝目标。
    TreasureMapTarget treasureMapTweaks$getTarget();
}
