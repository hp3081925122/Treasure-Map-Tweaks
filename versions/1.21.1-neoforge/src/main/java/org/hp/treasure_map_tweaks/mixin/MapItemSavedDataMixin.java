package org.hp.treasure_map_tweaks.mixin;

import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.hp.treasure_map_tweaks.Config;
import org.hp.treasure_map_tweaks.common.TreasureMapData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MapItemSavedData.class)
public abstract class MapItemSavedDataMixin {
    @Shadow
    @Final
    public int centerX;

    @Shadow
    @Final
    public int centerZ;

    @Shadow
    @Final
    public byte scale;

    @Shadow
    @Final
    public ResourceKey<Level> dimension;

    @Shadow
    @Final
    private boolean unlimitedTracking;

    @Shadow
    @Final
    Map<String, MapDecoration> decorations;

    @Shadow
    private int trackedDecorationCount;

    @Shadow
    abstract void setDecorationsDirty();

    // 在原版写入装饰前直接接管藏宝图外的玩家图标，避免与原版每 tick 覆写冲突和重复同步。
    @Inject(method = "addDecoration", at = @At("HEAD"), cancellable = true)
    private void treasureMapTweaks$keepOffMapDirectionArrow(
            Holder<MapDecorationType> type,
            @Nullable LevelAccessor level,
            String key,
            double x,
            double z,
            double rotation,
            @Nullable Component name,
            CallbackInfo ci
    ) {
        if (!Config.enableOffMapDirection || !type.is(MapDecorationTypes.PLAYER)) {
            return;
        }

        int mapScale = 1 << this.scale;
        float deltaX = (float) (x - (double) this.centerX) / (float) mapScale;
        float deltaZ = (float) (z - (double) this.centerZ) / (float) mapScale;
        if (deltaX >= -63.0F && deltaZ >= -63.0F && deltaX <= 63.0F && deltaZ <= 63.0F) {
            return;
        }

        if ((Math.abs(deltaX) >= 320.0F || Math.abs(deltaZ) >= 320.0F) && !this.unlimitedTracking) {
            return;
        }

        if (TreasureMapData.findTarget((MapItemSavedData) (Object) this) == null) {
            return;
        }

        byte mapX = (byte) ((int) ((double) (deltaX * 2.0F) + 0.5D));
        byte mapY = (byte) ((int) ((double) (deltaZ * 2.0F) + 0.5D));
        if (deltaX <= -63.0F) {
            mapX = -128;
        }
        if (deltaZ <= -63.0F) {
            mapY = -128;
        }
        if (deltaX >= 63.0F) {
            mapX = 127;
        }
        if (deltaZ >= 63.0F) {
            mapY = 127;
        }

        byte mapRot;
        if (this.dimension == Level.NETHER && level != null) {
            int time = (int) (level.getLevelData().getDayTime() / 10L);
            mapRot = (byte) (time * time * 34187121 + time * 121 >> 15 & 15);
        } else {
            double wrapped = Mth.wrapDegrees((float) rotation);
            wrapped += wrapped < 0.0D ? -8.0D : 8.0D;
            mapRot = (byte) ((int) (wrapped * 16.0D / 360.0D));
        }

        MapDecoration updated = new MapDecoration(MapDecorationTypes.PLAYER, mapX, mapY, mapRot, Optional.ofNullable(name));
        MapDecoration previous = this.decorations.put(key, updated);
        if (!updated.equals(previous)) {
            if (previous != null && previous.type().value().trackCount()) {
                --this.trackedDecorationCount;
            }
            if (MapDecorationTypes.PLAYER.value().trackCount()) {
                ++this.trackedDecorationCount;
            }
            this.setDecorationsDirty();
        }
        ci.cancel();
    }
}
