package org.hp.treasure_map_tweaks.mixin;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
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

    @Inject(method = "run", at = @At("HEAD"))
    private void treasureMapTweaks$beginSearch(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> cir) {
        // 只对原版藏宝图标签开启玩家级目标去重搜索上下文。
        if (!Config.enableUniqueTreasureMaps || !StructureTags.ON_TREASURE_MAPS.equals(destination)) {
            return;
        }

        Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        if (entity instanceof ServerPlayer player) {
            TreasureMapSearchContext.begin(
                    player,
                    TreasureMapPlayerData.loadUsedTargets(player),
                    Config.treasureMapSearchRadius
            );
        }
    }

    @Inject(method = "run", at = @At("RETURN"))
    private void treasureMapTweaks$clearSearch(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> cir) {
        // 无论原版是否找到结构，都清理本次线程上下文。
        TreasureMapSearchContext.clear();
    }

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
        // 将原版搜索半径限制为配置值，并在成功后记录实际结构坐标。
        TreasureMapSearchContext.State state = TreasureMapSearchContext.current();
        if (state == null) {
            return level.findNearestMapStructure(destination, origin, searchRadius, skipKnownStructures);
        }

        try {
            BlockPos target = level.findNearestMapStructure(
                    destination,
                    origin,
                    Math.min(searchRadius, state.searchRadius()),
                    skipKnownStructures
            );
            if (target != null) {
                TreasureMapPlayerData.rememberTarget(state.player(), target);
            } else {
                LOGGER.warn(
                        "No unused treasure structure found for player {} within {} search rings",
                        state.player().getGameProfile().getName(),
                        Math.min(searchRadius, state.searchRadius())
                );
            }
            return target;
        } finally {
            TreasureMapSearchContext.clear();
        }
    }
}
