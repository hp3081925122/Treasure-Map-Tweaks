package org.hp.treasure_map_tweaks.mixin;

import com.mojang.logging.LogUtils;
import java.util.Map;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.map.MapDecoration;
import net.minecraft.item.map.MapDecorationTypes;
import net.minecraft.item.map.MapState;
import net.minecraft.util.math.MathHelper;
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

@Mixin(MapState.class)
public abstract class MapStateMixin {
    private static final Logger LOGGER = LogUtils.getLogger();

    @Shadow
    @Final
    Map<String, MapDecoration> decorations;

    @Shadow
    abstract void markDecorationsDirty();

    @Unique
    private boolean treasureMapTweaks$loggedTickHook;

    @Unique
    private boolean treasureMapTweaks$loggedMissingTarget;

    @Unique
    private boolean treasureMapTweaks$loggedOffMapCandidate;

    @Unique
    private boolean treasureMapTweaks$loggedOffMapArrow;

    @Unique
    private MapDecoration treasureMapTweaks$lastLoggedDecoration;

    // 在原版地图更新完成后，把藏宝图外的玩家标记改为方向箭头。
    @Inject(method = "update", at = @At("TAIL"))
    private void treasureMapTweaks$redirectOffMapArrow(PlayerEntity player, ItemStack stack, CallbackInfo ci) {
        String id = player.getName().getString();
        MapDecoration current = decorations.get(id);
        if (!treasureMapTweaks$loggedTickHook) {
            LOGGER.info(
                    "Map update hook active: enabled={}, player={}, decorationType={}, hasTreasureTarget={}",
                    Config.enableOffMapDirection,
                    id,
                    current == null ? "null" : current.type(),
                    TreasureMapData.findTarget((MapState) (Object) this) != null
            );
            treasureMapTweaks$loggedTickHook = true;
        }

        if (!Config.enableOffMapDirection || current == null) {
            return;
        }

        if (!current.equals(treasureMapTweaks$lastLoggedDecoration)) {
            LOGGER.info(
                    "Map player decoration state: player={}, type={}, x={}, z={}, rotation={}",
                    id,
                    current.type(),
                    current.x(),
                    current.z(),
                    current.rotation()
            );
            treasureMapTweaks$lastLoggedDecoration = current;
        }

        if (!current.type().equals(MapDecorationTypes.PLAYER_OFF_MAP) && !current.type().equals(MapDecorationTypes.PLAYER_OFF_LIMITS)) {
            return;
        }

        if (!treasureMapTweaks$loggedOffMapCandidate) {
            LOGGER.info(
                    "Off-map player decoration candidate: player={}, type={}, x={}, z={}",
                    id,
                    current.type(),
                    current.x(),
                    current.z()
            );
            treasureMapTweaks$loggedOffMapCandidate = true;
        }

        if (TreasureMapData.findTarget((MapState) (Object) this) == null) {
            if (!treasureMapTweaks$loggedMissingTarget) {
                LOGGER.info("Off-map player decoration skipped because no RED_X decoration is present");
                treasureMapTweaks$loggedMissingTarget = true;
            }
            return;
        }

        float wrappedRotation = MathHelper.wrapDegrees(player.getYaw());
        wrappedRotation += wrappedRotation < 0.0F ? -8.0F : 8.0F;
        MapDecoration updated = new MapDecoration(
                MapDecorationTypes.PLAYER,
                current.x(),
                current.z(),
                (byte) ((int) (wrappedRotation * 16.0F / 360.0F)),
                current.name()
        );
        if (!updated.equals(current)) {
            decorations.put(id, updated);
            markDecorationsDirty();
            if (!treasureMapTweaks$loggedOffMapArrow) {
                LOGGER.info(
                        "Off-map player direction arrow applied: player={}, x={}, z={}, playerRotation={}, mapRotation={}",
                        id,
                        current.x(),
                        current.z(),
                        player.getYaw(),
                        updated.rotation()
                );
                treasureMapTweaks$loggedOffMapArrow = true;
            }
        }
    }
}
