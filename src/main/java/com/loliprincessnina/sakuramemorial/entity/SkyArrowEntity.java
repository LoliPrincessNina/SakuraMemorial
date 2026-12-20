package com.loliprincessnina.sakuramemorial.entity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * Sky Arrow (天箭) — Aurora Bow's charged right-click barrage projectile.
 * <ul>
 *     <li>Rains down vertically on the aimed target point (5 ~ 16 arrows depending on charge).</li>
 *     <li>Fixed 15 damage per arrow (no ±5 random fluctuation; scales with Power/Punch/Flame).</li>
 *     <li>Supports Piercing enchantment.</li>
 *     <li>Same cyan-blue appearance as Crystal Arrow, with blue trail particles.</li>
 * </ul>
 */
public class SkyArrowEntity extends AuroraArrowEntity {

    private static final DustParticleOptions BLUE_TRAIL =
            new DustParticleOptions(new Vector3f(0.20F, 0.60F, 1.00F), 0.95F);

    public SkyArrowEntity(EntityType<? extends SkyArrowEntity> type, Level level) {
        super(type, level);
        this.fluctuateDamage = false;
        this.auroraBaseDamage = 15.0;
        this.maxLifeTicks = 160;
    }

    public SkyArrowEntity(
            LivingEntity owner,
            double x,
            double y,
            double z,
            Level level,
            @Nullable ItemStack firedFromWeapon
    ) {
        super(ModEntities.SKY_ARROW.get(), x, y, z, level, firedFromWeapon);
        this.setOwner(owner);
        this.fluctuateDamage = false;
        this.auroraBaseDamage = 15.0;
        this.maxLifeTicks = 160;
    }

    @Override
    protected @Nullable ParticleOptions getTrailParticle() {
        return BLUE_TRAIL;
    }
}
