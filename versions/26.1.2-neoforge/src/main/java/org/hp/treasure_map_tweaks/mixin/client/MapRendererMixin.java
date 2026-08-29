package org.hp.treasure_map_tweaks.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.network.chat.Component;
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
    // 在 26.1.2 的地图渲染状态提取阶段保存地图目标。
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void treasureMapTweaks$extractTarget(
            MapId mapId,
            MapItemSavedData mapData,
            MapRenderState mapRenderState,
            CallbackInfo callbackInfo
    ) {
        ((MapRenderStateAccess) mapRenderState).treasureMapTweaks$setTarget(TreasureMapData.findTarget(mapData));
    }

    // 在原版地图内容提交后绘制半尺寸的白色距离文本和黑色背景。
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
        if (minecraft.player == null) {
            return;
        }

        TreasureMapTarget target = ((MapRenderStateAccess) mapRenderState).treasureMapTweaks$getTarget();
        if (target == null) {
            return;
        }

        long distance = Math.round(Math.hypot(target.x() - minecraft.player.getX(), target.z() - minecraft.player.getZ()));
        Component text = Component.translatable("treasure_map_tweaks.distance", distance);
        Font font = minecraft.font;
        float textWidth = font.width(text);

        poseStack.pushPose();
        poseStack.translate(64.0F - textWidth * 0.25F, 64.0F, -0.03F);
        poseStack.scale(0.5F, 0.5F, -1.0F);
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
