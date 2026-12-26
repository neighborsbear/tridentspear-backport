package com.neighborsbear.tridentspear.compat;

import java.util.Optional;

import com.blackgear.vanillabackport.common.level.items.spear.AttackRange;
import com.blackgear.vanillabackport.common.level.items.spear.KineticWeapon;
import com.blackgear.vanillabackport.common.level.items.spear.PiercingWeapon;
import com.blackgear.vanillabackport.common.level.items.spear.SpearItem;
import com.blackgear.vanillabackport.common.level.items.spear.SwingAnimation;
import com.blackgear.vanillabackport.common.level.items.spear.SwingAnimationType;
import com.blackgear.vanillabackport.common.level.items.spear.UseEffects;
import com.blackgear.vanillabackport.common.registries.items.ModItems;
import com.neighborsbear.tridentspear.TuningConfig;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;

// VanillaBackport의 형식으로 만든 삼지창의 수치. mixin/vanillabackport에서만 쓴다
public final class VanillaBackportStats {
    // 찌르기 동작
    public static final SwingAnimation SWING = new SwingAnimation(SwingAnimationType.STAB, TridentStats.SWING_TICKS);

    private VanillaBackportStats() {
    }

    // 삼지창의 돌격. 소리와 앞으로 내미는 정도는 다이아 창과 같다
    public static KineticWeapon kinetic(Item trident) {
        KineticWeapon diamond = ((SpearItem) ModItems.DIAMOND_SPEAR.get()).getKineticWeapon();
        return new KineticWeapon(TridentStats.CONTACT_COOLDOWN_TICKS, TridentStats.delayTicks(trident),
                KineticWeapon.Condition.ofAttackerSpeed(TridentStats.dismountEndTicks(trident), TridentStats.DISMOUNT_MIN_SPEED),
                KineticWeapon.Condition.ofAttackerSpeed(TridentStats.knockbackEndTicks(trident), TridentStats.KNOCKBACK_MIN_SPEED),
                KineticWeapon.Condition.ofRelativeSpeed(TridentStats.damageEndTicks(trident), TridentStats.DAMAGE_MIN_RELATIVE_SPEED),
                diamond.forwardMovement(), TridentStats.damageMultiplier(trident), diamond.sound(), diamond.hitSound());
    }

    public static PiercingWeapon piercing() {
        return netherite().getPiercingWeapon();
    }

    public static AttackRange range() {
        return netherite().getAttackRange();
    }

    public static UseEffects useEffects() {
        return netherite().getUseEffects();
    }

    private static SpearItem netherite() {
        return (SpearItem) ModItems.NETHERITE_SPEAR.get();
    }

    // 설정 파일의 돌격 항목을 창에 적용한 새 값을 만든다. 적지 않은 항목은 원래 값 그대로다
    public static KineticWeapon withSettings(Item item, KineticWeapon base) {
        SoundEvent baseSound = base.sound().map(Holder::value).orElse(null);
        SoundEvent sound = TuningConfig.chargeSound(item, baseSound);
        Optional<Holder<SoundEvent>> soundHolder = sound == baseSound
                ? base.sound() : Optional.of(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound));
        return new KineticWeapon(base.contactCooldownTicks(), TuningConfig.chargeDelayTicks(item, base.delayTicks()),
                stage(item, 0, base.dismountConditions()),
                stage(item, 1, base.knockbackConditions()),
                stage(item, 2, base.damageConditions()),
                base.forwardMovement(), TuningConfig.chargeDamageMultiplier(item, base.damageMultiplier()),
                soundHolder, base.hitSound());
    }

    private static Optional<KineticWeapon.Condition> stage(Item item, int stage, Optional<KineticWeapon.Condition> base) {
        return base.map(c -> new KineticWeapon.Condition(
                TuningConfig.chargeStageEndTicks(item, stage, c.maxDurationTicks()), c.minSpeed(), c.minRelativeSpeed()));
    }
}
