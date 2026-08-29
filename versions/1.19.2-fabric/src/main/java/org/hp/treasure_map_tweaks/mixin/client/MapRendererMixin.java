package org.hp.treasure_map_tweaks.mixin.client;

import com.mojang.logging.LogUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.MapRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.map.MapState;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Matrix4f;
import org.hp.treasure_map_tweaks.Config;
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
    private static final RenderLayer BACKGROUND_RENDER_LAYER = RenderLayer.getText(
            new Identifier("minecraft", "textures/block/white_concrete.png")
    );

    @Unique
    private static boolean treasureMapTweaks$loggedDistanceRenderer;

    // 在原版地图绘制完成后叠加半尺寸的距离标签和黑色背景。
    @Inject(method = "draw", at = @At("TAIL"))
    private void treasureMapTweaks$renderDistance(
            MatrixStack poseStack,
            VertexConsumerProvider bufferSource,
            int mapId,
            MapState data,
            boolean renderOnFrame,
            int packedLight,
            CallbackInfo ci
    ) {
        if (!Config.enableDistanceDisplay) {
            return;
        }

        MinecraftClient minecraft = MinecraftClient.getInstance();
        if (minecraft.player == null || minecraft.world == null || !data.dimension.equals(minecraft.world.getRegistryKey())) {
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
        Text text = Text.translatable("treasure_map_tweaks.distance", distance);
        TextRenderer font = minecraft.textRenderer;
        float textWidth = font.getWidth(text);

        // 使用纯白色并缩小到原来的一半，同时保持文字在地图中心。
        poseStack.push();
        poseStack.translate(64.0F - textWidth * 0.25F, 64.0F, -0.03F);
        poseStack.scale(0.5F, 0.5F, 1.0F);
        Matrix4f textPose = poseStack.peek().getPositionMatrix();
        VertexConsumer background = bufferSource.getBuffer(BACKGROUND_RENDER_LAYER);
        background.vertex(textPose, -2.0F, -2.0F, 0.0F).color(0, 0, 0, 192).texture(0.0F, 0.0F).light(packedLight).next();
        background.vertex(textPose, -2.0F, font.fontHeight + 1.0F, 0.0F).color(0, 0, 0, 192).texture(0.0F, 1.0F).light(packedLight).next();
        background.vertex(textPose, textWidth + 2.0F, font.fontHeight + 1.0F, 0.0F).color(0, 0, 0, 192).texture(1.0F, 1.0F).light(packedLight).next();
        background.vertex(textPose, textWidth + 2.0F, -2.0F, 0.0F).color(0, 0, 0, 192).texture(1.0F, 0.0F).light(packedLight).next();
        font.draw(
                text,
                0.0F,
                0.0F,
                0xFFFFFFFF,
                false,
                poseStack.peek().getPositionMatrix(),
                bufferSource,
                false,
                Integer.MIN_VALUE,
                packedLight
        );
        poseStack.pop();
    }
}
