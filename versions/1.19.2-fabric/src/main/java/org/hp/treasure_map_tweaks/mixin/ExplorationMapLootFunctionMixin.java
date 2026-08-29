package org.hp.treasure_map_tweaks.mixin;

import com.mojang.logging.LogUtils;
import net.minecraft.item.ItemStack;
import net.minecraft.item.map.MapIcon;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.function.ExplorationMapLootFunction;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.tag.StructureTags;
import net.minecraft.tag.TagKey;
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

    // 进入原版探索地图结构搜索前绑定玩家级去重状态。
    @Inject(method = "process", at = @At("HEAD"))
    private void treasureMapTweaks$beginSearch(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> cir) {
        if (!Config.enableUniqueTreasureMaps || !StructureTags.ON_TREASURE_MAPS.equals(destination)) {
            return;
        }

        if (context.get(LootContextParameters.THIS_ENTITY) instanceof ServerPlayerEntity player) {
            TreasureMapSearchContext.begin(
                    player,
                    TreasureMapPlayerData.loadUsedTargets(player),
                    Config.treasureMapSearchRadius
            );
        }
    }

    // 无论原版结构搜索是否成功，都清理当前线程的去重状态。
    @Inject(method = "process", at = @At("RETURN"))
    private void treasureMapTweaks$clearSearch(ItemStack stack, LootContext context, CallbackInfoReturnable<ItemStack> cir) {
        TreasureMapSearchContext.clear();
    }

    // 将原版结构搜索半径限制为配置值，并在返回目标后记录玩家已使用地点。
    @Redirect(
            method = "process",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/world/ServerWorld;locateStructure(Lnet/minecraft/tag/TagKey;Lnet/minecraft/util/math/BlockPos;IZ)Lnet/minecraft/util/math/BlockPos;"
            )
    )
    private BlockPos treasureMapTweaks$findUniqueTarget(
            ServerWorld level,
            TagKey<Structure> destination,
            BlockPos origin,
            int searchRadius,
            boolean skipExistingChunks
    ) {
        TreasureMapSearchContext.State state = TreasureMapSearchContext.current();
        if (state == null) {
            return level.locateStructure(destination, origin, searchRadius, skipExistingChunks);
        }

        try {
            BlockPos target = level.locateStructure(
                    destination,
                    origin,
                    Math.min(searchRadius, state.searchRadius()),
                    skipExistingChunks
            );
            if (target != null) {
                TreasureMapPlayerData.rememberTarget(state.player(), target);
            } else {
                LOGGER.warn(
                        "No unused treasure structure found for player {} within {} search rings",
                        state.player().getName().getString(),
                        Math.min(searchRadius, state.searchRadius())
                );
            }
            return target;
        } finally {
            TreasureMapSearchContext.clear();
        }
    }
}
