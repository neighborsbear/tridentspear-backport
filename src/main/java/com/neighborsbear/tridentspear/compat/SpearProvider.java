package com.neighborsbear.tridentspear.compat;

import javax.annotation.Nullable;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

// 1.20.1에는 바닐라 창이 없어서 다른 모드의 창을 쓴다. 그 모드에 기대는 부분을 모두 이 인터페이스 뒤에 둔다.
// 창을 주는 모드를 추가하려면:
//   1. 이 인터페이스를 구현하고 SpearCompat에 등록한다
//   2. 그 모드 전용 믹스인은 별도 패키지와 별도 믹스인 설정 파일에 두고, SpearModMixinPlugin으로 켠다
//   3. mods.toml의 의존성을 고친다
// 이 패키지와 전용 믹스인 패키지 밖에서는 창을 주는 모드의 클래스를 직접 쓰지 않는다
public interface SpearProvider {

    // 창을 주는 모드의 id
    String modId();

    // 이 모드가 주는(또는 이 모드의 창을 상속한) 창인지. 삼지창은 포함하지 않는다
    boolean isSpear(ItemStack stack);

    // 지금 설정에서 삼지창의 우클릭 돌격이 켜져 있는지
    boolean canTridentCharge();

    // 창의 돌격 시작 소리
    SoundEvent chargeSound();

    // 돌진(Lunge) 인챈트. 없으면 null
    @Nullable
    Enchantment lunge();

    // 삼지창으로 우클릭 차징 중인 매 틱, 서버에서 불린다. 창과 같은 돌격 판정을 한다
    void tickTridentCharge(ServerLevel level, Player player, ItemStack stack, int usedTicks);
}
