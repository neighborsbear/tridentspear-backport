package com.neighborsbear.tridentspear.mixin.backportedspears;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.neighborsbear.tridentspear.ThrowRules;
import com.notunanancyowen.spears.Spears;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Mixin(value = Spears.class, remap = false)
public abstract class SpearsMixin {
    // 크리에이티브 모드의 최대 사거리 (최신 바닐라의 값)
    private static final float REACH_MAX_CREATIVE = 6.5F;

    // 삼지창은 크리에이티브 모드에서 더 멀리 닿는다. Backported Spears의 사거리 컴포넌트에는 크리에이티브 값이 없어서
    // 판정하는 곳에서 바꾼다 (찌르기와 돌격이 모두 이 메서드를 쓴다)
    @ModifyVariable(method = "collectPiercingCollisions(Lnet/minecraft/world/entity/LivingEntity;FFFLjava/util/function/Predicate;)Ljava/util/Collection;",
            at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private static float tridentspear$creativeReach(float maxReach, LivingEntity user) {
        ItemStack weapon = user.isUsingItem() ? user.getUseItem() : user.getMainHandItem();
        if (user instanceof Player player && player.isCreative() && ThrowRules.isTrident(weapon)) {
            return Math.max(maxReach, REACH_MAX_CREATIVE);
        }
        return maxReach;
    }
}
