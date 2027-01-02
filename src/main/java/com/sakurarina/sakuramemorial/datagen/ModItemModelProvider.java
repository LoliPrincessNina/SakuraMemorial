package com.sakurarina.sakuramemorial.datagen;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModItemModelProvider extends ItemModelProvider {

    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, SakuraMemorial.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        ModItems.ALL_ITEMS.forEach(item -> {
            if (item.get() == ModItems.CRYO_SABER.get()) {
                registerCryoSaberModels();
                return;
            }
            if (item.get() == ModItems.AURORA_BOW.get()) {
                registerAuroraBowModels();
                return;
            }
            if (item.get() == ModItems.COSMILITE_OMNI_TOOL.get()) {
                registerCosmiliteOmniToolModels();
                return;
            }
            if (item.get() instanceof com.sakurarina.sakuramemorial.item.MemorialRiuriArmorItem) {
                registerMemorialRiuriArmorModel(item.getId().getPath());
                return;
            }
            if (item.getId().getPath().equals("cryo_soul")) {
                registerCryoSoulModels();
                return;
            }
            if (item.get() == ModItems.CHRONO_WEATHER_STAFF.get()) {
                ItemModelBuilder offline = withExistingParent("chrono_weather_staff_offline", "item/handheld")
                        .texture("layer0", modLoc("item/chrono_weather_staff_offline"));
                withExistingParent("chrono_weather_staff", "item/handheld")
                        .texture("layer0", modLoc("item/chrono_weather_staff"))
                        .override()
                        .predicate(modLoc("offline"), 1.0F)
                        .model(offline)
                        .end();
                return;
            }
            if (item.get() == ModItems.DREAMWAND.get()) {
                applyTopLeftHandheldTransforms(
                        withExistingParent("dreamwand", "item/generated")
                                .texture("layer0", modLoc("item/dreamwand"))
                );
                return;
            }
            if (item.get() == ModItems.SAKURA_MEMORIAL_CABLE.get()) {
                registerSakuraMemorialCableModel();
                return;
            }
            if (item.get() instanceof com.sakurarina.sakuramemorial.item.EnvironmentCardItem) {
                String path = item.getId().getPath();
                withExistingParent(path, "item/generated")
                        .texture("layer0", modLoc("item/" + path))
                        .texture("layer1", modLoc("item/" + path + "_overlay"));
                return;
            }
            if (item.get() instanceof com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellItem) {
                String path = item.getId().getPath();
                withExistingParent(path, "item/generated")
                        .texture("layer0", modLoc("item/cell/infinite_cell_base"))
                        .texture("layer1", modLoc("item/cell/infinite_cell_overlay"));
                return;
            }
            String path = item.getId().getPath();
            // Skip items that already have a hand-authored model in src/main/resources
            if (existingFileHelper.exists(modLoc("models/item/" + path + ".json"), PackType.CLIENT_RESOURCES)) {
                return;
            }
            String parent = (item.get() == ModItems.MEMORIAL_STAFF.get()
                    || item.get() == ModItems.VORPAL_SWORD.get()
                    || item.get() == ModItems.FLAMINGO_MALLET.get()
                    || item.get() == ModItems.CHESHIRE_PHASE_LINKER.get())
                    ? "item/handheld" : "item/generated";
            // Blank and unconfigured filled modules both use the blank module base texture
            String texturePath = (item.get() == ModItems.FILLED_MODULE.get() || item.get() == ModItems.BLANK_MODULE.get())
                    ? "blank" : path;
            if (!existingFileHelper.exists(modLoc("textures/item/" + texturePath + ".png"), PackType.CLIENT_RESOURCES)) {
                return;
            }
            withExistingParent(path, parent)
                    .texture("layer0", modLoc("item/" + texturePath));
        });
    }

    /**
     * Cryo-Saber textures intentionally point UP-LEFT (blade) to DOWN-RIGHT (hilt),
     * opposite to vanilla's top-right handheld orientation. Apply mirrored Y/Z handheld
     * transforms so first-person and third-person grip aligns with the hilt, while GUI
     * icons retain the iconic top-left blade silhouette.
     */
    private void registerCryoSaberModels() {
        ItemModelBuilder shortBlade = applyTopLeftHandheldTransforms(
                withExistingParent("cryo_saber_short", "item/generated")
                        .texture("layer0", modLoc("item/cryo_saber_short"))
        );

        ItemModelBuilder degraded = applyTopLeftHandheldTransforms(
                withExistingParent("cryo_saber_degraded", "item/generated")
                        .texture("layer0", modLoc("item/cryo_saber_degraded"))
        );

        applyTopLeftHandheldTransforms(
                withExistingParent("cryo_saber", "item/generated")
                        .texture("layer0", modLoc("item/cryo_saber"))
        )
                .override()
                .predicate(modLoc("blade_state"), 1.0F)
                .model(shortBlade)
                .end()
                .override()
                .predicate(modLoc("blade_state"), 2.0F)
                .model(degraded)
                .end();
    }

    /**
     * Aurora Bow uses animated glowing textures with bow pulling stages (0/1/2) when powered
     * and switches to a dim static texture ({@code aurora_bow_unpowered}) when unpowered.
     */
    private void registerAuroraBowModels() {
        ItemModelBuilder pulling0 = withExistingParent("aurora_bow_pulling_0", "item/bow")
                .texture("layer0", modLoc("item/aurora_bow_pulling_0"));
        ItemModelBuilder pulling1 = withExistingParent("aurora_bow_pulling_1", "item/bow")
                .texture("layer0", modLoc("item/aurora_bow_pulling_1"));
        ItemModelBuilder pulling2 = withExistingParent("aurora_bow_pulling_2", "item/bow")
                .texture("layer0", modLoc("item/aurora_bow_pulling_2"));
        ItemModelBuilder unpowered = withExistingParent("aurora_bow_unpowered", "item/bow")
                .texture("layer0", modLoc("item/aurora_bow_unpowered"));

        withExistingParent("aurora_bow", "item/bow")
                .texture("layer0", modLoc("item/aurora_bow"))
                .override()
                .predicate(mcLoc("pulling"), 1.0F)
                .model(pulling0)
                .end()
                .override()
                .predicate(mcLoc("pulling"), 1.0F)
                .predicate(mcLoc("pull"), 0.45F)
                .model(pulling1)
                .end()
                .override()
                .predicate(mcLoc("pulling"), 1.0F)
                .predicate(mcLoc("pull"), 0.9F)
                .model(pulling2)
                .end()
                .override()
                .predicate(modLoc("offline"), 1.0F)
                .model(unpowered)
                .end();
    }

    /**
     * Cosmilite Omni-Tool uses an animated glowing energy blade when powered and switches to a static
     * retracted emitter frame model ({@code cosmilite_omni_tool_offline}) when unpowered.
     */
    private void registerCosmiliteOmniToolModels() {
        ItemModelBuilder offline = withExistingParent("cosmilite_omni_tool_offline", "item/handheld")
                .texture("layer0", modLoc("item/cosmilite_omni_tool_offline"));

        withExistingParent("cosmilite_omni_tool", "item/handheld")
                .texture("layer0", modLoc("item/cosmilite_omni_tool"))
                .override()
                .predicate(modLoc("offline"), 1.0F)
                .model(offline)
                .end();
    }

    /**
     * Memorial Riuri Armor pieces display a flowing animated Riuri wireframe when powered
     * and switch to a static wireframe ({@code <name>_offline}) when unpowered.
     */
    private void registerMemorialRiuriArmorModel(String path) {
        ItemModelBuilder offline = withExistingParent(path + "_offline", "item/generated")
                .texture("layer0", modLoc("item/" + path + "_offline"));

        withExistingParent(path, "item/generated")
                .texture("layer0", modLoc("item/" + path))
                .override()
                .predicate(modLoc("offline"), 1.0F)
                .model(offline)
                .end();
    }

    /**
     * Cryo-Soul displays an animated glowing ice spirit when powered (&gt; 0 AE)
     * and switches to a static dim silhouette ({@code cryo_soul_offline}) when unpowered (0 AE).
     */
    private void registerCryoSoulModels() {
        ItemModelBuilder offline = withExistingParent("cryo_soul_offline", "item/generated")
                .texture("layer0", modLoc("item/cryo_soul_offline"));

        withExistingParent("cryo_soul", "item/generated")
                .texture("layer0", modLoc("item/cryo_soul"))
                .override()
                .predicate(modLoc("offline"), 1.0F)
                .model(offline)
                .end();
    }

    /**
     * Sakura Memorial Cable uses AE2's exact 3D {@code ae2:item/smart_cable_base} item model
     * with bespoke Sakura Memorial pearlescent-pink / crystal-cyan base and channel strip textures
     * so its inventory, hotbar, and handheld appearance matches vanilla AE2 Smart Cables.
     */
    private void registerSakuraMemorialCableModel() {
        getBuilder("sakura_memorial_cable")
                .parent(new ModelFile.UncheckedModelFile(ResourceLocation.parse("ae2:item/smart_cable_base")))
                .texture("base", modLoc("part/cable/smart/sakura_memorial"))
                .texture("channelsOdd", modLoc("part/cable/smart/sakura_memorial_channels_odd"))
                .texture("channelsEven", modLoc("part/cable/smart/sakura_memorial_channels_even"));
    }

    private static ItemModelBuilder applyTopLeftHandheldTransforms(ItemModelBuilder builder) {
        builder.transforms()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
                .rotation(0, 90, -55)
                .translation(0, 4.0F, 0.5F)
                .scale(0.85F, 0.85F, 0.85F)
                .end()
                .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
                .rotation(0, -90, 55)
                .translation(0, 4.0F, 0.5F)
                .scale(0.85F, 0.85F, 0.85F)
                .end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
                .rotation(0, 90, -25)
                .translation(1.13F, 3.2F, 1.13F)
                .scale(0.68F, 0.68F, 0.68F)
                .end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
                .rotation(0, -90, 25)
                .translation(1.13F, 3.2F, 1.13F)
                .scale(0.68F, 0.68F, 0.68F)
                .end();
        return builder;
    }
}
