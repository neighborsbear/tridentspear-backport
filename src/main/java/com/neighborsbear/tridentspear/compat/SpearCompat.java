package com.neighborsbear.tridentspear.compat;

import net.neoforged.fml.ModList;

// 설치된 모드 중에서 창을 주는 모드를 고른다
public final class SpearCompat {
    private static SpearProvider provider;

    private SpearCompat() {
    }

    public static SpearProvider get() {
        if (provider == null) {
            provider = find();
        }
        return provider;
    }

    // 구현 클래스는 그 모드가 설치됐을 때만 로드된다
    private static SpearProvider find() {
        if (ModList.get().isLoaded(SpearModMixinPlugin.BACKPORTED_SPEARS)) {
            return new BackportedSpearsProvider();
        }
        // neoforge.mods.toml의 필수 의존성 때문에 보통은 여기까지 오지 않는다
        throw new IllegalStateException("Trident Spear needs a mod that adds spears (Backported Spears)");
    }
}
