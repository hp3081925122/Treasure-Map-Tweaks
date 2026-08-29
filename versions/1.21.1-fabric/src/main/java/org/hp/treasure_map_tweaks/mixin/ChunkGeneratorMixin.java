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

@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorMixin {
    // 跳过当前玩家已经记录的结构候选，让原版搜索继续尝试下一候选。
    @Inject(
            method = "locateStructure(Ljava/util/Set;Lnet/minecraft/world/WorldView;Lnet/minecraft/world/gen/StructureAccessor;ZLnet/minecraft/world/gen/chunk/placement/StructurePlacement;Lnet/minecraft/util/math/ChunkPos;)Lcom/mojang/datafixers/util/Pair;",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void treasureMapTweaks$skipUsedTarget(
            Set<RegistryEntry<Structure>> structures,
            WorldView world,
            StructureAccessor structureAccessor,
            boolean skipReferencedStructures,
            StructurePlacement placement,
            ChunkPos chunkPos,
            CallbackInfoReturnable<Pair<BlockPos, RegistryEntry<Structure>>> cir
    ) {
        if (TreasureMapSearchContext.isExcluded(placement.getLocatePos(chunkPos))) {
            cir.setReturnValue(null);
        }
    }
}
