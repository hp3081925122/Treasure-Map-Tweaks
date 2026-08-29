package org.hp.treasure_map_tweaks.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.MapRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.saveddata.maps.MapId;
import org.joml.Matrix4f;
import org.hp.treasure_map_tweaks.Config;
import org.hp.treasure_map_tweaks.common.TreasureMapData;
import org.hp.treasure_map_tweaks.common.TreasureMapTarget;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MapRenderer.class, remap = false)
public abstract class MapRendererMixin {
    private static final Logger LOGGER = LogUtils.getLogger();

    // 仅首次命中目标时记录一次，避免每帧刷屏。
    @Unique
    private static boolean treasureMapTweaks$loggedDistanceRenderer;

    @Inject(method = "render", at = @At("TAIL"), remap = false)
    private void treasureMapTweaks$renderDistance(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            MapId mapId,
            MapItemSavedData data,
            boolean renderOnFrame,
            int packedLight,
            CallbackInfo ci
    ) {
        if (!Config.enableDistanceDisplay) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || data.dimension != minecraft.level.dimension()) {
            return;
        }

        TreasureMapTarget target = TreasureMapData.findTarget(minecraft.player, mapId.id());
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

        // 使用纯白色并缩小到原来的一半，同时保持文字在地图中心。
        poseStack.pushPose();
        poseStack.translate(64.0F - textWidth * 0.25F, 64.0F, -0.03F);
        poseStack.scale(0.5F, 0.5F, 1.0F);
        Matrix4f textPose = poseStack.last().pose();
        VertexConsumer background = bufferSource.getBuffer(RenderType.textBackground());
        int backgroundColor = 0xC0000000;
        background.addVertex(textPose, -2.0F, -2.0F, 0.0F).setColor(backgroundColor).setLight(packedLight);
        background.addVertex(textPose, -2.0F, font.lineHeight + 1.0F, 0.0F).setColor(backgroundColor).setLight(packedLight);
        background.addVertex(textPose, textWidth + 2.0F, font.lineHeight + 1.0F, 0.0F).setColor(backgroundColor).setLight(packedLight);
        background.addVertex(textPose, textWidth + 2.0F, -2.0F, 0.0F).setColor(backgroundColor).setLight(packedLight);
        font.drawInBatch(
                text,
                0.0F,
                0.0F,
                0xFFFFFFFF,
                false,
                poseStack.last().pose(),
                bufferSource,
                Font.DisplayMode.NORMAL,
                Integer.MIN_VALUE,
                packedLight
        );
        poseStack.popPose();
    }
}
