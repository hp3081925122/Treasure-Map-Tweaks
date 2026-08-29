package org.hp.treasure_map_tweaks.common;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

public final class TreasureMapSearchContext {
    private static final ThreadLocal<State> CURRENT = new ThreadLocal<>();

    private TreasureMapSearchContext() {
    }

    public static void begin(ServerPlayer player, LongOpenHashSet usedTargets, int searchRadius) {
        CURRENT.set(new State(player, usedTargets, searchRadius));
    }

    public static boolean isExcluded(BlockPos position) {
        State state = CURRENT.get();
        return state != null && state.usedTargets().contains(TreasureMapData.pack(position));
    }

    public static State current() {
        return CURRENT.get();
    }

    public static void clear() {
        CURRENT.remove();
    }

    public record State(ServerPlayer player, LongOpenHashSet usedTargets, int searchRadius) {
    }
}
