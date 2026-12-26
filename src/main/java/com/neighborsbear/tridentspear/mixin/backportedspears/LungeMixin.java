package com.neighborsbear.tridentspear.mixin.backportedspears;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.neighborsbear.tridentspear.SpearEnchantments;
import com.notunanancyowen.spears.enchantments.Lunge;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

// 돌진 인챈트는 창만 받도록 따로 정의돼 있어서 삼지창을 추가한다 (배포 환경의 이름도 함께 적는다)
@Mixin(value = Lunge.class, remap = false)
public abstract class LungeMixin {

    @Inject(method = {"canEnchant", "m_6081_"}, at = @At("RETURN"), cancellable = true)
    private void tridentspear$canEnchant(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && SpearEnchantments.isExtraAllowed((Enchantment) (Object) this, stack)) {
            cir.setReturnValue(true);
        }
    }
}
