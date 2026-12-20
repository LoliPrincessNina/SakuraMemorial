package com.loliprincessnina.sakuramemorial.entity;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers Sakura Memorial entities (Icy spirit companion and her homing Ice Qi Bolt).
 * Note: Icy intentionally has no SpawnEggItem.
 */
public final class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, SakuraMemorial.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<IcyEntity>> ICY =
            ENTITY_TYPES.register("icy", () -> EntityType.Builder.<IcyEntity>of(IcyEntity::new, MobCategory.MISC)
                    .sized(0.55F, 0.75F)
                    .eyeHeight(0.54F)
                    .clientTrackingRange(10)
                    .updateInterval(2)
                    .build("icy"));

    public static final DeferredHolder<EntityType<?>, EntityType<IcyBoltEntity>> ICY_BOLT =
            ENTITY_TYPES.register("icy_bolt", () -> EntityType.Builder.<IcyBoltEntity>of(IcyBoltEntity::new, MobCategory.MISC)
                    .sized(0.35F, 0.35F)
                    .clientTrackingRange(8)
                    .updateInterval(2)
                    .build("icy_bolt"));

    public static final DeferredHolder<EntityType<?>, EntityType<CrystalArrowEntity>> CRYSTAL_ARROW =
            ENTITY_TYPES.register("crystal_arrow", () -> EntityType.Builder.<CrystalArrowEntity>of(CrystalArrowEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .eyeHeight(0.13F)
                    .clientTrackingRange(8)
                    .updateInterval(2)
                    .build("crystal_arrow"));

    public static final DeferredHolder<EntityType<?>, EntityType<ExplosiveArrowEntity>> EXPLOSIVE_ARROW =
            ENTITY_TYPES.register("explosive_arrow", () -> EntityType.Builder.<ExplosiveArrowEntity>of(ExplosiveArrowEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .eyeHeight(0.13F)
                    .clientTrackingRange(8)
                    .updateInterval(2)
                    .build("explosive_arrow"));

    public static final DeferredHolder<EntityType<?>, EntityType<ReboundArrowEntity>> REBOUND_ARROW =
            ENTITY_TYPES.register("rebound_arrow", () -> EntityType.Builder.<ReboundArrowEntity>of(ReboundArrowEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .eyeHeight(0.13F)
                    .clientTrackingRange(8)
                    .updateInterval(2)
                    .build("rebound_arrow"));

    public static final DeferredHolder<EntityType<?>, EntityType<SkyArrowEntity>> SKY_ARROW =
            ENTITY_TYPES.register("sky_arrow", () -> EntityType.Builder.<SkyArrowEntity>of(SkyArrowEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .eyeHeight(0.13F)
                    .clientTrackingRange(8)
                    .updateInterval(2)
                    .build("sky_arrow"));

    private ModEntities() {
    }

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ICY.get(), IcyEntity.createAttributes().build());
    }
}
