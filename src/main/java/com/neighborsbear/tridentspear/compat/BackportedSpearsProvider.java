package com.neighborsbear.tridentspear.compat;

import java.util.Optional;

import com.neighborsbear.tridentspear.TuningConfig;
import com.neighborsbear.tridentspear.tridentspear;
import com.notunanancyowen.spears.Spears;
import com.notunanancyowen.spears.components.KineticWeapon;
import com.notunanancyowen.spears.components.PiercingWeapon;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

// Backported Spears (모드 id: spears). 최신 바닐라와 같은 이름의 컴포넌트를 이 모드가 등록한다
class BackportedSpearsProvider implements SpearProvider {
    // 삼지창으로 찌를 때, 조준이 빗나가도 맞은 것으로 치는 여유(블록). 최신 바닐라의 값이다
    private static final float TRIDENT_HITBOX_MARGIN = 0.125F;
    // 삼지창 돌격의 단계별 지속시간(틱)과 필요한 속도. 최신 바닐라 다이아 창의 값이다
    // (Backported Spears의 다이아 창은 1, 2단계 값이 조금 달라서 그대로 가져오지 않는다)
    private static final KineticWeapon.Condition TRIDENT_DISMOUNT = new KineticWeapon.Condition(60, 10.0F, 0.0F);
    private static final KineticWeapon.Condition TRIDENT_KNOCKBACK = new KineticWeapon.Condition(130, 5.1F, 0.0F);
    private static final KineticWeapon.Condition TRIDENT_DAMAGE = new KineticWeapon.Condition(200, 0.0F, 4.6F);

    @Override
    public String modId() {
        return SpearModMixinPlugin.BACKPORTED_SPEARS;
    }

    @Override
    public boolean hasCharge(DataComponentMap components) {
        return components.has(Spears.KINETIC_WEAPON);
    }

    // Backported Spears는 이 소리를 서버에서만 내면서 본인을 빼기 때문에, 본인에게는 들리지 않는다.
    // 다른 사람에게 들리는 소리는 그 모드가 내므로 여기서는 본인 것만 낸다
    @Override
    public void onChargeStart(Player player, ItemStack stack, boolean isTrident) {
        KineticWeapon kinetic = stack.get(Spears.KINETIC_WEAPON);
        if (kinetic != null && player.level().isClientSide()) {
            kinetic.playSound(player);
        }
    }

    // Backported Spears는 돌격 컴포넌트가 있는 모든 아이템의 돌격 판정을 직접 한다
    @Override
    public void tickTridentCharge(Player player, ItemStack stack, int remainingTicks) {
    }

    @Override
    public UseAnim chargeAnimation() {
        return UseAnim.NONE;
    }

    @Override
    public void applyToTrident(Item trident, DataComponentPatch.Builder builder) {
        // 찌르기와 공격 범위 등은 네더라이트 창에서 그대로 가져온다 (삼지창의 공격력과 공격 속도는 그대로 둔다)
        // Backported Spears 설정에서 찌르기나 돌격을 끄면 창에도 그 컴포넌트가 없어서 삼지창도 함께 꺼진다
        DataComponentMap netherite = Spears.NETHERITE_SPEAR.components();
        PiercingWeapon jab = netherite.get(Spears.PIERCING_WEAPON);
        if (jab != null) {
            builder.set(Spears.PIERCING_WEAPON, new PiercingWeapon(TRIDENT_HITBOX_MARGIN,
                    jab.dealsKnockback(), jab.dismounts(), jab.sound(), jab.hitSound())); // 좌클릭 찌르기
            copy(builder, netherite, Spears.MINIMUM_ATTACK_CHARGE); // 찌르기에 필요한 최소 공격 충전
            copy(builder, netherite, Spears.SWING_ANIMATION);       // 찌르기 동작
        }
        copy(builder, netherite, Spears.ATTACK_RANGE);              // 공격 범위

        // 우클릭 돌격은 두 창을 섞는다: 준비 시간 등은 가벼운 다이아 창, 피해 배수는 네더라이트 창
        KineticWeapon fromNetherite = netherite.get(Spears.KINETIC_WEAPON);
        KineticWeapon fromDiamond = Spears.DIAMOND_SPEAR.components().get(Spears.KINETIC_WEAPON);
        if (fromNetherite != null && fromDiamond != null) {
            copy(builder, netherite, Spears.USE_EFFECTS);           // 돌격 중 질주 가능
            // 설정 파일에 삼지창의 돌격 항목이 있으면 기본값 위에 덮어쓴다
            KineticWeapon mixed = new KineticWeapon(fromDiamond.hitboxMargin(), fromDiamond.contactCooldownTicks(),
                    fromDiamond.delayTicks(), Optional.of(TRIDENT_DISMOUNT), Optional.of(TRIDENT_KNOCKBACK),
                    Optional.of(TRIDENT_DAMAGE), fromDiamond.forwardMovement(), fromNetherite.damageMultiplier(),
                    fromDiamond.sound(), fromDiamond.hitSound());
            builder.set(Spears.KINETIC_WEAPON, withSettings(trident, mixed));
        }
    }

    @Override
    public void applyChargeSettings(Item item, DataComponentPatch.Builder builder) {
        KineticWeapon base = item.components().get(Spears.KINETIC_WEAPON);
        if (base != null) {
            builder.set(Spears.KINETIC_WEAPON, withSettings(item, base));
        }
    }

    // 설정 파일의 돌격 항목을 적용한 새 값을 만든다. 적지 않은 항목은 원래 값 그대로다
    private static KineticWeapon withSettings(Item item, KineticWeapon base) {
        int delay = TuningConfig.chargeDelayTicks(item, base.delayTicks());
        float multiplier = TuningConfig.chargeDamageMultiplier(item, base.damageMultiplier());
        SoundEvent baseSound = base.sound().map(Holder::value).orElse(null);
        SoundEvent sound = TuningConfig.chargeSound(item, baseSound);
        Optional<Holder<SoundEvent>> soundHolder = sound == baseSound
                ? base.sound() : Optional.of(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound));

        KineticWeapon result = new KineticWeapon(base.hitboxMargin(), base.contactCooldownTicks(), delay,
                stage(item, 0, base.dismountConditions()),
                stage(item, 1, base.knockbackConditions()),
                stage(item, 2, base.damageConditions()),
                base.forwardMovement(), multiplier, soundHolder, base.hitSound());
        tridentspear.LOGGER.debug("[config] charge of {}: delay={} multiplier={} dismount={} knockback={} damage={}",
                BuiltInRegistries.ITEM.getKey(item), delay, multiplier,
                result.dismountConditions(), result.knockbackConditions(), result.damageConditions());
        return result;
    }

    private static Optional<KineticWeapon.Condition> stage(Item item, int stage, Optional<KineticWeapon.Condition> base) {
        return base.map(c -> new KineticWeapon.Condition(
                TuningConfig.chargeStageEndTicks(item, stage, c.maxDurationTicks()), c.minSpeed(), c.minRelativeSpeed()));
    }

    private static <T> void copy(DataComponentPatch.Builder builder, DataComponentMap from, DataComponentType<T> type) {
        T value = from.get(type);
        if (value != null) {
            builder.set(type, value);
        }
    }
}
