package com.sakurarina.sakuramemorial.compat.kubejs;

import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentTypeRegistry;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import dev.latvian.mods.kubejs.script.TypeWrapperRegistry;
import net.minecraft.resources.ResourceLocation;

/**
 * Soft-dependency KubeJS 7.2 (2101) plugin discovered exclusively via SPI
 * ({@code META-INF/services/dev.latvian.mods.kubejs.plugin.KubeJSPlugin}) ONLY when KubeJS is loaded.
 * <p>
 * All KubeJS references are strictly isolated to {@code com.sakurarina.sakuramemorial.compat.kubejs}.
 */
public class SakuraMemorialKubeJSPlugin implements KubeJSPlugin {

    @Override
    public void registerRecipeComponents(RecipeComponentTypeRegistry registry) {
        registry.register(GenericKeyComponent.TYPE);
        registry.register(ChemicalStackComponent.TYPE);
        registry.register(SakuraMachineRecipeSchema.MACHINE_TYPE);
        registry.register(PermafrostPantheonRecipeSchema.REQUIREMENT_TYPE);
        registry.register(PermafrostPantheonRecipeSchema.MIN_TIER_TYPE);
    }

    @Override
    public void registerTypeWrappers(TypeWrapperRegistry registry) {
        registry.register(GenericStack.class, GenericKeyComponent::wrapFromContext);
        registry.register(ChemicalStackSpec.class, ChemicalStackComponent::wrapObject);
    }

    @Override
    public void registerBindings(BindingRegistry bindings) {
        bindings.add("SakuraKey", SakuraKeyBinding.INSTANCE);
        bindings.add("SakuraInfinite", SakuraInfiniteBinding.INSTANCE);
    }

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        // 1. Generic singleblock machine processing serializer (machine_processing)
        registry.register(
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "machine_processing"),
                SakuraMachineRecipeSchema.GENERIC_SCHEMA
        );

        // 2. All 18 per-machine serializers (dedicated schema for refactored Dreamweaver)
        for (SakuraMachineType machineType : SakuraMachineType.values()) {
            if (machineType == SakuraMachineType.SAKURA_GALVANIZER || machineType == SakuraMachineType.SAKURA_GENERATOR) {
                continue;
            }
            registry.register(
                    ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, machineType.getId()),
                    machineType == SakuraMachineType.SAKURA_DREAMWEAVER
                            ? SakuraMachineRecipeSchema.DREAMWEAVER_SCHEMA
                            : SakuraMachineRecipeSchema.PER_MACHINE_SCHEMA
            );
        }

        // 3. Endgame Permafrost Pantheon multiblock serializer (permafrost_pantheon)
        registry.register(
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "permafrost_pantheon"),
                PermafrostPantheonRecipeSchema.SCHEMA
        );
    }
}
