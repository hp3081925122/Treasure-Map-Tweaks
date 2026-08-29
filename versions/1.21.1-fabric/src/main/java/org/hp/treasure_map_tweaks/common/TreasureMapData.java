package org.hp.treasure_map_tweaks.common;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.MapDecorationsComponent;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.map.MapDecoration;
import net.minecraft.item.map.MapDecorationTypes;
import net.minecraft.item.map.MapState;
import net.minecraft.util.math.BlockPos;

public final class TreasureMapData {
    private TreasureMapData() {
    }

    // 从 1.21.1 地图数据组件中查找红色 X 目标位置。
    public static TreasureMapTarget findTarget(ItemStack stack) {
        MapDecorationsComponent decorations = stack.get(DataComponentTypes.MAP_DECORATIONS);
        if (decorations == null) {
            return null;
        }

        for (MapDecorationsComponent.Decoration decoration : decorations.decorations().values()) {
            if (decoration.type().equals(MapDecorationTypes.RED_X)) {
                return new TreasureMapTarget(decoration.x(), decoration.z());
            }
        }
        return null;
    }

    // 在玩家主手库存和副手中定位与地图状态相同 ID 的藏宝图。
    public static TreasureMapTarget findTarget(PlayerEntity player, MapIdComponent mapId) {
        PlayerInventory inventory = player.getInventory();
        for (ItemStack stack : inventory.main) {
            if (mapId.equals(stack.get(DataComponentTypes.MAP_ID))) {
                TreasureMapTarget target = findTarget(stack);
                if (target != null) {
                    return target;
                }
            }
        }

        for (ItemStack stack : inventory.offHand) {
            if (mapId.equals(stack.get(DataComponentTypes.MAP_ID))) {
                return findTarget(stack);
            }
        }
        return null;
    }

    // 从服务端地图状态的字节坐标还原世界中的红色 X 目标位置。
    public static TreasureMapTarget findTarget(MapState data) {
        for (MapDecoration decoration : data.getDecorations()) {
            if (decoration.type().equals(MapDecorationTypes.RED_X)) {
                double scale = 1 << data.scale;
                return new TreasureMapTarget(
                        data.centerX + decoration.x() * scale / 2.0D,
                        data.centerZ + decoration.z() * scale / 2.0D
                );
            }
        }
        return null;
    }

    // 按基线的 X/Z 组合方式保存结构位置，保持既有长整型契约。
    public static long pack(BlockPos pos) {
        return pack(pos.getX(), pos.getZ());
    }

    // 将两个有符号的世界坐标无损编码进一个长整型。
    public static long pack(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }
}
