package org.hp.treasure_map_tweaks.mixin;

import com.mojang.logging.LogUtils;
import java.util.Map;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.map.MapIcon;
import net.minecraft.item.map.MapState;
import net.minecraft.text.Text;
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

// 将藏宝图地图外玩家图标从边界标记替换为代表玩家朝向的箭头。
@Mixin(MapState.class)
public abstract class MapStateMixin {
    private static final Logger LOGGER = LogUtils.getLogger();

    @Shadow
    @Final
    private Map<String, MapIcon> icons;

    // 每张地图只记录一次关键状态变化，避免客户端和服务端日志刷屏。
    @Unique
    private boolean treasureMapTweaks$loggedUpdateHook;

    @Unique
    private boolean treasureMapTweaks$loggedMissingTarget;

    @Unique
    private boolean treasureMapTweaks$loggedOffMapCandidate;

    @Unique
    private boolean treasureMapTweaks$loggedOffMapArrow;

    @Unique
    private MapIcon.Type treasureMapTweaks$lastLoggedType;

    // 在原版地图状态更新完成后修正地图外玩家图标的类型与旋转。
    @Inject(method = "update", at = @At("TAIL"))
    private void treasureMapTweaks$redirectOffMapArrow(PlayerEntity player, ItemStack stack, CallbackInfo ci) {
        String id = player.getName().getString();
        MapIcon current = icons.get(id);
        if (!treasureMapTweaks$loggedUpdateHook) {
            LOGGER.info(
                    "Map update hook active: enabled={}, player={}, decorationType={}, hasTreasureTarget={}",
                    Config.enableOffMapDirection,
                    id,
                    current == null ? "null" : current.getType(),
                    TreasureMapData.findTarget((MapState) (Object) this) != null
            );
            treasureMapTweaks$loggedUpdateHook = true;
        }

        if (!Config.enableOffMapDirection || current == null) {
            return;
        }

        if (current.getType() != treasureMapTweaks$lastLoggedType) {
            LOGGER.info(
                    "Map player decoration state: player={}, type={}, x={}, z={}, rotation={}",
                    id,
                    current.getType(),
                    current.getX(),
                    current.getZ(),
                    current.getRotation()
            );
            treasureMapTweaks$lastLoggedType = current.getType();
        }

        if (current.getType() != MapIcon.Type.PLAYER_OFF_MAP && current.getType() != MapIcon.Type.PLAYER_OFF_LIMITS) {
            return;
        }

        if (!treasureMapTweaks$loggedOffMapCandidate) {
            LOGGER.info(
                    "Off-map player decoration candidate: player={}, type={}, x={}, z={}",
                    id,
                    current.getType(),
                    current.getX(),
                    current.getZ()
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
        MapIcon updated = new MapIcon(
                MapIcon.Type.PLAYER,
                current.getX(),
                current.getZ(),
                (byte) ((int) (wrappedRotation * 16.0F / 360.0F)),
                current.getText()
        );
        if (!updated.equals(current)) {
            icons.put(id, updated);
            ((MapState) (Object) this).markDirty();
            if (!treasureMapTweaks$loggedOffMapArrow) {
                LOGGER.info(
                        "Off-map player direction arrow applied: player={}, x={}, z={}, playerRotation={}, mapRotation={}",
                        id,
                        current.getX(),
                        current.getZ(),
                        player.getYaw(),
                        updated.getRotation()
                );
                treasureMapTweaks$loggedOffMapArrow = true;
            }
        }
    }
}
