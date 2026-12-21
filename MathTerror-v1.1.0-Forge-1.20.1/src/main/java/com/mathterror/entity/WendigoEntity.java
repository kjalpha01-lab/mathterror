package com.mathterror.entity;

import com.mathterror.MTConfig;
import com.mathterror.ModEntities;
import com.mathterror.ModItems;
import com.mathterror.ModSounds;
import com.mathterror.QuizManager;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreakDoorGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * O Wendigo: caça UM jogador (o que errou a pergunta) e não para até ele morrer.
 *  - Ao aparecer, solta um rugido e fica parado por ~2,5 s te encarando.
 *  - Depois corre atrás de você: mais rápido quando está longe, mais devagar quando está colado.
 *  - Se você mudar de dimensão, ele reaparece atrás de você. Se você morrer, ele some.
 *  - Se VOCÊ matar ele: drop de Chifre de Wendigo + recompensa épica.
 */
public class WendigoEntity extends Monster {
    private UUID huntTarget;
    private int spawnGrace = 0;
    private int heartbeatCooldown = 0;

    public WendigoEntity(EntityType<? extends WendigoEntity> type, Level level) {
        super(type, level);
        this.xpReward = 50;
    }

    /** Valores padrão (o que vale de verdade é o arquivo de configuração, aplicado ao nascer). */
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 120.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.FOLLOW_RANGE, 128.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7D)
                .add(Attributes.ARMOR, 6.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new BreakDoorGoal(this, difficulty -> true));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 24.0F));
        if (this.getNavigation() instanceof GroundPathNavigation nav) {
            nav.setCanOpenDoors(true);
        }
    }

    private void applyConfigStats() {
        AttributeInstance hp = this.getAttribute(Attributes.MAX_HEALTH);
        if (hp != null) hp.setBaseValue(MTConfig.WENDIGO_HEALTH.get());
        AttributeInstance dmg = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dmg != null) dmg.setBaseValue(MTConfig.WENDIGO_DAMAGE.get());
        AttributeInstance spd = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (spd != null) spd.setBaseValue(MTConfig.WENDIGO_SPEED.get());
        this.setHealth(this.getMaxHealth());
    }

    // ---------- Lógica de caçada ----------

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide && this.random.nextInt(4) == 0) {
            // cinzas e flocos de neve caindo do corpo
            this.level().addParticle(this.random.nextBoolean() ? ParticleTypes.ASH : ParticleTypes.SNOWFLAKE,
                    this.getRandomX(0.6D), this.getRandomY(), this.getRandomZ(0.6D), 0.0D, -0.02D, 0.0D);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || this.huntTarget == null || this.getServer() == null) return;

        ServerPlayer target = this.getServer().getPlayerList().getPlayer(this.huntTarget);
        if (target == null) return; // jogador offline: fica parado esperando

        if (!target.isAlive() || target.isSpectator()) {
            this.discard(); // missão cumprida (ou jogador saiu do jogo)
            return;
        }

        if (target.level() != this.level()) {
            // O jogador mudou de dimensão: some daqui e reaparece atrás dele.
            this.discard();
            summon(target, false);
            return;
        }

        double dist = Math.sqrt(this.distanceToSqr(target));

        // Fase 1: rugido e encarada
        if (this.spawnGrace > 0) {
            this.spawnGrace--;
            this.getNavigation().stop();
            this.setTarget(null);
            this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            return;
        }

        // Fase 2: caçada
        if (this.getTarget() != target) {
            this.setTarget(target);
        }

        if (this.tickCount % 10 == 0) {
            adjustSpeed(dist);
        }

        // Muito longe? Teletransporta pra perto (a cada 1 segundo checa).
        if (this.tickCount % 20 == 0 && dist > 50.0D) {
            Vec3 spot = findSpot((ServerLevel) this.level(), target, 24.0D);
            this.moveTo(spot.x, spot.y, spot.z, this.getYRot(), this.getXRot());
            this.getNavigation().stop();
        }

        heartbeat(target, dist);
    }

    /** Mais rápido de longe, um pouquinho mais lento colado em você (dá chance de despistar). */
    private void adjustSpeed(double dist) {
        double base = MTConfig.WENDIGO_SPEED.get();
        double factor = dist > 24.0D ? 1.25D : (dist > 10.0D ? 1.0D : 0.9D);
        AttributeInstance spd = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (spd != null) spd.setBaseValue(base * factor);
    }

    /** Batimento cardíaco que acelera conforme ele chega perto. */
    private void heartbeat(ServerPlayer target, double dist) {
        if (!MTConfig.HEARTBEAT.get() || dist > 28.0D) return;
        if (--this.heartbeatCooldown > 0) return;
        float volume = (float) Mth.clamp(1.3D - dist / 28.0D, 0.15D, 1.2D);
        target.playNotifySound(ModSounds.WENDIGO_HEARTBEAT.get(), SoundSource.HOSTILE, volume, 1.0F);
        this.heartbeatCooldown = (int) Mth.clamp(dist * 1.2D, 10.0D, 40.0D);
    }

    /** Invoca um Wendigo atrás do jogador (com rugido). */
    public static void summonFor(ServerPlayer player) {
        summon(player, true);
    }

    private static void summon(ServerPlayer player, boolean fresh) {
        ServerLevel level = player.serverLevel();
        WendigoEntity wendigo = ModEntities.WENDIGO.get().create(level);
        if (wendigo == null) return;

        Vec3 spot = findSpot(level, player, 22.0D);
        wendigo.moveTo(spot.x, spot.y, spot.z, level.random.nextFloat() * 360.0F, 0.0F);
        wendigo.applyConfigStats();
        wendigo.huntTarget = player.getUUID();
        wendigo.spawnGrace = fresh ? 50 : 15;
        wendigo.setPersistenceRequired();
        level.addFreshEntity(wendigo);

        level.playSound(null, spot.x, spot.y, spot.z, ModSounds.WENDIGO_SCREAM.get(),
                SoundSource.HOSTILE, 4.0F, fresh ? 1.0F : 1.2F);

        if (fresh && MTConfig.DARKNESS_ON_SPAWN.get()) {
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 140, 0));
        }
    }

    /** Já existe um Wendigo caçando esse jogador por perto? */
    public static boolean isHunting(ServerPlayer player) {
        return !player.serverLevel()
                .getEntitiesOfClass(WendigoEntity.class,
                        player.getBoundingBox().inflate(256.0D),
                        w -> w.isAlive() && player.getUUID().equals(w.huntTarget))
                .isEmpty();
    }

    private static Vec3 findSpot(ServerLevel level, ServerPlayer player, double distance) {
        BlockPos origin = player.blockPosition();
        for (int attempt = 0; attempt < 30; attempt++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            double d = distance * (0.8D + level.random.nextDouble() * 0.4D);
            int x = origin.getX() + (int) Math.round(Math.cos(angle) * d);
            int z = origin.getZ() + (int) Math.round(Math.sin(angle) * d);
            for (int dy = 6; dy >= -8; dy--) {
                BlockPos feet = new BlockPos(x, origin.getY() + dy, z);
                if (!level.hasChunkAt(feet)) continue;
                if (level.getBlockState(feet).isAir()
                        && level.getBlockState(feet.above()).isAir()
                        && level.getBlockState(feet.above(2)).isAir()
                        && level.getBlockState(feet.below()).blocksMotion()) {
                    return Vec3.atBottomCenterOf(feet);
                }
            }
        }
        return player.position().add(2.0D, 0.0D, 2.0D); // plano B
    }

    // ---------- Morte, drops e recompensa ----------

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!this.level().isClientSide && this.huntTarget != null && this.getServer() != null
                && MTConfig.BOUNTY_ON_KILL.get()) {
            ServerPlayer p = this.getServer().getPlayerList().getPlayer(this.huntTarget);
            if (p != null && p.isAlive()) {
                QuizManager.giveBounty(p);
            }
        }
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        this.spawnAtLocation(new ItemStack(ModItems.WENDIGO_ANTLER.get()));
    }

    // ---------- Persistência ----------

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.huntTarget != null) {
            tag.putUUID("HuntTarget", this.huntTarget);
        }
        tag.putInt("SpawnGrace", this.spawnGrace);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("HuntTarget")) {
            this.huntTarget = tag.getUUID("HuntTarget");
        }
        this.spawnGrace = tag.getInt("SpawnGrace");
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    // ---------- Sons próprios ----------

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.WENDIGO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.WENDIGO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.WENDIGO_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(ModSounds.WENDIGO_STEP.get(), 0.7F, 0.9F + this.random.nextFloat() * 0.2F);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240; // gemidos mais raros (e mais assustadores)
    }

    @Override
    protected float getSoundVolume() {
        return 1.6F;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit) {
            this.playSound(ModSounds.WENDIGO_ATTACK.get(), 1.5F, 0.9F + this.random.nextFloat() * 0.2F);
        }
        return hit;
    }
}
