package org.hp.treasure_map_tweaks.common;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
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

    // 优先查玩家背包、副手与光标，再查附近物品展示框，避免客户端 MapItemSavedData(x=0,z=0) 算错坐标。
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
        Integer stackMapId = MapItem.getMapId(stack);
        if (stackMapId != null && stackMapId == mapId) {
            return findTarget(stack);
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
        return pack(pos.getX(), pos.getZ());
    }

    public static long pack(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }
}
