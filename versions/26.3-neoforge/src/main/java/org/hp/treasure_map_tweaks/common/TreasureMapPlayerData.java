package org.hp.treasure_map_tweaks.common;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public final class TreasureMapPlayerData {
    public static final String USED_TARGETS_TAG = "treasure_map_tweaks_used_targets";
    private static final String USED_TARGETS_BY_DIM_TAG = "treasure_map_tweaks_used_targets_by_dim";

    private TreasureMapPlayerData() {
    }

    // 从 PlayerPersisted 读取玩家指定维度已记录的藏宝地点，确保死亡重生后保留并兼容旧位置。
    public static LongOpenHashSet loadUsedTargets(ServerPlayer player, ResourceKey<Level> dimension) {
        LongOpenHashSet targets = new LongOpenHashSet();
        CompoundTag persisted = getPersistedData(player, false);
        if (Level.OVERWORLD.equals(dimension)) {
            if (persisted != null) {
                addLongArray(persisted, USED_TARGETS_TAG, targets);
            }
            // 兼容读取历史版本曾直接写入 getPersistentData() 顶层的主世界记录。
            addLongArray(player.getPersistentData(), USED_TARGETS_TAG, targets);
            return targets;
        }

        if (persisted != null) {
            persisted.getCompound(USED_TARGETS_BY_DIM_TAG)
                    .ifPresent(byDim -> addLongArray(byDim, dimension.identifier().toString(), targets));
        }
        return targets;
    }

    // 将新的藏宝地点按维度写入 PlayerPersisted，由 NeoForge 在死亡重生与跨维度时自动复制。
    public static void rememberTarget(ServerPlayer player, ResourceKey<Level> dimension, BlockPos target) {
        CompoundTag persisted = getPersistedData(player, true);
        if (persisted == null) {
            return;
        }

        long packed = TreasureMapData.pack(target);
        if (Level.OVERWORLD.equals(dimension)) {
            LongOpenHashSet targets = new LongOpenHashSet();
            addLongArray(persisted, USED_TARGETS_TAG, targets);
            // 迁移并清理早期版本写入顶层的旧数组，避免继续残留。
            CompoundTag entityData = player.getPersistentData();
            if (entityData.contains(USED_TARGETS_TAG)) {
                addLongArray(entityData, USED_TARGETS_TAG, targets);
                entityData.remove(USED_TARGETS_TAG);
            }
            targets.add(packed);
            persisted.putLongArray(USED_TARGETS_TAG, targets.toLongArray());
            return;
        }

        CompoundTag byDim = persisted.getCompound(USED_TARGETS_BY_DIM_TAG).orElseGet(CompoundTag::new);
        String dimKey = dimension.identifier().toString();
        LongOpenHashSet targets = new LongOpenHashSet();
        addLongArray(byDim, dimKey, targets);
        if (targets.add(packed)) {
            byDim.putLongArray(dimKey, targets.toLongArray());
            persisted.put(USED_TARGETS_BY_DIM_TAG, byDim);
        }
    }

    private static void addLongArray(CompoundTag container, String key, LongOpenHashSet out) {
        container.getLongArray(key).ifPresent(values -> {
            for (long value : values) {
                out.add(value);
            }
        });
    }

    @Nullable
    private static CompoundTag getPersistedData(Player player, boolean create) {
        CompoundTag entityData = player.getPersistentData();
        var existing = entityData.getCompound(Player.PERSISTED_NBT_TAG);
        if (existing.isPresent()) {
            return existing.get();
        }
        if (!create) {
            return null;
        }
        CompoundTag persisted = new CompoundTag();
        entityData.put(Player.PERSISTED_NBT_TAG, persisted);
        return persisted;
    }
}
