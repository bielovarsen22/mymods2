package ua.epicmeteor.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import ua.epicmeteor.MeteorEntity;

/** Version 1: a big spinning obsidian block. */
public class MeteorRenderer extends EntityRenderer<MeteorEntity> {
    public MeteorRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(MeteorEntity meteor, float yaw, float partialTick, PoseStack pose,
            MultiBufferSource buffers, int light) {
        float age = meteor.tickCount + partialTick - MeteorEntity.APPEAR_TICK;

        if (age <= 0.0F) {
            return;
        }

        float scale = MeteorEntity.SIZE * Mth.clamp(age / 10.0F, 0.0F, 1.0F);

        pose.pushPose();
        pose.translate(0.0D, MeteorEntity.SIZE / 2.0D, 0.0D);
        pose.mulPose(Axis.YP.rotationDegrees(age * 6.0F));
        pose.mulPose(Axis.XP.rotationDegrees(age * 4.0F));
        pose.scale(scale, scale, scale);
        pose.translate(-0.5D, -0.5D, -0.5D);
        net.minecraft.client.Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                Blocks.OBSIDIAN.defaultBlockState(), pose, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    @SuppressWarnings("deprecation")
    @Override
    public ResourceLocation getTextureLocation(MeteorEntity meteor) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
