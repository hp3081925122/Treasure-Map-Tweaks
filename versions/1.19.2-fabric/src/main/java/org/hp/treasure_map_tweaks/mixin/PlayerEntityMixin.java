package org.hp.treasure_map_tweaks.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import org.hp.treasure_map_tweaks.common.TreasureMapPlayerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {
    // 在 Fabric 玩家加载完成后恢复藏宝地点去重数据。
    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void treasureMapTweaks$readData(NbtCompound nbt, CallbackInfo ci) {
        TreasureMapPlayerData.read((PlayerEntity) (Object) this, nbt);
    }

    // 在 Fabric 玩家保存自定义数据时写入与 Forge 基线一致的 NBT 契约。
    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void treasureMapTweaks$writeData(NbtCompound nbt, CallbackInfo ci) {
        TreasureMapPlayerData.write((PlayerEntity) (Object) this, nbt);
    }
}
