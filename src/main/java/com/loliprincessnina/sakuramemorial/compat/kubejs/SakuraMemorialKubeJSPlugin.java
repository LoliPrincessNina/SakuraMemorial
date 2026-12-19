package com.loliprincessnina.sakuramemorial.compat.kubejs;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchemaRegistry;
import net.minecraft.resources.ResourceLocation;

/**
 * Soft-dependency KubeJS 7.2 plugin discovered via META-INF/services ONLY when KubeJS is installed.
 */
public class SakuraMemorialKubeJSPlugin implements KubeJSPlugin {

    @Override
    public void registerRecipeSchemas(RecipeSchemaRegistry registry) {
        registry.register(
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "machine_processing"),
                SakuraMachineRecipeSchema.GENERIC_SCHEMA
        );
        for (SakuraMachineType machineType : SakuraMachineType.values()) {
            if (machineType == SakuraMachineType.SAKURA_GALVANIZER || machineType == SakuraMachineType.SAKURA_GENERATOR) {
                continue;
            }
            registry.register(
                    ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, machineType.getId()),
                    SakuraMachineRecipeSchema.PER_MACHINE_SCHEMA
            );
        }
    }
}
