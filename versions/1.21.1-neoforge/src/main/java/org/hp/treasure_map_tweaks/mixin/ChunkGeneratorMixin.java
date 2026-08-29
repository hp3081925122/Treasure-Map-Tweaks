package org.hp.treasure_map_tweaks.mixin;

import com.mojang.datafixers.util.Pair;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import org.hp.treasure_map_tweaks.common.TreasureMapSearchContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ChunkGenerator.class, remap = false)
public abstract class ChunkGeneratorMixin {
    @Inject(
            method = "getStructureGeneratingAt(Ljava/util/Set;Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/world/level/StructureManager;ZLnet/minecraft/world/level/levelgen/structure/placement/StructurePlacement;Lnet/minecraft/world/level/ChunkPos;)Lcom/mojang/datafixers/util/Pair;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void treasureMapTweaks$skipUsedTarget(
            Set<Holder<Structure>> structures,
            LevelReader level,
            StructureManager structureManager,
            boolean skipKnownStructures,
            StructurePlacement placement,
            ChunkPos chunkPos,
            CallbackInfoReturnable<Pair<BlockPos, Holder<Structure>>> cir
    ) {
        if (TreasureMapSearchContext.isExcluded(placement.getLocatePos(chunkPos))) {
            cir.setReturnValue(null);
        }
    }
}
