package com.sakurarina.sakuramemorial.entity.ai;

import com.sakurarina.sakuramemorial.entity.CardSoldierEntity;
import com.sakurarina.sakuramemorial.entity.CroquetHedgehogEntity;
import com.sakurarina.sakuramemorial.entity.DormouseEntity;
import com.sakurarina.sakuramemorial.entity.WhiteRabbitEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.Path;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Guides structure-bound Wonderland residents back to their home anchor when they stray
 * outside their tether radius. If pathfinding cannot reach or meaningfully progress toward
 * home, temporarily clears restriction so normal strolling can continue without getting stuck,
 * while periodically re-checking so the resident walks back once a route becomes available.
 */
public class WonderlandSmartReturnHomeGoal extends Goal {

    private final PathfinderMob mob;
    private final double speedModifier;
    private int nextCheckTick = 0;
    private int failStreak = 0;
    @Nullable
    private Path activePath = null;

    public WonderlandSmartReturnHomeGoal(PathfinderMob mob, double speedModifier) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!WonderlandHomeHelper.hasBoundHome(this.mob)) {
            return false;
        }
        if (this.mob.getTarget() != null && this.mob.getTarget().isAlive()) {
            return false;
        }
        if (this.mob.isPassenger() || this.mob.isVehicle()) {
            return false;
        }
        if (this.mob instanceof WhiteRabbitEntity wr && wr.isPoliteStanding()) {
            return false;
        }
        if (this.mob instanceof DormouseEntity dm && dm.getAwakeTicks() <= 0) {
            return false;
        }
        if (this.mob instanceof CroquetHedgehogEntity ch && ch.getRollTicks() > 0) {
            return false;
        }
        if (this.mob instanceof CardSoldierEntity cs && cs.isSummonedMinion()) {
            return false;
        }

        BlockPos home = WonderlandHomeHelper.getHomePos(this.mob);
        int radius = WonderlandHomeHelper.getHomeRadius(this.mob);
        double distSq = this.mob.distanceToSqr(home.getX() + 0.5D, home.getY(), home.getZ() + 0.5D);
        if (distSq <= (double) (radius * radius)) {
            if (!this.mob.hasRestriction()) {
                this.mob.restrictTo(home, radius);
            }
            return false;
        }

        if (this.mob.tickCount < this.nextCheckTick) {
            return false;
        }
        this.nextCheckTick = this.mob.tickCount + 30;

        Path path = this.mob.getNavigation().createPath(home, 2);
        boolean canWalkBack = false;
        if (path != null) {
            if (path.canReach()) {
                canWalkBack = true;
            } else if (path.getEndNode() != null && path.getNodeCount() > 1) {
                BlockPos endPos = path.getEndNode().asBlockPos();
                int curDist = this.mob.blockPosition().distManhattan(home);
                int endDist = endPos.distManhattan(home);
                canWalkBack = (endDist + 2 < curDist) && (Math.abs(endPos.getY() - home.getY()) <= 4);
            }
        }

        if (canWalkBack) {
            this.failStreak = 0;
            this.mob.restrictTo(home, radius);
            this.activePath = path;
            return true;
        }

        // Cannot path back home right now: temporarily lift restriction and exponentially back off A* retries.
        this.mob.clearRestriction();
        this.failStreak = Math.min(4, this.failStreak + 1);
        this.nextCheckTick = this.mob.tickCount + (50 << this.failStreak);
        this.activePath = null;
        return false;
    }

    @Override
    public void start() {
        if (this.activePath != null) {
            this.mob.getNavigation().moveTo(this.activePath, this.speedModifier);
        }
    }

    @Override
    public boolean canContinueToUse() {
        if (!WonderlandHomeHelper.hasBoundHome(this.mob)) {
            return false;
        }
        if (this.mob.getTarget() != null && this.mob.getTarget().isAlive()) {
            return false;
        }
        if (this.mob instanceof WhiteRabbitEntity wr && wr.isPoliteStanding()) {
            return false;
        }
        if (this.mob instanceof DormouseEntity dm && dm.getAwakeTicks() <= 0) {
            return false;
        }
        if (this.mob instanceof CroquetHedgehogEntity ch && ch.getRollTicks() > 0) {
            return false;
        }
        BlockPos home = WonderlandHomeHelper.getHomePos(this.mob);
        int radius = WonderlandHomeHelper.getHomeRadius(this.mob);
        double stopDist = Math.max(1.5D, radius * 0.6D);
        return this.mob.getNavigation().isInProgress()
                && this.mob.distanceToSqr(home.getX() + 0.5D, home.getY(), home.getZ() + 0.5D) > stopDist * stopDist;
    }

    @Override
    public void stop() {
        this.activePath = null;
        this.mob.getNavigation().stop();
    }
}
