package org.hp.treasure_map_tweaks.common;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jetbrains.annotations.Nullable;

public final class TreasureMapData {
    private static final String DECORATIONS_TAG = "Decorations";

    private TreasureMapData() {
    }

    @Nullable
    public static TreasureMapTarget findTarget(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(DECORATIONS_TAG, 9)) {
            return null;
        }

        ListTag decorations = tag.getList(DECORATIONS_TAG, 10);
        for (int i = 0; i < decorations.size(); i++) {
            CompoundTag decoration = decorations.getCompound(i);
            if (MapDecoration.Type.byIcon(decoration.getByte("type")) == MapDecoration.Type.RED_X) {
                return new TreasureMapTarget(decoration.getDouble("x"), decoration.getDouble("z"));
            }
        }
        return null;
    }

    @Nullable
    public static TreasureMapTarget findTarget(Player player, int mapId) {
        for (ItemStack stack : player.getInventory().items) {
            Integer stackMapId = MapItem.getMapId(stack);
            if (stackMapId != null && stackMapId == mapId) {
                TreasureMapTarget target = findTarget(stack);
                if (target != null) {
                    return target;
                }
            }
        }

        ItemStack offhand = player.getOffhandItem();
        Integer offhandMapId = MapItem.getMapId(offhand);
        if (offhandMapId != null && offhandMapId == mapId) {
            return findTarget(offhand);
        }
        return null;
    }

    @Nullable
    public static TreasureMapTarget findTarget(MapItemSavedData data) {
        for (MapDecoration decoration : data.getDecorations()) {
            if (decoration.getType() == MapDecoration.Type.RED_X) {
                double scale = 1 << data.scale;
                return new TreasureMapTarget(
                        data.centerX + decoration.getX() * scale / 2.0D,
                        data.centerZ + decoration.getY() * scale / 2.0D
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
