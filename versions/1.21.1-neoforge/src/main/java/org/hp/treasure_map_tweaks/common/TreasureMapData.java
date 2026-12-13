package org.hp.treasure_map_tweaks.common;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.MapDecorations;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public final class TreasureMapData {
    private TreasureMapData() {
    }

    @Nullable
    public static TreasureMapTarget findTarget(ItemStack stack) {
        // 1.21.1 使用 MAP_DECORATIONS component 保存地图上的目标标记。
        MapDecorations decorations = stack.getOrDefault(DataComponents.MAP_DECORATIONS, MapDecorations.EMPTY);
        for (MapDecorations.Entry decoration : decorations.decorations().values()) {
            if (decoration.type().is(MapDecorationTypes.RED_X)) {
                return new TreasureMapTarget(decoration.x(), decoration.z());
            }
        }
        return null;
    }

    // 优先查玩家背包、副手与光标，再查附近物品展示框，避免客户端 MapItemSavedData(center=0,0) 算错坐标。
    @Nullable
    public static TreasureMapTarget findTarget(Player player, @Nullable Level level, int mapId) {
        for (ItemStack stack : player.getInventory().items) {
            TreasureMapTarget target = matchStackTarget(stack, mapId);
            if (target != null) {
                return target;
            }
        }

        TreasureMapTarget offhandTarget = matchStackTarget(player.getOffhandItem(), mapId);
        if (offhandTarget != null) {
            return offhandTarget;
        }

        if (player.containerMenu != null) {
            TreasureMapTarget carriedTarget = matchStackTarget(player.containerMenu.getCarried(), mapId);
            if (carriedTarget != null) {
                return carriedTarget;
            }
        }

        if (level != null) {
            for (ItemFrame frame : level.getEntitiesOfClass(ItemFrame.class, player.getBoundingBox().inflate(64.0D))) {
                TreasureMapTarget frameTarget = matchStackTarget(frame.getItem(), mapId);
                if (frameTarget != null) {
                    return frameTarget;
                }
            }
        }
        return null;
    }

    @Nullable
    private static TreasureMapTarget matchStackTarget(ItemStack stack, int mapId) {
        MapId stackMapId = stack.get(DataComponents.MAP_ID);
        if (stackMapId != null && stackMapId.id() == mapId) {
            return findTarget(stack);
        }
        return null;
    }

    @Nullable
    public static TreasureMapTarget findTarget(MapItemSavedData data) {
        for (MapDecoration decoration : data.getDecorations()) {
            if (decoration.type().is(MapDecorationTypes.RED_X)) {
                double scale = 1 << data.scale;
                return new TreasureMapTarget(
                        data.centerX + decoration.x() * scale / 2.0D,
                        data.centerZ + decoration.y() * scale / 2.0D
                );
            }
        }
        return null;
    }

    public static long pack(BlockPos pos) {
        return pack(pos.getX(), pos.getZ());
    }

    public static long pack(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }
}
