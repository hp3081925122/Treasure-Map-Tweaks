package org.hp.treasure_map_tweaks.mixin;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.hp.treasure_map_tweaks.Config;
import org.hp.treasure_map_tweaks.common.TreasureMapData;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MapItemSavedData.class)
public abstract class MapItemSavedDataMixin {
    @Shadow
    protected abstract byte calculateRotation(@Nullable LevelAccessor level, double yRot);

    // 直接在原版计算地图外玩家装饰类型与朝向时返回 PLAYER 箭头，避免每 tick 覆写与重复同步。
    @Inject(method = "playerDecorationTypeAndRotation", at = @At("RETURN"), cancellable = true)
    private void treasureMapTweaks$keepOffMapDirectionArrow(
            Holder<MapDecorationType> type,
            @Nullable LevelAccessor level,
            double yRot,
            float xDeltaFromCenter,
            float yDeltaFromCenter,
            CallbackInfoReturnable<@Nullable Pair<Holder<MapDecorationType>, Byte>> cir
    ) {
        if (!Config.enableOffMapDirection) {
            return;
        }

        Pair<Holder<MapDecorationType>, Byte> result = cir.getReturnValue();
        if (result == null) {
            return;
        }

        Holder<MapDecorationType> resultType = result.getFirst();
        if (!resultType.is(MapDecorationTypes.PLAYER_OFF_MAP) && !resultType.is(MapDecorationTypes.PLAYER_OFF_LIMITS)) {
            return;
        }

        if (TreasureMapData.findTarget((MapItemSavedData) (Object) this) == null) {
            return;
        }

        cir.setReturnValue(Pair.of(MapDecorationTypes.PLAYER, this.calculateRotation(level, yRot)));
    }
}
