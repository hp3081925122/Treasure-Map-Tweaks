package org.hp.treasure_map_tweaks.common;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.MapDecorationsComponent;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.map.MapDecoration;
import net.minecraft.item.map.MapDecorationTypes;
import net.minecraft.item.map.MapState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public final class TreasureMapData {
    private TreasureMapData() {
    }

    // 从 1.21.1 地图数据组件中查找红色 X 目标位置。
    @Nullable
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

    // 优先查玩家背包、副手与光标，再查附近物品展示框，避免客户端 MapState(center=0,0) 算错坐标。
    @Nullable
    public static TreasureMapTarget findTarget(PlayerEntity player, @Nullable World world, MapIdComponent mapId) {
        PlayerInventory inventory = player.getInventory();
        for (ItemStack stack : inventory.main) {
            TreasureMapTarget target = matchStackTarget(stack, mapId);
            if (target != null) {
                return target;
            }
        }

        for (ItemStack stack : inventory.offHand) {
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
    private static TreasureMapTarget matchStackTarget(ItemStack stack, MapIdComponent mapId) {
        if (mapId.equals(stack.get(DataComponentTypes.MAP_ID))) {
            return findTarget(stack);
        }
        return null;
    }

    // 仅供服务端地图状态判断是否存在 RED_X 装饰。
    @Nullable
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

    public static long pack(BlockPos pos) {
        return pack(pos.getX(), pos.getZ());
    }

    public static long pack(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }
}
