package com.neighborsbear.tridentspear.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.neighborsbear.tridentspear.ThrowRules;

import net.minecraft.client.model.AbstractZombieModel;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.monster.Monster;

// 삼지창을 든 드라운드는 바닐라 자세 그대로 둔다. 몹의 삼지창은 던지는 무기다.
// 창 모드는 찌르기 동작이 있는 무기를 든 좀비 계열의 팔 자세를 건너뛰는데, 삼지창에도 그 동작이 생겨서 함께 걸린다.
// 우선순위를 기본값(1000)보다 낮춰 창 모드보다 먼저 실행해서, 바닐라 자세를 적용하고 끝낸다
@Mixin(value = AbstractZombieModel.class, priority = 500)
public abstract class AbstractZombieModelMixin<T extends Monster> extends HumanoidModel<T> {

    private AbstractZombieModelMixin() {
        super(null);
    }

    @Inject(
            method = "setupAnim(Lnet/minecraft/world/entity/monster/Monster;FFFFF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/AnimationUtils;animateZombieArms(Lnet/minecraft/client/model/geom/ModelPart;Lnet/minecraft/client/model/geom/ModelPart;ZFF)V"),
            cancellable = true)
    private void tridentspear$keepTridentPose(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                                              float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (ThrowRules.isTrident(entity.getMainHandItem())) {
            AnimationUtils.animateZombieArms(this.leftArm, this.rightArm,
                    ((AbstractZombieModel<T>) (Object) this).isAggressive(entity), this.attackTime, ageInTicks);
            ci.cancel();
        }
    }
}
