package com.sakurarina.sakuramemorial.event;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.MEStorage;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.sakurarina.sakuramemorial.entity.AuroraArrowEntity;
import com.sakurarina.sakuramemorial.item.AuroraBowItem;
import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolItem;
import com.sakurarina.sakuramemorial.item.CryoSaberItem;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.joml.Vector3f;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class CryoSaberEvents {

    private static final String DEFLECTED_TICK_KEY = "sakuramemorial_cryo_deflected_tick";
    private static final DustParticleOptions DEFLECT_SPARK = new DustParticleOptions(new Vector3f(0.36F, 0.92F, 1.00F),
            1.1F);

    public static final ThreadLocal<Boolean> IN_SKILL_DAMAGE = ThreadLocal.withInitial(() -> false);

    private static final Map<UUID, Long> CRYO_BURST_READY_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> IAIJUTSU_READY_TICK = new ConcurrentHashMap<>();

    private static volatile long clientIaijutsuReadyTick = 0L;
    private static volatile long clientBurstReadyTick = 0L;

    private CryoSaberEvents() {
    }

    public static long getCryoBurstRemainingTicks(UUID playerId, long now) {
        Long ready = CRYO_BURST_READY_TICK.get(playerId);
        return ready == null ? 0L : Math.max(0L, ready - now);
    }

    public static void setCryoBurstCooldown(UUID playerId, long readyTick) {
        CRYO_BURST_READY_TICK.put(playerId, readyTick);
    }

    public static long getIaijutsuRemainingTicks(UUID playerId, long now) {
        Long ready = IAIJUTSU_READY_TICK.get(playerId);
        return ready == null ? 0L : Math.max(0L, ready - now);
    }

    public static void setIaijutsuCooldown(UUID playerId, long readyTick) {
        IAIJUTSU_READY_TICK.put(playerId, readyTick);
    }

    public static void syncClientCooldowns(long clientGameTime, int iaijutsuRemainingTicks, int burstRemainingTicks) {
        clientIaijutsuReadyTick = iaijutsuRemainingTicks > 0 ? clientGameTime + iaijutsuRemainingTicks : 0L;
        clientBurstReadyTick = burstRemainingTicks > 0 ? clientGameTime + burstRemainingTicks : 0L;
    }

    public static long getClientIaijutsuRemainingTicks(long clientGameTime) {
        long ready = clientIaijutsuReadyTick;
        return ready <= 0L ? 0L : Math.max(0L, ready - clientGameTime);
    }

    public static long getClientCryoBurstRemainingTicks(long clientGameTime) {
        long ready = clientBurstReadyTick;
        return ready <= 0L ? 0L : Math.max(0L, ready - clientGameTime);
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        CRYO_BURST_READY_TICK.clear();
        IAIJUTSU_READY_TICK.clear();
        clientIaijutsuReadyTick = 0L;
        clientBurstReadyTick = 0L;
    }

    private static boolean isHoldingFallImmuneTool(Player player) {
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        return main.getItem() instanceof CryoSaberItem
                || off.getItem() instanceof CryoSaberItem
                || main.getItem() instanceof CosmiliteOmniToolItem
                || off.getItem() instanceof CosmiliteOmniToolItem;
    }

    /**
     * Grants complete fall damage immunity while holding Cryo-Saber or Cosmilite
     * Omni-Tool in either hand.
     */
    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player && isHoldingFallImmuneTool(player)) {
            event.setDistance(0.0F);
            event.setDamageMultiplier(0.0F);
            event.setCanceled(true);
        }
    }

    /**
     * 1. Cancels any incoming {@link DamageTypes#FALL} damage while holding
     * Cryo-Saber or Cosmilite Omni-Tool.
     * 2. When unpowered (AE < 1,000), force melee hits with Cryo-Saber to act
     * strictly like bare hands
     * (max 1.0 base damage, preventing enchantments like Sharpness from bypassing
     * the unpowered penalty).
     */
    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().is(DamageTypes.FALL)
                && event.getEntity() instanceof Player victim
                && isHoldingFallImmuneTool(victim)) {
            event.setCanceled(true);
            return;
        }
        if (IN_SKILL_DAMAGE.get()) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof Player player) || !event.getSource().isDirect()) {
            return;
        }
        if (player.getAbilities().instabuild) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (held.getItem() instanceof CryoSaberItem && !CryoSaberItem.hasPowerForAttack(held)) {
            event.setAmount(Math.min(event.getAmount(), 1.0F));
        }
    }

    /**
     * Consumes 1,000 AE per damaged living entity on melee/sweep hits and applies
     * Powder Snow freezing
     * (consuming 50 mB Glacial Aether per successfully frozen target).
     */
    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        if (IN_SKILL_DAMAGE.get()) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof Player player) || !event.getSource().isDirect()) {
            return;
        }
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof CryoSaberItem saber)) {
            return;
        }

        boolean creative = player.getAbilities().instabuild;
        if (!creative && !CryoSaberItem.hasPowerForAttack(held)) {
            // Unpowered: bare-hand hit, consumes neither AE nor fluid
            return;
        }

        if (!creative) {
            saber.extractAEPower(held, CryoSaberItem.ATTACK_ENERGY_COST, Actionable.MODULATE);
        }

        LivingEntity target = event.getEntity();
        if (target instanceof com.sakurarina.sakuramemorial.entity.QueenOfHeartsEntity
                && (creative || player.isSpectator())) {
            return;
        }
        if (target.isAlive() && target.canFreeze()
                && (creative || CryoSaberItem.getStoredFluid(held) >= CryoSaberItem.FREEZE_FLUID_COST)) {
            if (!creative) {
                CryoSaberItem.drainFluid(held, CryoSaberItem.FREEZE_FLUID_COST, false);
            }
            CryoSaberItem.applyPowderSnowFreeze(serverLevel, target, 140);
        }
    }

    private static boolean isKilledByCryoOrAurora(ServerPlayer player,
            net.minecraft.world.damagesource.DamageSource source) {
        if (source.getDirectEntity() instanceof AuroraArrowEntity) {
            return true;
        }
        ItemStack main = player.getMainHandItem();
        return main.getItem() instanceof CryoSaberItem || main.getItem() instanceof AuroraBowItem;
    }

    /**
     * Soft-dependency Mystical Agriculture Soul Siphoner support for Cryo-Saber:
     * fills compatible Soul Jars in the player's inventory on mob kill.
     */
    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!ModList.get().isLoaded("mysticalagriculture")) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack main = player.getMainHandItem();
        if (!(main.getItem() instanceof CryoSaberItem)) {
            return;
        }
        int siphonLevel = getOptionalEnchantmentLevel(player, main, "mysticalagriculture", "soul_siphoner");
        if (siphonLevel <= 0) {
            return;
        }
        try {
            Class<?> registryCls = Class.forName("com.blakebr0.mysticalagriculture.registry.MobSoulTypeRegistry");
            Object regInst = registryCls.getMethod("getInstance").invoke(null);
            Object soulType = registryCls.getMethod("getMobSoulTypeByEntity", LivingEntity.class)
                    .invoke(regInst, event.getEntity());
            if (soulType == null) {
                return;
            }
            Class<?> utilsCls = Class.forName("com.blakebr0.mysticalagriculture.api.util.MobSoulUtils");
            Class<?> soulTypeCls = Class.forName("com.blakebr0.mysticalagriculture.api.soul.MobSoulType");
            Item jarItem = BuiltInRegistries.ITEM.get(ResourceLocation.parse("mysticalagriculture:soul_jar"));
            if (jarItem == Items.AIR) {
                return;
            }
            double amount = 1.0 + 0.1 * siphonLevel;
            var canAdd = utilsCls.getMethod("canAddTypeToJar", ItemStack.class, soulTypeCls);
            var addSouls = utilsCls.getMethod("addSoulsToJar", ItemStack.class, soulTypeCls, double.class);
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack jar = player.getInventory().getItem(i);
                if (!jar.isEmpty() && jar.is(jarItem) && Boolean.TRUE.equals(canAdd.invoke(null, jar, soulType))) {
                    double rem = (Double) addSouls.invoke(null, jar, soulType, amount);
                    if (rem <= 0.0) {
                        break;
                    }
                    amount = rem;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * 1. Soft-dependency Mystical Agriculture Mystical Enlightenment support for
     * Cryo-Saber
     * (Wither / Ender Dragon drops Cognizant Dust).
     * 2. Auto-collect kill drops for Cryo-Saber &amp; Aurora Bow: routes straight
     * into ME network
     * when carrying a Wireless Mnemosyne Terminal with ME pickup enabled, or into
     * player inventory otherwise.
     */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }
        LivingEntity victim = event.getEntity();
        ItemStack main = player.getMainHandItem();

        // 1. Mystical Enlightenment Cognizant Dust drop for Cryo-Saber
        if (ModList.get().isLoaded("mysticalagriculture")
                && main.getItem() instanceof CryoSaberItem
                && (victim instanceof WitherBoss || victim instanceof EnderDragon)) {
            int enlLevel = getOptionalEnchantmentLevel(player, main, "mysticalagriculture", "mystical_enlightenment");
            if (enlLevel > 0) {
                Item dust = BuiltInRegistries.ITEM.get(ResourceLocation.parse("mysticalagriculture:cognizant_dust"));
                if (dust != Items.AIR) {
                    int count = Math.max(1, 4 * enlLevel);
                    event.getDrops().add(new ItemEntity(
                            victim.level(), victim.getX(), victim.getY(), victim.getZ(),
                            new ItemStack(dust, count)));
                }
            }
        }

        // 2. Auto-collect drops for Cryo-Saber and Aurora Bow kills
        if (!isKilledByCryoOrAurora(player, event.getSource())) {
            return;
        }
        MEStorage me = MnemosyneWirelessEvents.resolveLootMeStorage(player);
        IActionSource src = IActionSource.ofPlayer(player);
        var it = event.getDrops().iterator();
        while (it.hasNext()) {
            ItemEntity drop = it.next();
            ItemStack stack = drop.getItem();
            if (stack.isEmpty()) {
                it.remove();
                continue;
            }
            if (me != null) {
                AEItemKey key = AEItemKey.of(stack);
                if (key != null) {
                    long inserted = me.insert(key, stack.getCount(), Actionable.MODULATE, src);
                    if (inserted > 0L) {
                        stack.shrink((int) inserted);
                    }
                }
            }
            if (!stack.isEmpty()) {
                player.getInventory().add(stack);
            }
            if (stack.isEmpty()) {
                it.remove();
            }
        }
    }

    /**
     * Auto-collect XP for Cryo-Saber and Aurora Bow kills:
     * when carrying a Wireless Mnemosyne Terminal with ME pickup enabled, converts
     * XP 1:1 into
     * {@link SakuraMemorialKey#CHRONO_ECHO} inside the ME network; otherwise awards
     * directly to the player.
     */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingExperienceDrop(LivingExperienceDropEvent event) {
        if (!(event.getAttackingPlayer() instanceof ServerPlayer player)) {
            return;
        }
        int xp = event.getDroppedExperience();
        if (xp <= 0) {
            return;
        }
        ItemStack main = player.getMainHandItem();
        if (!(main.getItem() instanceof CryoSaberItem) && !(main.getItem() instanceof AuroraBowItem)) {
            return;
        }
        MEStorage me = MnemosyneWirelessEvents.resolveLootMeStorage(player);
        int remaining = xp;
        if (me != null) {
            long inserted = me.insert(SakuraMemorialKey.CHRONO_ECHO, xp, Actionable.MODULATE,
                    IActionSource.ofPlayer(player));
            remaining -= (int) Math.min(remaining, inserted);
        }
        if (remaining > 0) {
            player.giveExperiencePoints(remaining);
        }
        event.setDroppedExperience(0);
    }

    private static int getOptionalEnchantmentLevel(ServerPlayer player, ItemStack stack, String ns, String path) {
        try {
            var lookup = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            var key = ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(ns, path));
            var holder = lookup.get(key);
            return holder.map(stack::getEnchantmentLevel).orElse(0);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /**
     * Idle Projectile Deflection (光暈原版待機格擋):
     * While holding Cryo-Saber, not swinging, attack cooldown bar full, Glacial
     * Aether > 0 mB, and AE >= 1,000,
     * automatically reflects incoming hostile projectiles back along their original
     * trajectory.
     * Costs 1,000 AE per deflected projectile and 0 mB Glacial Aether.
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || !(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }

        ItemStack saberStack = findHeldCryoSaber(player);
        if (saberStack.isEmpty() || !(saberStack.getItem() instanceof CryoSaberItem saber)) {
            return;
        }

        // Must be idle (not swinging and attack charge bar fully recovered)
        if (player.swinging || player.getAttackStrengthScale(0.0F) < 1.0F) {
            return;
        }

        // Must hold > 0 mB Glacial Aether (does not consume it on deflect)
        if (!CryoSaberItem.hasFluid(saberStack)) {
            return;
        }

        boolean creative = player.getAbilities().instabuild;
        if (!creative && saber.getAECurrentPower(saberStack) < CryoSaberItem.DEFLECT_ENERGY_COST) {
            return;
        }

        long now = serverLevel.getGameTime();
        AABB guardBox = player.getBoundingBox().inflate(2.25);
        List<Projectile> projectiles = serverLevel.getEntitiesOfClass(Projectile.class, guardBox);
        if (projectiles.isEmpty()) {
            return;
        }

        Vec3 playerCenter = player.position().add(0.0, player.getBbHeight() * 0.55, 0.0);

        for (Projectile proj : projectiles) {
            if (!proj.isAlive() || proj.isRemoved()) {
                continue;
            }
            if (proj instanceof AbstractArrow arrow && arrow.onGround()) {
                continue;
            }
            if (proj instanceof com.sakurarina.sakuramemorial.entity.QueenCardProjectileEntity) {
                continue;
            }
            if (proj.getOwner() == player) {
                continue;
            }
            long lastDeflected = proj.getPersistentData().getLong(DEFLECTED_TICK_KEY);
            if (lastDeflected > 0 && now - lastDeflected < 10) {
                continue;
            }

            Vec3 vel = proj.getDeltaMovement();
            if (vel.lengthSqr() < 1.0e-4) {
                continue;
            }
            Vec3 toPlayer = playerCenter.subtract(proj.position());
            if (vel.dot(toPlayer) <= 0.0) {
                continue;
            }

            if (!creative && saber.getAECurrentPower(saberStack) < CryoSaberItem.DEFLECT_ENERGY_COST) {
                break;
            }

            // Reflect accurately back along the incoming path
            Vec3 reflected = vel.scale(-1.15);
            proj.setDeltaMovement(reflected);
            double horizLen = reflected.horizontalDistance();
            if (horizLen > 1.0e-4) {
                proj.setYRot((float) (Math.atan2(reflected.x, reflected.z) * (180.0 / Math.PI)));
                proj.setXRot((float) (Math.atan2(reflected.y, horizLen) * (180.0 / Math.PI)));
                proj.yRotO = proj.getYRot();
                proj.xRotO = proj.getXRot();
            }
            proj.setOwner(player);
            proj.hasImpulse = true;
            proj.hurtMarked = true;
            proj.getPersistentData().putLong(DEFLECTED_TICK_KEY, now);

            if (!creative) {
                saber.extractAEPower(saberStack, CryoSaberItem.DEFLECT_ENERGY_COST, Actionable.MODULATE);
            }

            serverLevel.playSound(null, proj.getX(), proj.getY(), proj.getZ(),
                    com.sakurarina.sakuramemorial.sound.ModSounds.CRYO_SABER_PARRY.get(), SoundSource.PLAYERS, 0.9F,
                    1.0F);
            serverLevel.sendParticles(DEFLECT_SPARK, proj.getX(), proj.getY(), proj.getZ(), 8, 0.15, 0.15, 0.15, 0.0);
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, proj.getX(), proj.getY(), proj.getZ(), 5, 0.12, 0.12,
                    0.12, 0.04);
        }
    }

    private static ItemStack findHeldCryoSaber(Player player) {
        ItemStack main = player.getMainHandItem();
        if (main.getItem() instanceof CryoSaberItem) {
            return main;
        }
        ItemStack off = player.getOffhandItem();
        if (off.getItem() instanceof CryoSaberItem) {
            return off;
        }
        return ItemStack.EMPTY;
    }
}
