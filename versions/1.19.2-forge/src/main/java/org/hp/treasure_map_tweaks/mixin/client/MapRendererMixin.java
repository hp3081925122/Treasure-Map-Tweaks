package org.hp.treasure_map_tweaks.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import com.mojang.math.Matrix4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.MapRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.hp.treasure_map_tweaks.Config;
import org.hp.treasure_map_tweaks.client.TreasureMapRenderTypes;
import org.hp.treasure_map_tweaks.common.TreasureMapData;
import org.hp.treasure_map_tweaks.common.TreasureMapTarget;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MapRenderer.class)
public abstract class MapRendererMixin {
    private static final Logger LOGGER = LogUtils.getLogger();

    @Unique
    private static boolean treasureMapTweaks$loggedDistanceRenderer;

    @Inject(method = "render", at = @At("TAIL"))
    private void treasureMapTweaks$renderDistance(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int mapId,
            MapItemSavedData data,
            boolean renderOnFrame,
            int packedLight,
            CallbackInfo ci
    ) {
        // 在原版地图绘制完成后叠加藏宝地点距离文本。
        if (!Config.enableDistanceDisplay) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || data.dimension != minecraft.level.dimension()) {
            return;
        }

        TreasureMapTarget target = TreasureMapData.findTarget(minecraft.player, mapId);
        if (target == null) {
            target = TreasureMapData.findTarget(data);
        }
        if (target == null) {
            return;
        }

        if (!treasureMapTweaks$loggedDistanceRenderer && LOGGER.isDebugEnabled()) {
            LOGGER.debug(
                    "Treasure map distance renderer active for map {} with target ({}, {})",
                    mapId,
                    target.x(),
                    target.z()
            );
            treasureMapTweaks$loggedDistanceRenderer = true;
        }

        long distance = Math.round(Math.hypot(target.x() - minecraft.player.getX(), target.z() - minecraft.player.getZ()));
        Component text = Component.translatable("treasure_map_tweaks.distance", distance);
        Font font = minecraft.font;
        float textWidth = font.width(text);

        // 使用白色半尺寸文字和黑色半透明背景，并让文本位于地图中心。
        poseStack.pushPose();
        poseStack.translate(64.0F - textWidth * 0.25F, 64.0F, -0.03F);
        poseStack.scale(0.5F, 0.5F, 1.0F);
        Matrix4f textPose = poseStack.last().pose();
        RenderType backgroundType = TreasureMapRenderTypes.textBackground();
        VertexConsumer background = bufferSource.getBuffer(backgroundType);
        int backgroundColor = 0xC0000000;
        background.vertex(textPose, -2.0F, -2.0F, 0.0F).color(backgroundColor).uv2(packedLight).endVertex();
        background.vertex(textPose, -2.0F, font.lineHeight + 1.0F, 0.0F).color(backgroundColor).uv2(packedLight).endVertex();
        background.vertex(textPose, textWidth + 2.0F, font.lineHeight + 1.0F, 0.0F).color(backgroundColor).uv2(packedLight).endVertex();
        background.vertex(textPose, textWidth + 2.0F, -2.0F, 0.0F).color(backgroundColor).uv2(packedLight).endVertex();
        font.drawInBatch(
                text,
                0.0F,
                0.0F,
                0xFFFFFFFF,
                false,
                poseStack.last().pose(),
                bufferSource,
                false,
                Integer.MIN_VALUE,
                packedLight
        );
        poseStack.popPose();
    }
}
