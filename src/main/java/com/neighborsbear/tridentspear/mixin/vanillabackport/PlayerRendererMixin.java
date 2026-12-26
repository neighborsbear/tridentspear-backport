package com.neighborsbear.tridentspear.mixin.vanillabackport;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.blackgear.vanillabackport.common.api.extensions.entity.arms.ArmPoses;
import com.neighborsbear.tridentspear.ThrowPoseState;
import com.neighborsbear.tridentspear.ThrowRules;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

// VanillaBackport는 창을 들고 있으면 무조건 창 자세로 바꾼다. 그 뒤에 실행되도록 우선순위를 기본값(1000)보다 높게 둔다
@Mixin(value = PlayerRenderer.class, priority = 1500)
public abstract class PlayerRendererMixin {

    @Inject(method = "getArmPose", at = @At("RETURN"), cancellable = true)
    private static void tridentspear$armPose(AbstractClientPlayer player, InteractionHand hand,
                                             CallbackInfoReturnable<HumanoidModel.ArmPose> cir) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty()) {
            return;
        }
        ThrowPoseState.Entry entry = ThrowPoseState.get(player.getId());
        if (entry != null && entry.hand() == hand) {
            // 던지기 차징 중: 삼지창 던지기 자세
            cir.setReturnValue(HumanoidModel.ArmPose.THROW_SPEAR);
        } else if (ThrowRules.isTrident(stack) && player.isUsingItem() && player.getUsedItemHand() == hand) {
            // 삼지창 돌격 중: 창 자세
            cir.setReturnValue(ArmPoses.SPEAR.get());
        }
    }
}
