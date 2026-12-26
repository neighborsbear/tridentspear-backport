package com.neighborsbear.tridentspear;

import java.util.Set;

import com.neighborsbear.tridentspear.compat.SpearCompat;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

// 창과 삼지창이 서로의 인챈트를 받을 수 있게 하는 규칙.
// 26.3은 데이터팩 태그로 정하지만, 1.20.1의 인챈트는 코드라서 믹스인이 이 규칙을 물어본다
public class SpearEnchantments {
    // 창이 추가로 받는 삼지창 인챈트
    private static final Set<Enchantment> TRIDENT_ENCHANTMENTS = Set.of(
            Enchantments.LOYALTY, Enchantments.RIPTIDE, Enchantments.CHANNELING, Enchantments.IMPALING);
    // 삼지창이 추가로 받는 근접 무기 인챈트 (창의 돌진 인챈트는 아래에서 따로 확인한다)
    private static final Set<Enchantment> MELEE_ENCHANTMENTS = Set.of(
            Enchantments.SHARPNESS, Enchantments.SMITE, Enchantments.BANE_OF_ARTHROPODS,
            Enchantments.FIRE_ASPECT, Enchantments.KNOCKBACK, Enchantments.MOB_LOOTING);

    // 원래는 못 붙지만 이 모드가 허용하는 조합인지
    public static boolean isExtraAllowed(Enchantment enchantment, ItemStack stack) {
        if (ThrowRules.isTrident(stack)) {
            return MELEE_ENCHANTMENTS.contains(enchantment) || enchantment == SpearCompat.get().lunge();
        }
        return TRIDENT_ENCHANTMENTS.contains(enchantment) && SpearCompat.get().isSpear(stack);
    }
}
