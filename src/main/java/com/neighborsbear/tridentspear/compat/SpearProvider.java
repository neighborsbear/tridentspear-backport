package com.neighborsbear.tridentspear.compat;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

// 1.21.1에는 바닐라 창이 없어서 다른 모드의 창을 쓴다. 그 모드에 기대는 부분을 모두 이 인터페이스 뒤에 둔다.
// 창을 주는 모드를 추가하려면:
//   1. 이 인터페이스를 구현하고 SpearCompat에 등록한다
//   2. 그 모드 전용 믹스인은 별도 패키지와 별도 믹스인 설정 파일에 두고, SpearModMixinPlugin으로 켠다
//   3. neoforge.mods.toml의 의존성을 고친다
// 이 패키지와 전용 믹스인 패키지 밖에서는 창을 주는 모드의 클래스를 직접 쓰지 않는다
public interface SpearProvider {

    // 창을 주는 모드의 id
    String modId();

    // 창의 돌격 컴포넌트가 있는지
    boolean hasCharge(DataComponentMap components);

    // 창인지. 돌격 컴포넌트가 있으면 어느 모드의 것이든 창으로 본다
    default boolean isSpear(ItemStack stack) {
        return hasCharge(stack.getComponents());
    }

    // 플레이어가 돌격을 시작할 때 양쪽(클라이언트, 서버)에서 불린다. 창을 주는 모드가 내지 않는 소리만 낸다
    void onChargeStart(Player player, ItemStack stack, boolean isTrident);

    // 플레이어가 삼지창으로 우클릭 차징 중인 매 틱, 서버에서 불린다.
    // 창을 주는 모드가 삼지창의 돌격 판정까지 해 주면 아무것도 하지 않는다
    void tickTridentCharge(Player player, ItemStack stack, int remainingTicks);

    // 돌격 중인 삼지창의 사용 모션. 창을 주는 모드의 창과 같은 값이어야 그 모드의 돌격 모션이 나온다
    UseAnim chargeAnimation();

    // 삼지창의 기본 컴포넌트에 창의 기능(찌르기, 돌격)을 넣는다
    void applyToTrident(Item trident, DataComponentPatch.Builder builder);

    // 설정 파일의 돌격 항목을 아이템의 돌격 컴포넌트에 적용한다. 돌격 컴포넌트가 있는 아이템에만 부른다
    void applyChargeSettings(Item item, DataComponentPatch.Builder builder);
}
