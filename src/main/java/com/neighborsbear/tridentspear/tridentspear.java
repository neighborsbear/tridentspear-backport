package com.neighborsbear.tridentspear;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.neighborsbear.tridentspear.compat.SpearCompat;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

// 창과 삼지창을 합치는 모드의 메인 클래스. 값은 mods.toml의 모드 id와 같아야 한다
@Mod(tridentspear.MODID)
public class tridentspear {
    public static final String MODID = "tridentspear";
    public static final Logger LOGGER = LogUtils.getLogger();

    // 생성자는 인자 없이 둔다. FMLJavaModLoadingContext를 인자로 받는 방식은 NeoForge 1.20.1(47.1.x)에 없다
    @SuppressWarnings("removal")
    public tridentspear() {
        // 창을 주는 모드는 둘 중 하나만 있으면 되는데, mods.toml로는 그런 조건을 적을 수 없어서 여기서 확인한다
        String problem = SpearCompat.problem();
        if (problem != null) {
            throw new IllegalStateException(problem);
        }

        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        // 던져진 창 엔티티를 등록한다
        ModEntities.ENTITY_TYPES.register(modEventBus);
        modEventBus.addListener(this::commonSetup);
        ModNetwork.register();
    }

    // 아이템 등록이 끝난 뒤에 설정 파일을 읽는다
    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            LOGGER.info("[compat] spears provided by {}", SpearCompat.get().modId());
            TuningConfig.ensureLoaded();
        });
    }
}
