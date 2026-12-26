package com.neighborsbear.tridentspear.mixin.vanillabackport;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.blackgear.vanillabackport.common.api.extensions.entity.arms.ItemUseAnimations;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.UseAnim;

@Mixin(TridentItem.class)
public abstract class TridentItemMixin {

    // VanillaBackport는 사용 모션이 자기 창과 같을 때만 1인칭 돌격 모션을 그린다
    @Inject(method = "getUseAnimation", at = @At("RETURN"), cancellable = true)
    private void tridentspear$spearUseAnimation(ItemStack stack, CallbackInfoReturnable<UseAnim> cir) {
        if (cir.getReturnValue() == UseAnim.SPEAR) {
            cir.setReturnValue(ItemUseAnimations.REAL_SPEAR.get());
        }
    }
}
