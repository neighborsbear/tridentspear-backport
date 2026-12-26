package com.neighborsbear.tridentspear;

import org.joml.Matrix3f;
import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.neighborsbear.tridentspear.compat.SpearCompat;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

// 손에 든 아이템의 방향을 맞춘다 (3인칭)
public class SpearHandFlip {
    // 창이 던지기 자세(팔을 머리 위로 든 자세)에서 반대로 보이는 것을 바로잡는 회전 (팔의 길이 방향 축, 도 단위)
    private static final float SPEAR_THROW_FLIP_DEGREES = 180.0F;
    // 삼지창이 돌격 자세(창 자세)에서 반대로 보이는 것을 바로잡는 회전 (팔의 길이 방향 축, 도 단위)
    private static final float TRIDENT_CHARGE_FLIP_DEGREES = 180.0F;

    // 창 모드가 아이템을 움직이기 전의 위치 (렌더링 스레드에서만 쓴다)
    private static final Matrix4f SAVED_POSE = new Matrix4f();
    private static final Matrix3f SAVED_NORMAL = new Matrix3f();

    // 창 모드보다 먼저 불린다
    public static void save(PoseStack poseStack) {
        SAVED_POSE.set(poseStack.last().pose());
        SAVED_NORMAL.set(poseStack.last().normal());
    }

    // 창 모드가 아이템을 움직인 것을 되돌린다
    private static void restore(PoseStack poseStack) {
        poseStack.last().pose().set(SAVED_POSE);
        poseStack.last().normal().set(SAVED_NORMAL);
    }

    // 바닐라가 손에 든 아이템을 그리기 직전, 창 모드가 아이템을 움직인 다음에 불린다
    public static void apply(LivingEntity entity, HumanoidArm arm, PoseStack poseStack, ItemStack item) {
        if (!ThrowRules.isThrowable(item)) {
            return;
        }
        if (!(entity instanceof Player player)) {
            // 드라운드 같은 몹의 삼지창은 바닐라처럼 던지는 무기라서, 창처럼 움직이지 않게 한다
            if (ThrowRules.isTrident(item)) {
                restore(poseStack);
            }
            return;
        }
        InteractionHand hand = arm == player.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        boolean isTrident = ThrowRules.isTrident(item);

        // 던지기 차징 중인 손
        ThrowPoseState.Entry entry = ThrowPoseState.get(player.getId());
        if (entry != null && entry.hand() == hand) {
            restore(poseStack);
            // 삼지창 계열은 손 모델이 이미 팔을 든 자세에 맞춰져 있어서 돌리지 않는다
            if (!isTrident) {
                poseStack.mulPose(Axis.ZP.rotationDegrees(SPEAR_THROW_FLIP_DEGREES));
            }
            return;
        }

        // 삼지창으로 우클릭 차징(돌격) 중: 자세가 창 자세로 바뀌어서, 삼지창을 뒤집어 방향을 맞춘다
        if (isTrident && player.isUsingItem() && player.getUsedItemHand() == hand && SpearCompat.get().isSpear(item)) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(TRIDENT_CHARGE_FLIP_DEGREES));
        }
    }
}
