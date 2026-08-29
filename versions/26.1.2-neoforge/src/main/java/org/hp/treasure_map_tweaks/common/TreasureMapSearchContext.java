package org.hp.treasure_map_tweaks.common;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

public final class TreasureMapSearchContext {
    private static final ThreadLocal<State> CURRENT = new ThreadLocal<>();

    private TreasureMapSearchContext() {
    }

    // 保存当前探索地图搜索对应的玩家、已用目标和搜索半径。
    public static void begin(ServerPlayer player, LongOpenHashSet usedTargets, int searchRadius) {
        CURRENT.set(new State(player, usedTargets, searchRadius));
    }

    // 判断结构定位算法当前候选的位置是否已经被该玩家使用。
    public static boolean isExcluded(BlockPos position) {
        State state = CURRENT.get();
        return state != null && state.usedTargets().contains(TreasureMapData.pack(position));
    }

    // 取得当前线程正在执行的探索地图搜索上下文。
    public static State current() {
        return CURRENT.get();
    }

    // 清理搜索上下文，避免后续无关搜索继承玩家状态。
    public static void clear() {
        CURRENT.remove();
    }

    // 描述一次玩家级藏宝地点去重搜索。
    public record State(ServerPlayer player, LongOpenHashSet usedTargets, int searchRadius) {
    }
}
