package com.neighborsbear.tridentspear.compat;

import java.nio.file.Files;
import java.util.List;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import net.minecraftforge.fml.loading.LoadingModList;

// 창을 주는 모드 중 어느 것을 쓸지 정하고, 그 모드 전용 믹스인만 켠다
// 믹스인 패키지의 마지막 이름으로 어느 모드용인지 구분한다 (mixin.backportedspears 등)
// 게임 클래스가 로드되기 전에 실행되므로 여기서 마인크래프트 클래스를 쓰면 안 된다
public class SpearModMixinPlugin implements IMixinConfigPlugin {
    public static final String BACKPORTED_SPEARS = "spears";
    public static final String VANILLA_BACKPORT = "vanillabackport";

    // VanillaBackportProvider가 쓰는 클래스. 그 모드가 다음 버전에서 창 구현을 바꾸면 이 파일이 없어지므로,
    // 게임이 튕기는 대신 "아직 지원하지 않는 버전"으로 판단할 수 있다
    private static final String VANILLA_BACKPORT_CLASS =
            "com/blackgear/vanillabackport/common/level/items/spear/KineticWeapon.class";

    private boolean enabled;

    // 실제로 쓸 창 모드의 id. 쓸 수 있는 것이 없으면 null.
    // (두 창 모드는 같은 id를 등록해서 서로 충돌하므로 함께 설치할 수 없다)
    public static String selected() {
        if (isInstalled(BACKPORTED_SPEARS)) {
            return BACKPORTED_SPEARS;
        }
        return hasFile(VANILLA_BACKPORT, VANILLA_BACKPORT_CLASS) ? VANILLA_BACKPORT : null;
    }

    public static boolean isInstalled(String modId) {
        return LoadingModList.get().getModFileById(modId) != null;
    }

    private static boolean hasFile(String modId, String path) {
        return isInstalled(modId)
                && Files.exists(LoadingModList.get().getModFileById(modId).getFile().findResource(path.split("/")));
    }

    @Override
    public void onLoad(String mixinPackage) {
        String modId = mixinPackage.endsWith(".backportedspears") ? BACKPORTED_SPEARS
                : mixinPackage.endsWith(".vanillabackport") ? VANILLA_BACKPORT : null;
        this.enabled = modId != null && modId.equals(selected());
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return this.enabled;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
