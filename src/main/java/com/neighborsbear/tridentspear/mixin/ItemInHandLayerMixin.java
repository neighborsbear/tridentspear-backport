package com.neighborsbear.tridentspear.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.vertex.PoseStack;
import com.neighborsbear.tridentspear.SpearHandFlip;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

// 우선순위가 높은 믹스인이 나중에 적용되어 아이템을 그리기 바로 앞에 놓인다.
// 창 모드가 자세를 잡은 다음에 아이템만 돌려야 해서 기본값(1000)보다 높게 둔다
@Mixin(value = ItemInHandLayer.class, priority = 1100)
public abstract class ItemInHandLayerMixin {

    @Inject(
            method = "renderArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"))
    private void tridentspear$flipThrownSpear(LivingEntity entity, ItemStack stack, ItemDisplayContext context,
                                              HumanoidArm arm, PoseStack poseStack, MultiBufferSource buffer,
                                              int packedLight, CallbackInfo ci) {
        SpearHandFlip.apply(entity, arm, poseStack, stack);
    }
}
