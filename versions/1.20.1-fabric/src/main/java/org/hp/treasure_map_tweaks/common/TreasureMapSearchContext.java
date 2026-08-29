package org.hp.treasure_map_tweaks.common;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

// 保存一次探索地图结构搜索期间的玩家和去重上下文。
public final class TreasureMapSearchContext {
    private static final ThreadLocal<State> CURRENT = new ThreadLocal<>();

    // 防止上下文工具类被意外实例化。
    private TreasureMapSearchContext() {
    }

    // 在进入原版结构搜索前建立当前线程上下文。
    public static void begin(ServerPlayerEntity player, LongOpenHashSet usedTargets, int searchRadius) {
        CURRENT.set(new State(player, usedTargets, searchRadius));
    }

    // 判断候选结构定位点是否属于当前玩家已经使用过的地点。
    public static boolean isExcluded(BlockPos position) {
        State state = CURRENT.get();
        return state != null && state.usedTargets().contains(TreasureMapData.pack(position));
    }

    // 读取当前线程的搜索状态。
    public static State current() {
        return CURRENT.get();
    }

    // 清理搜索完成后的线程局部状态。
    public static void clear() {
        CURRENT.remove();
    }

    // 封装一次结构搜索需要的玩家、去重集合和搜索半径。
    public record State(ServerPlayerEntity player, LongOpenHashSet usedTargets, int searchRadius) {
    }
}
