package org.hp.treasure_map_tweaks.common;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class TreasureMapPlayerData {
    public static final String USED_TARGETS_TAG = "treasure_map_tweaks_used_targets";

    private TreasureMapPlayerData() {
    }

    public static LongOpenHashSet loadUsedTargets(ServerPlayer player) {
        LongOpenHashSet targets = new LongOpenHashSet();
        CompoundTag persisted = getPersistedData(player, false);
        if (persisted != null && persisted.contains(USED_TARGETS_TAG, 12)) {
            for (long target : persisted.getLongArray(USED_TARGETS_TAG)) {
                targets.add(target);
            }
        }
        return targets;
    }

    public static void rememberTarget(ServerPlayer player, BlockPos target) {
        CompoundTag persisted = getPersistedData(player, true);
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
