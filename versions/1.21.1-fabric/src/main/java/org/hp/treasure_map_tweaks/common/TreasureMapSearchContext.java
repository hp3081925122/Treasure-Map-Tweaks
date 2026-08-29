package org.hp.treasure_map_tweaks.common;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

public final class TreasureMapSearchContext {
    private static final ThreadLocal<State> CURRENT = new ThreadLocal<>();

    private TreasureMapSearchContext() {
    }

    // 在原版探索地图查找期间绑定当前玩家的去重集合和搜索范围。
    public static void begin(ServerPlayerEntity player, LongOpenHashSet usedTargets, int searchRadius) {
        CURRENT.set(new State(player, usedTargets, searchRadius));
    }

    // 判断结构定位候选是否已经被当前玩家记录。
    public static boolean isExcluded(BlockPos position) {
        State state = CURRENT.get();
        return state != null && state.usedTargets().contains(TreasureMapData.pack(position));
    }

    // 读取当前线程中的探索地图搜索状态。
    public static State current() {
        return CURRENT.get();
    }

    // 清除搜索状态，避免影响后续普通结构定位。
    public static void clear() {
        CURRENT.remove();
    }

    public record State(ServerPlayerEntity player, LongOpenHashSet usedTargets, int searchRadius) {
    }
}
