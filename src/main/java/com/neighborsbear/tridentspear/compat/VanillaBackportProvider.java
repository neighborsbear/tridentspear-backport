package com.neighborsbear.tridentspear.compat;

import com.blackgear.vanillabackport.common.level.items.spear.SpearItem;
import com.blackgear.vanillabackport.common.registries.items.ModEnchantments;
import com.blackgear.vanillabackport.client.registries.ModSoundEvents;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

// VanillaBackport (모드 id: vanillabackport)
// 이 모드는 창의 수치를 SpearItem에서만 찾는다. 삼지창의 수치를 돌려주는 일은 mixin/vanillabackport가 맡는다.
// 이 모드가 다음 버전에서 창 구현을 바꾸면 이 클래스와 VanillaBackportStats, mixin/vanillabackport를 고치고,
// SpearModMixinPlugin이 확인하는 클래스 이름도 맞춘다
class VanillaBackportProvider implements SpearProvider {
    @Override
    public String modId() {
        return SpearModMixinPlugin.VANILLA_BACKPORT;
    }

    @Override
    public boolean isSpear(ItemStack stack) {
        return stack.getItem() instanceof SpearItem;
    }

    // 이 모드에는 돌격을 끄는 설정이 없다
    @Override
    public boolean canTridentCharge() {
        return true;
    }

    @Override
    public SoundEvent chargeSound() {
        return ModSoundEvents.SPEAR_USE.value();
    }

    @Override
    public Enchantment lunge() {
        return ModEnchantments.LUNGE.get();
    }

    @Override
    public void tickTridentCharge(ServerLevel level, Player player, ItemStack stack, int usedTicks) {
        EquipmentSlot slot = player.getUsedItemHand() == InteractionHand.MAIN_HAND
                ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        VanillaBackportStats.kinetic(stack.getItem())
                .damageEntities(stack, stack.getUseDuration() - usedTicks, player, slot);
    }
}
