package org.hp.treasure_map_tweaks.common;

// 保存藏宝地点的世界坐标，供服务端逻辑和客户端距离显示共同使用。
public record TreasureMapTarget(double x, double z) {
}
