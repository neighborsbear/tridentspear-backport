package com.neighborsbear.tridentspear.mixin.vanillabackport;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.blackgear.vanillabackport.common.level.items.spear.PiercingWeapon;
import com.neighborsbear.tridentspear.ThrowRules;
import com.neighborsbear.tridentspear.compat.VanillaBackportStats;

import net.minecraft.world.item.ItemStack;

// VanillaBackport는 이 메서드로 아이템의 창 수치를 찾는데, 자기 창이 아니면 없다고 답한다. 삼지창의 수치를 알려준다
@Mixin(value = PiercingWeapon.class, remap = false)
public abstract class PiercingWeaponMixin {

    @Inject(method = "get", at = @At("HEAD"), cancellable = true)
    private static void tridentspear$trident(ItemStack stack, CallbackInfoReturnable<PiercingWeapon> cir) {
        if (ThrowRules.isTrident(stack)) {
            cir.setReturnValue(VanillaBackportStats.piercing());
        }
    }
}
