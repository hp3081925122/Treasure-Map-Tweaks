package org.hp.treasure_map_tweaks.mixin;

import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.placement.StructurePlacement;
import net.minecraft.world.gen.structure.Structure;
import org.hp.treasure_map_tweaks.common.TreasureMapSearchContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// 在原版随机扩散结构候选点阶段排除玩家已经使用过的藏宝地点。
@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorMixin {
    // 只拦截 1.20.1 Yarn 中负责检查单个结构定位点的私有静态方法。
    @Inject(
            method = "locateStructure(Ljava/util/Set;Lnet/minecraft/world/WorldView;Lnet/minecraft/world/gen/StructureAccessor;ZLnet/minecraft/world/gen/chunk/placement/StructurePlacement;Lnet/minecraft/util/math/ChunkPos;)Lcom/mojang/datafixers/util/Pair;",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void treasureMapTweaks$skipUsedTarget(
            Set<RegistryEntry<Structure>> structures,
            WorldView world,
            StructureAccessor structureAccessor,
            boolean skipExistingChunks,
            StructurePlacement placement,
            ChunkPos chunkPos,
            CallbackInfoReturnable<Pair<BlockPos, RegistryEntry<Structure>>> cir
    ) {
        if (TreasureMapSearchContext.isExcluded(placement.getLocatePos(chunkPos))) {
            cir.setReturnValue(null);
        }
    }
}
