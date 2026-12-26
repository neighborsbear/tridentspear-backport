package com.neighborsbear.tridentspear;

import java.util.Optional;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    // 네트워크 버전. 패킷 구조를 바꿀 때 올린다
    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(tridentspear.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    public static void register() {
        // 클라이언트 -> 서버: 던지기 요청
        CHANNEL.registerMessage(0, ThrowRequestPayload.class,
                ThrowRequestPayload::encode, ThrowRequestPayload::decode,
                ServerPayloadHandler::handleThrowRequest,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));

        // 클라이언트 -> 서버: 던지기 차징 자세 시작/끝
        CHANNEL.registerMessage(1, ThrowPosePayload.class,
                ThrowPosePayload::encode, ThrowPosePayload::decode,
                ThrowPoseSync::handleClientUpdate,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));

        // 서버 -> 클라이언트: 다른 플레이어의 던지기 차징 자세
        CHANNEL.registerMessage(2, ThrowPoseBroadcastPayload.class,
                ThrowPoseBroadcastPayload::encode, ThrowPoseBroadcastPayload::decode,
                ThrowPoseBroadcastPayload::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }
}
