package ua.epicmeteor;

import java.util.UUID;

import org.joml.Vector3f;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class MeteorEntity extends Entity {
    public static final float SIZE = 3.0F;
    /** Animation timing in ticks. Keep in step with meteor_cast.json. */
    public static final int APPEAR_TICK = 14;
    private static final int LAUNCH_TICK = 32;
    private static final int FALL_TICKS = 18;
    private static final double IMPACT_RADIUS = 4.5D;
    private static final float DAMAGE = 16.0F;

    /** Movement per tick. Zero while hovering. Synced so the client moves smoothly on its own. */
    private static final EntityDataAccessor<Vector3f> VELOCITY =
            SynchedEntityData.defineId(MeteorEntity.class, EntityDataSerializers.VECTOR3);

    private Vec3 target = Vec3.ZERO;
    private UUID ownerId;

    public MeteorEntity(EntityType<? extends MeteorEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
    }

    public MeteorEntity(Level level, Player owner, Vec3 spawn, Vec3 target) {
        this(EpicMeteor.METEOR.get(), level);
        this.setPos(spawn.x, spawn.y, spawn.z);
        this.target = target;
        this.ownerId = owner.getUUID();
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(VELOCITY, new Vector3f());
    }

    @Override
    public void tick() {
        super.tick();
        boolean server = !this.level().isClientSide;

        if (server && this.tickCount == LAUNCH_TICK) {
            // The bottom of the block should end up on the target point
            Vec3 step = this.target.subtract(this.position()).scale(1.0D / FALL_TICKS);
            this.entityData.set(VELOCITY, step.toVector3f());
            this.playSound(SoundEvents.FIRECHARGE_USE, 4.0F, 0.5F);
        }

        Vec3 velocity = new Vec3(this.entityData.get(VELOCITY));

        if (velocity.lengthSqr() > 0.0D) {
            this.setPos(this.getX() + velocity.x, this.getY() + velocity.y, this.getZ() + velocity.z);
        }

        if (server) {
            if (this.tickCount >= LAUNCH_TICK + FALL_TICKS) {
                this.impact((ServerLevel) this.level());
            }
        } else if (this.tickCount >= APPEAR_TICK) {
            for (int i = 0; i < 6; i++) {
                this.level().addParticle(i % 2 == 0 ? ParticleTypes.FLAME : ParticleTypes.LARGE_SMOKE,
                        this.getRandomX(0.8D), this.getRandomY(), this.getRandomZ(0.8D), 0.0D, 0.0D, 0.0D);
            }
        }
    }

    private void impact(ServerLevel level) {
        Vec3 point = this.target;

        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, point.x, point.y + 1.0D, point.z, 2, 1.0D, 0.5D, 1.0D, 0.0D);
        level.sendParticles(ParticleTypes.LAVA, point.x, point.y + 0.5D, point.z, 60, 2.0D, 0.5D, 2.0D, 0.0D);
        level.playSound(null, point.x, point.y, point.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 6.0F, 0.6F);

        // Damages mobs and players, never breaks blocks
        Player owner = this.ownerId == null ? null : level.getPlayerByUUID(this.ownerId);
        AABB area = new AABB(point, point).inflate(IMPACT_RADIUS);

        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (victim == owner || victim.position().distanceTo(point) > IMPACT_RADIUS) {
                continue;
            }

            if (owner != null && victim instanceof Player other && !owner.canHarmPlayer(other)) {
                continue;
            }

            if (victim.hurt(owner != null ? this.damageSources().playerAttack(owner) : this.damageSources().magic(), DAMAGE)) {
                Vec3 push = victim.position().subtract(point);
                victim.knockback(1.5D, -push.x, -push.z);
            }
        }

        this.discard();
    }

    /** Ignore server position corrections, both sides compute the same path. */
    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps, boolean teleport) {
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 128.0D * 128.0D;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
