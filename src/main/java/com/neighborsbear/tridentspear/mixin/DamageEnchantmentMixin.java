package com.neighborsbear.tridentspear.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.neighborsbear.tridentspear.SpearEnchantments;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.DamageEnchantment;
import net.minecraft.world.item.enchantment.Enchantment;

// 날카로움, 강타, 살충은 canEnchant를 따로 정의해서 EnchantmentMixin이 닿지 않는다.
// 창 모드도 이 메서드의 맨 앞에서 결과를 확정하므로, 우선순위를 기본값(1000)보다 낮춰 먼저 실행되게 한다
@Mixin(value = DamageEnchantment.class, priority = 500)
public abstract class DamageEnchantmentMixin {

    @Inject(method = "canEnchant", at = @At("HEAD"), cancellable = true)
    private void tridentspear$canEnchant(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (SpearEnchantments.isExtraAllowed((Enchantment) (Object) this, stack)) {
            cir.setReturnValue(true);
        }
    }
}
