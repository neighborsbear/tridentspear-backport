package com.neighborsbear.tridentspear.compat;

import com.notunanancyowen.spears.Spears;
import com.notunanancyowen.spears.dataholders.MovementFixer;
import com.notunanancyowen.spears.dataholders.SpearUser;
import com.notunanancyowen.spears.items.SpearItem;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

// Backported Spears (모드 id: spears)
// 삼지창의 찌르기와 자세는 mixin/backportedspears의 TridentItemMixin이 맡고, 돌격 판정은 여기서 한다
class BackportedSpearsProvider implements SpearProvider {
    @Override
    public String modId() {
        return SpearModMixinPlugin.BACKPORTED_SPEARS;
    }

    @Override
    public boolean isSpear(ItemStack stack) {
        return stack.getItem() instanceof SpearItem;
    }

    @Override
    public boolean canTridentCharge() {
        return Spears.makeConfig().getOrDefault("spear_charge_attacks", true);
    }

    @Override
    public SoundEvent chargeSound() {
        return Spears.SPEAR_USE;
    }

    @Override
    public Enchantment lunge() {
        return Spears.LUNGE;
    }

    // SpearItem.onUseTick과 같은 판정을 삼지창의 수치로 한다
    @Override
    public void tickTridentCharge(ServerLevel level, Player player, ItemStack stack, int usedTicks) {
        Item item = stack.getItem();
        int ticks = usedTicks - TridentStats.delayTicks(item);
        if (ticks < 0 || !(player instanceof SpearUser user)) {
            return;
        }

        Vec3 look = player.getLookAngle();
        double speed = look.dot(movementOf(player));
        double baseDamage = player.getAttributeBaseValue(Attributes.ATTACK_DAMAGE);
        EquipmentSlot slot = player.getUsedItemHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        boolean canDismount = ticks <= TridentStats.dismountEndTicks(item) && speed >= TridentStats.DISMOUNT_MIN_SPEED;
        boolean canKnockback = ticks <= TridentStats.knockbackEndTicks(item) && speed >= TridentStats.KNOCKBACK_MIN_SPEED;
        boolean hitAny = false;

        for (EntityHitResult hit : SpearItem.collectPiercingCollisions(player, TridentStats.REACH_MIN, TridentStats.REACH_MAX,
                TridentStats.HITBOX_MARGIN, target -> SpearItem.canHit(player, target))) {
            Entity target = hit.getEntity();
            boolean coolingDown = user.isInPiercingCooldown(target, TridentStats.CONTACT_COOLDOWN_TICKS);
            user.startPiercingCooldown(target);
            if (coolingDown) {
                continue;
            }
            double relativeSpeed = Math.max(0.0D, speed - look.dot(movementOf(target)));
            boolean canDamage = ticks <= TridentStats.damageEndTicks(item)
                    && relativeSpeed >= TridentStats.DAMAGE_MIN_RELATIVE_SPEED;
            if (canDismount || canKnockback || canDamage) {
                float damage = (float) baseDamage + Mth.floor(relativeSpeed * TridentStats.damageMultiplier(item));
                hitAny |= user.pierce(slot, target, damage, canDamage, canKnockback, canDismount);
            }
        }

        if (hitAny) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), Spears.SPEAR_HIT, player.getSoundSource(), 1.0F, 1.0F);
            // Backported Spears가 "방금 돌격이 맞았다"는 1인칭 반동을 그리는 신호
            level.broadcastEntityEvent(player, (byte) 2);
        }
    }

    // 초당 움직인 거리. 접속한 뒤 한 번도 움직이지 않은 플레이어는 값이 null이라 0으로 본다
    private static Vec3 movementOf(Entity entity) {
        if (entity instanceof Player && entity instanceof MovementFixer fixer && fixer.getMovement() == null) {
            return Vec3.ZERO;
        }
        return SpearItem.getAmplifiedMovement(entity);
    }
}
