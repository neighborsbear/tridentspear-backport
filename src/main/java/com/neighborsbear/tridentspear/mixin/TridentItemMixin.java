package com.neighborsbear.tridentspear.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.neighborsbear.tridentspear.compat.SpearCompat;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.UseAnim;

@Mixin(TridentItem.class)
public abstract class TridentItemMixin {

    // 돌격할 수 있는 삼지창은 창과 같은 사용 모션으로 바꿔야 창 모드의 돌격 모션이 그대로 적용된다.
    // 삼지창 모션으로 두면 1인칭에서 두 모션이 겹친다
    @Inject(method = "getUseAnimation", at = @At("RETURN"), cancellable = true)
    private void tridentspear$spearUseAnimation(ItemStack stack, CallbackInfoReturnable<UseAnim> cir) {
        if (cir.getReturnValue() == UseAnim.SPEAR && SpearCompat.get().isSpear(stack)) {
            cir.setReturnValue(SpearCompat.get().chargeAnimation());
        }
    }
}
