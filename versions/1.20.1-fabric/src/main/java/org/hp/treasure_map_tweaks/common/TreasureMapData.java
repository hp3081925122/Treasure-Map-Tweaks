package org.hp.treasure_map_tweaks.common;

import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.map.MapIcon;
import net.minecraft.item.map.MapState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

// 读取藏宝图物品和地图状态中的 RED_X 坐标。
public final class TreasureMapData {
    private static final String DECORATIONS_TAG = "Decorations";

    private TreasureMapData() {
    }

    // 从物品 NBT 的原版 Decorations 列表读取藏宝地点。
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

    // 优先查玩家背包、副手与光标，再查附近物品展示框，避免客户端 MapState(center=0,0) 算错坐标。
    @Nullable
    public static TreasureMapTarget findTarget(PlayerEntity player, @Nullable World world, int mapId) {
        for (ItemStack stack : player.getInventory().main) {
            TreasureMapTarget target = matchStackTarget(stack, mapId);
            if (target != null) {
                return target;
            }
        }

        for (ItemStack stack : player.getInventory().offHand) {
            TreasureMapTarget target = matchStackTarget(stack, mapId);
            if (target != null) {
                return target;
            }
        }

        if (player.currentScreenHandler != null) {
            TreasureMapTarget cursorTarget = matchStackTarget(player.currentScreenHandler.getCursorStack(), mapId);
            if (cursorTarget != null) {
                return cursorTarget;
            }
        }

        if (world != null) {
            for (ItemFrameEntity frame : world.getEntitiesByClass(ItemFrameEntity.class, player.getBoundingBox().expand(64.0D), entity -> true)) {
                TreasureMapTarget frameTarget = matchStackTarget(frame.getHeldItemStack(), mapId);
                if (frameTarget != null) {
                    return frameTarget;
                }
            }
        }
        return null;
    }

    @Nullable
    private static TreasureMapTarget matchStackTarget(ItemStack stack, int mapId) {
        Integer stackMapId = FilledMapItem.getMapId(stack);
        if (stackMapId != null && stackMapId == mapId) {
            return findTarget(stack);
        }
        return null;
    }

    // 仅供服务端地图状态判断是否存在 RED_X 图标。
    @Nullable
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

    public static long pack(BlockPos pos) {
        return pack(pos.getX(), pos.getZ());
    }

    public static long pack(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }
}
