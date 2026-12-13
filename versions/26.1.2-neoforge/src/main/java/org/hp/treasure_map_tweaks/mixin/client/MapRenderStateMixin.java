package org.hp.treasure_map_tweaks.mixin.client;

import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.hp.treasure_map_tweaks.client.MapRenderStateAccess;
import org.hp.treasure_map_tweaks.common.TreasureMapTarget;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(MapRenderState.class)
public abstract class MapRenderStateMixin implements MapRenderStateAccess {
    @Unique
    @Nullable
    private TreasureMapTarget treasureMapTweaks$target;

    @Unique
    @Nullable
    private ResourceKey<Level> treasureMapTweaks$dimension;

    @Override
    public void treasureMapTweaks$setTarget(@Nullable TreasureMapTarget target) {
        this.treasureMapTweaks$target = target;
    }

    @Override
    @Nullable
    public TreasureMapTarget treasureMapTweaks$getTarget() {
        return this.treasureMapTweaks$target;
    }

    @Override
    public void treasureMapTweaks$setDimension(@Nullable ResourceKey<Level> dimension) {
        this.treasureMapTweaks$dimension = dimension;
    }

    @Override
    @Nullable
    public ResourceKey<Level> treasureMapTweaks$getDimension() {
        return this.treasureMapTweaks$dimension;
    }
}
