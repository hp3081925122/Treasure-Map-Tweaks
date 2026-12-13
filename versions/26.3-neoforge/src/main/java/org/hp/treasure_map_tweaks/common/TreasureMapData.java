package org.hp.treasure_map_tweaks.common;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.MapDecorations;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jspecify.annotations.Nullable;

public final class TreasureMapData {
    private TreasureMapData() {
    }

    // 从组件化地图物品中查找红色 X 的精确世界坐标。
    @Nullable
    public static TreasureMapTarget findTarget(ItemStack stack) {
        MapDecorations decorations = stack.get(DataComponents.MAP_DECORATIONS);
        if (decorations == null) {
            return null;
        }

        for (MapDecorations.Entry decoration : decorations.decorations().values()) {
            if (decoration.type().is(MapDecorationTypes.RED_X)) {
                return new TreasureMapTarget(decoration.x(), decoration.z());
            }
        }
        return null;
    }

    // 优先查玩家背包、副手与光标，再查附近物品展示框，避免客户端 MapItemSavedData(center=0,0) 算错坐标。
    @Nullable
    public static TreasureMapTarget findTarget(Player player, @Nullable Level level, MapId mapId) {
        Inventory inventory = player.getInventory();
        int size = inventory.getContainerSize();
        for (int i = 0; i < size; i++) {
            TreasureMapTarget target = matchStackTarget(inventory.getItem(i), mapId);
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
    private static TreasureMapTarget matchStackTarget(ItemStack stack, MapId mapId) {
        if (mapId.equals(stack.get(DataComponents.MAP_ID))) {
            return findTarget(stack);
        }
        return null;
    }

    // 仅供服务端判断地图数据中是否存在 RED_X 装饰。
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
