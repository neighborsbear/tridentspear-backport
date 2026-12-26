package com.neighborsbear.tridentspear;

import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, tridentspear.MODID);

    // 던져진 창 (투사체라서 MISC, 크기는 삼지창과 비슷하게)
    public static final Supplier<EntityType<ThrownSpear>> THROWN_SPEAR = ENTITY_TYPES.register(
            "thrown_spear",
            () -> EntityType.Builder.<ThrownSpear>of(ThrownSpear::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20)
                    .build("thrown_spear"));
}