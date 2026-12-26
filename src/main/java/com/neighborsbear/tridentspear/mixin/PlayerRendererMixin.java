package com.neighborsbear.tridentspear.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.neighborsbear.tridentspear.ThrowPoseState;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.InteractionHand;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {

    // 던지기 차징 중인 손의 팔은 삼지창을 던질 때처럼 머리 위로 든다
    @Inject(method = "getArmPose", at = @At("HEAD"), cancellable = true)
    private static void tridentspear$throwPose(AbstractClientPlayer player, InteractionHand hand,
                                               CallbackInfoReturnable<HumanoidModel.ArmPose> cir) {
        ThrowPoseState.Entry entry = ThrowPoseState.get(player.getId());
        if (entry != null && entry.hand() == hand && !player.getItemInHand(hand).isEmpty()) {
            cir.setReturnValue(HumanoidModel.ArmPose.THROW_SPEAR);
        }
    }
}
