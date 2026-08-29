package org.hp.treasure_map_tweaks.mixin;

import com.mojang.logging.LogUtils;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.function.ExplorationMapLootFunction;
import net.minecraft.registry.tag.StructureTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.structure.Structure;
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

@Mixin(ExplorationMapLootFunction.class)
public abstract class ExplorationMapLootFunctionMixin {
    private static final Logger LOGGER = LogUtils.getLogger();

    @Shadow
    @Final
    private TagKey<Structure> destination;

    // 在原版探索地图函数开始时绑定当前玩家的已用藏宝地点。
    @Inject(method = "process", at = @At("HEAD"))
    private void treasureMapTweaks$beginSearch(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> cir) {
        if (!Config.enableUniqueTreasureMaps || !StructureTags.ON_TREASURE_MAPS.equals(destination)) {
            return;
        }

        if (context.hasParameter(LootContextParameters.THIS_ENTITY)) {
            Entity entity = context.get(LootContextParameters.THIS_ENTITY);
            if (entity instanceof ServerPlayerEntity player) {
                TreasureMapSearchContext.begin(
                        player,
                        TreasureMapPlayerData.loadUsedTargets(player),
                        Config.treasureMapSearchRadius
                );
            }
        }
    }

    // 无论探索地图函数是否提前返回，都清理本线程搜索状态。
    @Inject(method = "process", at = @At("RETURN"))
    private void treasureMapTweaks$clearSearch(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> cir) {
        TreasureMapSearchContext.clear();
    }

    // 将结构定位半径限制为配置值，并在成功后记录本玩家使用过的结构坐标。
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
