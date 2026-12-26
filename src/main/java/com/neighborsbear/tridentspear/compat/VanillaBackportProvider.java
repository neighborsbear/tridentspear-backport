package com.neighborsbear.tridentspear.compat;

import java.util.Optional;

import com.blackgear.vanillabackport.common.api.extensions.entity.arms.ItemUseAnimations;
import com.blackgear.vanillabackport.common.level.components.AttackRange;
import com.blackgear.vanillabackport.common.level.components.KineticWeapon;
import com.blackgear.vanillabackport.common.registries.items.ModDataComponents;
import com.blackgear.vanillabackport.common.registries.items.ModItems;
import com.neighborsbear.tridentspear.TuningConfig;
import com.neighborsbear.tridentspear.tridentspear;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

// VanillaBackport (모드 id: vanillabackport). 최신 바닐라와 같은 이름과 구조의 컴포넌트를 이 모드가 등록한다.
// 이 모드가 다음 버전에서 창 구현을 바꾸면 이 클래스와 mixin/vanillabackport를 고치고,
// SpearModMixinPlugin이 확인하는 클래스 이름도 맞춘다
class VanillaBackportProvider implements SpearProvider {
    // 삼지창 돌격의 단계별 지속시간(틱)과 필요한 속도. 최신 바닐라 다이아 창의 값이다
    // (이 모드의 다이아 창은 1단계에 필요한 속도가 달라서 그대로 가져오지 않는다)
    private static final KineticWeapon.Condition TRIDENT_DISMOUNT = new KineticWeapon.Condition(60, 10.0F, 0.0F);
    private static final KineticWeapon.Condition TRIDENT_KNOCKBACK = new KineticWeapon.Condition(130, 5.1F, 0.0F);
    private static final KineticWeapon.Condition TRIDENT_DAMAGE = new KineticWeapon.Condition(200, 0.0F, 4.6F);

    @Override
    public String modId() {
        return SpearModMixinPlugin.VANILLA_BACKPORT;
    }

    @Override
    public boolean hasCharge(DataComponentMap components) {
        return components.has(ModDataComponents.KINETIC_WEAPON.get());
    }

    // 창의 소리는 그 모드의 창 아이템이 낸다. 삼지창은 그 과정을 거치지 않아서 여기서 낸다.
    // 양쪽에서 부르면 본인은 자기 클라이언트에서, 다른 사람은 서버를 통해 듣는다
    @Override
    public void onChargeStart(Player player, ItemStack stack, boolean isTrident) {
        KineticWeapon kinetic = KineticWeapon.get(stack);
        if (isTrident && kinetic != null) {
            kinetic.makeSound(player);
        }
    }

    // 돌격 판정은 그 모드의 창 아이템이 한다. 삼지창은 여기서 부른다
    @Override
    public void tickTridentCharge(Player player, ItemStack stack, int remainingTicks) {
        KineticWeapon kinetic = KineticWeapon.get(stack);
        if (kinetic != null) {
            EquipmentSlot slot = player.getUsedItemHand() == InteractionHand.MAIN_HAND
                    ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
            kinetic.damageEntities(stack, remainingTicks, player, slot);
        }
    }

    @Override
    public UseAnim chargeAnimation() {
        return ItemUseAnimations.REAL_SPEAR.get();
    }

    @Override
    public void applyToTrident(Item trident, DataComponentPatch.Builder builder) {
        // 찌르기와 공격 범위 등은 네더라이트 창에서 그대로 가져온다 (삼지창의 공격력과 공격 속도는 그대로 둔다)
        DataComponentMap netherite = ModItems.NETHERITE_SPEAR.get().components();
        copy(builder, netherite, ModDataComponents.PIERCING_WEAPON.get());       // 좌클릭 찌르기
        copy(builder, netherite, ModDataComponents.MINIMUM_ATTACK_CHARGE.get()); // 찌르기에 필요한 최소 공격 충전
        copy(builder, netherite, ModDataComponents.SWING_ANIMATION.get());       // 찌르기 동작
        copy(builder, netherite, ModDataComponents.ATTACK_RANGE.get());          // 공격 범위

        // 우클릭 돌격은 두 창을 섞는다: 준비 시간 등은 가벼운 다이아 창, 피해 배수는 네더라이트 창
        KineticWeapon fromNetherite = netherite.get(ModDataComponents.KINETIC_WEAPON.get());
        KineticWeapon fromDiamond = ModItems.DIAMOND_SPEAR.get().components().get(ModDataComponents.KINETIC_WEAPON.get());
        if (fromNetherite != null && fromDiamond != null) {
            copy(builder, netherite, ModDataComponents.USE_EFFECTS.get());       // 돌격 중 질주 가능
            KineticWeapon mixed = new KineticWeapon(fromDiamond.contactCooldownTicks(), fromDiamond.delayTicks(),
                    Optional.of(TRIDENT_DISMOUNT), Optional.of(TRIDENT_KNOCKBACK), Optional.of(TRIDENT_DAMAGE),
                    fromDiamond.forwardMovement(), fromNetherite.damageMultiplier(),
                    fromDiamond.sound(), fromDiamond.hitSound());
            // 설정 파일에 삼지창의 돌격 항목이 있으면 기본값 위에 덮어쓴다
            builder.set(ModDataComponents.KINETIC_WEAPON.get(), withSettings(trident, mixed));
        }
    }

    @Override
    public void applyChargeSettings(Item item, DataComponentPatch.Builder builder) {
        KineticWeapon base = item.components().get(ModDataComponents.KINETIC_WEAPON.get());
        if (base != null) {
            builder.set(ModDataComponents.KINETIC_WEAPON.get(), withSettings(item, base));
        }
    }

    // 설정 파일의 돌격 항목을 적용한 새 값을 만든다. 적지 않은 항목은 원래 값 그대로다
    private static KineticWeapon withSettings(Item item, KineticWeapon base) {
        SoundEvent baseSound = base.sound().map(Holder::value).orElse(null);
        SoundEvent sound = TuningConfig.chargeSound(item, baseSound);
        Optional<Holder<SoundEvent>> soundHolder = sound == baseSound
                ? base.sound() : Optional.of(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound));

        KineticWeapon result = new KineticWeapon(base.contactCooldownTicks(),
                TuningConfig.chargeDelayTicks(item, base.delayTicks()),
                stage(item, 0, base.dismountConditions()),
                stage(item, 1, base.knockbackConditions()),
                stage(item, 2, base.damageConditions()),
                base.forwardMovement(), TuningConfig.chargeDamageMultiplier(item, base.damageMultiplier()),
                soundHolder, base.hitSound());
        tridentspear.LOGGER.debug("[config] charge of {}: {}", BuiltInRegistries.ITEM.getKey(item), result);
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
