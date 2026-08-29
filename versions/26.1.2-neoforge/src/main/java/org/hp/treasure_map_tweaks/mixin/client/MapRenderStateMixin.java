package org.hp.treasure_map_tweaks.mixin.client;

import net.minecraft.client.renderer.state.MapRenderState;
import org.hp.treasure_map_tweaks.client.MapRenderStateAccess;
import org.hp.treasure_map_tweaks.common.TreasureMapTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(MapRenderState.class)
public abstract class MapRenderStateMixin implements MapRenderStateAccess {
    @Unique
    private TreasureMapTarget treasureMapTweaks$target;

    // 保存本次地图提取阶段发现的藏宝目标。
    @Override
    public void treasureMapTweaks$setTarget(TreasureMapTarget target) {
        this.treasureMapTweaks$target = target;
    }

    // 返回给地图渲染器使用的藏宝目标。
    @Override
    public TreasureMapTarget treasureMapTweaks$getTarget() {
        return this.treasureMapTweaks$target;
    }
}
