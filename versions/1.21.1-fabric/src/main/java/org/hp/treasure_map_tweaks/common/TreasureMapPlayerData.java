package org.hp.treasure_map_tweaks.common;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

public final class TreasureMapPlayerData {
    public static final String PERSISTED_NBT_TAG = "PlayerPersisted";
    public static final String USED_TARGETS_TAG = "treasure_map_tweaks_used_targets";

    private TreasureMapPlayerData() {
    }

    // 读取玩家持久化数据中的已使用藏宝地点集合。
    public static LongOpenHashSet loadUsedTargets(ServerPlayerEntity player) {
        LongOpenHashSet targets = new LongOpenHashSet();
        NbtCompound persisted = getPersistedData(player);
        if (persisted != null && persisted.contains(USED_TARGETS_TAG, 12)) {
            for (long target : persisted.getLongArray(USED_TARGETS_TAG)) {
                targets.add(target);
            }
        }
        return targets;
    }

    // 将新藏宝地点写回玩家持久化数据并保持去重。
    public static void rememberTarget(ServerPlayerEntity player, BlockPos target) {
        NbtCompound persisted = getPersistedData(player);
        if (persisted == null) {
            return;
        }

        LongOpenHashSet targets = new LongOpenHashSet();
        if (persisted.contains(USED_TARGETS_TAG, 12)) {
            for (long value : persisted.getLongArray(USED_TARGETS_TAG)) {
                targets.add(value);
            }
        }
        if (targets.add(TreasureMapData.pack(target))) {
            persisted.putLongArray(USED_TARGETS_TAG, targets.toLongArray());
        }
    }

    // 取得 PlayerEntity Mixin 提供的持久化数据容器。
    private static NbtCompound getPersistedData(ServerPlayerEntity player) {
        if (player instanceof PlayerDataAccess access) {
            return access.treasureMapTweaks$getPersistentData();
        }
        return null;
    }
}
