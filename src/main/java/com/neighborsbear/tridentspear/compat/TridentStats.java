package com.neighborsbear.tridentspear.compat;

import com.neighborsbear.tridentspear.TuningConfig;

import net.minecraft.world.item.Item;

// 삼지창에 입히는 창의 수치. 26.3판과 같은 값이다
// (찌르기와 공격 범위는 네더라이트 창, 돌격 지속시간은 다이아 창, 돌격 피해 배수는 네더라이트 창)
public final class TridentStats {
    public static final int SWING_TICKS = 23;
    public static final float REACH_MIN = 2.0F;
    public static final float REACH_MAX = 4.5F;
    // 크리에이티브 모드의 최대 사거리
    public static final float REACH_MAX_CREATIVE = 6.5F;
    // 조준이 빗나가도 맞은 것으로 치는 여유 (블록)
    public static final float HITBOX_MARGIN = 0.125F;
    // 같은 대상을 다시 맞히기까지의 시간(틱)
    public static final int CONTACT_COOLDOWN_TICKS = 10;
    // 단계별로 필요한 속도 (블록/초)
    public static final float DISMOUNT_MIN_SPEED = 10.0F;
    public static final float KNOCKBACK_MIN_SPEED = 5.1F;
    public static final float DAMAGE_MIN_RELATIVE_SPEED = 4.6F;

    private TridentStats() {
    }

    // 아래 값들은 설정 파일에 돌격 항목이 있으면 그 값을 쓴다

    public static int delayTicks(Item item) {
        return TuningConfig.chargeDelayTicks(item, 10);
    }

    public static int dismountEndTicks(Item item) {
        return TuningConfig.chargeStageEndTicks(item, 0, 60);
    }

    public static int knockbackEndTicks(Item item) {
        return TuningConfig.chargeStageEndTicks(item, 1, 130);
    }

    public static int damageEndTicks(Item item) {
        return TuningConfig.chargeStageEndTicks(item, 2, 200);
    }

    public static float damageMultiplier(Item item) {
        return TuningConfig.chargeDamageMultiplier(item, 1.2F);
    }
}
