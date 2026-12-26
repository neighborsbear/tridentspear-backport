package com.neighborsbear.tridentspear;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

// 던져진 창을 "손에 든 모델"로, 날아가는 방향에 맞춰 그린다
public class ThrownSpearRenderer extends EntityRenderer<ThrownSpear> {

    // 보정값: 회전X 회전Y 회전Z 이동X 이동Y 이동Z (회전은 도, 이동은 블록)
    // 손에 든 모델의 기울기를 날아가는 방향에 맞추고, 박히는 깊이를 삼지창과 비슷하게 맞춘다
    private static final float[] SPEAR_VALUES = {180.0F, 90.0F, 0.0F, 0.0F, -0.75F, 0.0F};
    // 삼지창 계열은 손 모델의 방향이 달라서 값이 다르다
    private static final float[] TRIDENT_VALUES = {180.0F, -60.0F, 0.0F, 0.0F, -0.5F, 0.0F};

    private final ItemRenderer itemRenderer;

    public ThrownSpearRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(ThrownSpear entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        ItemStack stack = entity.getItem();
        float[] v = ThrowRules.isTrident(stack) ? TRIDENT_VALUES : SPEAR_VALUES;

        poseStack.pushPose();
        // 날아가는 방향으로 눕힌다 (삼지창 렌더러와 같은 기본 회전)
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTick, entity.yRotO, entity.getYRot()) - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTick, entity.xRotO, entity.getXRot()) + 90.0F));
        // 손에 든 모델의 자세를 보정한다
        poseStack.mulPose(Axis.XP.rotationDegrees(v[0]));
        poseStack.mulPose(Axis.YP.rotationDegrees(v[1]));
        poseStack.mulPose(Axis.ZP.rotationDegrees(v[2]));
        poseStack.translate(v[3], v[4], v[5]);

        // 아이콘 모델(GROUND) 대신 손에 드는 모델을 고른다. 전용 모델이 없는 아이템은 자동 입체 모델이 된다
        this.itemRenderer.renderStatic(stack, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, packedLight,
                OverlayTexture.NO_OVERLAY, poseStack, buffer, entity.level(), entity.getId());
        poseStack.popPose();

        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(ThrownSpear entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
