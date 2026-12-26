package com.neighborsbear.tridentspear.mixin.vanillabackport;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.blackgear.vanillabackport.common.level.items.spear.KineticWeapon;
import com.blackgear.vanillabackport.common.level.items.spear.SpearItem;
import com.neighborsbear.tridentspear.compat.VanillaBackportStats;

import net.minecraft.world.item.Item;

// 설정 파일의 돌격 항목을 창에 적용한다.
// 마인크래프트에서 물려받은 메서드(use, onUseTick)는 배포 환경에서 이름이 달라서 두 이름을 모두 적는다
@Mixin(value = SpearItem.class, remap = false)
public abstract class SpearItemMixin {
    @Shadow
    @Final
    private KineticWeapon kineticWeapon;

    // 설정을 적용한 값. 설정 파일은 게임을 켤 때 한 번만 읽으므로 한 번만 만든다
    @Unique
    private KineticWeapon tridentspear$tuned;

    @Redirect(method = {"getKineticWeapon", "use", "m_7203_", "onUseTick", "m_5929_"}, at = @At(value = "FIELD",
            target = "Lcom/blackgear/vanillabackport/common/level/items/spear/SpearItem;kineticWeapon:Lcom/blackgear/vanillabackport/common/level/items/spear/KineticWeapon;"))
    private KineticWeapon tridentspear$tunedKinetic(SpearItem spear) {
        if (this.tridentspear$tuned == null) {
            this.tridentspear$tuned = VanillaBackportStats.withSettings((Item) (Object) this, this.kineticWeapon);
        }
        return this.tridentspear$tuned;
    }
}
