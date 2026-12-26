package com.neighborsbear.tridentspear;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

// 지금 그리는 중인 엔티티에게 창 모드의 자세를 그대로 쓸지 정한다.
// 창 모드는 "우클릭으로 창을 쓰는 중"이면 돌격 자세를 그리는데, 던지기 차징 중에도 우클릭은 눌려 있어서
// 두 자세가 겹친다. 그리는 동안만 창 자세를 꺼서 던지기 자세만 보이게 한다.
// 싱글플레이에서는 서버 스레드가 같은 아이템 객체를 쓰므로, 그리는 스레드에만 보이도록 ThreadLocal을 쓴다
public class SpearPoseContext {
    public enum Mode {
        // 창 모드가 하던 대로 둔다
        NORMAL,
        // 던지기 자세: 창 자세를 전부 끈다
        THROWING,
        // 플레이어가 아닌 몹(드라운드 등): 삼지창의 창 자세를 끈다. 몹의 삼지창은 바닐라처럼 던지는 무기다
        MOB
    }

    private static final ThreadLocal<Mode> MODE = ThreadLocal.withInitial(() -> Mode.NORMAL);

    public static void begin(LivingEntity entity) {
        if (ThrowPoseState.get(entity.getId()) != null) {
            MODE.set(Mode.THROWING);
        } else {
            MODE.set(entity instanceof Player ? Mode.NORMAL : Mode.MOB);
        }
    }

    public static void end() {
        MODE.set(Mode.NORMAL);
    }

    public static boolean isThrowing() {
        return MODE.get() == Mode.THROWING;
    }

    public static boolean isMob() {
        return MODE.get() == Mode.MOB;
    }
}
