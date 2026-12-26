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

// 창 모드가 아이템을 움직이기 전의 위치를 기억해 둔다.
// 창 모드는 이 이동(translate) 바로 뒤(VanillaBackport)나 아이템을 그리기 직전(Backported Spears)에 움직인다.
// 같은 자리(명령 바로 뒤)에는 나중에 적용된 믹스인이 앞에 놓이므로, 우선순위를 기본값(1000)보다 높게 둔다
@Mixin(value = ItemInHandLayer.class, priority = 1500)
public abstract class ItemInHandLayerSaveMixin {

    @Inject(
            method = "renderArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V",
                    shift = At.Shift.AFTER))
    private void tridentspear$savePose(LivingEntity entity, ItemStack stack, ItemDisplayContext context,
                                       HumanoidArm arm, PoseStack poseStack, MultiBufferSource buffer,
                                       int packedLight, CallbackInfo ci) {
        SpearHandFlip.save(poseStack);
    }
}
