package org.hp.treasure_map_tweaks.common;

import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.map.MapIcon;
import net.minecraft.item.map.MapState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import org.jetbrains.annotations.Nullable;

public final class TreasureMapData {
    private static final String DECORATIONS_TAG = "Decorations";

    private TreasureMapData() {
    }

    // 从地图物品的 Decorations NBT 中定位原版 RED_X 目标。
    @Nullable
    public static TreasureMapTarget findTarget(ItemStack stack) {
        NbtCompound tag = stack.getNbt();
        if (tag == null || !tag.contains(DECORATIONS_TAG, 9)) {
            return null;
        }

        NbtList decorations = tag.getList(DECORATIONS_TAG, 10);
        for (int i = 0; i < decorations.size(); i++) {
            NbtCompound decoration = decorations.getCompound(i);
            if (MapIcon.Type.byId(decoration.getByte("type")) == MapIcon.Type.RED_X) {
                return new TreasureMapTarget(decoration.getDouble("x"), decoration.getDouble("z"));
            }
        }
        return null;
    }

    // 在玩家主物品栏和副手中查找指定地图 ID 对应的藏宝目标。
    @Nullable
    public static TreasureMapTarget findTarget(PlayerEntity player, int mapId) {
        for (ItemStack stack : player.getInventory().main) {
            Integer stackMapId = FilledMapItem.getMapId(stack);
            if (stackMapId != null && stackMapId == mapId) {
                TreasureMapTarget target = findTarget(stack);
                if (target != null) {
                    return target;
                }
            }
        }

        for (ItemStack stack : player.getInventory().offHand) {
            Integer stackMapId = FilledMapItem.getMapId(stack);
            if (stackMapId != null && stackMapId == mapId) {
                return findTarget(stack);
            }
        }
        return null;
    }

    // 从服务端地图状态的 RED_X 图标还原世界坐标。
    @Nullable
    public static TreasureMapTarget findTarget(MapState data) {
        for (MapIcon icon : data.getIcons()) {
            if (icon.getType() == MapIcon.Type.RED_X) {
                double scale = 1 << data.scale;
                return new TreasureMapTarget(
                        data.centerX + icon.getX() * scale / 2.0D,
                        data.centerZ + icon.getZ() * scale / 2.0D
                );
            }
        }
        return null;
    }

    // 将结构坐标压缩为稳定的两个 32 位坐标组合，用于玩家级去重集合。
    public static long pack(BlockPos pos) {
        return pack(pos.getX(), pos.getZ());
    }

    // 将 X/Z 坐标压缩为与既有 Forge 数据兼容的 long 值。
    public static long pack(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }
}
