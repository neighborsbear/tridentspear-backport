package com.neighborsbear.tridentspear;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

// 던지거나 돌진할 때 나는 소리를 정하는 곳
public class ThrowSounds {

    // 1순위: 급류 소리 (단계별로 다르다)
    // 2순위: 설정 파일에서 이 아이템에 지정한 소리
    // 3순위: 바닐라 삼지창 던지기 소리
    public static SoundEvent forStack(ItemStack stack) {
        int riptide = EnchantmentHelper.getRiptide(stack);
        if (riptide >= 3) {
            return SoundEvents.TRIDENT_RIPTIDE_3;
        }
        if (riptide == 2) {
            return SoundEvents.TRIDENT_RIPTIDE_2;
        }
        if (riptide == 1) {
            return SoundEvents.TRIDENT_RIPTIDE_1;
        }
        SoundEvent configured = TuningConfig.throwSound(stack);
        return configured != null ? configured : SoundEvents.TRIDENT_THROW;
    }
}
