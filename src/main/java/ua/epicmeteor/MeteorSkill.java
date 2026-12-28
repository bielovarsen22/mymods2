package ua.epicmeteor;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.player.ServerPlayerPatch;

/** Server side of the skill. */
public final class MeteorSkill {
    private static final double RANGE = 40.0D;
    private static final double SPAWN_HEIGHT = 18.0D;
    private static final double SPAWN_BEHIND = 6.0D;
    private static final int COOLDOWN_TICKS = 8 * 20;
    private static final String COOLDOWN_KEY = "epicmeteor_ready_at";

    public static void cast(ServerPlayer player) {
        ServerPlayerPatch patch = EpicFightCapabilities.getServerPlayerPatch(player);

        if (patch == null || !player.isAlive() || player.isSpectator()) {
            return;
        }

        if (!patch.isEpicFightMode()) {
            player.displayClientMessage(Component.translatable("message.epicmeteor.battle_mode"), true);
            return;
        }

        // Not while attacking, dodging, being hit, riding etc.
        if (patch.getEntityState().inaction() || !patch.getEntityState().canUseSkill()
                || !player.onGround() || player.isPassenger()) {
            return;
        }

        ServerLevel level = player.serverLevel();
        long now = level.getServer().getTickCount();
        long readyAt = player.getPersistentData().getLong(COOLDOWN_KEY);

        // The second check drops stale values left over from a previous server session
        if (now < readyAt && readyAt - now <= COOLDOWN_TICKS) {
            long seconds = (readyAt - now + 19) / 20;
            player.displayClientMessage(Component.translatable("message.epicmeteor.cooldown", seconds), true);
            return;
        }

        player.getPersistentData().putLong(COOLDOWN_KEY, now + COOLDOWN_TICKS);

        Vec3 target = findTarget(player);
        Vec3 forward = Vec3.directionFromRotation(0.0F, player.getYRot());
        Vec3 spawn = player.position().add(0.0D, SPAWN_HEIGHT, 0.0D).subtract(forward.scale(SPAWN_BEHIND));

        level.addFreshEntity(new MeteorEntity(level, player, spawn, target));
        patch.playAnimationSynchronized(EpicMeteor.CAST_ANIMATION, 0.0F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 0.6F);
    }

    /** The point under the crosshair: a mob, a block, or the ground below the farthest point. */
    private static Vec3 findTarget(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);

        HitResult block = level.clip(new ClipContext(eye, eye.add(look.scale(RANGE)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, player));
        Vec3 end = block.getLocation();

        AABB area = player.getBoundingBox().expandTowards(look.scale(RANGE)).inflate(1.0D);
        EntityHitResult entity = ProjectileUtil.getEntityHitResult(level, player, eye, end, area,
                candidate -> candidate instanceof LivingEntity && candidate.isAlive() && !candidate.isSpectator());

        if (entity != null) {
            return entity.getEntity().position();
        }

        if (block.getType() != HitResult.Type.MISS) {
            return end;
        }

        return level.clip(new ClipContext(end, end.add(0.0D, -64.0D, 0.0D),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, player)).getLocation();
    }
}
