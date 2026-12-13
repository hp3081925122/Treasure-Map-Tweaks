package org.hp.treasure_map_tweaks.mixin;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ExplorationMapFunction.class)
public abstract class ExplorationMapFunctionMixin {
    private static final Logger LOGGER = LogUtils.getLogger();

    @Shadow
    @Final
    private TagKey<Structure> destination;

    // 在原版探索地图开始查找目标时压入当前玩家的去重栈帧。
    @Inject(method = "run", at = @At("HEAD"))
    private void treasureMapTweaks$beginSearch(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> callbackInfo) {
        if (!Config.enableUniqueTreasureMaps
                || !StructureTags.ON_TREASURE_MAPS.equals(destination)
                || !stack.is(Items.MAP)
                || context.getOptionalParameter(LootContextParams.ORIGIN) == null) {
            TreasureMapSearchContext.pushNoop();
            return;
        }

        Entity entity = context.getOptionalParameter(LootContextParams.THIS_ENTITY);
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
                    target = "Lnet/minecraft/server/level/ServerLevel;findNearestMapStructure(Lnet/minecraft/tags/TagKey;Lnet/minecraft/core/BlockPos;IZ)Lnet/minecraft/core/BlockPos;"
            )
    )
    private BlockPos treasureMapTweaks$findUniqueTarget(
            ServerLevel level,
            TagKey<Structure> destination,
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
