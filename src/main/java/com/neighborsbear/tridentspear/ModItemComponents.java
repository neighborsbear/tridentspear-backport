package com.neighborsbear.tridentspear;

import java.util.Map;

import com.neighborsbear.tridentspear.compat.SpearCompat;
import com.neighborsbear.tridentspear.compat.SpearProvider;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

// 바닐라 삼지창에 창의 기능(찌르기, 돌격)을 입히고, 설정 파일의 돌격 항목을 아이템 기본값에 적용한다
@EventBusSubscriber(modid = tridentspear.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ModItemComponents {

    // 창 모드와 다른 모드가 기본 컴포넌트를 바꾼 뒤의 값을 보도록 우선순위를 가장 낮게 둔다
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void modifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        SpearProvider spears = SpearCompat.get();
        tridentspear.LOGGER.info("[compat] spears provided by {}", spears.modId());

        event.modify(Items.TRIDENT, builder -> spears.applyToTrident(Items.TRIDENT, builder));
        tridentspear.LOGGER.debug("[trident] spear components applied to trident");

        // 설정 파일에 돌격 항목이 있는 다른 아이템(다른 모드의 창 포함)에도 적용한다
        for (Map.Entry<Item, TuningConfig.ItemTuning> entry : TuningConfig.all().entrySet()) {
            Item item = entry.getKey();
            if (item == Items.TRIDENT || !entry.getValue().hasChargeSettings()) {
                continue;
            }
            if (!spears.hasCharge(item.components())) {
                tridentspear.LOGGER.warn("[config] {} has no kinetic weapon component; charge settings ignored",
                        BuiltInRegistries.ITEM.getKey(item));
                continue;
            }
            event.modify(item, builder -> spears.applyChargeSettings(item, builder));
        }
    }
}
