package com.neighborsbear.tridentspear;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

// PlayerMixin이 플레이어에 붙이는 기능. 급류로 돌진하는 동안 쓸 피해와 무기를 기억한다
public interface RiptideAttacker {
    void tridentspear$setSpinAttack(float damage, ItemStack weapon);

    // 돌진으로 부딪힌 대상을 공격한다
    void tridentspear$spinAttack(LivingEntity target);
}
