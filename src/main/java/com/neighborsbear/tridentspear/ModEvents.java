package com.neighborsbear.tridentspear;

import com.neighborsbear.tridentspear.compat.SpearCompat;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = tridentspear.MODID)
public class ModEvents {

    // 삼지창의 우클릭을 뗄 때 일어나는 바닐라 던지기를 막는다 (던지기는 우클릭 중 좌클릭 차징으로 한다)
    @SubscribeEvent
    public static void onUseItemStop(LivingEntityUseItemEvent.Stop event) {
        ItemStack stack = event.getItem();
        // 플레이어만 해당한다. 드라운드 같은 몹의 삼지창은 바닐라 그대로 둔다
        if (event.getEntity() instanceof Player && ThrowRules.isTrident(stack)) {
            // 취소하면 아이템에 "사용을 멈췄다"는 알림이 가지 않아서, 바닐라 던지기와 급류가 실행되지 않는다
            event.setCanceled(true);
        }
    }

    // 돌격(우클릭 차징)을 시작할 때 돌격 소리를 낸다
    @SubscribeEvent
    public static void onUseItemStart(LivingEntityUseItemEvent.Start event) {
        ItemStack stack = event.getItem();
        if (event.getEntity() instanceof Player player && SpearCompat.get().isSpear(stack)) {
            SpearCompat.get().onChargeStart(player, stack, ThrowRules.isTrident(stack));
        }
    }

    // 삼지창으로 우클릭 차징 중인 매 틱: 창처럼 돌격 판정을 한다
    @SubscribeEvent
    public static void onUseItemTick(LivingEntityUseItemEvent.Tick event) {
        ItemStack stack = event.getItem();
        if (event.getEntity() instanceof Player player && !player.level().isClientSide() && ThrowRules.isTrident(stack)) {
            SpearCompat.get().tickTridentCharge(player, stack, event.getDuration());
        }
    }

    // 바닐라 삼지창의 use()는 "급류가 있는데 물 밖" 또는 "다음 사용에 부서질 내구도(마지막 1칸)"일 때
    // 우클릭 자체를 거부한다. 지금은 돌격이 있으니, 그런 경우에도 우클릭 차징(돌격)은 되게 한다.
    // 던지기는 따로 막는다 (클라이언트와 서버가 같은 규칙으로 거부한다)
    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getItemStack();
        Player player = event.getEntity();
        if (!ThrowRules.isTrident(stack)) {
            return;
        }
        boolean riptideOutOfWater = ThrowRules.isRiptideOutOfWater(player, stack);
        boolean lastDurability = ThrowRules.isLastDurability(stack);
        // 바닐라가 거부할 상황만 가로챈다. 그 외에는 바닐라 동작 그대로다
        if (riptideOutOfWater || lastDurability) {
            // 바닐라 use()가 하는 일과 같다: 사용을 시작한다 (클라이언트와 서버 양쪽에서 실행된다)
            player.startUsingItem(event.getHand());
            event.setCancellationResult(InteractionResult.CONSUME);
            event.setCanceled(true);
        }
    }
}
