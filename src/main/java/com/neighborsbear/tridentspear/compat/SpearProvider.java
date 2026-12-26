package com.neighborsbear.tridentspear.compat;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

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

    // 돌격을 시작한 본인에게 들리는 소리를 낸다. 클라이언트에서만 부른다
    void playChargeSoundForSelf(Player player, ItemStack stack);

    // 삼지창의 기본 컴포넌트에 창의 기능(찌르기, 돌격)을 넣는다
    void applyToTrident(Item trident, DataComponentPatch.Builder builder);

    // 설정 파일의 돌격 항목을 아이템의 돌격 컴포넌트에 적용한다. 돌격 컴포넌트가 있는 아이템에만 부른다
    void applyChargeSettings(Item item, DataComponentPatch.Builder builder);
}
