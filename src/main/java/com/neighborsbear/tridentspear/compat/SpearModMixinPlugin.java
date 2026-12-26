package com.neighborsbear.tridentspear.compat;

import java.util.List;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import net.minecraftforge.fml.loading.LoadingModList;

// 창을 주는 모드 전용 믹스인을, 그 모드가 설치됐을 때만 켠다
// 믹스인 패키지의 마지막 이름으로 어느 모드용인지 구분한다 (mixin.backportedspears 등)
// 게임 클래스가 로드되기 전에 실행되므로 여기서 마인크래프트 클래스를 쓰면 안 된다
public class SpearModMixinPlugin implements IMixinConfigPlugin {
    public static final String BACKPORTED_SPEARS = "spears";

    private boolean enabled;

    @Override
    public void onLoad(String mixinPackage) {
        String modId = mixinPackage.endsWith(".backportedspears") ? BACKPORTED_SPEARS : null;
        this.enabled = modId != null && LoadingModList.get().getModFileById(modId) != null;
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
