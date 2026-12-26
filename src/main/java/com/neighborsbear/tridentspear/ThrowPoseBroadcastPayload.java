package com.neighborsbear.tridentspear;

import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.network.NetworkEvent;

// 서버 -> 클라이언트: "이 엔티티(플레이어)가 던지기 차징 자세를 시작했다/끝냈다"
public record ThrowPoseBroadcastPayload(int entityId, boolean active, boolean offHand) {

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.entityId);
        buffer.writeBoolean(this.active);
        buffer.writeBoolean(this.offHand);
    }

    public static ThrowPoseBroadcastPayload decode(FriendlyByteBuf buffer) {
        return new ThrowPoseBroadcastPayload(buffer.readVarInt(), buffer.readBoolean(), buffer.readBoolean());
    }

    // 클라이언트에서만 불린다. ThrowPoseState는 클라이언트 전용 클래스를 쓰지 않아서 서버에서 로드돼도 안전하다
    public void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            if (this.active) {
                InteractionHand hand = this.offHand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
                ThrowPoseState.set(this.entityId, hand, 1);
            } else {
                ThrowPoseState.clear(this.entityId);
            }
        });
        context.get().setPacketHandled(true);
    }
}
