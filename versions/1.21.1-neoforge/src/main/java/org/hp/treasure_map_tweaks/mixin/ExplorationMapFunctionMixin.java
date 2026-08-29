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

@Mixin(value = ExplorationMapFunction.class, remap = false)
public abstract class ExplorationMapFunctionMixin {
    private static final Logger LOGGER = LogUtils.getLogger();

    @Shadow(remap = false)
    @Final
    private TagKey<Structure> destination;

    @Inject(method = "run", at = @At("HEAD"), remap = false)
    private void treasureMapTweaks$beginSearch(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> cir) {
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

    @Inject(method = "run", at = @At("RETURN"), remap = false)
    private void treasureMapTweaks$clearSearch(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> cir) {
        TreasureMapSearchContext.clear();
    }

    @Redirect(
            method = "run",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;findNearestMapStructure(Lnet/minecraft/tags/TagKey;Lnet/minecraft/core/BlockPos;IZ)Lnet/minecraft/core/BlockPos;",
                    remap = false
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
