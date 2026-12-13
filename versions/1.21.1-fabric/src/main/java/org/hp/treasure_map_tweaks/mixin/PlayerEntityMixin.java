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

    // 读取玩家持久化数据，并兼容迁移历史版本的旧键。
    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void treasureMapTweaks$readPersistentData(NbtCompound nbt, CallbackInfo ci) {
        treasureMapTweaks$data = TreasureMapPlayerData.readFromPlayerNbt(nbt);
    }

    // 仅写回模组专属键，避免覆盖其他模组的数据。
    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void treasureMapTweaks$writePersistentData(NbtCompound nbt, CallbackInfo ci) {
        TreasureMapPlayerData.writeToPlayerNbt(treasureMapTweaks$data, nbt);
    }
}
