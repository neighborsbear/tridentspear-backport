package com.neighborsbear.tridentspear.mixin.backportedspears;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.neighborsbear.tridentspear.SpearPoseContext;
import com.neighborsbear.tridentspear.ThrowRules;
import com.neighborsbear.tridentspear.TuningConfig;
import com.neighborsbear.tridentspear.compat.TridentStats;
import com.notunanancyowen.spears.Spears;
import com.notunanancyowen.spears.dataholders.SpearLike;
import com.notunanancyowen.spears.items.SpearItem;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

// 던지기 차징 중에는 창 자세를 끄고, 설정 파일의 돌격 항목을 창에 적용한다.
// 마인크래프트에서 물려받은 메서드(use, onUseTick)는 배포 환경에서 이름이 달라서 두 이름을 모두 적는다
@Mixin(value = SpearItem.class, remap = false)
public abstract class SpearItemMixin implements SpearLike {

    private Item tridentspear$self() {
        return (Item) (Object) this;
    }

    @Override
    public boolean canStabAttack() {
        return !SpearPoseContext.isThrowing() && Spears.makeConfig().getOrDefault("spear_stabbing_animation", true);
    }

    @Override
    public boolean canChargeAttack() {
        return !SpearPoseContext.isThrowing() && Spears.makeConfig().getOrDefault("spear_charge_attacks", true);
    }

    @Inject(method = "shouldHoldUp", at = @At("HEAD"), cancellable = true)
    private void tridentspear$noHoldUpWhileThrowing(ItemStack stack, LivingEntity entity, float handSwingProgress,
                                                    CallbackInfoReturnable<Boolean> cir) {
        if (SpearPoseContext.isThrowing()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "delayTicks", at = @At("RETURN"), cancellable = true)
    private void tridentspear$delay(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(TuningConfig.chargeDelayTicks(tridentspear$self(), cir.getReturnValueI()));
    }

    @Inject(method = "getMaxDurationForDismountInTicks", at = @At("RETURN"), cancellable = true)
    private void tridentspear$dismountEnd(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(TuningConfig.chargeStageEndTicks(tridentspear$self(), 0, cir.getReturnValueI()));
    }

    @Inject(method = "getMaxDurationForChargeKnockbackInTicks", at = @At("RETURN"), cancellable = true)
    private void tridentspear$knockbackEnd(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(TuningConfig.chargeStageEndTicks(tridentspear$self(), 1, cir.getReturnValueI()));
    }

    @Inject(method = "getMaxDurationForChargeDamageInTicks", at = @At("RETURN"), cancellable = true)
    private void tridentspear$damageEnd(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(TuningConfig.chargeStageEndTicks(tridentspear$self(), 2, cir.getReturnValueI()));
    }

    // 원래 계산은 위 메서드들을 거치지 않고 필드를 직접 읽어서 다시 계산한다
    @Inject(method = "getUseTicks", at = @At("RETURN"), cancellable = true)
    private void tridentspear$useTicks(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(delayTicks() + Math.max(getMaxDurationForDismountInTicks(),
                Math.max(getMaxDurationForChargeKnockbackInTicks(), getMaxDurationForChargeDamageInTicks())));
    }

    // 삼지창은 크리에이티브 모드에서 더 멀리 닿는다. Backported Spears의 사거리는 누가 쓰는지 알 수 없는 값이라
    // 판정하는 곳에서 바꾼다 (찌르기와 돌격이 모두 이 메서드를 쓴다)
    @ModifyVariable(method = "collectPiercingCollisions(Lnet/minecraft/world/entity/LivingEntity;FFFLjava/util/function/Predicate;)Ljava/util/Collection;",
            at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private static float tridentspear$creativeReach(float maxReach, LivingEntity user) {
        ItemStack weapon = user.isUsingItem() ? user.getUseItem() : user.getMainHandItem();
        if (user instanceof Player player && player.isCreative() && ThrowRules.isTrident(weapon)) {
            return Math.max(maxReach, TridentStats.REACH_MAX_CREATIVE);
        }
        return maxReach;
    }

    @Redirect(method = {"onUseTick", "m_5929_"}, at = @At(value = "FIELD",
            target = "Lcom/notunanancyowen/spears/items/SpearItem;chargeDamageMultiplier:F"))
    private float tridentspear$damageMultiplier(SpearItem spear) {
        return TuningConfig.chargeDamageMultiplier(spear, spear.chargeDamageMultiplier);
    }

    @Redirect(method = {"use", "m_7203_"}, at = @At(value = "FIELD",
            target = "Lcom/notunanancyowen/spears/items/SpearItem;useSound:Lnet/minecraft/sounds/SoundEvent;"))
    private SoundEvent tridentspear$useSound(SpearItem spear) {
        return TuningConfig.chargeSound(spear, spear.useSound);
    }
}
