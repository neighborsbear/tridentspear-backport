package com.neighborsbear.tridentspear.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.neighborsbear.tridentspear.RiptideAttacker;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

// 급류 돌진의 피해. 최신 버전은 돌진을 시작할 때 피해와 무기를 정할 수 있지만 1.20.1에는 그 기능이 없고,
// 부딪히면 주 손에 든 무기로 일반 공격을 한다. 최신 버전처럼 돌진을 시작한 아이템의 피해와 인챈트로 때리게 한다
@Mixin(Player.class)
public abstract class PlayerMixin implements RiptideAttacker {
    @Unique
    private float tridentspear$spinDamage;
    // 돌진을 시작한 아이템. 이 모드가 시작한 돌진이 아니면 비어 있다
    @Unique
    private ItemStack tridentspear$spinWeapon = ItemStack.EMPTY;
    // 돌진으로 부딪혀 공격하는 중인지
    @Unique
    private boolean tridentspear$spinHitting;

    @Override
    public void tridentspear$setSpinAttack(float damage, ItemStack weapon) {
        this.tridentspear$spinDamage = damage;
        this.tridentspear$spinWeapon = weapon;
    }

    @Override
    public void tridentspear$spinAttack(LivingEntity target) {
        ((Player) (Object) this).attack(target);
    }

    // 다른 모드가 시작한 돌진에 이전 값이 남지 않게 지운다 (SpearRiptide는 이 다음에 값을 넣는다)
    @Inject(method = "startAutoSpinAttack", at = @At("HEAD"))
    private void tridentspear$resetSpinAttack(int ticks, CallbackInfo ci) {
        tridentspear$setSpinAttack(0.0F, ItemStack.EMPTY);
    }

    @Inject(method = "doAutoAttackOnTouch", at = @At("HEAD"), cancellable = true)
    private void tridentspear$spinHit(LivingEntity target, CallbackInfo ci) {
        if (this.tridentspear$spinWeapon.isEmpty()) {
            return;
        }
        Player self = (Player) (Object) this;
        ItemStack mainHand = self.getInventory().getSelected();
        this.tridentspear$spinHitting = true;
        try {
            tridentspear$spinAttack(target);
        } finally {
            this.tridentspear$spinHitting = false;
        }
        // 왼손 무기가 이 공격으로 부서지면 바닐라는 주 손을 비운다. 주 손의 아이템을 되돌린다
        if (mainHand != this.tridentspear$spinWeapon && !mainHand.isEmpty() && self.getInventory().getSelected().isEmpty()) {
            self.getInventory().items.set(self.getInventory().selected, mainHand);
        }
        ci.cancel();
    }

    // 공격 계산의 첫 번째 값(무기의 공격 피해)을 돌진 피해로 바꾼다
    @ModifyVariable(method = "attack", at = @At(value = "STORE", ordinal = 0), ordinal = 0)
    private float tridentspear$spinDamage(float damage) {
        return this.tridentspear$spinHitting ? this.tridentspear$spinDamage : damage;
    }

    // 돌진으로 때리는 동안에는 돌진을 시작한 아이템이 주 손 무기다 (인챈트와 내구도가 그 아이템 기준이 된다)
    @Inject(method = "getItemBySlot", at = @At("HEAD"), cancellable = true)
    private void tridentspear$spinWeapon(EquipmentSlot slot, CallbackInfoReturnable<ItemStack> cir) {
        if (this.tridentspear$spinHitting && slot == EquipmentSlot.MAINHAND) {
            cir.setReturnValue(this.tridentspear$spinWeapon);
        }
    }
}
