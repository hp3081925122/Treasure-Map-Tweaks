package org.hp.treasure_map_tweaks.common;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

public final class TreasureMapSearchContext {
    private static final ThreadLocal<State> CURRENT = new ThreadLocal<>();

    private TreasureMapSearchContext() {
    }

    // 在原版探索地图结构搜索期间绑定当前玩家和已使用目标。
    public static void begin(ServerPlayerEntity player, LongOpenHashSet usedTargets, int searchRadius) {
        CURRENT.set(new State(player, usedTargets, searchRadius));
    }

    // 判断结构定位候选位置是否属于当前玩家已记录目标。
    public static boolean isExcluded(BlockPos position) {
        State state = CURRENT.get();
        return state != null && state.usedTargets().contains(TreasureMapData.pack(position));
    }

    // 读取当前线程绑定的探索地图搜索状态。
    public static State current() {
        return CURRENT.get();
    }

    // 清理搜索状态，避免后续非藏宝图搜索继承玩家上下文。
    public static void clear() {
        CURRENT.remove();
    }

    public record State(ServerPlayerEntity player, LongOpenHashSet usedTargets, int searchRadius) {
    }
}
