package com.neighborsbear.tridentspear;

import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

// 던져진 창. 던진 아이템 스택을 들고 있어서, 어떤 창이든 자기 모양으로 그려지고 줍으면 그대로 돌아온다
public class ThrownSpear extends AbstractArrow implements ItemSupplier {
    // 던진 아이템. 클라이언트가 창 모양을 그릴 수 있도록 동기화한다
    private static final EntityDataAccessor<ItemStack> DATA_SPEAR_ITEM =
            SynchedEntityData.defineId(ThrownSpear.class, EntityDataSerializers.ITEM_STACK);
    // 충성 수치(돌아오는 가속도). 0이면 돌아오지 않는다. 클라이언트에서도 같은 움직임을 계산하려고 동기화한다
    private static final EntityDataAccessor<Byte> DATA_LOYALTY =
            SynchedEntityData.defineId(ThrownSpear.class, EntityDataSerializers.BYTE);

    // 이미 피해를 줬는지 (한 번 맞히면 더 이상 다른 대상을 맞히지 않는다)
    private boolean dealtDamage = false;
    // 돌아오기 시작한 뒤 지난 틱 수 (돌아오는 소리를 한 번만 내려고 센다)
    private int returnTicks = 0;

    // 월드 로드, 네트워크 생성용 생성자
    public ThrownSpear(EntityType<? extends ThrownSpear> type, Level level) {
        super(type, level);
    }

