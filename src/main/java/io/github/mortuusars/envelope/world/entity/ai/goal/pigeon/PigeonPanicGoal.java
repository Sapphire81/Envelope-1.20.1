package io.github.mortuusars.envelope.world.entity.ai.goal.pigeon;

import io.github.mortuusars.envelope.world.entity.Pigeon;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

public class PigeonPanicGoal extends PanicGoal {
    private final @Nullable Function<PathfinderMob, TagKey<DamageType>> damageTypes;

    public PigeonPanicGoal(Pigeon pigeon, double speedModifier) {
        super(pigeon, speedModifier);
        damageTypes = null;
    }

    public PigeonPanicGoal(Pigeon pigeon, double speedModifier, TagKey<DamageType> panicCausingDamageTypes) {
        this(pigeon, speedModifier, mob -> panicCausingDamageTypes);
    }

    public PigeonPanicGoal(Pigeon pigeon, double speedModifier, Function<PathfinderMob, TagKey<DamageType>> panicCausingDamageTypes) {
        super(pigeon, speedModifier);
        damageTypes = panicCausingDamageTypes;
    }

    @Override
    protected boolean shouldPanic() {
        DamageSource damage = mob.getLastDamageSource();
        return damageTypes == null ? super.shouldPanic() : damage != null && damage.is(damageTypes.apply(mob));
    }

    @Override
    protected boolean findRandomPosition() {
        DamageSource damageSource = mob.getLastDamageSource();
        Entity entity = damageSource == null ? null : damageSource.getDirectEntity();
        if (entity == null) return super.findRandomPosition();

        @Nullable Vec3 pos = PigeonAvoidEntityGoal.getPosAway(mob, 14, 8, entity.position());

        if (pos != null) {
            this.posX = pos.x;
            this.posY = pos.y;
            this.posZ = pos.z;
            return true;
        }

        return super.findRandomPosition();
    }
}
