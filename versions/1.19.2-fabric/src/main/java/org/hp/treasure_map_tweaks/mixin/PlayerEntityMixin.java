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

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin implements PlayerDataAccess {
    @Unique
    private NbtCompound treasureMapTweaks$data = new NbtCompound();

    @Override
    public NbtCompound treasureMapTweaks$getData() {
        return treasureMapTweaks$data;
    }

    // 在玩家加载自定义数据时恢复藏宝地点去重记录。
    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void treasureMapTweaks$readData(NbtCompound nbt, CallbackInfo ci) {
        treasureMapTweaks$data = TreasureMapPlayerData.readFromPlayerNbt(nbt);
    }

    // 在玩家保存自定义数据时写回藏宝地点去重记录。
    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void treasureMapTweaks$writeData(NbtCompound nbt, CallbackInfo ci) {
        TreasureMapPlayerData.writeToPlayerNbt(treasureMapTweaks$data, nbt);
    }
}
