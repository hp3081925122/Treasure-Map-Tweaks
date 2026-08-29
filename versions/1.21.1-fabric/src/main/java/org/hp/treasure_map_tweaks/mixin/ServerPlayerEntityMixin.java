package org.hp.treasure_map_tweaks.mixin;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import org.hp.treasure_map_tweaks.common.PlayerDataAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerEntityMixin {
    // 在玩家重生替换实体时复制藏宝地点集合，保持同一玩家的去重状态。
    @Inject(method = "copyFrom", at = @At("TAIL"))
    private void treasureMapTweaks$copyPersistentData(ServerPlayerEntity oldPlayer, boolean alive, CallbackInfo ci) {
        PlayerDataAccess oldData = (PlayerDataAccess) oldPlayer;
        PlayerDataAccess newData = (PlayerDataAccess) this;
        NbtCompound data = oldData.treasureMapTweaks$getPersistentData();
        newData.treasureMapTweaks$getPersistentData().copyFrom(data);
    }
}
