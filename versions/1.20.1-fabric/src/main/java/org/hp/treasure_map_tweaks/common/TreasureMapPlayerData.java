package org.hp.treasure_map_tweaks.common;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

// 管理玩家级藏宝地点记录，并保留原版 LongArray NBT 键。
public final class TreasureMapPlayerData {
    public static final String USED_TARGETS_TAG = "treasure_map_tweaks_used_targets";

    // 由 PlayerEntity Mixin 实现，用于让普通逻辑访问混入到玩家对象中的集合。
    public interface Access {
        LongOpenHashSet treasureMapTweaks$getUsedTargets();
    }

    // 防止工具类被意外实例化。
    private TreasureMapPlayerData() {
    }

    // 读取玩家当前已经记录的藏宝地点集合。
    public static LongOpenHashSet loadUsedTargets(ServerPlayerEntity player) {
        return ((Access) player).treasureMapTweaks$getUsedTargets();
    }

    // 记录新藏宝地点，并避免重复写入同一个 X/Z 键。
    public static void rememberTarget(ServerPlayerEntity player, BlockPos target) {
        loadUsedTargets(player).add(TreasureMapData.pack(target));
    }

    // 从玩家自定义 NBT 读取稳定的 LongArray 去重记录。
    public static void readFromNbt(Access access, NbtCompound nbt) {
        LongOpenHashSet targets = access.treasureMapTweaks$getUsedTargets();
        targets.clear();
        if (nbt.contains(USED_TARGETS_TAG, 12)) {
            for (long target : nbt.getLongArray(USED_TARGETS_TAG)) {
                targets.add(target);
            }
        }
    }

    // 将玩家级去重记录写回原版玩家自定义 NBT。
    public static void writeToNbt(Access access, NbtCompound nbt) {
        LongOpenHashSet targets = access.treasureMapTweaks$getUsedTargets();
        if (targets.isEmpty()) {
            nbt.remove(USED_TARGETS_TAG);
        } else {
            nbt.putLongArray(USED_TARGETS_TAG, targets.toLongArray());
        }
    }
}
