package org.hp.treasure_map_tweaks.common;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

public final class TreasureMapPlayerData {
    public static final String USED_TARGETS_TAG = "treasure_map_tweaks_used_targets";

    private TreasureMapPlayerData() {
    }

    // 从 NeoForge 的玩家持久化数据中读取已经记录的藏宝地点。
    public static LongOpenHashSet loadUsedTargets(ServerPlayer player) {
        LongOpenHashSet targets = new LongOpenHashSet();
        CompoundTag persisted = player.getPersistentData();
        persisted.getLongArray(USED_TARGETS_TAG).ifPresent(values -> {
            for (long value : values) {
                targets.add(value);
            }
        });
        return targets;
    }

    // 将新的藏宝地点追加到玩家持久化数据，并保持原有数据键不变。
    public static void rememberTarget(ServerPlayer player, BlockPos target) {
        CompoundTag persisted = player.getPersistentData();
        LongOpenHashSet targets = new LongOpenHashSet();
        persisted.getLongArray(USED_TARGETS_TAG).ifPresent(values -> {
            for (long value : values) {
                targets.add(value);
            }
        });
        if (targets.add(TreasureMapData.pack(target))) {
            persisted.putLongArray(USED_TARGETS_TAG, targets.toLongArray());
        }
    }
}
