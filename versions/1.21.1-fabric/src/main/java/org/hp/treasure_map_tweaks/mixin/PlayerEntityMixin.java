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
    private NbtCompound treasureMapTweaks$persistentData = new NbtCompound();

    // 暴露普通业务类访问玩家持久化数据的稳定接口。
    @Override
    public NbtCompound treasureMapTweaks$getPersistentData() {
        return treasureMapTweaks$persistentData;
    }

    // 从玩家 NBT 读取与 Forge 基线相同的 PlayerPersisted 容器。
    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void treasureMapTweaks$readPersistentData(NbtCompound nbt, CallbackInfo ci) {
        treasureMapTweaks$persistentData = nbt.contains(TreasureMapPlayerData.PERSISTED_NBT_TAG, 10)
                ? nbt.getCompound(TreasureMapPlayerData.PERSISTED_NBT_TAG).copy()
                : new NbtCompound();
    }

    // 将玩家持久化数据写回 PlayerPersisted，保持世界存档契约。
    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void treasureMapTweaks$writePersistentData(NbtCompound nbt, CallbackInfo ci) {
        if (!treasureMapTweaks$persistentData.isEmpty()) {
            nbt.put(TreasureMapPlayerData.PERSISTED_NBT_TAG, treasureMapTweaks$persistentData.copy());
        }
    }
}
