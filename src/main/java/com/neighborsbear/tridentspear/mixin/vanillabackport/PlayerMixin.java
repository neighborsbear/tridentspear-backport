package com.neighborsbear.tridentspear.mixin.vanillabackport;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.neighborsbear.tridentspear.ThrowRules;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

// VanillaBackport의 믹스인(우선순위 1000)이 Player에 넣은 메서드를 고치므로, 그보다 나중에 적용되게 한다
@Mixin(value = Player.class, priority = 1500)
public abstract class PlayerMixin {

    // 삼지창도 창처럼 공격 충전이 끝나야 찌를 수 있다
    @Inject(method = "vb$cannotAttackWithItem", at = @At("HEAD"), cancellable = true, remap = false)
    private void tridentspear$tridentAttackCharge(ItemStack stack, int tolerance, CallbackInfoReturnable<Boolean> cir) {
        if (ThrowRules.isTrident(stack)) {
            cir.setReturnValue(((Player) (Object) this).getAttackStrengthScale(tolerance) < 1.0F);
        }
    }
}
