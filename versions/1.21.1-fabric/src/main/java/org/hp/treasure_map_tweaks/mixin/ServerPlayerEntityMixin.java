package org.hp.treasure_map_tweaks.mixin;

import net.minecraft.server.network.ServerPlayerEntity;
import org.hp.treasure_map_tweaks.common.PlayerDataAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerEntityMixin {
    // 在玩家死亡重生或跨维度返回时复制藏宝地点去重数据。
    @Inject(method = "copyFrom", at = @At("TAIL"))
    private void treasureMapTweaks$copyPersistentData(ServerPlayerEntity oldPlayer, boolean alive, CallbackInfo ci) {
        PlayerDataAccess oldData = (PlayerDataAccess) oldPlayer;
        PlayerDataAccess newData = (PlayerDataAccess) this;
        newData.treasureMapTweaks$getData().copyFrom(oldData.treasureMapTweaks$getData());
    }
}
