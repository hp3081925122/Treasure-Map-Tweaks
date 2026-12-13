package org.hp.treasure_map_tweaks.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import org.hp.treasure_map_tweaks.common.PlayerDataAccess;
import org.hp.treasure_map_tweaks.common.TreasureMapPlayerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// 为玩家实体保存持久化的藏宝地点记录。
@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin implements PlayerDataAccess {
    @Unique
    private NbtCompound treasureMapTweaks$data = new NbtCompound();

    @Override
    public NbtCompound treasureMapTweaks$getData() {
        return treasureMapTweaks$data;
    }

    // 在原版玩家自定义数据读取完成后恢复去重记录。
    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void treasureMapTweaks$readUsedTargets(NbtCompound nbt, CallbackInfo ci) {
        treasureMapTweaks$data = TreasureMapPlayerData.readFromPlayerNbt(nbt);
    }

    // 在原版玩家自定义数据写入完成后保存去重记录。
    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void treasureMapTweaks$writeUsedTargets(NbtCompound nbt, CallbackInfo ci) {
        TreasureMapPlayerData.writeToPlayerNbt(treasureMapTweaks$data, nbt);
    }
}
