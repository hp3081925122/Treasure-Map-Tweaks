package org.hp.treasure_map_tweaks.mixin;

import com.mojang.logging.LogUtils;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.context.LootContext;
import net.minecraft.registry.tag.StructureTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.loot.function.ExplorationMapLootFunction;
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

// 在原版探索地图定位结构时为每个玩家排除已经使用过的目标。
@Mixin(ExplorationMapLootFunction.class)
public abstract class ExplorationMapLootFunctionMixin {
    private static final Logger LOGGER = LogUtils.getLogger();

    @Shadow
    @Final
    private TagKey<Structure> destination;

    // 在原版 process 开始时建立本次玩家级结构搜索上下文。
    @Inject(method = "process", at = @At("HEAD"))
    private void treasureMapTweaks$beginSearch(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> cir) {
        if (!Config.enableUniqueTreasureMaps
                || !StructureTags.ON_TREASURE_MAPS.equals(destination)
                || !context.hasParameter(net.minecraft.loot.context.LootContextParameters.THIS_ENTITY)) {
            return;
        }

        Entity entity = context.get(net.minecraft.loot.context.LootContextParameters.THIS_ENTITY);
        if (entity instanceof ServerPlayerEntity player) {
            TreasureMapSearchContext.begin(
                    player,
                    TreasureMapPlayerData.loadUsedTargets(player),
                    Config.treasureMapSearchRadius
            );
        }
    }

    // 无论探索地图是否找到目标，都清理本次线程局部搜索状态。
    @Inject(method = "process", at = @At("RETURN"))
    private void treasureMapTweaks$clearSearch(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> cir) {
        TreasureMapSearchContext.clear();
    }

    // 将原版 ServerWorld.locateStructure 调用重定向到受玩家记录约束的搜索半径。
    @Redirect(
            method = "process",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/world/ServerWorld;locateStructure(Lnet/minecraft/registry/tag/TagKey;Lnet/minecraft/util/math/BlockPos;IZ)Lnet/minecraft/util/math/BlockPos;"
            )
    )
    private BlockPos treasureMapTweaks$findUniqueTarget(
            ServerWorld world,
            TagKey<Structure> destination,
            BlockPos origin,
            int searchRadius,
            boolean skipExistingChunks
    ) {
        TreasureMapSearchContext.State state = TreasureMapSearchContext.current();
        if (state == null) {
            return world.locateStructure(destination, origin, searchRadius, skipExistingChunks);
        }

        try {
            int effectiveRadius = Math.min(searchRadius, state.searchRadius());
            BlockPos target = world.locateStructure(destination, origin, effectiveRadius, skipExistingChunks);
            if (target != null) {
                TreasureMapPlayerData.rememberTarget(state.player(), target);
            } else {
                LOGGER.warn(
                        "No unused treasure structure found for player {} within {} search rings",
                        state.player().getGameProfile().getName(),
                        effectiveRadius
                );
            }
            return target;
        } finally {
            TreasureMapSearchContext.clear();
        }
    }
}
