package com.sakurarina.sakuramemorial.entity;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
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

    public static final DeferredHolder<EntityType<?>, EntityType<WhiteRabbitEntity>> WHITE_RABBIT =
            ENTITY_TYPES.register("white_rabbit", () -> EntityType.Builder.<WhiteRabbitEntity>of(WhiteRabbitEntity::new, MobCategory.CREATURE)
                    .sized(0.5F, 0.85F)
                    .eyeHeight(0.68F)
                    .clientTrackingRange(10)
                    .build("white_rabbit"));

    public static final DeferredHolder<EntityType<?>, EntityType<CardSoldierEntity>> CARD_SOLDIER =
            ENTITY_TYPES.register("card_soldier", () -> EntityType.Builder.<CardSoldierEntity>of(CardSoldierEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.9F)
                    .eyeHeight(1.62F)
                    .clientTrackingRange(10)
                    .build("card_soldier"));

    public static final DeferredHolder<EntityType<?>, EntityType<CheshireCatEntity>> CHESHIRE_CAT =
            ENTITY_TYPES.register("cheshire_cat", () -> EntityType.Builder.<CheshireCatEntity>of(CheshireCatEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 0.7F)
                    .eyeHeight(0.5F)
                    .clientTrackingRange(10)
                    .build("cheshire_cat"));

    public static final DeferredHolder<EntityType<?>, EntityType<MadHatterEntity>> MAD_HATTER =
            ENTITY_TYPES.register("mad_hatter", () -> EntityType.Builder.<MadHatterEntity>of(MadHatterEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.95F)
                    .eyeHeight(1.65F)
                    .clientTrackingRange(10)
                    .build("mad_hatter"));

    public static final DeferredHolder<EntityType<?>, EntityType<MarchHareEntity>> MARCH_HARE =
            ENTITY_TYPES.register("march_hare", () -> EntityType.Builder.<MarchHareEntity>of(MarchHareEntity::new, MobCategory.CREATURE)
                    .sized(0.55F, 1.35F)
                    .eyeHeight(1.08F)
                    .clientTrackingRange(10)
                    .build("march_hare"));

    public static final DeferredHolder<EntityType<?>, EntityType<BlueCaterpillarEntity>> BLUE_CATERPILLAR =
            ENTITY_TYPES.register("blue_caterpillar", () -> EntityType.Builder.<BlueCaterpillarEntity>of(BlueCaterpillarEntity::new, MobCategory.CREATURE)
                    .sized(0.65F, 1.1F)
                    .eyeHeight(0.88F)
                    .clientTrackingRange(10)
                    .build("blue_caterpillar"));

    public static final DeferredHolder<EntityType<?>, EntityType<QueenOfHeartsEntity>> QUEEN_OF_HEARTS =
            ENTITY_TYPES.register("queen_of_hearts", () -> EntityType.Builder.<QueenOfHeartsEntity>of(QueenOfHeartsEntity::new, MobCategory.MONSTER)
                    .sized(0.75F, 2.35F)
                    .eyeHeight(2.05F)
                    .clientTrackingRange(16)
                    .fireImmune()
                    .build("queen_of_hearts"));

    public static final DeferredHolder<EntityType<?>, EntityType<QueenCardProjectileEntity>> QUEEN_CARD_PROJECTILE =
            ENTITY_TYPES.register("queen_card_projectile", () -> EntityType.Builder.<QueenCardProjectileEntity>of(QueenCardProjectileEntity::new, MobCategory.MISC)
                    .sized(0.45F, 0.45F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build("queen_card_projectile"));

    public static final DeferredHolder<EntityType<?>, EntityType<JabberwockEntity>> JABBERWOCK =
            ENTITY_TYPES.register("jabberwock", () -> EntityType.Builder.<JabberwockEntity>of(JabberwockEntity::new, MobCategory.MONSTER)
                    .sized(1.3F, 2.7F)
                    .eyeHeight(2.3F)
                    .clientTrackingRange(16)
                    .build("jabberwock"));

    public static final DeferredHolder<EntityType<?>, EntityType<ChessPieceEntity>> CHESS_PIECE =
            ENTITY_TYPES.register("chess_piece", () -> EntityType.Builder.<ChessPieceEntity>of(ChessPieceEntity::new, MobCategory.CREATURE)
                    .sized(0.65F, 1.8F)
                    .eyeHeight(1.5F)
                    .clientTrackingRange(10)
                    .build("chess_piece"));

    public static final DeferredHolder<EntityType<?>, EntityType<TweedleTwinEntity>> TWEEDLE_TWIN =
            ENTITY_TYPES.register("tweedle_twin", () -> EntityType.Builder.<TweedleTwinEntity>of(TweedleTwinEntity::new, MobCategory.CREATURE)
                    .sized(0.75F, 1.65F)
                    .eyeHeight(1.35F)
                    .clientTrackingRange(10)
                    .build("tweedle_twin"));

    public static final DeferredHolder<EntityType<?>, EntityType<HumptyDumptyEntity>> HUMPTY_DUMPTY =
            ENTITY_TYPES.register("humpty_dumpty", () -> EntityType.Builder.<HumptyDumptyEntity>of(HumptyDumptyEntity::new, MobCategory.CREATURE)
                    .sized(0.75F, 1.35F)
                    .eyeHeight(1.0F)
                    .clientTrackingRange(10)
                    .build("humpty_dumpty"));

    public static final DeferredHolder<EntityType<?>, EntityType<DormouseEntity>> DORMOUSE =
            ENTITY_TYPES.register("dormouse", () -> EntityType.Builder.<DormouseEntity>of(DormouseEntity::new, MobCategory.CREATURE)
                    .sized(0.45F, 0.45F)
                    .eyeHeight(0.32F)
                    .clientTrackingRange(8)
                    .build("dormouse"));

    public static final DeferredHolder<EntityType<?>, EntityType<CroquetHedgehogEntity>> CROQUET_HEDGEHOG =
            ENTITY_TYPES.register("croquet_hedgehog", () -> EntityType.Builder.<CroquetHedgehogEntity>of(CroquetHedgehogEntity::new, MobCategory.CREATURE)
                    .sized(0.55F, 0.48F)
                    .eyeHeight(0.32F)
                    .clientTrackingRange(10)
                    .build("croquet_hedgehog"));

    public static final DeferredHolder<EntityType<?>, EntityType<DodoEntity>> DODO =
            ENTITY_TYPES.register("dodo", () -> EntityType.Builder.<DodoEntity>of(DodoEntity::new, MobCategory.CREATURE)
                    .sized(0.65F, 1.2F)
                    .eyeHeight(0.95F)
                    .clientTrackingRange(10)
                    .build("dodo"));

    public static final DeferredHolder<EntityType<?>, EntityType<MockTurtleEntity>> MOCK_TURTLE =
            ENTITY_TYPES.register("mock_turtle", () -> EntityType.Builder.<MockTurtleEntity>of(MockTurtleEntity::new, MobCategory.CREATURE)
                    .sized(0.85F, 0.95F)
                    .eyeHeight(0.55F)
                    .clientTrackingRange(10)
                    .build("mock_turtle"));

    public static final DeferredHolder<EntityType<?>, EntityType<GryphonEntity>> GRYPHON =
            ENTITY_TYPES.register("gryphon", () -> EntityType.Builder.<GryphonEntity>of(GryphonEntity::new, MobCategory.CREATURE)
                    .sized(0.95F, 1.35F)
                    .eyeHeight(1.05F)
                    .clientTrackingRange(10)
                    .build("gryphon"));

    public static final DeferredHolder<EntityType<?>, EntityType<WhiteQueenEntity>> WHITE_QUEEN =
            ENTITY_TYPES.register("white_queen", () -> EntityType.Builder.<WhiteQueenEntity>of(WhiteQueenEntity::new, MobCategory.CREATURE)
                    .sized(0.65F, 1.9F)
                    .eyeHeight(1.65F)
                    .clientTrackingRange(10)
                    .build("white_queen"));

    public static final DeferredHolder<EntityType<?>, EntityType<RedQueenEntity>> RED_QUEEN =
            ENTITY_TYPES.register("red_queen", () -> EntityType.Builder.<RedQueenEntity>of(RedQueenEntity::new, MobCategory.CREATURE)
                    .sized(0.65F, 1.95F)
                    .eyeHeight(1.65F)
                    .clientTrackingRange(10)
                    .build("red_queen"));

    private ModEntities() {
    }

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ICY.get(), IcyEntity.createAttributes().build());
        event.put(WHITE_RABBIT.get(), WhiteRabbitEntity.createAttributes().build());
        event.put(CARD_SOLDIER.get(), CardSoldierEntity.createAttributes().build());
        event.put(CHESHIRE_CAT.get(), CheshireCatEntity.createAttributes().build());
        event.put(MAD_HATTER.get(), MadHatterEntity.createAttributes().build());
        event.put(MARCH_HARE.get(), MarchHareEntity.createAttributes().build());
        event.put(BLUE_CATERPILLAR.get(), BlueCaterpillarEntity.createAttributes().build());
        event.put(QUEEN_OF_HEARTS.get(), QueenOfHeartsEntity.createAttributes().build());
        event.put(JABBERWOCK.get(), JabberwockEntity.createAttributes().build());
        event.put(CHESS_PIECE.get(), ChessPieceEntity.createAttributes().build());
        event.put(TWEEDLE_TWIN.get(), TweedleTwinEntity.createAttributes().build());
        event.put(HUMPTY_DUMPTY.get(), HumptyDumptyEntity.createAttributes().build());
        event.put(DORMOUSE.get(), DormouseEntity.createAttributes().build());
        event.put(CROQUET_HEDGEHOG.get(), CroquetHedgehogEntity.createAttributes().build());
        event.put(DODO.get(), DodoEntity.createAttributes().build());
        event.put(MOCK_TURTLE.get(), MockTurtleEntity.createAttributes().build());
        event.put(GRYPHON.get(), GryphonEntity.createAttributes().build());
        event.put(WHITE_QUEEN.get(), WhiteQueenEntity.createAttributes().build());
        event.put(RED_QUEEN.get(), RedQueenEntity.createAttributes().build());
    }

    public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(WHITE_RABBIT.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::checkWonderlandSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(CARD_SOLDIER.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::checkWonderlandSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(CHESHIRE_CAT.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::checkWonderlandSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(MAD_HATTER.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::checkWonderlandSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(MARCH_HARE.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::checkWonderlandSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(BLUE_CATERPILLAR.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::checkWonderlandSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(CHESS_PIECE.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::checkWonderlandSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(TWEEDLE_TWIN.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::checkWonderlandSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(DORMOUSE.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::checkWonderlandSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(CROQUET_HEDGEHOG.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::checkWonderlandSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(DODO.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::checkWonderlandSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(MOCK_TURTLE.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::checkWonderlandSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(GRYPHON.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::checkWonderlandSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(WHITE_QUEEN.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::checkWonderlandSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(RED_QUEEN.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::checkWonderlandSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    public static boolean checkWonderlandSpawnRules(
            EntityType<? extends Mob> entityType,
            ServerLevelAccessor level,
            MobSpawnType spawnType,
            BlockPos pos,
            RandomSource random
    ) {
        return !level.getBlockState(pos.below()).isAir()
                && level.getBlockState(pos.below()).isSolidRender(level, pos.below());
    }
}
