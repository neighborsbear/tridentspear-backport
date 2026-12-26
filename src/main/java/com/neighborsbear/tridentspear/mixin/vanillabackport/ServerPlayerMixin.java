package com.neighborsbear.tridentspear.mixin.vanillabackport;

import org.spongepowered.asm.mixin.Mixin;

import com.mojang.authlib.GameProfile;
import com.neighborsbear.tridentspear.RiptideAttacker;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

// VanillaBackport는 주 손에 찌르는 무기를 들고 있으면 ServerPlayer.attack을 막는다 (찌르기는 다른 경로로 처리한다).
// 급류 돌진도 그 메서드로 때리기 때문에 피해가 들어가지 않는다. 돌진은 Player의 공격을 바로 불러서 막히지 않게 한다
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin extends Player implements RiptideAttacker {

    private ServerPlayerMixin(Level level, BlockPos pos, float yRot, GameProfile profile) {
        super(level, pos, yRot, profile);
    }

    @Override
    public void tridentspear$spinAttack(LivingEntity target) {
        super.attack(target);
    }
}
