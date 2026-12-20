package com.loliprincessnina.sakuramemorial.datagen;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.entity.ModEntities;
import com.loliprincessnina.sakuramemorial.util.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModEntityTypeTagsProvider extends EntityTypeTagsProvider {

    public ModEntityTypeTagsProvider(PackOutput output,
                                     CompletableFuture<HolderLookup.Provider> lookupProvider,
                                     @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, SakuraMemorial.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // Ice projectiles: never deflected by Icy; heal Icy on impact (min +1.0F)
        tag(ModTags.EntityTypes.ICE_PROJECTILES)
                .add(ModEntities.ICY_BOLT.get())
                .add(EntityType.SNOWBALL);

        // Icy is permanently immune to powder snow / freezing effects
        tag(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES)
                .add(ModEntities.ICY.get());

        // Mark IcyBolt as an impact projectile for standard vanilla/mod interactions
        tag(EntityTypeTags.IMPACT_PROJECTILES)
                .add(ModEntities.ICY_BOLT.get());
    }
}
