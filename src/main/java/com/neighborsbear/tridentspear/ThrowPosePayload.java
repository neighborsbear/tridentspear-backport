package com.neighborsbear.tridentspear;

import net.minecraft.network.FriendlyByteBuf;

// 클라이언트 -> 서버: "던지기 차징 자세를 시작했다/끝냈다"
public record ThrowPosePayload(boolean active, boolean offHand) {

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(this.active);
        buffer.writeBoolean(this.offHand);
    }

    public static ThrowPosePayload decode(FriendlyByteBuf buffer) {
        return new ThrowPosePayload(buffer.readBoolean(), buffer.readBoolean());
    }
}
