package com.neighborsbear.tridentspear;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.neighborsbear.tridentspear.compat.SpearCompat;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingException;
import net.neoforged.fml.ModLoadingIssue;
import net.neoforged.fml.common.Mod;

// 창과 삼지창을 합치는 모드의 메인 클래스. 값은 neoforge.mods.toml의 모드 id와 같아야 한다
@Mod(tridentspear.MODID)
public class tridentspear {
    public static final String MODID = "tridentspear";
    public static final Logger LOGGER = LogUtils.getLogger();

    public tridentspear(IEventBus modEventBus, ModContainer container) {
        // 창을 주는 모드는 둘 중 하나만 있으면 되는데, neoforge.mods.toml로는 그런 조건을 적을 수 없어서 여기서 확인한다
        String problem = SpearCompat.problem();
        if (problem != null) {
            throw new ModLoadingException(ModLoadingIssue.error(problem).withAffectedMod(container.getModInfo()));
        }

        // 던져진 창 엔티티를 등록한다
        ModEntities.ENTITY_TYPES.register(modEventBus);
    }
}