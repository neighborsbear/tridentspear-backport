package com.neighborsbear.tridentspear;

import net.minecraft.network.FriendlyByteBuf;

// 클라이언트 -> 서버: "이 손에 든 아이템을 던지고 싶다"
public record ThrowRequestPayload(boolean offHand, int chargeTicks) {

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(this.offHand);
        buffer.writeVarInt(this.chargeTicks);
    }

    public static ThrowRequestPayload decode(FriendlyByteBuf buffer) {
        return new ThrowRequestPayload(buffer.readBoolean(), buffer.readVarInt());
    }
}
