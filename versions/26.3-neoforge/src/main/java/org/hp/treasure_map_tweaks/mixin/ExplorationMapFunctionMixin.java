package org.hp.treasure_map_tweaks.mixin;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.ExplorationMapFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.hp.treasure_map_tweaks.Config;
import org.hp.treasure_map_tweaks.common.TreasureMapPlayerData;
import org.hp.treasure_map_tweaks.common.TreasureMapSearchContext;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ExplorationMapFunction.class)
public abstract class ExplorationMapFunctionMixin {
    private static final Logger LOGGER = LogUtils.getLogger();

    @Shadow
    @Final
    private HolderSet<Structure> destination;

    // 匹配原版 #minecraft:on_treasure_maps 标签集合，或直接引用藏宝图标签内结构的集合。
    @Unique
    private boolean treasureMapTweaks$isTreasureMapDestination() {
        if (this.destination.unwrapKey().map(StructureTags.ON_TREASURE_MAPS::equals).orElse(false)) {
            return true;
        }
        return this.destination.stream().anyMatch(holder -> holder.is(StructureTags.ON_TREASURE_MAPS));
    }

    // 在 26.3 原版探索地图开始查找目标时压入当前玩家的去重栈帧。
    @Inject(method = "run", at = @At("HEAD"))
    private void treasureMapTweaks$beginSearch(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> callbackInfo) {
        if (!Config.enableUniqueTreasureMaps
                || !treasureMapTweaks$isTreasureMapDestination()
                || stack.isEmpty()
                || context.getOptional(LootContextParams.ORIGIN) == null) {
            TreasureMapSearchContext.pushNoop();
            return;
        }

        Entity entity = context.getOptional(LootContextParams.THIS_ENTITY);
        if (entity instanceof ServerPlayer player) {
            TreasureMapSearchContext.push(
                    player,
                    TreasureMapPlayerData.loadUsedTargets(player, context.getLevel().dimension()),
                    Config.treasureMapSearchRadius
            );
        } else {
            TreasureMapSearchContext.pushNoop();
        }
    }

    // 无论原版地图函数是否找到目标，都弹出本次搜索栈帧。
    @Inject(method = "run", at = @At("RETURN"))
    private void treasureMapTweaks$clearSearch(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> callbackInfo) {
        TreasureMapSearchContext.pop();
    }

    // 使用配置项指定的最大搜索环数，并按维度记录最终找到的玩家级唯一目标。
    @Redirect(
            method = "run",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;findNearestMapStructure(Lnet/minecraft/core/HolderSet;Lnet/minecraft/core/BlockPos;IZ)Lnet/minecraft/core/BlockPos;"
            )
    )
    private BlockPos treasureMapTweaks$findUniqueTarget(
            ServerLevel level,
            HolderSet<Structure> destination,
            BlockPos origin,
            int searchRadius,
            boolean skipKnownStructures
    ) {
        TreasureMapSearchContext.State state = TreasureMapSearchContext.current();
        if (state == null) {
            return level.findNearestMapStructure(destination, origin, searchRadius, skipKnownStructures);
        }

        try {
            int effectiveRadius = state.searchRadius();
            BlockPos target = level.findNearestMapStructure(destination, origin, effectiveRadius, skipKnownStructures);
            if (target != null) {
                TreasureMapPlayerData.rememberTarget(state.player(), level.dimension(), target);
            } else {
                LOGGER.warn(
                        "No unused treasure structure found for player {} within {} search rings",
                        state.player().getGameProfile().name(),
                        effectiveRadius
                );
            }
            return target;
        } catch (Throwable throwable) {
            TreasureMapSearchContext.popIfTop(state);
            throw throwable;
        } finally {
            state.deactivate();
        }
    }
}
