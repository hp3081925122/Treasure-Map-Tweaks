package org.hp.treasure_map_tweaks.mixin;

import com.mojang.logging.LogUtils;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.hp.treasure_map_tweaks.Config;
import org.hp.treasure_map_tweaks.common.TreasureMapData;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MapItemSavedData.class)
public abstract class MapItemSavedDataMixin {
    private static final Logger LOGGER = LogUtils.getLogger();

    @Shadow
    @Final
    private Map<String, MapDecoration> decorations;

    @Shadow
    private void setDecorationsDirty() {
    }

    // 每张地图只记录一次关键状态变化，避免调试日志按 tick 重复输出。
    @Unique
    private boolean treasureMapTweaks$loggedTickHook;

    // 记录没有目标装饰时的单次诊断日志状态。
    @Unique
    private boolean treasureMapTweaks$loggedMissingTarget;

    // 记录发现地图外玩家装饰时的单次诊断日志状态。
    @Unique
    private boolean treasureMapTweaks$loggedOffMapCandidate;

    // 记录应用朝向箭头时的单次诊断日志状态。
    @Unique
    private boolean treasureMapTweaks$loggedOffMapArrow;

    // 记录上次输出过的装饰类型，避免同一状态反复输出。
    @Unique
    private Holder<MapDecorationType> treasureMapTweaks$lastLoggedType;

    // 在原版更新玩家地图装饰后，将地图外位置图标替换为玩家朝向箭头。
    @Inject(method = "tickCarriedBy", at = @At("TAIL"))
    private void treasureMapTweaks$redirectOffMapArrow(Player player, ItemStack stack, ItemFrame placedInFrame, CallbackInfo callbackInfo) {
        String id = player.getPlainTextName();
        MapDecoration current = decorations.get(id);
        if (!treasureMapTweaks$loggedTickHook) {
            LOGGER.info(
                    "Map tick hook active: enabled={}, player={}, decorationType={}, hasTreasureTarget={}",
                    Config.enableOffMapDirection,
                    id,
                    current == null ? "null" : current.type(),
                    TreasureMapData.findTarget((MapItemSavedData) (Object) this) != null
            );
            treasureMapTweaks$loggedTickHook = true;
        }

        if (!Config.enableOffMapDirection || current == null) {
            return;
        }

        if (current.type() != treasureMapTweaks$lastLoggedType) {
            LOGGER.info(
                    "Map player decoration state: player={}, type={}, x={}, y={}, rotation={}",
                    id,
                    current.type(),
                    current.x(),
                    current.y(),
                    current.rot()
            );
            treasureMapTweaks$lastLoggedType = current.type();
        }

        if (!current.type().is(MapDecorationTypes.PLAYER_OFF_MAP) && !current.type().is(MapDecorationTypes.PLAYER_OFF_LIMITS)) {
            return;
        }

        if (!treasureMapTweaks$loggedOffMapCandidate) {
            LOGGER.info(
                    "Off-map player decoration candidate: player={}, type={}, x={}, y={}",
                    id,
                    current.type(),
                    current.x(),
                    current.y()
            );
            treasureMapTweaks$loggedOffMapCandidate = true;
        }

        if (TreasureMapData.findTarget((MapItemSavedData) (Object) this) == null) {
            if (!treasureMapTweaks$loggedMissingTarget) {
                LOGGER.info("Off-map player decoration skipped because no RED_X decoration is present");
                treasureMapTweaks$loggedMissingTarget = true;
            }
            return;
        }

        float wrappedRotation = Mth.wrapDegrees(player.getYRot());
        wrappedRotation += wrappedRotation < 0.0F ? -8.0F : 8.0F;
        MapDecoration updated = new MapDecoration(
                MapDecorationTypes.PLAYER,
                current.x(),
                current.y(),
                (byte) ((int) (wrappedRotation * 16.0F / 360.0F)),
                current.name()
        );
        if (!updated.equals(current)) {
            decorations.put(id, updated);
            setDecorationsDirty();
            if (!treasureMapTweaks$loggedOffMapArrow) {
                LOGGER.info(
                        "Off-map player direction arrow applied: player={}, x={}, y={}, playerRotation={}, mapRotation={}",
                        id,
                        current.x(),
                        current.y(),
                        player.getYRot(),
                        updated.rot()
                );
                treasureMapTweaks$loggedOffMapArrow = true;
            }
        }
    }
}
