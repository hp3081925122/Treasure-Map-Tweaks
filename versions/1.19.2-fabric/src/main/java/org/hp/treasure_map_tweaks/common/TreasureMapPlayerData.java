package org.hp.treasure_map_tweaks.common;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

public final class TreasureMapPlayerData {
    public static final String USED_TARGETS_TAG = "treasure_map_tweaks_used_targets";
    private static final String PERSISTED_NBT_TAG = "ForgeData";
    private static final Map<UUID, LongOpenHashSet> USED_TARGETS = new HashMap<>();

    private TreasureMapPlayerData() {
    }

    // 返回玩家当前已记录目标的副本，避免搜索过程直接修改持久化集合。
    public static LongOpenHashSet loadUsedTargets(ServerPlayerEntity player) {
        return new LongOpenHashSet(USED_TARGETS.computeIfAbsent(player.getUuid(), ignored -> new LongOpenHashSet()));
    }

    // 记录新的结构目标；实际持久化由 PlayerEntity 的 NBT Mixin 在保存时完成。
    public static void rememberTarget(ServerPlayerEntity player, BlockPos target) {
        USED_TARGETS.computeIfAbsent(player.getUuid(), ignored -> new LongOpenHashSet()).add(TreasureMapData.pack(target));
    }

    // 从玩家 NBT 的 ForgeData 嵌套节点恢复既有目标集合。
    public static void read(PlayerEntity player, NbtCompound entityData) {
        LongOpenHashSet targets = new LongOpenHashSet();
        if (entityData.contains(PERSISTED_NBT_TAG, 10)) {
            NbtCompound persisted = entityData.getCompound(PERSISTED_NBT_TAG);
            if (persisted.contains(USED_TARGETS_TAG, 12)) {
                for (long target : persisted.getLongArray(USED_TARGETS_TAG)) {
                    targets.add(target);
                }
            }
        }
        USED_TARGETS.put(player.getUuid(), targets);
    }

    // 将玩家目标集合写回与 Forge 基线一致的 ForgeData NBT 节点。
    public static void write(PlayerEntity player, NbtCompound entityData) {
        LongOpenHashSet targets = USED_TARGETS.get(player.getUuid());
        if (targets == null || targets.isEmpty()) {
            return;
        }
        NbtCompound persisted = entityData.contains(PERSISTED_NBT_TAG, 10)
                ? entityData.getCompound(PERSISTED_NBT_TAG)
                : new NbtCompound();
        persisted.putLongArray(USED_TARGETS_TAG, targets.toLongArray());
        entityData.put(PERSISTED_NBT_TAG, persisted);
    }
}
