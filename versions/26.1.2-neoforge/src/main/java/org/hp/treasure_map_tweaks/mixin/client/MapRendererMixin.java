package org.hp.treasure_map_tweaks.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.hp.treasure_map_tweaks.Config;
import org.hp.treasure_map_tweaks.client.MapRenderStateAccess;
import org.hp.treasure_map_tweaks.common.TreasureMapData;
import org.hp.treasure_map_tweaks.common.TreasureMapTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MapRenderer.class)
public abstract class MapRendererMixin {
    // 在 26.1.2 地图渲染状态提取阶段同步记录地图维度，并优先取物品组件中的精确藏宝坐标。
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void treasureMapTweaks$extractTarget(
            MapId mapId,
            MapItemSavedData mapData,
            MapRenderState mapRenderState,
            CallbackInfo callbackInfo
    ) {
        MapRenderStateAccess access = (MapRenderStateAccess) mapRenderState;
        access.treasureMapTweaks$setDimension(mapData.dimension);

        TreasureMapTarget target = null;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            target = TreasureMapData.findTarget(minecraft.player, minecraft.level, mapId);
        }
        access.treasureMapTweaks$setTarget(target);
    }

    // 在原版地图内容提交后绘制半尺寸白色距离文本和黑色背景，并对齐原版 Z 深度偏移。
    @Inject(method = "render", at = @At("TAIL"))
    private void treasureMapTweaks$renderDistance(
            MapRenderState mapRenderState,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            boolean showOnlyFrame,
            int packedLight,
            CallbackInfo callbackInfo
    ) {
        if (!Config.enableDistanceDisplay) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        MapRenderStateAccess access = (MapRenderStateAccess) mapRenderState;
        ResourceKey<Level> mapDimension = access.treasureMapTweaks$getDimension();
        if (minecraft.player == null || minecraft.level == null || !Objects.equals(mapDimension, minecraft.level.dimension())) {
            return;
        }

        TreasureMapTarget target = access.treasureMapTweaks$getTarget();
        if (target == null) {
            return;
        }

        long distance = Math.round(Math.hypot(target.x() - minecraft.player.getX(), target.z() - minecraft.player.getZ()));
        Component text = Component.translatable("treasure_map_tweaks.distance", distance);
        Font font = minecraft.font;
        float textWidth = font.width(text);

        // 与 26.1.2 原版 MapRenderer 绘制标签一致：翻转 Z 后再偏移 +0.1F，使背景与文字均位于所有地图装饰前方。
        poseStack.pushPose();
        poseStack.translate(64.0F - textWidth * 0.25F, 64.0F, -0.025F);
        poseStack.scale(0.5F, 0.5F, -1.0F);
        poseStack.translate(0.0F, 0.0F, 0.1F);
        submitNodeCollector.order(1).submitText(
                poseStack,
                0.0F,
                0.0F,
                text.getVisualOrderText(),
                false,
                Font.DisplayMode.NORMAL,
                packedLight,
                0xFFFFFFFF,
                0xC0000000,
                0
        );
        poseStack.popPose();
    }
}
