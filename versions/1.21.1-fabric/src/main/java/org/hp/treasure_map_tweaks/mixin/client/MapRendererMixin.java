package org.hp.treasure_map_tweaks.mixin.client;

import com.mojang.logging.LogUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.MapRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.item.map.MapState;
import net.minecraft.text.Text;
import org.hp.treasure_map_tweaks.Config;
import org.hp.treasure_map_tweaks.common.TreasureMapData;
import org.hp.treasure_map_tweaks.common.TreasureMapTarget;
import org.joml.Matrix4f;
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

    // 在原版地图绘制完成后叠加藏宝地点距离文本。
    @Inject(method = "draw", at = @At("TAIL"))
    private void treasureMapTweaks$renderDistance(
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            MapIdComponent mapId,
            MapState data,
            boolean hidePlayerIcons,
            int light,
            CallbackInfo ci
    ) {
        if (!Config.enableDistanceDisplay) {
            return;
        }

        MinecraftClient minecraft = MinecraftClient.getInstance();
        if (minecraft.player == null || minecraft.world == null || data.dimension != minecraft.world.getRegistryKey()) {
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
                    mapId.id(),
                    target.x(),
                    target.z()
            );
            treasureMapTweaks$loggedDistanceRenderer = true;
        }

        long distance = Math.round(Math.hypot(target.x() - minecraft.player.getX(), target.z() - minecraft.player.getZ()));
        Text text = Text.translatable("treasure_map_tweaks.distance", distance);
        TextRenderer textRenderer = minecraft.textRenderer;
        float textWidth = textRenderer.getWidth(text);

        // 使用纯白色并缩小到原来的一半，同时保持文字在地图中心。
        matrices.push();
        matrices.translate(64.0F - textWidth * 0.25F, 64.0F, -0.03F);
        matrices.scale(0.5F, 0.5F, 1.0F);
        Matrix4f textMatrix = matrices.peek().getPositionMatrix();
        VertexConsumer background = vertexConsumers.getBuffer(RenderLayer.getTextBackground());
        background.vertex(textMatrix, -2.0F, -2.0F, 0.0F).color(0, 0, 0, 192).light(light);
        background.vertex(textMatrix, -2.0F, textRenderer.fontHeight + 1.0F, 0.0F).color(0, 0, 0, 192).light(light);
        background.vertex(textMatrix, textWidth + 2.0F, textRenderer.fontHeight + 1.0F, 0.0F).color(0, 0, 0, 192).light(light);
        background.vertex(textMatrix, textWidth + 2.0F, -2.0F, 0.0F).color(0, 0, 0, 192).light(light);
        textRenderer.draw(
                text,
                0.0F,
                0.0F,
                0xFFFFFFFF,
                false,
                matrices.peek().getPositionMatrix(),
                vertexConsumers,
                TextRenderer.TextLayerType.NORMAL,
                Integer.MIN_VALUE,
                light
        );
        matrices.pop();
    }
}
