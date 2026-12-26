package com.neighborsbear.tridentspear.compat;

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

    // 쓸 수 있는 창 모드가 없으면 그 이유를, 있으면 null을 돌려준다
    public static String problem() {
        if (SpearModMixinPlugin.selected() != null) {
            return null;
        }
        return SpearModMixinPlugin.isInstalled(SpearModMixinPlugin.VANILLA_BACKPORT)
                ? "Trident Spear does not support this version of VanillaBackport yet. Update Trident Spear, or use Backported Spears."
                : "Trident Spear needs a mod that adds spears. Install Backported Spears or VanillaBackport.";
    }

    // 구현 클래스는 그 모드가 설치됐을 때만 로드된다
    private static SpearProvider find() {
        String selected = SpearModMixinPlugin.selected();
        if (SpearModMixinPlugin.BACKPORTED_SPEARS.equals(selected)) {
            return new BackportedSpearsProvider();
        }
        if (SpearModMixinPlugin.VANILLA_BACKPORT.equals(selected)) {
            return new VanillaBackportProvider();
        }
        throw new IllegalStateException(problem());
    }
}
