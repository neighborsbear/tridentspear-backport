package com.neighborsbear.tridentspear.mixin.backportedspears;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.neighborsbear.tridentspear.SpearPoseContext;
import com.neighborsbear.tridentspear.compat.TridentStats;
import com.notunanancyowen.spears.Spears;
import com.notunanancyowen.spears.dataholders.SpearLike;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.UseAnim;

// Backported Spears는 삼지창을 "찌르기와 돌격이 꺼진 창"(SpearLike)으로 만들어 둔다.
// 그 값을 진짜 창의 값으로 바꾼다. 같은 메서드가 있으면 우선순위가 높은 믹스인의 것이 남으므로 1000보다 높게 둔다
@Mixin(value = TridentItem.class, priority = 1500)
public abstract class TridentItemMixin implements SpearLike {

    private Item tridentspear$self() {
        return (Item) (Object) this;
    }

    @Override
    public int swingTicks() {
        return TridentStats.SWING_TICKS;
    }

    @Override
    public int delayTicks() {
        return TridentStats.delayTicks(tridentspear$self());
    }

    @Override
    public int getUseTicks() {
        return delayTicks() + Math.max(getMaxDurationForDismountInTicks(),
                Math.max(getMaxDurationForChargeKnockbackInTicks(), getMaxDurationForChargeDamageInTicks()));
    }

    @Override
    public int getMaxDurationForDismountInTicks() {
        return TridentStats.dismountEndTicks(tridentspear$self());
    }

    @Override
    public int getMaxDurationForChargeKnockbackInTicks() {
        return TridentStats.knockbackEndTicks(tridentspear$self());
    }

    @Override
    public int getMaxDurationForChargeDamageInTicks() {
        return TridentStats.damageEndTicks(tridentspear$self());
    }

    @Override
    public float attackReachMin() {
        return TridentStats.REACH_MIN;
    }

    @Override
    public float attackReachMax() {
        return TridentStats.REACH_MAX;
    }

    @Override
    public float hitboxMargin() {
        return TridentStats.HITBOX_MARGIN;
    }

    @Override
    public SoundEvent hitSound() {
        return Spears.SPEAR_HIT;
    }

    @Override
    public SoundEvent attackSound() {
        return Spears.SPEAR_ATTACK;
    }

    @Override
    public boolean canStabAttack() {
        if (SpearPoseContext.isMob()) {
            // 몹의 삼지창 자세는 Backported Spears가 정한 대로 둔다
            return Spears.makeConfig().getOrDefault("tridents_use_spear_attack_animation", false);
        }
        return !SpearPoseContext.isThrowing() && Spears.makeConfig().getOrDefault("spear_stabbing_animation", true);
    }

    @Override
    public boolean canChargeAttack() {
        return !SpearPoseContext.isThrowing() && !SpearPoseContext.isMob()
                && Spears.makeConfig().getOrDefault("spear_charge_attacks", true);
    }

    @Override
    public boolean shouldHoldUp(ItemStack stack, LivingEntity entity, float handSwingProgress) {
        if (SpearPoseContext.isThrowing()) {
            return false;
        }
        // 아래는 Backported Spears의 원래 조건과 같다
        return (entity.isUsingItem() && !entity.isAutoSpinAttack())
                || !(entity instanceof Player)
                || (handSwingProgress > 0.0F && canStabAttack());
    }

    // 창과 같은 "모션 없음"으로 바꿔야 창 모드의 돌격 모션이 그대로 적용된다.
    // 삼지창 모션으로 두면 1인칭에서 두 모션이 겹친다
    @Inject(method = "getUseAnimation", at = @At("RETURN"), cancellable = true)
    private void tridentspear$spearUseAnimation(ItemStack stack, CallbackInfoReturnable<UseAnim> cir) {
        if (cir.getReturnValue() == UseAnim.SPEAR && canChargeAttack()) {
            cir.setReturnValue(UseAnim.NONE);
        }
    }
}
