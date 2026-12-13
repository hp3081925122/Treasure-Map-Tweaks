package org.hp.treasure_map_tweaks.mixin.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.MapRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.item.map.MapState;
import net.minecraft.text.Text;
import org.hp.treasure_map_tweaks.Config;
import org.hp.treasure_map_tweaks.common.TreasureMapData;
import org.hp.treasure_map_tweaks.common.TreasureMapTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MapRenderer.class)
public abstract class MapRendererMixin {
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

        TreasureMapTarget target = TreasureMapData.findTarget(minecraft.player, minecraft.world, mapId);
        if (target == null) {
            return;
        }

        long distance = Math.round(Math.hypot(target.x() - minecraft.player.getX(), target.z() - minecraft.player.getZ()));
        Text text = Text.translatable("treasure_map_tweaks.distance", distance);
        TextRenderer textRenderer = minecraft.textRenderer;
        float textWidth = textRenderer.getWidth(text);

        // 复用原版地图标签深度偏移与字体内置背景色，避免共面 Z-fighting、双层叠框和被装饰遮挡。
        matrices.push();
        matrices.translate(64.0F - textWidth * 0.25F, 64.0F, -0.025F);
        matrices.scale(0.5F, 0.5F, 1.0F);
        matrices.translate(0.0F, 0.0F, -0.1F);
        textRenderer.draw(
                text,
                0.0F,
                0.0F,
                0xFFFFFFFF,
                false,
                matrices.peek().getPositionMatrix(),
                vertexConsumers,
                TextRenderer.TextLayerType.NORMAL,
                0xC0000000,
                light
        );
        matrices.pop();
    }
}
