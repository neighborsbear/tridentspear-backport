package com.neighborsbear.tridentspear;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

// 던지기 차징 중의 1인칭 손: 삼지창을 차징할 때와 같은 모양으로 그린다
// (삼지창의 돌격 모션은 창을 주는 모드가 자기 창과 똑같이 그린다)
@Mod.EventBusSubscriber(modid = tridentspear.MODID, value = Dist.CLIENT)
public class ThrowHandRenderer {

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ItemStack stack = event.getItemStack();
        if (player == null || stack.isEmpty()) {
            return;
        }
        ThrowPoseState.Entry entry = ThrowPoseState.get(player.getId());
        if (entry == null || entry.hand() != event.getHand()) {
            return;
        }

        HumanoidArm arm = event.getHand() == InteractionHand.MAIN_HAND
                ? player.getMainArm() : player.getMainArm().getOpposite();
        boolean right = arm == HumanoidArm.RIGHT;
        int side = right ? 1 : -1;
        PoseStack poseStack = event.getPoseStack();

        poseStack.pushPose();
        // 손의 기본 위치 (아이템을 꺼내는 동작 포함)
        poseStack.translate(side * 0.56F, -0.52F + event.getEquipProgress() * -0.6F, -0.72F);

        // 삼지창 차징 자세
        poseStack.translate(side * -0.5F, 0.7F, 0.1F);
        poseStack.mulPose(Axis.XP.rotationDegrees(-55.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(side * 35.3F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(side * -9.785F));

        float time = entry.chargeTicks() + event.getPartialTick();
        float progress = Math.min(time / 10.0F, 1.0F);
        if (progress > 0.1F) {
            float shake = (float) Math.sin((time - 0.1F) * 1.3F) * (progress - 0.1F);
            poseStack.translate(0.0F, shake * 0.004F, 0.0F);
        }
        poseStack.translate(0.0F, 0.0F, progress * 0.2F);
        poseStack.scale(1.0F, 1.0F, 1.0F + progress * 0.2F);
        poseStack.mulPose(Axis.YN.rotationDegrees(side * 45.0F));

        mc.getEntityRenderDispatcher().getItemInHandRenderer().renderItem(player, stack,
                right ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
                !right, poseStack, event.getMultiBufferSource(), event.getPackedLight());
        poseStack.popPose();

        // 바닐라와 다른 모드가 같은 손을 다시 그리지 않게 한다
        event.setCanceled(true);
    }
}
