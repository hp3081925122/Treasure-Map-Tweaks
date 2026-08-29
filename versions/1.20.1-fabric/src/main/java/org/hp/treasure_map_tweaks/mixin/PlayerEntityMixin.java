package org.hp.treasure_map_tweaks.mixin;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import org.hp.treasure_map_tweaks.common.TreasureMapPlayerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// 为玩家提供持久化的藏宝地点集合，替代 Forge 专属的 PlayerPersisted 存储入口。
@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin implements TreasureMapPlayerData.Access {
    @Unique
    private final LongOpenHashSet treasureMapTweaks$usedTargets = new LongOpenHashSet();

    // 向普通逻辑暴露当前玩家对象中的去重集合。
    @Override
    public LongOpenHashSet treasureMapTweaks$getUsedTargets() {
        return treasureMapTweaks$usedTargets;
    }

    // 在原版玩家自定义数据读取完成后恢复去重记录。
    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void treasureMapTweaks$readUsedTargets(NbtCompound nbt, CallbackInfo ci) {
        TreasureMapPlayerData.readFromNbt(this, nbt);
    }

    // 在原版玩家自定义数据写入完成后保存去重记录。
    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void treasureMapTweaks$writeUsedTargets(NbtCompound nbt, CallbackInfo ci) {
        TreasureMapPlayerData.writeToNbt(this, nbt);
    }
}
