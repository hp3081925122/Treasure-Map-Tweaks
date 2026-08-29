package org.hp.treasure_map_tweaks.common;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

public final class TreasureMapSearchContext {
    private static final ThreadLocal<State> CURRENT = new ThreadLocal<>();

    private TreasureMapSearchContext() {
    }

    public static void begin(ServerPlayer player, LongOpenHashSet usedTargets, int searchRadius) {
        // 在原版结构搜索调用链期间绑定当前玩家和去重坐标集合。
        CURRENT.set(new State(player, usedTargets, searchRadius));
    }

    public static boolean isExcluded(BlockPos position) {
        // Mixin在原版候选结构坐标命中时使用该集合跳过已记录目标。
        State state = CURRENT.get();
        return state != null && state.usedTargets().contains(TreasureMapData.pack(position));
    }

    public static State current() {
        return CURRENT.get();
    }

    public static void clear() {
        // 结束一次探索地图生成，确保线程池复用时不会串联玩家状态。
        CURRENT.remove();
    }

    public record State(ServerPlayer player, LongOpenHashSet usedTargets, int searchRadius) {
    }
}
