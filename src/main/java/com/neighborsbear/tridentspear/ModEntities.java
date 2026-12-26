package com.neighborsbear.tridentspear;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, tridentspear.MODID);

    // 던져진 창 (투사체라서 MISC, 크기는 삼지창과 비슷하게)
    public static final RegistryObject<EntityType<ThrownSpear>> THROWN_SPEAR = ENTITY_TYPES.register(
            "thrown_spear",
            () -> EntityType.Builder.<ThrownSpear>of(ThrownSpear::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build(tridentspear.MODID + ":thrown_spear"));
}
