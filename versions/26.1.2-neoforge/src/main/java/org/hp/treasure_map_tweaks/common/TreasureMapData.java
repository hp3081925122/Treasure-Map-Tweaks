package org.hp.treasure_map_tweaks.common;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jspecify.annotations.Nullable;

public final class TreasureMapData {
    private TreasureMapData() {
    }

    // 从 26.1.2 的地图保存数据中查找红色 X，并换算为世界坐标。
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

    // 从组件化地图物品中查找红色 X，供服务端和客户端的物品数据检查使用。
    @Nullable
    public static TreasureMapTarget findTarget(net.minecraft.world.item.ItemStack stack) {
        net.minecraft.world.item.component.MapDecorations decorations = stack.get(DataComponents.MAP_DECORATIONS);
        if (decorations == null) {
            return null;
        }

        for (net.minecraft.world.item.component.MapDecorations.Entry decoration : decorations.decorations().values()) {
            if (decoration.type().is(MapDecorationTypes.RED_X)) {
                return new TreasureMapTarget(decoration.x(), decoration.z());
            }
        }
        return null;
    }

    // 使用 X 和 Z 合并成稳定的 long 键，保持基线 NBT 数组中的数据格式。
    public static long pack(BlockPos pos) {
        return pack(pos.getX(), pos.getZ());
    }

    // 将两个有符号的方块坐标无损编码为一个 long。
    public static long pack(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }
}
