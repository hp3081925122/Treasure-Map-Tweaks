package org.hp.treasure_map_tweaks.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.MapRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.hp.treasure_map_tweaks.Config;
import org.hp.treasure_map_tweaks.common.TreasureMapData;
import org.hp.treasure_map_tweaks.common.TreasureMapTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MapRenderer.class)
public abstract class MapRendererMixin {
    @Inject(method = "render", at = @At("TAIL"))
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

        TreasureMapTarget target = TreasureMapData.findTarget(minecraft.player, minecraft.level, mapId.id());
        if (target == null) {
            return;
        }

        long distance = Math.round(Math.hypot(target.x() - minecraft.player.getX(), target.z() - minecraft.player.getZ()));
        Component text = Component.translatable("treasure_map_tweaks.distance", distance);
        Font font = minecraft.font;
        float textWidth = font.width(text);

        // 复用原版地图标签深度偏移与字体内置背景色，避免共面 Z-fighting、双层叠框和被装饰遮挡。
        poseStack.pushPose();
        poseStack.translate(64.0F - textWidth * 0.25F, 64.0F, -0.025F);
        poseStack.scale(0.5F, 0.5F, 1.0F);
        poseStack.translate(0.0F, 0.0F, -0.1F);
        font.drawInBatch(
                text,
                0.0F,
                0.0F,
                0xFFFFFFFF,
                false,
                poseStack.last().pose(),
                bufferSource,
                Font.DisplayMode.NORMAL,
                0xC0000000,
                packedLight
        );
        poseStack.popPose();
    }
}
