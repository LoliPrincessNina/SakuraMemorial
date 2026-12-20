package com.loliprincessnina.sakuramemorial.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Crystal Arrow (水晶矢) — Aurora Bow's left-click primary attack projectile.
 * <ul>
 *     <li>No gravity ({@code setNoGravity(true)}), finite lifetime so it never flies forever.</li>
 *     <li>30 ± 5 direct damage (scales with Power/Punch/Flame).</li>
 *     <li>Supports Piercing and Multishot (handled on fire).</li>
 *     <li>Cyan-blue appearance with no trail particles.</li>
 * </ul>
 */
public class CrystalArrowEntity extends AuroraArrowEntity {

    public CrystalArrowEntity(EntityType<? extends CrystalArrowEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.maxLifeTicks = 160;
    }

    public CrystalArrowEntity(LivingEntity owner, Level level, @Nullable ItemStack firedFromWeapon) {
        super(ModEntities.CRYSTAL_ARROW.get(), owner, level, firedFromWeapon);
        this.setNoGravity(true);
        this.maxLifeTicks = 160;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0;
    }
}