    // 플레이어가 던질 때 쓰는 생성자
    public ThrownSpear(Level level, LivingEntity owner, ItemStack stack) {
        super(ModEntities.THROWN_SPEAR.get(), owner, level);
        this.setSpearItem(stack);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_SPEAR_ITEM, ItemStack.EMPTY);
        this.entityData.define(DATA_LOYALTY, (byte) 0);
    }

    private void setSpearItem(ItemStack stack) {
        this.entityData.set(DATA_SPEAR_ITEM, stack.copy());
        this.entityData.set(DATA_LOYALTY, (byte) EnchantmentHelper.getLoyalty(stack));
    }

    // ItemSupplier: 렌더러가 이 아이템 모양으로 그린다
    @Override
    public ItemStack getItem() {
        return this.entityData.get(DATA_SPEAR_ITEM);
    }

    @Override
    protected ItemStack getPickupItem() {
        ItemStack stack = this.getItem();
        // 던진 아이템 정보가 없을 때만 쓰이는 대비용 값
        return stack.isEmpty() ? new ItemStack(Items.STICK) : stack.copy();
    }

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }

    // 물속에서 느려지는 정도 (삼지창과 같은 값)
    @Override
    protected float getWaterInertia() {
        return 0.99F;
    }

    // 던진 사람에게 돌아올 수 있는 상태인지
    private boolean canReturnTo(Entity owner) {
        if (!owner.isAlive()) {
            return false;
        }
        return !(owner instanceof ServerPlayer) || !owner.isSpectator();
    }

    @Override
    public void tick() {
        // 땅에 박힌 지 조금 지나면 더 이상 대상을 맞히지 않는다
        if (this.inGroundTime > 4) {
            this.dealtDamage = true;
        }

        // 충성: 맞히거나 박힌 뒤에는 던진 사람에게 돌아온다
        byte loyalty = this.entityData.get(DATA_LOYALTY);
        Entity owner = this.getOwner();
        if (loyalty > 0 && (this.dealtDamage || this.isNoPhysics()) && owner != null) {
            if (!canReturnTo(owner)) {
                // 주인이 죽었거나 관전 모드면, 그 자리에 아이템을 떨어뜨리고 사라진다
                if (!this.level().isClientSide() && this.pickup == AbstractArrow.Pickup.ALLOWED) {
                    this.spawnAtLocation(this.getPickupItem(), 0.1F);
                }
                this.discard();
            } else {
                // 벽을 통과하며 주인의 눈 위치를 향해 가속한다
                this.setNoPhysics(true);
                Vec3 toOwner = owner.getEyePosition().subtract(this.position());
                this.setPosRaw(this.getX(), this.getY() + toOwner.y * 0.015D * loyalty, this.getZ());
                if (this.level().isClientSide()) {
                    this.yOld = this.getY();
                }
                double acceleration = 0.05D * loyalty;
                this.setDeltaMovement(this.getDeltaMovement().scale(0.95D).add(toOwner.normalize().scale(acceleration)));
                if (this.returnTicks == 0) {
                    this.playSound(SoundEvents.TRIDENT_RETURN, 10.0F, 1.0F);
                }
                this.returnTicks++;
            }
        }

        super.tick();
    }

    // 충성으로 돌아오는 중에는 시간이 지나도 사라지지 않는다
    @Override
    protected void tickDespawn() {
        byte loyalty = this.entityData.get(DATA_LOYALTY);
        if (this.pickup != AbstractArrow.Pickup.ALLOWED || loyalty <= 0) {
            super.tickDespawn();
        }
    }

    // 돌아오는 중에는 던진 사람의 인벤토리로 바로 들어간다
    @Override
    protected boolean tryPickup(Player player) {
        return super.tryPickup(player)
                || (this.isNoPhysics() && this.ownedBy(player) && player.getInventory().add(this.getPickupItem()));
    }

    // 한 번에 하나의 대상만 맞힌다
    @Override
    protected EntityHitResult findHitEntity(Vec3 start, Vec3 end) {
        return this.dealtDamage ? null : super.findHitEntity(start, end);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        ItemStack stack = this.getItem();
        Entity target = result.getEntity();
        Entity owner = this.getOwner();
        DamageSource source = this.damageSources().trident(this, owner == null ? this : owner);

        // 던진 창 아이템의 공격 피해를 읽는다 (최소 피해보다 낮으면 최소 피해)
        float damage = TuningConfig.throwDamage(stack, ThrowDamage.fromStack(stack));
        if (target instanceof LivingEntity living) {
            // 날카로움, 강타, 찌르기 같은 인챈트 피해를 던진 아이템 기준으로 더한다
            damage += EnchantmentHelper.getDamageBonus(stack, living.getMobType());
        }

        if (!this.level().isClientSide()) {
            tridentspear.LOGGER.debug("[spear] hit target={} damage={}", target.getName().getString(), damage);
        }

        this.dealtDamage = true;

        if (target.hurt(source, damage)) {
            // 발전 과제: 던져서 몹에게 피해를 줬으면 발전 과제를 준다
            awardThrowAdvancement();
            if (target.getType() == EntityType.ENDERMAN) {
                return;
            }
            // 발화: 던진 아이템 기준으로 불을 붙인다
            int fireAspect = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FIRE_ASPECT, stack);
            if (fireAspect > 0) {
                target.setSecondsOnFire(fireAspect * 4);
            }
            if (target instanceof LivingEntity living) {
                if (owner instanceof LivingEntity livingOwner) {
                    EnchantmentHelper.doPostHurtEffects(living, livingOwner);
                    EnchantmentHelper.doPostDamageEffects(livingOwner, living);
                }
                applyKnockback(living, stack);
                this.doPostHurtEffects(living);
            }
        }

        // 맞은 뒤에는 거의 멈춰서 아래로 떨어진다
        Vec3 flying = this.getDeltaMovement();
        this.setDeltaMovement(flying.multiply(-0.01D, -0.1D, -0.01D));

        // 집전: 천둥이 칠 때 하늘이 보이는 대상에게 번개를 떨어뜨린다
        if (canChannel(stack) && this.level().canSeeSky(target.blockPosition())) {
            strikeLightning(target.blockPosition());
        } else {
            this.playSound(SoundEvents.TRIDENT_HIT, 1.0F, 1.0F);
        }
    }

    // 밀치기: 날아가던 방향으로 민다 (바닐라 화살과 같은 계산식)
    private void applyKnockback(LivingEntity target, ItemStack stack) {
        int level = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.KNOCKBACK, stack);
        if (level <= 0) {
            return;
        }
        double resistance = Math.max(0.0D, 1.0D - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        Vec3 push = this.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D).normalize().scale(level * 0.6D * resistance);
        if (push.lengthSqr() > 0.0D) {
            target.push(push.x, 0.1D, push.z);
        }
    }

    // 집전: 피뢰침에 박혔을 때도 번개를 떨어뜨린다
    // 바닐라 피뢰침은 바닐라 삼지창 엔티티만 확인해서 여기서 직접 처리한다
    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        BlockPos pos = result.getBlockPos();
        if (canChannel(this.getItem())
                && this.level().getBlockState(pos).is(Blocks.LIGHTNING_ROD)
                && this.level().canSeeSky(pos)) {
            strikeLightning(pos.above());
        }
    }

    private boolean canChannel(ItemStack stack) {
        return this.level() instanceof ServerLevel serverLevel
                && serverLevel.isThundering()
                && EnchantmentHelper.hasChanneling(stack);
    }

    private void strikeLightning(BlockPos pos) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(this.level());
        if (bolt != null) {
            bolt.moveTo(Vec3.atBottomCenterOf(pos));
            bolt.setCause(this.getOwner() instanceof ServerPlayer player ? player : null);
            this.level().addFreshEntity(bolt);
            this.playSound(SoundEvents.TRIDENT_THUNDER, 5.0F, 1.0F);
        }
    }

    // 발전 과제: 던진 창이 몹에게 피해를 줬을 때 발전 과제를 준다
    // - 삼지창: 바닐라 "준비하시고... 쏘세요!". 던진 삼지창이 바닐라 삼지창 엔티티가 아니라서
    //           바닐라 조건에는 걸리지 않으므로 여기서 직접 준다
    // - 그 외의 창: 이 모드의 "투창 명수"
    private void awardThrowAdvancement() {
        if (!(this.getOwner() instanceof ServerPlayer player)) {
            return;
        }
        ResourceLocation id = ThrowRules.isTrident(this.getItem())
                ? new ResourceLocation("adventure/throw_trident")
                : new ResourceLocation(tridentspear.MODID, "throw_spear");
        Advancement advancement = player.server.getAdvancements().getAdvancement(id);
        if (advancement == null) {
            return;
        }
        // 조건 이름을 몰라도 되도록, 아직 달성하지 않은 조건을 전부 달성시킨다
        PlayerAdvancements advancements = player.getAdvancements();
        for (String criterion : advancements.getOrStartProgress(advancement).getRemainingCriteria()) {
            advancements.award(advancement, criterion);
        }
    }

    // 던진 사람만 주울 수 있다 (삼지창과 같은 규칙)
    @Override
    public void playerTouch(Player player) {
        if (this.ownedBy(player) || this.getOwner() == null) {
            super.playerTouch(player);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("Item", this.getItem().save(new CompoundTag()));
        tag.putBoolean("DealtDamage", this.dealtDamage);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setSpearItem(ItemStack.of(tag.getCompound("Item")));
        this.dealtDamage = tag.getBoolean("DealtDamage");
    }

    @Override
    public boolean shouldRender(double x, double y, double z) {
        return true;
    }
}
