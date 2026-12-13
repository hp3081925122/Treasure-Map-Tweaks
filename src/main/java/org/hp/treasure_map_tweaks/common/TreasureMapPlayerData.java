package org.hp.treasure_map_tweaks.common;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class TreasureMapPlayerData {
    public static final String USED_TARGETS_TAG = "treasure_map_tweaks_used_targets";
    private static final String USED_TARGETS_BY_DIM_TAG = "treasure_map_tweaks_used_targets_by_dim";

    private TreasureMapPlayerData() {
    }

    public static LongOpenHashSet loadUsedTargets(ServerPlayer player, ResourceKey<Level> dimension) {
        LongOpenHashSet targets = new LongOpenHashSet();
        CompoundTag persisted = getPersistedData(player, false);
        if (persisted == null) {
            return targets;
        }

        if (Level.OVERWORLD.equals(dimension)) {
            if (persisted.contains(USED_TARGETS_TAG, 12)) {
                for (long target : persisted.getLongArray(USED_TARGETS_TAG)) {
                    targets.add(target);
                }
            }
            return targets;
        }

        if (persisted.contains(USED_TARGETS_BY_DIM_TAG, 10)) {
            CompoundTag byDim = persisted.getCompound(USED_TARGETS_BY_DIM_TAG);
            String dimKey = dimension.location().toString();
            if (byDim.contains(dimKey, 12)) {
                for (long target : byDim.getLongArray(dimKey)) {
                    targets.add(target);
                }
            }
        }
        return targets;
    }

    public static void rememberTarget(ServerPlayer player, ResourceKey<Level> dimension, BlockPos target) {
        CompoundTag persisted = getPersistedData(player, true);
        if (persisted == null) {
            return;
        }

        long packed = TreasureMapData.pack(target);
        if (Level.OVERWORLD.equals(dimension)) {
            LongOpenHashSet targets = loadFromTag(persisted, USED_TARGETS_TAG);
            if (targets.add(packed)) {
                persisted.putLongArray(USED_TARGETS_TAG, targets.toLongArray());
            }
            return;
        }

        CompoundTag byDim = persisted.contains(USED_TARGETS_BY_DIM_TAG, 10)
                ? persisted.getCompound(USED_TARGETS_BY_DIM_TAG)
                : new CompoundTag();
        String dimKey = dimension.location().toString();
        LongOpenHashSet targets = loadFromTag(byDim, dimKey);
        if (targets.add(packed)) {
            byDim.putLongArray(dimKey, targets.toLongArray());
            persisted.put(USED_TARGETS_BY_DIM_TAG, byDim);
        }
    }

    private static LongOpenHashSet loadFromTag(CompoundTag container, String key) {
        LongOpenHashSet targets = new LongOpenHashSet();
        if (container.contains(key, 12)) {
            for (long value : container.getLongArray(key)) {
                targets.add(value);
            }
        }
        return targets;
    }

    @Nullable
    private static CompoundTag getPersistedData(Player player, boolean create) {
        CompoundTag entityData = player.getPersistentData();
        if (entityData.contains(Player.PERSISTED_NBT_TAG, 10)) {
            return entityData.getCompound(Player.PERSISTED_NBT_TAG);
        }
        if (!create) {
            return null;
        }
        CompoundTag persisted = new CompoundTag();
        entityData.put(Player.PERSISTED_NBT_TAG, persisted);
        return persisted;
    }
}
