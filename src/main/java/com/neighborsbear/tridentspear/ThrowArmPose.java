package com.neighborsbear.tridentspear;

import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

// 던지기 차징 중인 팔을 바닐라 삼지창 던지기 자세로 둔다 (3인칭)
// 던지기 차징 중에도 우클릭은 눌려 있어서 창 모드가 돌격 자세를 겹쳐 그린다.
// 그래서 자세 계산이 모두 끝난 뒤, 바닐라와 같은 식으로 그 팔만 처음부터 다시 계산한다
public class ThrowArmPose {

    public static void apply(HumanoidModel<?> model, LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks) {
        ThrowPoseState.Entry entry = ThrowPoseState.get(entity.getId());
        if (entry == null) {
            return;
        }
        HumanoidArm side = entry.hand() == InteractionHand.MAIN_HAND ? entity.getMainArm() : entity.getMainArm().getOpposite();
        boolean right = side == HumanoidArm.RIGHT;
        ModelPart arm = right ? model.rightArm : model.leftArm;

        // 걸을 때의 팔 흔들림
        float swing = Mth.cos(limbSwing * 0.6662F + (right ? Mth.PI : 0.0F)) * limbSwingAmount;
        if (model.riding) {
            swing -= Mth.PI / 5.0F;
        }
        // 팔을 머리 위로 든다
        arm.xRot = swing * 0.5F - Mth.PI;
        arm.yRot = 0.0F;
        arm.zRot = 0.0F;
        if (model.crouching) {
            arm.xRot += 0.4F;
        }
        // 숨쉬는 듯한 작은 흔들림
        AnimationUtils.bobModelPart(arm, ageInTicks, right ? 1.0F : -1.0F);
    }
}
