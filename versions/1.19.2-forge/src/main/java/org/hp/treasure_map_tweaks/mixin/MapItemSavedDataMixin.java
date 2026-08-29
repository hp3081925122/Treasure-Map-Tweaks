package org.hp.treasure_map_tweaks.mixin;

import com.mojang.logging.LogUtils;
import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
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
    Map<String, MapDecoration> decorations;

    @Shadow
    abstract void setDecorationsDirty();

    @Unique
    private boolean treasureMapTweaks$loggedTickHook;

    @Unique
    private boolean treasureMapTweaks$loggedMissingTarget;

    @Unique
    private boolean treasureMapTweaks$loggedOffMapCandidate;

    @Unique
    private boolean treasureMapTweaks$loggedOffMapArrow;

    @Unique
    private MapDecoration.Type treasureMapTweaks$lastLoggedType;

    @Inject(method = "tickCarriedBy", at = @At("TAIL"))
    private void treasureMapTweaks$redirectOffMapArrow(Player player, ItemStack stack, CallbackInfo ci) {
        // 在原版地图追踪更新之后，将藏宝图外的玩家标记改为带朝向的玩家箭头。
        String id = player.getName().getString();
        MapDecoration current = decorations.get(id);
        if (!treasureMapTweaks$loggedTickHook) {
            LOGGER.info(
                    "Map tick hook active: enabled={}, player={}, decorationType={}, hasTreasureTarget={}",
                    Config.enableOffMapDirection,
                    id,
                    current == null ? "null" : current.getType(),
                    TreasureMapData.findTarget((MapItemSavedData) (Object) this) != null
            );
            treasureMapTweaks$loggedTickHook = true;
        }

        if (!Config.enableOffMapDirection || current == null) {
            return;
        }

        if (current.getType() != treasureMapTweaks$lastLoggedType) {
            LOGGER.info(
                    "Map player decoration state: player={}, type={}, x={}, y={}, rotation={}",
                    id,
                    current.getType(),
                    current.getX(),
                    current.getY(),
                    current.getRot()
            );
            treasureMapTweaks$lastLoggedType = current.getType();
        }

        if (current.getType() != MapDecoration.Type.PLAYER_OFF_MAP && current.getType() != MapDecoration.Type.PLAYER_OFF_LIMITS) {
            return;
        }

        if (!treasureMapTweaks$loggedOffMapCandidate) {
            LOGGER.info(
                    "Off-map player decoration candidate: player={}, type={}, x={}, y={}",
                    id,
                    current.getType(),
                    current.getX(),
                    current.getY()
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
                MapDecoration.Type.PLAYER,
                current.getX(),
                current.getY(),
                (byte) ((int) (wrappedRotation * 16.0F / 360.0F)),
                current.getName()
        );
        if (!updated.equals(current)) {
            decorations.put(id, updated);
            setDecorationsDirty();
            if (!treasureMapTweaks$loggedOffMapArrow) {
                LOGGER.info(
                        "Off-map player direction arrow applied: player={}, x={}, y={}, playerRotation={}, mapRotation={}",
                        id,
                        current.getX(),
                        current.getY(),
                        player.getYRot(),
                        updated.getRot()
                );
                treasureMapTweaks$loggedOffMapArrow = true;
            }
        }
    }
}
