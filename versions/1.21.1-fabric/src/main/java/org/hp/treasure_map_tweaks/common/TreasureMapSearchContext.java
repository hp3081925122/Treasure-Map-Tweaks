package org.hp.treasure_map_tweaks.common;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

public final class TreasureMapSearchContext {
    private static final State NOOP = new State(null, null, 0, false);
    private static final ThreadLocal<Deque<State>> STACK = new ThreadLocal<>();

    private TreasureMapSearchContext() {
    }

    public static State push(ServerPlayerEntity player, LongOpenHashSet usedTargets, int searchRadius) {
        State state = new State(player, usedTargets, searchRadius, true);
        pushFrame(state);
        return state;
    }

    public static void pushNoop() {
        pushFrame(NOOP);
    }

    private static void pushFrame(State state) {
        Deque<State> deque = STACK.get();
        if (deque == null) {
            deque = new ArrayDeque<>();
            STACK.set(deque);
        }
        deque.push(state);
    }

    public static boolean isExcluded(BlockPos position) {
        State state = current();
        return state != null && state.usedTargets().contains(TreasureMapData.pack(position));
    }

    @Nullable
    public static State current() {
        Deque<State> deque = STACK.get();
        if (deque == null || deque.isEmpty()) {
            return null;
        }
        State state = deque.peek();
        return state != null && state.isActive() ? state : null;
    }

    public static void pop() {
        Deque<State> deque = STACK.get();
        if (deque == null || deque.isEmpty()) {
            return;
        }
        deque.pop();
        if (deque.isEmpty()) {
            STACK.remove();
        }
    }

    public static void popIfTop(State expected) {
        Deque<State> deque = STACK.get();
        if (deque == null || deque.isEmpty()) {
            return;
        }
        if (deque.peek() == expected) {
            deque.pop();
        }
        if (deque.isEmpty()) {
            STACK.remove();
        }
    }

    public static final class State {
        private final ServerPlayerEntity player;
        private final LongOpenHashSet usedTargets;
        private final int searchRadius;
        private boolean active;

        private State(ServerPlayerEntity player, LongOpenHashSet usedTargets, int searchRadius, boolean active) {
            this.player = player;
            this.usedTargets = usedTargets;
            this.searchRadius = searchRadius;
            this.active = active;
        }

        public ServerPlayerEntity player() {
            return player;
        }

        public LongOpenHashSet usedTargets() {
            return usedTargets;
        }

        public int searchRadius() {
            return searchRadius;
        }

        public boolean isActive() {
            return active;
        }

        public void deactivate() {
            this.active = false;
        }
    }
}
