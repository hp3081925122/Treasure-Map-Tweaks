package org.hp.treasure_map_tweaks.common;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public final class TreasureMapData {
    private static final String DECORATIONS_TAG = "Decorations";

    private TreasureMapData() {
    }

    @Nullable
    public static TreasureMapTarget findTarget(ItemStack stack) {
        // 读取物品NBT中的藏宝图装饰，保留原版RED_X坐标契约。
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
        // 优先从玩家背包和副手的物品NBT中取得目标，避免客户端地图数据缺少目标信息。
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
        // 将服务端地图装饰坐标按1.19.2的x、z中心和缩放值还原为世界坐标。
        for (MapDecoration decoration : data.getDecorations()) {
            if (decoration.getType() == MapDecoration.Type.RED_X) {
                double scale = 1 << data.scale;
                return new TreasureMapTarget(
                        data.x + decoration.getX() * scale / 2.0D,
                        data.z + decoration.getY() * scale / 2.0D
                );
            }
        }
        return null;
    }

    public static long pack(BlockPos pos) {
        // 使用固定的X/Z长整型编码保存玩家已经领取过的结构坐标。
        return pack(pos.getX(), pos.getZ());
    }

    public static long pack(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }
}
