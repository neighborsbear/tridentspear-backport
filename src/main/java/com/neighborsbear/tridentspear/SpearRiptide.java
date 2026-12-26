package com.neighborsbear.tridentspear;

import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.Vec3;

// 급류: 던지는 대신 바라보는 방향으로 돌진한다 (물이나 비 속에서만)
public class SpearRiptide {

    // 아이템에 붙은 급류의 돌진 세기 (바닐라 삼지창과 같은 계산식). 0이면 급류가 없다
    public static float strength(ItemStack stack) {
        int level = EnchantmentHelper.getRiptide(stack);
        return level <= 0 ? 0.0F : 3.0F * ((1.0F + level) / 4.0F);
    }

    // 바라보는 방향으로 날아가며 빙글빙글 돈다
    public static void launch(Player player, ItemStack stack) {
        float strength = strength(stack);
        double yaw = Math.toRadians(player.getYRot());
        double pitch = Math.toRadians(player.getXRot());
        double dx = -Math.sin(yaw) * Math.cos(pitch);
        double dy = -Math.sin(pitch);
        double dz = Math.cos(yaw) * Math.cos(pitch);

        player.push(dx * strength, dy * strength, dz * strength);
        // 20틱 동안 돌진하며 부딪힌 상대에게 아이템의 공격 피해를 준다 (피해는 PlayerMixin이 적용한다)
        player.startAutoSpinAttack(20);
        ((RiptideAttacker) player).tridentspear$setSpinAttack(
                TuningConfig.throwDamage(stack, ThrowDamage.fromStack(stack)), stack);
        if (player.onGround()) {
            // 땅에 붙어 있으면 살짝 띄워서 마찰에 걸리지 않게 한다
            player.move(MoverType.SELF, new Vec3(0.0D, 1.1999999D, 0.0D));
        }
    }
}
