package org.hp.treasure_map_tweaks.common;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.map.MapIcon;
import net.minecraft.item.map.MapState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;

// 读取藏宝图物品和地图状态中的 RED_X 坐标。
public final class TreasureMapData {
    private static final String DECORATIONS_TAG = "Decorations";

    // 防止工具类被意外实例化。
    private TreasureMapData() {
    }

    // 从物品 NBT 的原版 Decorations 列表读取藏宝地点。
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

    // 从玩家背包和副手中定位当前渲染的地图物品。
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

    // 从服务端地图状态中的图标坐标还原藏宝地点世界坐标。
    public static TreasureMapTarget findTarget(MapState data) {
        for (MapIcon decoration : data.getIcons()) {
            if (decoration.getType() == MapIcon.Type.RED_X) {
                double scale = 1 << data.scale;
                return new TreasureMapTarget(
                        data.centerX + decoration.getX() * scale / 2.0D,
                        data.centerZ + decoration.getZ() * scale / 2.0D
                );
            }
        }
        return null;
    }

    // 只按 X/Z 打包结构坐标，保持与 Forge 基线的去重数据契约一致。
    public static long pack(BlockPos pos) {
        return pack(pos.getX(), pos.getZ());
    }

    // 将两个有符号 32 位坐标合并为一个稳定的 64 位键。
    public static long pack(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }
}
