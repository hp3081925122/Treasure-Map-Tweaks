package org.hp.treasure_map_tweaks.common;

import net.minecraft.nbt.NbtCompound;

// 向普通业务类暴露挂在玩家实体上的模组持久化 NBT 容器。
public interface PlayerDataAccess {
    NbtCompound treasureMapTweaks$getData();
}
