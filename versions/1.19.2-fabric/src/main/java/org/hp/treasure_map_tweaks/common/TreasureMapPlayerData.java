package org.hp.treasure_map_tweaks.common;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.world.World;

public final class TreasureMapPlayerData {
    public static final String DATA_TAG = "treasure_map_tweaks_data";
    public static final String USED_TARGETS_TAG = "treasure_map_tweaks_used_targets";
    private static final String USED_TARGETS_BY_DIM_TAG = "treasure_map_tweaks_used_targets_by_dim";
    private static final String LEGACY_FORGE_TAG = "ForgeData";
    private static final String LEGACY_PERSISTED_TAG = "PlayerPersisted";

    private TreasureMapPlayerData() {
    }

    // 读取玩家指定维度已记录的藏宝地点集合。
    public static LongOpenHashSet loadUsedTargets(ServerPlayerEntity player, RegistryKey<World> dimension) {
        LongOpenHashSet targets = new LongOpenHashSet();
        NbtCompound data = ((PlayerDataAccess) player).treasureMapTweaks$getData();
        if (World.OVERWORLD.equals(dimension)) {
            addLongArray(data, USED_TARGETS_TAG, targets);
            return targets;
        }

        if (data.contains(USED_TARGETS_BY_DIM_TAG, 10)) {
            NbtCompound byDim = data.getCompound(USED_TARGETS_BY_DIM_TAG);
            addLongArray(byDim, dimension.getValue().toString(), targets);
        }
        return targets;
    }

    // 将玩家新获得的藏宝地点按维度写回实体级持久化 NBT。
    public static void rememberTarget(ServerPlayerEntity player, RegistryKey<World> dimension, BlockPos target) {
        NbtCompound data = ((PlayerDataAccess) player).treasureMapTweaks$getData();
        long packed = TreasureMapData.pack(target);
        if (World.OVERWORLD.equals(dimension)) {
            LongOpenHashSet targets = new LongOpenHashSet();
            addLongArray(data, USED_TARGETS_TAG, targets);
            if (targets.add(packed)) {
                data.putLongArray(USED_TARGETS_TAG, targets.toLongArray());
            }
            return;
        }

        NbtCompound byDim = data.contains(USED_TARGETS_BY_DIM_TAG, 10)
                ? data.getCompound(USED_TARGETS_BY_DIM_TAG)
                : new NbtCompound();
        String dimKey = dimension.getValue().toString();
        LongOpenHashSet targets = new LongOpenHashSet();
        addLongArray(byDim, dimKey, targets);
        if (targets.add(packed)) {
            byDim.putLongArray(dimKey, targets.toLongArray());
            data.put(USED_TARGETS_BY_DIM_TAG, byDim);
        }
    }

    // 从玩家 NBT 读取数据，并兼容迁移历史版本写入的旧键位置。
    public static NbtCompound readFromPlayerNbt(NbtCompound nbt) {
        NbtCompound data = nbt.contains(DATA_TAG, 10) ? nbt.getCompound(DATA_TAG).copy() : new NbtCompound();
        LongOpenHashSet overworldTargets = new LongOpenHashSet();
        addLongArray(data, USED_TARGETS_TAG, overworldTargets);
        int beforeMigration = overworldTargets.size();

        addLongArray(nbt, USED_TARGETS_TAG, overworldTargets);
        if (nbt.contains(LEGACY_PERSISTED_TAG, 10)) {
            addLongArray(nbt.getCompound(LEGACY_PERSISTED_TAG), USED_TARGETS_TAG, overworldTargets);
        }
        if (nbt.contains(LEGACY_FORGE_TAG, 10)) {
            NbtCompound forgeData = nbt.getCompound(LEGACY_FORGE_TAG);
            addLongArray(forgeData, USED_TARGETS_TAG, overworldTargets);
            if (forgeData.contains(LEGACY_PERSISTED_TAG, 10)) {
                addLongArray(forgeData.getCompound(LEGACY_PERSISTED_TAG), USED_TARGETS_TAG, overworldTargets);
            }
        }

        if (overworldTargets.size() > beforeMigration) {
            data.putLongArray(USED_TARGETS_TAG, overworldTargets.toLongArray());
        }
        return data;
    }

    // 仅写入模组专属根键，避免覆盖其他模组的 PlayerPersisted 或 ForgeData 容器。
    public static void writeToPlayerNbt(NbtCompound data, NbtCompound nbt) {
        if (!data.isEmpty()) {
            nbt.put(DATA_TAG, data.copy());
        } else {
            nbt.remove(DATA_TAG);
        }
    }

    private static void addLongArray(NbtCompound container, String key, LongOpenHashSet out) {
        if (container.contains(key, 12)) {
            for (long value : container.getLongArray(key)) {
                out.add(value);
            }
        }
    }
}
