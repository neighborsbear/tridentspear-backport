package com.neighborsbear.tridentspear.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.neighborsbear.tridentspear.SpearEnchantments;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

// 창에 삼지창 인챈트를, 삼지창에 근접 무기 인챈트를 붙일 수 있게 한다
@Mixin(Enchantment.class)
public abstract class EnchantmentMixin {

    // 모루, 명령어
    @Inject(method = "canEnchant", at = @At("RETURN"), cancellable = true)
    private void tridentspear$canEnchant(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && SpearEnchantments.isExtraAllowed((Enchantment) (Object) this, stack)) {
            cir.setReturnValue(true);
        }
    }

    // 마법 부여대 (Forge가 추가한 메서드라 이름이 바뀌지 않는다)
    @Inject(method = "canApplyAtEnchantingTable", at = @At("RETURN"), cancellable = true, remap = false)
    private void tridentspear$canApplyAtTable(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && SpearEnchantments.isExtraAllowed((Enchantment) (Object) this, stack)) {
            cir.setReturnValue(true);
        }
    }
}
