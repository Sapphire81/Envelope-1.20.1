package io.github.mortuusars.envelope.world.entity.ai.goal;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.BlockPathTypes;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.function.Predicate;

public class FollowSpecificMobGoal extends Goal {
    private final Mob mob;
    private final Predicate<Mob> predicate;
    private final double speed;
    private final float stopDistance;
    private final float area;
    private Mob followingMob;
    private float oldWaterMalus;
    private int recalculatePath;

    public FollowSpecificMobGoal(Mob mob, Predicate<Mob> predicate, double speedModifier, float stopDistance, float areaSize) {
        this.mob = mob;
        this.predicate = predicate;
        this.speed = speedModifier;
        this.stopDistance = stopDistance;
        this.area = areaSize;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        followingMob = mob.level().getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(area),
                candidate -> candidate != mob && candidate.isAlive() && !candidate.isInvisible() && predicate.test(candidate))
                .stream().min(Comparator.comparingDouble(candidate -> mob.distanceToSqr(candidate))).orElse(null);
        return followingMob != null && mob.distanceToSqr(followingMob) > stopDistance * stopDistance;
    }

    @Override
    public boolean canContinueToUse() {
        return followingMob != null && followingMob.isAlive() && predicate.test(followingMob)
                && !mob.isLeashed() && mob.distanceToSqr(followingMob) > stopDistance * stopDistance
                && mob.distanceToSqr(followingMob) <= area * area;
    }

    @Override
    public void start() {
        recalculatePath = 0;
        oldWaterMalus = mob.getPathfindingMalus(BlockPathTypes.WATER);
        mob.setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
    }

    @Override
    public void tick() {
        if (followingMob == null) return;
        mob.getLookControl().setLookAt(followingMob, 10.0F, mob.getMaxHeadXRot());
        if (--recalculatePath <= 0) {
            recalculatePath = adjustedTickDelay(10);
            mob.getNavigation().moveTo(followingMob, speed);
        }
    }

    @Override
    public void stop() {
        followingMob = null;
        mob.getNavigation().stop();
        mob.setPathfindingMalus(BlockPathTypes.WATER, oldWaterMalus);
    }
}
