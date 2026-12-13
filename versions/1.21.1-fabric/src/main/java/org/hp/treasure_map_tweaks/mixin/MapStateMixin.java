package org.hp.treasure_map_tweaks.mixin;

import java.util.Map;
import java.util.Optional;
import net.minecraft.item.map.MapDecoration;
import net.minecraft.item.map.MapDecorationType;
import net.minecraft.item.map.MapDecorationTypes;
import net.minecraft.item.map.MapState;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import org.hp.treasure_map_tweaks.Config;
import org.hp.treasure_map_tweaks.common.TreasureMapData;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MapState.class)
public abstract class MapStateMixin {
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
    public RegistryKey<World> dimension;

    @Shadow
    @Final
    private boolean unlimitedTracking;

    @Shadow
    @Final
    Map<String, MapDecoration> decorations;

    @Shadow
    private int decorationCount;

    @Shadow
    abstract void markDecorationsDirty();

    // 在原版写入装饰前直接接管藏宝图外的玩家图标，避免每 tick 覆写冲突和日志刷屏。
    @Inject(method = "addDecoration", at = @At("HEAD"), cancellable = true)
    private void treasureMapTweaks$keepOffMapDirectionArrow(
            RegistryEntry<MapDecorationType> type,
            @Nullable WorldAccess world,
            String key,
            double x,
            double z,
            double rotation,
            @Nullable Text text,
            CallbackInfo ci
    ) {
        if (!Config.enableOffMapDirection || !MapDecorationTypes.PLAYER.equals(type)) {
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

        if (TreasureMapData.findTarget((MapState) (Object) this) == null) {
            return;
        }

        byte mapX = (byte) ((int) ((double) (deltaX * 2.0F) + 0.5D));
        byte mapZ = (byte) ((int) ((double) (deltaZ * 2.0F) + 0.5D));
        if (deltaX <= -63.0F) {
            mapX = -128;
        }
        if (deltaZ <= -63.0F) {
            mapZ = -128;
        }
        if (deltaX >= 63.0F) {
            mapX = 127;
        }
        if (deltaZ >= 63.0F) {
            mapZ = 127;
        }

        byte mapRot;
        if (this.dimension == World.NETHER && world != null) {
            int time = (int) (world.getLevelProperties().getTimeOfDay() / 10L);
            mapRot = (byte) (time * time * 34187121 + time * 121 >> 15 & 15);
        } else {
            double wrapped = MathHelper.wrapDegrees((float) rotation);
            wrapped += wrapped < 0.0D ? -8.0D : 8.0D;
            mapRot = (byte) ((int) (wrapped * 16.0D / 360.0D));
        }

        MapDecoration updated = new MapDecoration(MapDecorationTypes.PLAYER, mapX, mapZ, mapRot, Optional.ofNullable(text));
        MapDecoration previous = this.decorations.put(key, updated);
        if (!updated.equals(previous)) {
            if (previous != null && previous.type().value().trackCount()) {
                --this.decorationCount;
            }
            if (MapDecorationTypes.PLAYER.value().trackCount()) {
                ++this.decorationCount;
            }
            this.markDecorationsDirty();
        }
        ci.cancel();
    }
}
