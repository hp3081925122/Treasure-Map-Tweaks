package org.hp.treasure_map_tweaks.common;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.MapDecorations;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import javax.annotation.Nullable;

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

    @Nullable
    public static TreasureMapTarget findTarget(Player player, int mapId) {
        for (ItemStack stack : player.getInventory().items) {
            MapId stackMapId = stack.get(DataComponents.MAP_ID);
            if (stackMapId != null && stackMapId.id() == mapId) {
                TreasureMapTarget target = findTarget(stack);
                if (target != null) {
                    return target;
                }
            }
        }

        ItemStack offhand = player.getOffhandItem();
        MapId offhandMapId = offhand.get(DataComponents.MAP_ID);
        if (offhandMapId != null && offhandMapId.id() == mapId) {
            return findTarget(offhand);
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
