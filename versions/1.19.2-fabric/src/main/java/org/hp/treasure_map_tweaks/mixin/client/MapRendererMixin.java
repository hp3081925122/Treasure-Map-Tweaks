package org.hp.treasure_map_tweaks.mixin.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.MapRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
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
    // 在原版地图绘制完成后叠加半尺寸的距离标签和字体内置半透明背景。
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

        TreasureMapTarget target = TreasureMapData.findTarget(minecraft.player, minecraft.world, mapId);
        if (target == null) {
            return;
        }

        long distance = Math.round(Math.hypot(target.x() - minecraft.player.getX(), target.z() - minecraft.player.getZ()));
        Text text = Text.translatable("treasure_map_tweaks.distance", distance);
        TextRenderer font = minecraft.textRenderer;
        float textWidth = font.getWidth(text);

        // 复用原版地图标签深度偏移与字体内置背景色，不依赖方块纹理，避免资源包污染和双层叠框。
        poseStack.push();
        poseStack.translate(64.0F - textWidth * 0.25F, 64.0F, -0.025F);
        poseStack.scale(0.5F, 0.5F, 1.0F);
        poseStack.translate(0.0F, 0.0F, -0.1F);
        font.draw(
                text,
                0.0F,
                0.0F,
                0xFFFFFFFF,
                false,
                poseStack.peek().getPositionMatrix(),
                bufferSource,
                false,
                0xC0000000,
                packedLight
        );
        poseStack.pop();
    }
}
