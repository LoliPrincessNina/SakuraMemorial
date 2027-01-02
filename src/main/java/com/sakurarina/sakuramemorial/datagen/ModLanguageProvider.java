package com.sakurarina.sakuramemorial.datagen;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

import java.util.HashMap;
import java.util.Map;

public class ModLanguageProvider extends LanguageProvider {

    private final String locale;

    public ModLanguageProvider(PackOutput output, String locale) {
        super(output, SakuraMemorial.MOD_ID, locale);
        this.locale = locale;
    }

    @Override
    protected void addTranslations() {
        if (locale.equals("zh_tw")) {
            addTraditionalChineseTranslations();
        } else if (locale.equals("zh_cn")) {
            addSimplifiedChineseTranslations();
        } else {
            addEnglishTranslations();
        }
    }

    private void addEnglishTranslations() {
        add("itemGroup.sakuramemorial", "AE2: Sakura Memorial");
        add("sakuramemorial.mod_name", "AE2: Sakura Memorial");
        add("creativetab.sakuramemorial.items_tab", "AE2: Sakura Memorial");
        add("creativetab.sakuramemorial.tools_tab", "AE2: Sakura Memorial - Modules & Upgrades");

        ModItems.ALL_ITEMS.forEach(item -> {
            String path = item.getId().getPath();
            if (path.equals("cryo_saber")
                    || path.equals("aurora_bow")
                    || path.equals("cosmilite_omni_tool")
                    || path.equals("memorial_riuri_veil")
                    || path.equals("memorial_riuri_plume")
                    || path.equals("memorial_riuri_silks")
                    || path.equals("memorial_riuri_chimes")
                    || path.equals("cryo_soul")
                    || path.equals("sakura_memorial_cell_housing")
                    || path.equals("creative_sakura_memorial_cell")
                    || path.equals("wireless_mnemosyne_terminal")
                    || path.equals("sakura_memorial_cable")
                    || path.startsWith("sakura_memorial_storage_")
                    || path.startsWith("portable_sakura_memorial_cell_")
                    || path.startsWith("infinite_cell_")
                    || path.equals("custom_infinite_cell")
                    || path.equals("acolyte_relic")
                    || path.equals("sakura_relic")
                    || path.equals("glacial_relic")
                    || path.equals("astral_relic")
                    || path.equals("memorial_relic")
                    || path.equals("miracle_relic")
                    || path.equals("white_rabbit_egg")
                    || path.equals("looking_glass_crystal")
                    || path.equals("the_community")
                    || path.equals("hizakura_ingot")
                    || path.equals("dream_ashes")
                    || path.equals("exo_prism")
                    || path.equals("yuzakura_ingot")
                    || path.equals("myriad_feast")
                    || path.equals("hyakka_crown")
                    || path.equals("banboku_heart")
                    || path.equals("bountiful_sheaf")
                    || path.equals("evergrowing_soil")
                    || path.equals("celestial_wood")
                    || path.equals("calabash_vine")
                    || path.equals("elemental_core")
                    || path.equals("shinra_essence")
                    || path.equals("life_ring")
                    || path.equals("water_repelling_pearl")
                    || path.equals("thermal_tracker")
                    || isAliceWonderlandItemPath(path)) {
                return;
            }
            add(item.get(), toItemDisplayName(path));
        });
        add(ModItems.CRYO_SABER.get(), "Cryo-Saber");
        add(ModItems.AURORA_BOW.get(), "Aurora Bow");
        add(ModItems.COSMILITE_OMNI_TOOL.get(), "Cosmilite Omni-Tool");
        add(ModItems.MEMORIAL_RIURI_VEIL.get(), "Memorial Riuri Veil");
        add(ModItems.MEMORIAL_RIURI_PLUME.get(), "Memorial Riuri Plume");
        add(ModItems.MEMORIAL_RIURI_SILKS.get(), "Memorial Riuri Silks");
        add(ModItems.MEMORIAL_RIURI_CHIMES.get(), "Memorial Riuri Chimes");
        add("item.sakuramemorial.cryo_soul", "Cryo-Soul");
        add("curios.identifier.cryo_soul", "Cryo-Soul");
        add("curios.modifiers.cryo_soul", "When equipped in Cryo-Soul:");
        add("curios.identifier.mnemosyne_terminal", "Mnemosyne Wireless Terminal");
        add("curios.modifiers.mnemosyne_terminal", "When equipped in Mnemosyne Wireless Terminal:");
        add("curios.identifier.pocket_watch", "Pocket Watch");
        add("curios.modifiers.pocket_watch", "When equipped in Pocket Watch:");
        add(ModItems.ACOLYTE_RELIC.get(), "Acolyte's Devout Pact");
        add(ModItems.SAKURA_RELIC.get(), "Votary's Sakura Oath");
        add(ModItems.GLACIAL_RELIC.get(), "Priest's Glacial Emblem");
        add(ModItems.ASTRAL_RELIC.get(), "Envoy's Astral Seal");
        add(ModItems.MEMORIAL_RELIC.get(), "Saint's Memorial Reliquary");
        add(ModItems.MIRACLE_RELIC.get(), "Oracle's Miracle Diadem");

        ModBlocks.ALL_BLOCKS.forEach(block -> {
            String path = block.getId().getPath();
            if (path.startsWith("energy_cell_")) {
                String tier = path.substring("energy_cell_".length());
                add(block.get(), Character.toUpperCase(tier.charAt(0)) + tier.substring(1).toLowerCase() + " Energy Cell");
                return;
            }
            if (path.startsWith("mnemosyne_")
                    || path.equals("permafrost_pantheon_lightning_collapse_matrix_unit")
                    || path.equals("permafrost_pantheon_multiplication_unit")
                    || isAliceWonderlandBlockPath(path)) {
                return;
            }
            add(block.get(), toDisplayName(path));
        });

        add("gui.sakuramemorial.energy", "AE Energy: %s / %s AE");
        add("gui.sakuramemorial.grid_online", "ME Network: Online");
        add("gui.sakuramemorial.big_amount.digits", "%s digits");
        add("gui.sakuramemorial.grid_offline", "ME Network: Offline");
        add("gui.sakuramemorial.fluid_input", "Input Fluid Tank");
        add("gui.sakuramemorial.fluid_output", "Output Fluid Tank");
        add("gui.sakuramemorial.fluid_fuel", "Fuel Fluid Tank");
        add("gui.sakuramemorial.fluid_coolant", "Coolant Tank");
        add("gui.sakuramemorial.fluid_coolant_hint", "Water: 1.5x | Glacial Aether: 16x");
        add("gui.sakuramemorial.fluid_coolant_mult", "Efficiency Multiplier: %sx");
        add("gui.sakuramemorial.chemical_input", "Input Chemical Tank");
        add("gui.sakuramemorial.chemical_fuel_tank", "Chemical Fuel Tank");
        add("gui.sakuramemorial.chemical_output", "Output Chemical Tank");
        add("gui.sakuramemorial.fluid_empty", "Empty (0 / %s mB)");
        add("gui.sakuramemorial.current_mode", "Mode: %s");
        add("gui.sakuramemorial.priority", "Priority");
        add("gui.sakuramemorial.export_input_ae", "Export Inputs to ME Network");
        add("gui.sakuramemorial.export_output_ae", "Export Outputs to ME Network");
        add("gui.sakuramemorial.ae_export_priority.ae_first", "Export Priority: ME Network First");
        add("gui.sakuramemorial.ae_export_priority.io_first", "Export Priority: Machine Side IO First");
        add("gui.sakuramemorial.ae_export_priority.hint", "Click to switch export priority");
        add("gui.sakuramemorial.clear_tank", "Clear Tank");
        add("gui.sakuramemorial.clear_tank.confirm", "Click again to confirm clear");
        add("gui.sakuramemorial.clear_tank.shift_hint", "Shift + Left-Click to clear immediately");
        add("gui.sakuramemorial.redstone.title", "Redstone Mode: %s");
        add("gui.sakuramemorial.redstone.hint", "Left/Right-Click to cycle mode");
        add("gui.sakuramemorial.redstone.ignore", "Ignore");
        add("gui.sakuramemorial.redstone.high", "Active with Signal");
        add("gui.sakuramemorial.redstone.low", "Active without Signal");
        add("gui.sakuramemorial.redstone.pulse", "Active on Pulse");
        add("gui.sakuramemorial.whitelist.title", "Recipe Whitelist (16 Slots)");
        add("gui.sakuramemorial.whitelist.active", "Active (default matching overridden)");
        add("gui.sakuramemorial.whitelist.inactive", "Empty (using default pre-sorted matching)");
        add("gui.sakuramemorial.whitelist.empty_slot", "Empty Whitelist Slot");
        add("gui.sakuramemorial.whitelist.slot_hint", "Left-Click: Set / Right-Click: Clear / JEI Drag");
        add("gui.sakuramemorial.whitelist.match_components.on", "Match Components");
        add("gui.sakuramemorial.whitelist.match_components.off", "Ignore Components");
        add("gui.sakuramemorial.whitelist.match_components.desc_on", "Whitelist items with custom components must match exact item data.");
        add("gui.sakuramemorial.whitelist.match_components.desc_off", "Matches normal items by item ID only, ignoring durability/energy/names.");
        add("gui.sakuramemorial.whitelist.match_components.forced_hint", "Component-driven items (modules, potions, singularities, spawners, etc.) always match components.");
        add("gui.sakuramemorial.auto_balance.on", "Auto-Balance: ON");
        add("gui.sakuramemorial.auto_balance.off", "Auto-Balance: OFF");
        add("tooltip.sakuramemorial.common.on", "ON");
        add("tooltip.sakuramemorial.common.off", "OFF");
        add("tooltip.sakuramemorial.machine.saved_config", "Saved Configuration");
        add("tooltip.sakuramemorial.sakura_generator", "Generator that passively outputs 100 AE/t and can also burn solid or fluid fuels.");
        add("tooltip.sakuramemorial.sakura_galvanizer", "Simultaneously charges all FE- and AE-rechargeable items and tools across every slot.");
        add("tooltip.sakuramemorial.sakura_forger", "Crafts function modules for all Sakura Memorial machines.");
        add("tooltip.sakuramemorial.sakura_vacuum_station", "Extracts fluids and chemicals from buckets, tanks, and containers into internal storage.");
        add("tooltip.sakuramemorial.sakura_bottling_station", "Rapidly fills empty buckets and containers with stored fluids or chemicals.");
        add("tooltip.sakuramemorial.sakura_mixer", "Consumes water and brewing ingredients to automatically brew potions in batches.");
        add("tooltip.sakuramemorial.sakura_tideveil", "Consumes water to fish automatically; an enchanted fishing rod applies Luck of the Sea and Lure.");
        add("tooltip.sakuramemorial.sakura_harmonizer", "Unifies and converts items sharing the same tag or ore dictionary into a target variant.");
        add("tooltip.sakuramemorial.sakura_emporium", "Insert a profession module to automatically execute villager trades in batches.");
        add("tooltip.sakuramemorial.sakura_starbreaker", "Automatically breaks input blocks using installed tools, honoring Fortune and Silk Touch.");
        add("tooltip.sakuramemorial.sakura_polymerizer", "Used to smelt alloys and craft processors.");
        add("tooltip.sakuramemorial.sakura_refluentor", "Handles all charging recipes and cross-mod in-world transformation recipes.");
        add("tooltip.sakuramemorial.sakura_calciner", "Insert a matching module to rapidly run smelting, blasting, smoking, and campfire recipes.");
        add("tooltip.sakuramemorial.sakura_germinator", "Mass-produces trees, crops, coral, and other plants as well as crystal-related items.");
        add("tooltip.sakuramemorial.sakura_disintegrator", "Rapidly crushes items or decomposes modules to efficiently extract dusts and byproducts.");
        add("tooltip.sakuramemorial.sakura_phasor", "Handles phase and state transition recipes, plus selected Mekanism recipes.");
        add("tooltip.sakuramemorial.sakura_synthesizer", "Handles all recipes requiring inscriber presses or molds.");
        add("tooltip.sakuramemorial.sakura_collapsor", "Condenses large amounts of excess items and fluids into Matter Balls and Singularities.");
        add("tooltip.sakuramemorial.sakura_dreamweaver", "Handles recipes involving AE Keys or multi-fluid/chemical inputs and outputs.");
        add("tooltip.sakuramemorial.sakura_fabricator", "Features a massive 9x9 input grid supporting Draconic Evolution Fusion Crafting, Avaritia, Extended Crafting, and other high-input recipes.");
        add("tooltip.sakuramemorial.sakura_memorial_drive", "High-capacity ME Drive with 40 storage cell slots.");
        add("tooltip.sakuramemorial.sakura_memorial_pattern_provider", "54-slot atomic Pattern Provider with native Sakura Memorial machine & custom AE Key support.");
        add("tooltip.sakuramemorial.sakura_memorial_interface", "36-slot (9x4) generic ME Interface supporting items, fluids, chemicals, Sakura Memorial Keys, and CPU-first returns.");
        add("gui.sakuramemorial.pattern_provider.blocking_on", "Blocking Mode: ON (Skip occupied targets)");
        add("gui.sakuramemorial.pattern_provider.blocking_off", "Blocking Mode: OFF");
        add("gui.sakuramemorial.pattern_provider.lock_none", "Lock Mode: Disabled");
        add("gui.sakuramemorial.pattern_provider.lock_until_returned", "Lock Mode: Until Primary Output Returned");
        add("gui.sakuramemorial.pattern_provider.lock_until_redstone_high", "Lock Mode: Wait for Redstone HIGH");
        add("gui.sakuramemorial.pattern_provider.lock_until_redstone_low", "Lock Mode: Wait for Redstone LOW");
        add("gui.sakuramemorial.pattern_provider.dir_facing", "Push Direction: Facing Only");
        add("gui.sakuramemorial.pattern_provider.dir_all", "Push Direction: All Sides (Facing First)");
        add("gui.sakuramemorial.pattern_provider.terminal_visible", "Pattern Access Terminal: Visible");
        add("gui.sakuramemorial.pattern_provider.terminal_hidden", "Pattern Access Terminal: Hidden");
        add("gui.sakuramemorial.pattern_provider.unlock", "Click to clear current lock");
        add("gui.sakuramemorial.encoding.upload_wonderland", "Upload pattern to Sakura Wonderland");
        add("gui.sakuramemorial.encoding.upload_wonderland_no_unit", "Sakura Wonderland has no Upload Unit installed");
        add("gui.sakuramemorial.encoding.upload_pantheon", "Upload pattern to Permafrost Pantheon");
        add("gui.sakuramemorial.encoding.upload_pantheon_no_unit", "Permafrost Pantheon has no Upload Unit installed");
        add("message.sakuramemorial.upload.empty", "No encoded pattern in the encoding slot.");
        add("message.sakuramemorial.upload.wonderland_success", "Uploaded pattern to Sakura Wonderland.");
        add("message.sakuramemorial.upload.wonderland_duplicate", "Upload skipped: an identical pattern already exists in Sakura Wonderland.");
        add("message.sakuramemorial.upload.wonderland_invalid", "Upload rejected: Sakura Wonderland only accepts valid molecular assembly patterns.");
        add("message.sakuramemorial.upload.wonderland_full", "Upload failed: all Sakura Wonderland Pattern Units are full.");
        add("message.sakuramemorial.upload.wonderland_no_unit", "Upload failed: Sakura Wonderland has no Upload Unit installed.");
        add("message.sakuramemorial.upload.wonderland_offline", "Upload failed: no active formed Sakura Wonderland found on this network.");
        add("message.sakuramemorial.upload.pantheon_success", "Uploaded pattern to Permafrost Pantheon.");
        add("message.sakuramemorial.upload.pantheon_duplicate", "Upload skipped: an identical pattern already exists in Permafrost Pantheon.");
        add("message.sakuramemorial.upload.pantheon_invalid", "Upload rejected: not an accepted Permafrost Pantheon processing pattern.");
        add("message.sakuramemorial.upload.pantheon_missing_module", "Upload rejected: Permafrost Pantheon is missing the required Module for this pattern.");
        add("message.sakuramemorial.upload.pantheon_missing_catalyst", "Upload rejected: Permafrost Pantheon is missing the required Catalyst item for this pattern.");
        add("message.sakuramemorial.upload.pantheon_auto_module", "Auto-installed required Module from ME network: %s");
        add("message.sakuramemorial.upload.pantheon_auto_catalyst", "Auto-installed required Catalyst from ME network: %s");
        add("message.sakuramemorial.upload.pantheon_missing_module_detail", "Missing Module: %s");
        add("message.sakuramemorial.upload.pantheon_missing_module_any", "Missing Module (any one of): %s");
        add("message.sakuramemorial.upload.pantheon_missing_catalyst_detail", "Missing Catalyst: %s");
        add("message.sakuramemorial.upload.pantheon_missing_catalyst_any", "Missing Catalyst (any one of): %s");
        add("message.sakuramemorial.upload.pantheon_open_craft", "Found crafting pattern for %s — opening craft order screen (will auto-install upon completion).");
        add("message.sakuramemorial.upload.pantheon_auto_module_pos", "Auto-installed Module: %s (%s | Unit Free %s / Total Free %s)");
        add("message.sakuramemorial.upload.pantheon_auto_catalyst_pos", "Auto-installed Catalyst: %s (%s | Unit Free %s / Total Free %s)");
        add("message.sakuramemorial.upload.pos_slots", "Pos (%s) | Unit Free %s / Total Free %s");
        add("message.sakuramemorial.upload.quantum_full", "All Mnemosyne Quantum Crafter Units are full.");
        add("message.sakuramemorial.upload.quantum_invalid", "Not a valid Molecular Assembler pattern (crafting / stonecutting / smithing only).");
        add("message.sakuramemorial.upload.quantum_duplicate", "An identical pattern already exists in Mnemosyne Quantum Crafter Units.");
        add("message.sakuramemorial.upload.no_blank_pattern", "No Blank Patterns available in terminal or ME network.");
        add("message.sakuramemorial.upload.toast.success_wonderland", "[Sakura Memorial] Uploaded pattern to Sakura Wonderland");
        add("message.sakuramemorial.upload.toast.success_pantheon", "[Sakura Memorial] Uploaded pattern to Permafrost Pantheon");
        add("message.sakuramemorial.upload.toast.success_quantum", "[Sakura Memorial] Uploaded pattern to Mnemosyne Quantum Crafter");
        add("message.sakuramemorial.upload.toast.pantheon_post_craft", "[Sakura Memorial] Permafrost Pantheon auto-installed prerequisite");
        add("message.sakuramemorial.upload.toast.fail_wonderland", "[Sakura Memorial] Upload to Sakura Wonderland failed");
        add("message.sakuramemorial.upload.toast.fail_pantheon", "[Sakura Memorial] Upload to Permafrost Pantheon failed");
        add("message.sakuramemorial.upload.toast.fail_quantum", "[Sakura Memorial] Upload to Mnemosyne Quantum Crafter failed");
        add("message.sakuramemorial.upload.chat.success_pantheon", "[Sakura Memorial] Uploaded pattern to Permafrost Pantheon (%s) | Unit Free %s / Total Free %s");
        add("message.sakuramemorial.upload.chat.pantheon_post_craft_module", "[Sakura Memorial] Permafrost Pantheon auto-installed Module: %s (%s | Unit Free %s / Total Free %s)");
        add("message.sakuramemorial.upload.chat.pantheon_post_craft_catalyst", "[Sakura Memorial] Permafrost Pantheon auto-installed Catalyst: %s (%s | Unit Free %s / Total Free %s)");
        add("message.sakuramemorial.upload.chat.fail_prefix", "%s: %s");
        add("message.sakuramemorial.upload.pantheon_full", "Upload failed: all Permafrost Pantheon Pattern Units are full.");
        add("message.sakuramemorial.upload.pantheon_no_unit", "Upload failed: Permafrost Pantheon has no Upload Unit installed.");
        add("message.sakuramemorial.upload.pantheon_offline", "Upload failed: no active formed Permafrost Pantheon found on this network.");
        add("gui.sakuramemorial.interface.config", "Config (Filter)");
        add("gui.sakuramemorial.interface.storage", "Buffer (Storage)");
        add("gui.sakuramemorial.interface.config_hint", "Middle-click or Cog to set amount | Scroll (Shift=64, Ctrl=1000) | Right-click to clear");
        add("gui.sakuramemorial.interface.config_empty_hint", "Click with item (Right-click fluid container) or drag from JEI");
        add("gui.sakuramemorial.interface.set_amount", "Set Stock Amount");
        add("gui.sakuramemorial.interface.target_amount", "Target: %s");
        add("gui.sakuramemorial.interface.stored_amount", "Stored: %s");
        add("gui.sakuramemorial.interface.clear", "Clear");
        add("gui.sakuramemorial.interface.cancel", "Cancel");
        add("gui.sakuramemorial.interface.confirm", "OK");
        add("gui.sakuramemorial.interface.cpu_priority_on", "CPU Priority Return: ON");
        add("gui.sakuramemorial.interface.cpu_priority_off", "CPU Priority Return: OFF");
        add("gui.sakuramemorial.interface.auto_return_on", "Auto-Return Excess: ON");
        add("gui.sakuramemorial.interface.auto_return_off", "Auto-Return Excess: OFF");
        add("gui.sakuramemorial.planisphere.confirm.bookmarked", "Bookmarked target to JEI");
        add("gui.sakuramemorial.planisphere.confirm.bookmark_failed", "Could not bookmark to JEI");
        add("tooltip.sakuramemorial.machine.whitelist_count", "Whitelist: %s/%s");
        add("tooltip.sakuramemorial.machine.hold_shift", "Hold [Shift] for details");
        add("tooltip.sakuramemorial.machine.io_summary", "IO: %s sides | Auto-In: %s | Auto-Out: %s");
        add("tooltip.sakuramemorial.machine.stored_items", "Stored Items:");
        add("tooltip.sakuramemorial.machine.stored_fluids", "Stored Fluids:");
        add("tooltip.sakuramemorial.machine.more_entries", "  ... and %s more");
        add("gui.sakuramemorial.memory_card.title", "Sakura Memorial Card Configuration");
        add("gui.sakuramemorial.memory_card.section_sync", "Sync Options:");
        add("gui.sakuramemorial.memory_card.sync_io", "IO Config");
        add("gui.sakuramemorial.memory_card.sync_whitelist", "Whitelist");
        add("gui.sakuramemorial.memory_card.sync_redstone", "Redstone Mode");
        add("gui.sakuramemorial.memory_card.sync_auto_balance", "Auto-Balance");
        add("gui.sakuramemorial.memory_card.sync_upgrades", "Upgrade Slots");
        add("gui.sakuramemorial.memory_card.sync_module", "Module Slot");
        add("gui.sakuramemorial.memory_card.paste_mode_exact", "Paste Mode: Exact (Same Machine Only)");
        add("gui.sakuramemorial.memory_card.paste_mode_fuzzy", "Paste Mode: Fuzzy (Any Mod Machine)");
        add("gui.sakuramemorial.memory_card.chain_toggle", "Enable Chain Pasting");
        add("gui.sakuramemorial.memory_card.chain_hint", "Hold Ctrl to force chain pasting");
        add("gui.sakuramemorial.memory_card.chain_limit", "Chain Limit");
        add("gui.sakuramemorial.memory_card.chain_limit_label", "Max Chain Targets (%s - %s):");
        add("gui.sakuramemorial.memory_card.chain_limit_value", "Limit: %s machines");
        add("tooltip.sakuramemorial.memory_card.stored", "Stored Config: %s");
        add("tooltip.sakuramemorial.memory_card.empty", "No Configuration Stored");
        add("tooltip.sakuramemorial.memory_card.wireless_linked", "Linked Wireless Access Point: [%s, %s, %s] (%s)");
        add("tooltip.sakuramemorial.memory_card.wireless_unlinked", "Wireless Network: Unlinked");
        add("tooltip.sakuramemorial.memory_card.sync_items", "Sync: %s");
        add("tooltip.sakuramemorial.memory_card.paste_mode", "Paste Mode: %s");
        add("tooltip.sakuramemorial.memory_card.paste_mode.exact", "Exact");
        add("tooltip.sakuramemorial.memory_card.paste_mode.fuzzy", "Fuzzy");
        add("tooltip.sakuramemorial.memory_card.chain_status", "Chain Paste: %s (Max: %s)");
        add("tooltip.sakuramemorial.memory_card.hint_gui", "Shift + Right-Click Air: Open Config GUI");
        add("tooltip.sakuramemorial.memory_card.hint_use", "Shift+RC Machine: Save | RC: Paste | Ctrl+RC: Chain");
        add("message.sakuramemorial.memory_card.saved", "Saved configuration from %s");
        add("message.sakuramemorial.memory_card.no_config", "Sakura Memorial Card has no saved configuration");
        add("message.sakuramemorial.memory_card.no_sync_option", "No sync options are enabled on the card");
        add("message.sakuramemorial.memory_card.machine_mismatch", "Machine type mismatch (Exact mode requires %s)");
        add("message.sakuramemorial.memory_card.applied_single", "Applied configuration to 1 machine");
        add("message.sakuramemorial.memory_card.applied_chain", "Chain paste complete: configured %s machines");
        add("message.sakuramemorial.memory_card.applied_single_missing", "Applied configuration to 1 machine (%s item(s) missing)");
        add("message.sakuramemorial.memory_card.applied_chain_missing", "Chain paste: configured %s machines (%s item(s) missing)");
        add("gui.sakuramemorial.exact_count", "Amount: %s");
        add("gui.sakuramemorial.not_consumed", "Not Consumed");
        add("jei.sakuramemorial.collapsor.any_item", "Any Junk Item (excludes Matter Ball/Singularity/tools/armor/containers/storage cells/rare items; configurable)");
        add("jei.sakuramemorial.collapsor.any_fluid", "Any Fluid");
        add("gui.sakuramemorial.show_recipes", "Show Recipes");
        add("gui.sakuramemorial.jade.module", "Module: %s");
        add("gui.sakuramemorial.jade.none", "None");
        add("gui.sakuramemorial.jade.progress", "Progress: %s");
        add("gui.sakuramemorial.jade.recipe_label", "Recipe: ");
        add("gui.sakuramemorial.jade.recipe_text", "Recipe: %s");
        add("gui.sakuramemorial.jade.remaining_time", "Remaining: %s");
        add("gui.sakuramemorial.jade.overclock_1t", "⚡ Overclock · 1t");
        add("gui.sakuramemorial.jade.whitelist", "Whitelist Active: %s/%s");
        add("gui.sakuramemorial.jade.whitelist_match_components", "(Match Components)");
        add("gui.sakuramemorial.jade.whitelist_ignore_components", "(Ignore Components)");
        add("gui.sakuramemorial.output_chance", "Chance: %s");
        add("gui.sakuramemorial.slot.dreamweaver_multiplication.title", "Multiplication Card Slot");
        add("gui.sakuramemorial.slot.dreamweaver_multiplication.desc", "Accepts: Multiplication Card (Data Energistics)");
        add("gui.sakuramemorial.slot.dreamweaver_lightning.title", "Lightning Collapse Matrix Slot");
        add("gui.sakuramemorial.slot.dreamweaver_lightning.desc", "Accepts: Lightning Collapse Matrix (AE2LT)");
        add("gui.sakuramemorial.jade.drive_slots", "Cells: %s / %s");
        add("config.jade.plugin_sakuramemorial.machine_info", "Sakura Machine Info");
        add("config.jade.plugin_sakuramemorial.drive_info", "Sakura Drive Info");
        add("config.jade.plugin_sakuramemorial.pattern_provider_info", "Sakura Memorial Pattern Provider Info");
        add("config.jade.plugin_sakuramemorial.interface_info", "Sakura Memorial Interface Info");
        add("config.jade.plugin_sakuramemorial.energy_cell_info", "Sakura Energy Cell Info");
        add("config.jade.plugin_sakuramemorial.structure_protected", "Structure Protection Info");
        add("tooltip.sakuramemorial.jade.from_structure.sakura_block", "Protected Heritage Site. Unauthorized excavation prohibited.");
        add("tooltip.sakuramemorial.jade.from_structure.astral_block", "Crashed Hull Debris. Structurally degraded and unrecoverable.");
        add("gui.sakuramemorial.energy_cell.stored", "Stored: %s / %s AE (%s)");
        add("gui.sakuramemorial.jade.gen_rate", "Generation: %s AE/t");
        add("gui.sakuramemorial.jade.gen_parallel", "Active Fuel Batch: %sx");
        add("gui.sakuramemorial.jade.gen_burn", "Burn Remaining: %s ticks");
        add("gui.sakuramemorial.jade.gen_fluid", "Fuel Fluid: %s (%s mB)");
        add("gui.sakuramemorial.jade.gen_coolant", "Coolant Efficiency: %sx");
        add("gui.sakuramemorial.slot.generator_fuel.title", "Solid Fuel Slot");
        add("gui.sakuramemorial.slot.generator_fuel.desc", "Insert burnable solid fuels (Coal, Charcoal, Blaze Rods, etc.)");
        add("gui.sakuramemorial.slot.generator_fuel.no_bucket", "Buckets & fluid containers are rejected — use the Fuel Fluid Tank");
        add("gui.sakuramemorial.jei.any_mode", "Any Mode");
        add("gui.sakuramemorial.mode.solid_to_fluid", "Solid -> Fluid");
        add("gui.sakuramemorial.mode.fluid_to_solid", "Fluid -> Solid");
        add("gui.sakuramemorial.mode.vaporization", "Liquid -> Gas");
        add("gui.sakuramemorial.mode.condensation", "Gas -> Liquid");
        add("gui.sakuramemorial.mode.sublimation", "Solid -> Gas");
        add("gui.sakuramemorial.mode.deposition", "Gas -> Solid");
        add("gui.sakuramemorial.mode.smelting", "Smelting");
        add("gui.sakuramemorial.mode.blasting", "Blasting");
        add("gui.sakuramemorial.mode.smoking", "Smoking");
        add("gui.sakuramemorial.mode.campfire", "Campfire");
        add("gui.sakuramemorial.mode.crystal_growth", "Crystal Growth");
        add("gui.sakuramemorial.mode.plant_growth", "Plant Growth");
        add("gui.sakuramemorial.mode.condense", "Condense");
        add("gui.sakuramemorial.mode.inscribe", "Synthesize");
        add("gui.sakuramemorial.mode.crushing", "Crushing");
        add("gui.sakuramemorial.mode.decompose", "Decompose");
        add("gui.sakuramemorial.mode.polymerize", "Polymerize");
        add("gui.sakuramemorial.mode.ae_charger", "AE Charger");
        add("gui.sakuramemorial.mode.powah_energizing", "Powah Energizing");
        add("gui.sakuramemorial.mode.fluid_infusion", "Fluid Infusion");
        add("gui.sakuramemorial.mode.dyeing", "Dyeing");
        add("gui.sakuramemorial.mode.enlightening", "Enlightening");
        add("gui.sakuramemorial.mode.atomic_reconstructor", "Atomic Reconstructor");
        add("gui.sakuramemorial.mode.empowerer", "Empowerer");
        add("gui.sakuramemorial.mode.world_transform", "AE In-World Transform");
        add("gui.sakuramemorial.mode.gravity_transform", "Gravity Transform");
        add("gui.sakuramemorial.mode.lightning_transform", "Lightning Transform");
        add("gui.sakuramemorial.mode.data_conversion", "Data Energistics Conversion");
        add("gui.sakuramemorial.mode.crystal_fixer", "Crystal Fixer");
        add("gui.sakuramemorial.mode.brewing", "Brewing");
        add("gui.sakuramemorial.mode.fusion_crafting", "Fusion Crafting");
        add("gui.sakuramemorial.mode.bottling", "Bottling");
        add("gui.sakuramemorial.mode.vacuum", "Vacuum Emptying");
        add("gui.sakuramemorial.mode.forging", "Forging");
        add("gui.sakuramemorial.mode.dreamweaving", "Dreamweaving");
        add("gui.sakuramemorial.mode.fishing", "Fishing");
        add("gui.sakuramemorial.mode.harmonizing", "Harmonizing");
        add("gui.sakuramemorial.mode.trading", "Trading");
        add("gui.sakuramemorial.mode.starbreaking", "Block Breaking");
        add("jei.sakuramemorial.tideveil.rod_hint", "Fishing Rod optional (unconsumed; Luck of the Sea & Lure apply)");
        add("gui.sakuramemorial.ae_key_input", "AE Key Input (View Only)");
        add("gui.sakuramemorial.ae_key_output", "AE Key Output (View Only)");
        add("gui.sakuramemorial.ae_key_empty", "Empty");
        add("gui.sakuramemorial.jade.active_recipe", "Recipe: %s");
        add("gui.sakuramemorial.jade.idle", "Idle");
        add("gui.sakuramemorial.jade.cat_processor", "Inscriber Processor");
        add("gui.sakuramemorial.reserve.title", "ME Reserve Energy");
        add("gui.sakuramemorial.gui_length.title", "GUI Length: %s");
        add("gui.sakuramemorial.gui_length.short", "Short");
        add("gui.sakuramemorial.gui_length.medium", "Medium");
        add("gui.sakuramemorial.gui_length.tall", "Tall");
        add("gui.sakuramemorial.gui_length.full", "FULL");
        add("gui.sakuramemorial.gui_length.hint", "Left-click: next length | Right-click: previous");
        add("gui.sakuramemorial.reserve.input", "Reserve Amount");
        add("gui.sakuramemorial.reserve.hint", "Click to open manual input & quick presets (0..8E)");
        add("gui.sakuramemorial.open_guide", "Open Guide");
        add("item.sakuramemorial.guide", "Sakura Memorial Guide");
        add("gui.sakuramemorial.chemical_disabled", "Disabled (Mekanism not installed)");
        add("gui.sakuramemorial.requires_mekanism", "Requires Mekanism");
        add("key_type.sakuramemorial.memorial_key", "Special Materials");
        add("ae_key.sakuramemorial.sakura_memorial", "Sakura Memorial");
        add("ae_key.sakuramemorial.voltaic_surge", "Voltaic Surge");
        add("ae_key.sakuramemorial.cosmic_reverie", "Cosmic Reverie");
        add("ae_key.sakuramemorial.mortal_devotion", "Mortal Devotion");
        add("ae_key.sakuramemorial.chrono_echo", "Chrono Echo");
        add("ae_key.sakuramemorial.ethereal_haze", "Ethereal Haze");
        add("ae_key.sakuramemorial.weeping_rime", "Weeping Rime");
        add("ae_key.sakuramemorial.abyssal_dread", "Abyssal Dread");
        add("ae_key.sakuramemorial.vitality_prima", "Vitality Prima");
        add("ae_key.sakuramemorial.blight_ichor", "Blight Ichor");
        add("ae_key.sakuramemorial.radiant_gleam", "Radiant Gleam");
        add("ae_key.sakuramemorial.genesis_quintessence", "Genesis Quintessence");
        add("tooltip.sakuramemorial.ae_key.no_usage", "No acquisition method or usage yet");
        add("tooltip.sakuramemorial.ae_key.sakura_memorial", "Wonderland: 1,000 per 64 crafts. Used in Dreamweaver & endgame recipes.");
        add("tooltip.sakuramemorial.ae_key.voltaic_surge", "Astral Spire: 1,000 per 16M AE generated. Converts to AE2LT lightning & Genesis Quintessence.");
        add("tooltip.sakuramemorial.ae_key.cosmic_reverie", "Somnium Planisphere: 1,000 per 64 pattern dispatches. Used for Miracle Relic & Genesis Quintessence.");
        add("tooltip.sakuramemorial.ae_key.mortal_devotion", "Permafrost Pantheon: 1,000 per 32 crafts. Used for Miracle Matter, Relic & Genesis Quintessence.");
        add("tooltip.sakuramemorial.ae_key.chrono_echo", "Dreamweaver (XP Bottle→10) or Plane on XP fluid. Used as XP.");
        add("tooltip.sakuramemorial.ae_key.ethereal_haze", "Plane in mountains (Y>128) facing air. Used for Fathomless Sigil.");
        add("tooltip.sakuramemorial.ae_key.weeping_rime", "Plane in cold biomes on snow/ice/coolants. (Glacial Block 8×)");
        add("tooltip.sakuramemorial.ae_key.abyssal_dread", "Plane in Deep Dark/Soul Valley, or F&A Souls (1:10).");
        add("tooltip.sakuramemorial.ae_key.vitality_prima", "Plane in Flower Forest on flora/leaves, or F&A Blood (1:1).");
        add("tooltip.sakuramemorial.ae_key.blight_ichor", "Plane in swamp (Y>sea level) facing air. Used for Fathomless Sigil.");
        add("tooltip.sakuramemorial.ae_key.radiant_gleam", "Plane on non-mod light blocks, or F&A Aureal (1:1).");
        add("tooltip.sakuramemorial.ae_key.genesis_quintessence", "Ars Source (1:1) or Pantheon batch craft (×1,024k).");
        add("tooltip.sakuramemorial.storage_cell.whitelist", "Exclusively stores Sakura Memorial AE Keys");
        add("tooltip.sakuramemorial.creative_cell.desc", "Creative-only: infinitely provides all Sakura Memorial AE Keys");
        add("item.sakuramemorial.sakura_memorial_cell_housing", "Sakura Memorial Cell Housing");
        add("item.sakuramemorial.creative_sakura_memorial_cell", "Creative Sakura Memorial Cell");
        for (com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier tier : com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier.values()) {
            add("item.sakuramemorial.sakura_memorial_storage_component_" + tier.suffix(),
                    tier.displaySuffix() + " Sakura Memorial Storage Component");
            add("item.sakuramemorial.sakura_memorial_storage_cell_" + tier.suffix(),
                    tier.displaySuffix() + " Sakura Memorial Storage Cell");
            add("item.sakuramemorial.portable_sakura_memorial_cell_" + tier.suffix(),
                    tier.displaySuffix() + " Portable Sakura Memorial Cell");
        }
        add("gui.sakuramemorial.io.title", "Side IO Configuration");
        add("gui.sakuramemorial.io.auto_input", "Auto Input: %s");
        add("gui.sakuramemorial.io.auto_output", "Auto Output: %s");
        add("gui.sakuramemorial.io.on", "ON");
        add("gui.sakuramemorial.io.off", "OFF");
        add("gui.sakuramemorial.io.reset", "Reset All IO Settings");
        add("gui.sakuramemorial.io.side_header", "%s (%s)");
        add("gui.sakuramemorial.io.mode_line", "Mode: %s");
        add("gui.sakuramemorial.io.neighbor", "Adjacent: %s");
        add("gui.sakuramemorial.io.click_hint", "Left/Right click to cycle");
        add("gui.sakuramemorial.io.mode.none", "Disabled (Block All)");
        add("gui.sakuramemorial.io.mode.input", "Input");
        add("gui.sakuramemorial.io.mode.output", "Output");
        add("gui.sakuramemorial.io.mode.both", "Input & Output");
        add("gui.sakuramemorial.io.side.top", "Top");
        add("gui.sakuramemorial.io.side.bottom", "Bottom");
        add("gui.sakuramemorial.io.side.front", "Front");
        add("gui.sakuramemorial.io.side.back", "Back");
        add("gui.sakuramemorial.io.side.left", "Left");
        add("gui.sakuramemorial.io.side.right", "Right");
        add("gui.sakuramemorial.io.dir.up", "Up");
        add("gui.sakuramemorial.io.dir.down", "Down");
        add("gui.sakuramemorial.io.dir.north", "North");
        add("gui.sakuramemorial.io.dir.south", "South");
        add("gui.sakuramemorial.io.dir.west", "West");
        add("gui.sakuramemorial.io.dir.east", "East");

        // Fluids (fluid_type + fluid + block keys for Jade & tank tooltips)
        add("fluid_type.sakuramemorial.magma", "Molten Magma");
        add("fluid.sakuramemorial.magma", "Molten Magma");
        add("block.sakuramemorial.magma_fluid_block", "Molten Magma");
        add("fluid_type.sakuramemorial.slime", "Molten Slime");
        add("fluid.sakuramemorial.slime", "Molten Slime");
        add("block.sakuramemorial.slime_fluid_block", "Molten Slime");
        add("fluid_type.sakuramemorial.powder_snow", "Liquid Powder Snow");
        add("fluid.sakuramemorial.powder_snow", "Liquid Powder Snow");
        add("block.sakuramemorial.powder_snow_fluid_block", "Liquid Powder Snow");
        add("fluid_type.sakuramemorial.molten_sakura", "Molten Sakura");
        add("fluid.sakuramemorial.molten_sakura", "Molten Sakura");
        add("block.sakuramemorial.molten_sakura_fluid_block", "Molten Sakura");
        add("fluid_type.sakuramemorial.glacial_aether", "Glacial Aether");
        add("fluid.sakuramemorial.glacial_aether", "Glacial Aether");
        add("block.sakuramemorial.glacial_aether_fluid_block", "Glacial Aether");
        add("fluid_type.sakuramemorial.molten_astral", "Molten Astral");
        add("fluid.sakuramemorial.molten_astral", "Molten Astral");
        add("block.sakuramemorial.molten_astral_fluid_block", "Molten Astral");
        add("fluid_type.sakuramemorial.molten_sakura_memorial", "Molten Sakura Memorial");
        add("fluid.sakuramemorial.molten_sakura_memorial", "Molten Sakura Memorial");
        add("block.sakuramemorial.molten_sakura_memorial_fluid_block", "Molten Sakura Memorial");
        add("fluid_type.sakuramemorial.liquid_memory", "Liquid Memory");
        add("fluid.sakuramemorial.liquid_memory", "Liquid Memory");
        add("block.sakuramemorial.liquid_memory_fluid_block", "Liquid Memory");
        add("fluid_type.sakuramemorial.stellar_permafrost", "Stellar Permafrost");
        add("fluid.sakuramemorial.stellar_permafrost", "Stellar Permafrost");
        add("block.sakuramemorial.stellar_permafrost_fluid_block", "Stellar Permafrost");

        // Memorial Staff
        add("tooltip.sakuramemorial.memorial_staff.energy", "AE Energy: %s / %s AE");
        add("tooltip.sakuramemorial.memorial_staff.chain_status", "Chain Harvest: %s (Limit: %s)");
        add("tooltip.sakuramemorial.memorial_staff.desc", "Right-Click / Shift + Right-Click to losslessly harvest special & Silk Touch blocks");
        add("tooltip.sakuramemorial.memorial_staff.hint_gui", "Right-Click / Shift + Right-Click air to configure chain harvesting");
        add("message.sakuramemorial.memorial_staff.no_energy", "Not enough AE energy (requires 1,000 AE)");
        add("message.sakuramemorial.memorial_staff.harvested_chain", "Chain-harvested %s blocks");
        add("gui.sakuramemorial.memorial_staff.title", "Memorial Staff Configuration");
        add("gui.sakuramemorial.memorial_staff.chain_toggle", "Enable Chain Harvesting");
        add("gui.sakuramemorial.memorial_staff.chain_hint", "Hold Ctrl to force chain harvesting");
        add("gui.sakuramemorial.memorial_staff.chain_limit", "Chain Limit");
        add("gui.sakuramemorial.memorial_staff.chain_limit_label", "Max Chain Count (%s - %s):");
        add("gui.sakuramemorial.memorial_staff.chain_limit_value", "Limit: %s blocks");

        // Dreamwand
        add("tooltip.sakuramemorial.dreamwand.mode.none", "None (Preview Off)");
        add("tooltip.sakuramemorial.dreamwand.mode.astral_convergence_spire", "Astral Convergence Spire");
        add("tooltip.sakuramemorial.dreamwand.mode.permafrost_pantheon", "Permafrost Pantheon");
        add("tooltip.sakuramemorial.dreamwand.mode.somnium_planisphere", "Somnium Planisphere");
        add("tooltip.sakuramemorial.dreamwand.mode.sakura_wonderland", "Sakura Wonderland");
        add("tooltip.sakuramemorial.dreamwand.mode", "Blueprint: %s");
        add("tooltip.sakuramemorial.dreamwand.preview_pos", "Preview Anchor: [%s, %s, %s]");
        add("tooltip.sakuramemorial.dreamwand.preview_none", "Preview Anchor: Unbound");
        add("tooltip.sakuramemorial.dreamwand.network_online", "ME Network: Linked (%s, %s, %s) — Online");
        add("tooltip.sakuramemorial.dreamwand.network_offline", "ME Network: Linked (%s, %s, %s) — Offline");
        add("tooltip.sakuramemorial.dreamwand.network_unlinked", "ME Network: Unlinked");
        add("tooltip.sakuramemorial.dreamwand.hint_sneak", "Sneak + Right-Click: Bind Access Point / Build or Dismantle Controller / Open Config GUI");
        add("tooltip.sakuramemorial.dreamwand.hint_right_click", "Right-Click: Lock Preview (Controller or Y+1) / Clear Preview");
        add("tooltip.sakuramemorial.dreamwand.no_energy", "Zero Energy Required");
        add("tooltip.sakuramemorial.dreamwand.tool_mode", "Mode: %s");
        add("tooltip.sakuramemorial.dreamwand.tool_mode.build", "Build");
        add("tooltip.sakuramemorial.dreamwand.tool_mode.dismantle", "Dismantle");
        add("gui.sakuramemorial.dreamwand.title", "Dreamwand Configuration");
        add("gui.sakuramemorial.dreamwand.mode_label", "Operation Mode:");
        add("gui.sakuramemorial.dreamwand.blueprint_label", "Blueprint Selection:");
        add("gui.sakuramemorial.dreamwand.anim_label", "Animation Mode & Duration (20~1200 ticks):");
        add("gui.sakuramemorial.dreamwand.anim_ticks_label", "Duration (ticks)");
        add("tooltip.sakuramemorial.dreamwand.anim.instant", "Instant Build");
        add("tooltip.sakuramemorial.dreamwand.anim.minimal", "Minimal Shimmer");
        add("tooltip.sakuramemorial.dreamwand.anim.sakura_ring", "Sakura Mirage");
        add("tooltip.sakuramemorial.dreamwand.anim.star_stream", "Starpath Weave");
        add("tooltip.sakuramemorial.dreamwand.anim_status_instant", "Animation: Instant Build");
        add("tooltip.sakuramemorial.dreamwand.anim_status_timed", "Animation: %1$s (%3$ss / %2$s ticks)");
        add("gui.sakuramemorial.dreamwand.clear_preview", "Clear Preview");
        add("gui.sakuramemorial.dreamwand.preview_locked_short", "Anchor: [%s, %s, %s]");
        add("gui.sakuramemorial.dreamwand.dismantle_hint", "Dismantle mode preserves the core (remove it with a wrench) & halts if bag/ME is full.");
        add("message.sakuramemorial.dreamwand.linked", "Dreamwand linked to Wireless Access Point [%s, %s, %s]");
        add("message.sakuramemorial.dreamwand.mode_switched", "Dreamwand Blueprint: %s");
        add("message.sakuramemorial.dreamwand.config_saved", "Dreamwand set to %s · Blueprint: %s · Anim: %s");
        add("message.sakuramemorial.dreamwand.preview_locked", "Locked %s preview at [%s, %s, %s]");
        add("message.sakuramemorial.dreamwand.preview_locked_controller", "Locked %s preview to controller at [%s, %s, %s]");
        add("message.sakuramemorial.dreamwand.preview_cleared", "Cleared Dreamwand blueprint preview");
        add("message.sakuramemorial.dreamwand.build_already_running", "An auto-build or dismantle task is already running at this controller!");
        add("message.sakuramemorial.dreamwand.build_started", "Started auto-building %s from the bottom up...");
        add("message.sakuramemorial.dreamwand.build_done", "Finished %s: placed %s blocks, skipped %s obstructed blocks.");
        add("message.sakuramemorial.dreamwand.build_unloaded", "Skipped %s blocks in unloaded chunks.");
        add("message.sakuramemorial.dreamwand.build_missing_header", "Missing %s material type(s):");
        add("message.sakuramemorial.dreamwand.build_missing_line", "  - %s ×%s");
        add("message.sakuramemorial.dreamwand.build_missing_more", "  ...and %s more type(s).");
        add("message.sakuramemorial.dreamwand.dismantle_already_running", "A build or dismantle task is already running at this controller!");
        add("message.sakuramemorial.dreamwand.dismantle_started", "Started dismantling %s (core preserved)...");
        add("message.sakuramemorial.dreamwand.dismantle_done", "Finished dismantling %s: removed %s blocks, skipped %s.");
        add("message.sakuramemorial.dreamwand.dismantle_stopped_full", "Stopped dismantling %s after %s blocks: inventory & ME storage full! Core kept intact.");

        // Cryo-Saber
        add("tooltip.sakuramemorial.cryo_saber.quote", "\"The radiance of ice cleaves darkness; the chill of ice freezes life; the blade of ice sways the world.\"");
        add("tooltip.sakuramemorial.cryo_saber.energy", "AE Energy: %s / %s AE");
        add("tooltip.sakuramemorial.cryo_saber.fluid", "Glacial Aether: %s / %s mB");
        add("tooltip.sakuramemorial.cryo_saber.state_full", "Status: Empowered by Ice Soul");
        add("tooltip.sakuramemorial.cryo_saber.state_lost", "Status: Lost Aura");
        add("tooltip.sakuramemorial.cryo_saber.wireless_linked", "Wireless Access Point: Linked (Auto-Refilling AE & Glacial Aether)");
        add("tooltip.sakuramemorial.cryo_saber.wireless_unlinked", "Link in an AE2 Wireless Access Point to auto-refill AE & Glacial Aether");
        add("tooltip.sakuramemorial.cryo_saber.skill_iaijutsu", "Iaido: %s");
        add("tooltip.sakuramemorial.cryo_saber.skill_burst", "Cryo Burst: %s");
        add("tooltip.sakuramemorial.cryo_saber.skill_icy", "Summon Icy: %s");
        add("tooltip.sakuramemorial.cryo_saber.icy_ready", "Ready");
        add("tooltip.sakuramemorial.cryo_saber.icy_active", "Active");
        add("tooltip.sakuramemorial.cryo_saber.skill_hint_iaijutsu", "(Tap Right-Click)");
        add("tooltip.sakuramemorial.cryo_saber.skill_hint_burst", "(Sneak + Right-Click)");
        add("tooltip.sakuramemorial.cryo_saber.skill_hint_icy_summon", "(Charge Right-Click)");
        add("tooltip.sakuramemorial.cryo_saber.skill_hint_icy_recall", "(Charge Right-Click to Recall)");
        add("tooltip.sakuramemorial.cryo_saber.skill_icy_lonely", "Summon Icy: Master... where are you... Icy is so lonely...");
        add("tooltip.sakuramemorial.cryo_saber.skill_ready", "Ready");
        add("tooltip.sakuramemorial.cryo_saber.skill_cooldown", "%2$ss (%1$s ticks)");
        add("tooltip.sakuramemorial.cryo_saber.skill_unavailable", "Unavailable");
        add("tooltip.sakuramemorial.cryo_soul.quote", "\"Heart and Soul of the Poles.\"");
        add("tooltip.sakuramemorial.cryo_soul.energy", "AE Energy: %s / %s AE");
        add("tooltip.sakuramemorial.cryo_soul.state_active", "Status: Active");
        add("tooltip.sakuramemorial.cryo_soul.state_unpowered", "Status: Unpowered");
        add("tooltip.sakuramemorial.cryo_soul.icy_totem", "Icy Totem: %s");
        add("tooltip.sakuramemorial.cryo_soul.totem_unsummoned", "Unsummoned");
        add("tooltip.sakuramemorial.cryo_soul.totem_active", "Active");
        add("tooltip.sakuramemorial.cryo_soul.totem_used", "Used");
        add("message.sakuramemorial.cryo_saber.no_energy_skill", "Not enough AE energy (requires 80,000 AE)");
        add("message.sakuramemorial.cryo_saber.no_fluid_burst", "Not enough Glacial Aether (requires 1,000 mB)");
        add("message.sakuramemorial.cryo_saber.no_energy_icy", "Not enough AE energy (requires > 100,000 AE)");
        add("message.sakuramemorial.cryo_saber.no_fluid_icy", "Not enough Glacial Aether (requires >= 8,000 mB)");
        add("message.sakuramemorial.cryo_saber.burst_cooldown", "Cryo Burst on cooldown: %ss remaining");
        add("message.sakuramemorial.cryo_saber.iaijutsu_cooldown", "Iaido on cooldown: %ss remaining");
        add("message.sakuramemorial.cryo_saber.icy_summoned", "Summoned Icy");
        add("message.sakuramemorial.cryo_saber.icy_recalled", "Recalled Icy");
        add("message.sakuramemorial.cryo_saber.icy_unloaded", "Icy is in an unloaded chunk and cannot be recalled...");
        add("message.sakuramemorial.icy.retreated_to_saber", "Icy's out of steam! She slipped back into the Cryo Saber for a quick rest.");
        add("entity.sakuramemorial.icy", "Icy");
        add("entity.sakuramemorial.icy_bolt", "Ice Qi Bolt");

        // Aurora Bow
        add("tooltip.sakuramemorial.aurora_bow.quote", "\"Prism light splits the sky; crystal arrows rain without end.\"");
        add("tooltip.sakuramemorial.aurora_bow.energy", "AE Energy: %s / %s AE");
        add("tooltip.sakuramemorial.aurora_bow.state_powered", "Status: Aurora Core Active");
        add("tooltip.sakuramemorial.aurora_bow.state_offline", "Status: Unpowered");
        add("tooltip.sakuramemorial.aurora_bow.skill_explosive", "Explosive Arrow: %s");
        add("tooltip.sakuramemorial.aurora_bow.skill_rebound", "Rebound Arrow: %s");
        add("tooltip.sakuramemorial.aurora_bow.skill_sky", "Sky Arrow: %s");
        add("tooltip.sakuramemorial.aurora_bow.skill_hint_explosive", "(Tap Right-Click)");
        add("tooltip.sakuramemorial.aurora_bow.skill_hint_rebound", "(Sneak + Right-Click)");
        add("tooltip.sakuramemorial.aurora_bow.skill_hint_sky", "(Charge Right-Click)");
        add("message.sakuramemorial.aurora_bow.no_energy_normal", "Not enough AE energy (requires %s AE)");
        add("message.sakuramemorial.aurora_bow.no_energy_explosive", "Not enough AE energy (requires 16,000 AE)");
        add("message.sakuramemorial.aurora_bow.no_energy_rebound", "Not enough AE energy (requires 16,000 AE)");
        add("message.sakuramemorial.aurora_bow.no_energy_sky", "Not enough AE energy (requires at least 10,000 AE)");
        add("message.sakuramemorial.aurora_bow.explosive_cooldown", "Explosive Arrow on cooldown: %ss remaining");
        add("message.sakuramemorial.aurora_bow.rebound_cooldown", "Rebound Arrow on cooldown: %ss remaining");
        add("message.sakuramemorial.aurora_bow.sky_cooldown", "Sky Arrow on cooldown: %ss remaining");
        add("entity.sakuramemorial.crystal_arrow", "Crystal Arrow");
        add("entity.sakuramemorial.explosive_arrow", "Explosive Arrow");
        add("entity.sakuramemorial.rebound_arrow", "Rebound Arrow");
        add("entity.sakuramemorial.sky_arrow", "Sky Arrow");

        // Cosmilite Omni-Tool
        add("tooltip.sakuramemorial.cosmilite_omni_tool.energy", "AE Energy: %s / %s AE");
        add("tooltip.sakuramemorial.cosmilite_omni_tool.unpowered", "Insufficient energy; only Wrench is available");
        add("tooltip.sakuramemorial.cosmilite_omni_tool.mining_speed", "Mining Speed: %s");
        add("tooltip.sakuramemorial.cosmilite_omni_tool.enchant_mode_silk_touch", "Mode: Silk Touch");
        add("tooltip.sakuramemorial.cosmilite_omni_tool.enchant_mode_fortune", "Mode: Fortune %s");
        add("tooltip.sakuramemorial.cosmilite_omni_tool.auto_smelt", "Auto-Smelt: %s");
        add("tooltip.sakuramemorial.cosmilite_omni_tool.chain_status", "Chain Mining: %s (%s, Limit: %s)");
        add("tooltip.sakuramemorial.cosmilite_omni_tool.mode.pickaxe", "[Pick]");
        add("tooltip.sakuramemorial.cosmilite_omni_tool.mode.axe", "[Axe]");
        add("tooltip.sakuramemorial.cosmilite_omni_tool.mode.shovel", "[Shovel]");
        add("tooltip.sakuramemorial.cosmilite_omni_tool.mode.hoe", "[Hoe]");
        add("tooltip.sakuramemorial.cosmilite_omni_tool.mode.shears", "[Shears]");
        add("tooltip.sakuramemorial.cosmilite_omni_tool.mode.brush", "[Brush]");
        add("tooltip.sakuramemorial.cosmilite_omni_tool.mode.wrench", "[Wrench]");
        add("tooltip.sakuramemorial.cosmilite_omni_tool.mode.flint_and_steel", "[Flint]");
        add("tooltip.sakuramemorial.cosmilite_omni_tool.wireless_linked", "Wireless Access Point: Linked (Auto-Refill AE)");
        add("tooltip.sakuramemorial.cosmilite_omni_tool.wireless_unlinked", "Link in an AE2 Wireless Access Point to auto-refill AE");
        add("tooltip.sakuramemorial.cosmilite_omni_tool.hint_gui", "Shift + Right-Click air to configure sub-tools & mining speed");
        add("message.sakuramemorial.cosmilite_omni_tool.no_energy_blink", "Not enough AE energy (requires 50,000 AE)");
        add("message.sakuramemorial.cosmilite_omni_tool.mined_chain", "Chain-mined %s blocks");
        add("gui.sakuramemorial.cosmilite_omni_tool.title", "Cosmilite Omni-Tool Configuration");
        add("gui.sakuramemorial.cosmilite_omni_tool.subtools_label", "Sub-Tool Toggles:");
        add("gui.sakuramemorial.cosmilite_omni_tool.toggle.pickaxe", "Pickaxe");
        add("gui.sakuramemorial.cosmilite_omni_tool.toggle.axe", "Axe");
        add("gui.sakuramemorial.cosmilite_omni_tool.toggle.shovel", "Shovel");
        add("gui.sakuramemorial.cosmilite_omni_tool.toggle.hoe", "Hoe");
        add("gui.sakuramemorial.cosmilite_omni_tool.toggle.shears", "Shears");
        add("gui.sakuramemorial.cosmilite_omni_tool.toggle.brush", "Brush");
        add("gui.sakuramemorial.cosmilite_omni_tool.toggle.wrench", "Wrench");
        add("gui.sakuramemorial.cosmilite_omni_tool.toggle.flint_and_steel", "Flint & Steel");
        add("gui.sakuramemorial.cosmilite_omni_tool.priority_hint", "Priority: Brush > Shears > Axe > Shovel > Hoe > Wrench > Flint");
        add("gui.sakuramemorial.cosmilite_omni_tool.enchant_mode_label", "Built-in Mining Mode (Mutually Exclusive):");
        add("gui.sakuramemorial.cosmilite_omni_tool.silk_touch_on", "Silk Touch: ON");
        add("gui.sakuramemorial.cosmilite_omni_tool.silk_touch_off", "Silk Touch: OFF");
        add("gui.sakuramemorial.cosmilite_omni_tool.fortune_off", "Fortune: OFF");
        add("gui.sakuramemorial.cosmilite_omni_tool.fortune_level", "Fortune: %s");
        add("gui.sakuramemorial.cosmilite_omni_tool.toggle.auto_smelt", "Auto-Smelt (×4 AE)");
        add("gui.sakuramemorial.cosmilite_omni_tool.speed", "Mining Speed");
        add("gui.sakuramemorial.cosmilite_omni_tool.speed_label", "Mining Speed (%s - %s):");
        add("gui.sakuramemorial.cosmilite_omni_tool.speed_value", "Speed: %s");
        add("gui.sakuramemorial.cosmilite_omni_tool.chain_section_label", "Chain Mining:");
        add("gui.sakuramemorial.cosmilite_omni_tool.chain_toggle", "Enable Chain Mining");
        add("gui.sakuramemorial.cosmilite_omni_tool.chain_shape_button", "Shape: %s");
        add("gui.sakuramemorial.cosmilite_omni_tool.chain_limit", "Chain Limit");
        add("gui.sakuramemorial.cosmilite_omni_tool.chain_limit_label", "Max Chain Count (%s - %s):");
        add("gui.sakuramemorial.cosmilite_omni_tool.chain_limit_value", "Limit: %s blocks");
        add("gui.sakuramemorial.cosmilite_omni_tool.chain_ctrl_hint", "Hold Ctrl to force chain mining");
        add("gui.sakuramemorial.cosmilite_omni_tool.shape.shapeless", "Shapeless");
        add("gui.sakuramemorial.cosmilite_omni_tool.shape.tunnel_1x2", "Standard Tunnel (1×2)");
        add("gui.sakuramemorial.cosmilite_omni_tool.shape.tunnel_3x3", "Large Tunnel (3×3)");
        add("gui.sakuramemorial.cosmilite_omni_tool.shape.staircase_up", "Staircase Up (1×3)");
        add("gui.sakuramemorial.cosmilite_omni_tool.shape.staircase_down", "Staircase Down (1×3)");
        add("gui.sakuramemorial.cosmilite_omni_tool.shape.horizontal_plane", "Horizontal Plane");
        add("gui.sakuramemorial.cosmilite_omni_tool.shape.vertical_plane", "Vertical Wall");
        add("gui.sakuramemorial.cosmilite_omni_tool.shape.cube_9x9x9", "Cube (9×9×9)");
        add("hud.sakuramemorial.cosmilite_omni_tool.chain_active", "Chain: %s | %s / %s blocks");
        add("hud.sakuramemorial.cosmilite_omni_tool.chain_active_ctrl", "Chain [Ctrl]: %s | %s / %s blocks");
        add("hud.sakuramemorial.cosmilite_omni_tool.chain_idle", "Chain: %s | Max %s");
        add("hud.sakuramemorial.cosmilite_omni_tool.chain_idle_ctrl", "Chain [Ctrl]: %s | Max %s");

        // Memorial Riuri Armor Set
        add("tooltip.sakuramemorial.memorial_riuri_armor.energy", "AE Energy: %s / %s AE");
        add("message.sakuramemorial.monolith.radius", "Particle Spread Radius: %s blocks");
        add("message.sakuramemorial.astral_pedestal.rotation_on", "Display Rotation: ON");
        add("message.sakuramemorial.astral_pedestal.rotation_off", "Display Rotation: PAUSED");
        add("tooltip.sakuramemorial.memorial_riuri_armor.unpowered", "Unpowered: Enchantments & set bonuses disabled");
        add("tooltip.sakuramemorial.memorial_riuri_armor.dreams_blessing", "Dream's Blessing: ");
        add("tooltip.sakuramemorial.memorial_riuri_armor.status_active", "Active");
        add("tooltip.sakuramemorial.memorial_riuri_armor.status_inactive", "Inactive");
        add("tooltip.sakuramemorial.memorial_riuri_armor.phantom_of_the_past", "Phantom of the Past: ");
        add("tooltip.sakuramemorial.memorial_riuri_armor.phantom_ready", "Ready");
        add("tooltip.sakuramemorial.memorial_riuri_armor.phantom_cooldown", "%2$ss (%1$s ticks)");
        add("message.sakuramemorial.memorial_riuri_armor.shield_absorbed", "Memorial Shield absorbed %s damage (-%s AE)");

        // Empty Slot & Item Tooltips
        add("gui.sakuramemorial.slot.function.title", "Function Slot");
        add("gui.sakuramemorial.slot.function.accepts", "Accepted Modules / Molds:");
        add("gui.sakuramemorial.slot.function.molds", "Shaping / Packing / Unpacking Molds");
        add("gui.sakuramemorial.slot.function.presses", "Inscriber Presses (AE2 & Sakura Memorial)");
        add("gui.sakuramemorial.slot.function.world_triggers", "Filled Fluid Buckets / Tiny TNT");
        add("gui.sakuramemorial.slot.function.more", "...and %s more modules");
        add("gui.sakuramemorial.slot.tool.title", "Tool Slot");
        add("gui.sakuramemorial.slot.tool.desc", "Accepts any vanilla or modded tool (Pickaxes, Axes, Shovels, Hoes, Shears, AIOTs, Paxels, Mekanism tools, etc.)");
        add("gui.sakuramemorial.slot.tool.no_cost", "Never consumes tool durability or tool energy (FE / J / AE)");
        add("gui.sakuramemorial.starbreaker.status.need_ae_output_card", "Missing requirement: Install an AE Output Card");
        add("gui.sakuramemorial.starbreaker.status.need_me_network", "Missing requirement: Connect to an online ME Network");
        add("gui.sakuramemorial.starbreaker.status.need_silk_touch", "Missing requirement: Annihilation Plane requires Silk Touch for Floating Matter");
        add("gui.sakuramemorial.starbreaker.status.plane_condition_unmet", "Missing requirement: Check biome, Y-level (top layer for dusts), or valid inputs (or place sampled Biome / Height / Dimension Cards in input grid)");
        add("gui.sakuramemorial.starbreaker.status.need_lightning_input", "Missing requirement: Input Charged Snowball, Lightning Rod, or Thunderstorm Condensate");
        add("gui.sakuramemorial.starbreaker.status.need_hole_catalyst", "Missing requirement: Place a Black Hole or White Hole in the input grid (not consumed)");
        add("gui.sakuramemorial.starbreaker.status.need_graviton_junk", "Missing requirement: Input any junk item to convert into Graviton / Anti-Graviton");
        add("gui.sakuramemorial.starbreaker.status.need_night_or_signal_realm", "Missing requirement: Must be at night under open sky, inside Detached Signal Realm, or have a sampled Dimension Card");
        add("gui.sakuramemorial.starbreaker.status.need_data_extractor_input", "Missing requirement: Insert Armor Stand or Spawn Egg into input grid");
        add("gui.sakuramemorial.starbreaker.status.need_data_sanctum_junk", "Missing requirement: Insert any junk item into input grid");
        add("gui.sakuramemorial.starbreaker.status.me_storage_full", "Paused: ME Network cannot accept output");
        add("gui.sakuramemorial.starbreaker.status.output_full", "Paused: Output slots are full (cannot return empty container)");
        add("gui.sakuramemorial.slot.ae_output.title", "AE Output Card Slot");
        add("gui.sakuramemorial.slot.upgrade.title", "Upgrade Slot");
        add("gui.sakuramemorial.slot.upgrade.accepts", "Supported Upgrades:");
        add("gui.sakuramemorial.slot.upgrade.entry", "• %s (Max: %s)");
        add("gui.sakuramemorial.slot.upgrade.cat.acceleration", "Acceleration Cards");
        add("gui.sakuramemorial.slot.upgrade.cat.parallel", "Parallel Cards");
        add("gui.sakuramemorial.slot.upgrade.cat.energy", "Energy Cards");
        add("gui.sakuramemorial.slot.upgrade.cat.capacity", "Capacity Cards");
        add("tooltip.sakuramemorial.upgrade.supported_machines", "Supported Machines:");
        add("tooltip.sakuramemorial.upgrade.supported_machines_collapsed", "Compatible with %s Sakura machines (hold Shift to view all)");
        add("tooltip.sakuramemorial.module.compatible_machines", "Compatible Machine: %s");
        add("tooltip.sakuramemorial.fusion_module.energy_overdrive", "With 1+ Genesis Energy Card in the Sakura Fabricator: energy buffer becomes %s AE");

        // Astral Convergence Spire (Endgame Multiblock)
        if (ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CHEMICAL_FUEL_UNIT == null) {
            add("block.sakuramemorial.astral_convergence_spire_chemical_fuel_unit", "Astral Convergence Spire Chemical Fuel Unit");
        }
        add("config.jade.plugin_sakuramemorial.astral_spire_info", "Astral Convergence Spire Info");
        add("tooltip.sakuramemorial.spire_cell.stored", "Stored: %s / %s %s (%s)");
        add("tooltip.sakuramemorial.spire_cell.infinite", "Capacity: ∞ %s");
        add("tooltip.sakuramemorial.spire_cell.genesis_note", "Provides infinite AE/FE and disables coolant consumption");
        add("tooltip.sakuramemorial.spire_cell.exclusive_hint", "Only 1 Genesis %s cell is allowed; cannot be mixed with other cells of the same type");
        add("gui.sakuramemorial.spire.status.formed", "Structure: Formed");
        add("gui.sakuramemorial.spire.status.unformed", "Structure: Incomplete");
        add("gui.sakuramemorial.spire.net.online", "Online");
        add("gui.sakuramemorial.spire.net.offline", "Offline");
        add("gui.sakuramemorial.spire.unformed_hint", "Assemble the full Astral Convergence Spire structure to activate.");
        add("gui.sakuramemorial.spire.no_fe_cells", "FE: No FE Cells Installed");
        add("gui.sakuramemorial.spire.passive_only", "Passive Mode");
        add("gui.sakuramemorial.spire.genesis_mode", "Genesis Infinite Mode");
        add("gui.sakuramemorial.spire.fuel_slots", "Fuel Input (4×4)");
        add("gui.sakuramemorial.spire.slot.appflux_ready", "AppFlux detected: insert AE Output Card to push FE into ME Network");
        add("gui.sakuramemorial.spire.slot.appflux_missing", "Requires Applied Flux (appflux) to push FE directly into ME Network");
        add("gui.sakuramemorial.spire.slot.upgrade_supported", "Controller supports optional future upgrades (no battery/function slot)");
        add("gui.sakuramemorial.spire.slot.no_energy_card", "Energy Cards are NOT supported (use AE/FE Energy Cells on walls)");
        add("gui.sakuramemorial.spire.tooltip.ae_total", "Total AE Storage: %s / %s AE (%s)");
        add("gui.sakuramemorial.spire.tooltip.fe_total", "Total FE Storage: %s / %s FE (%s)");
        add("gui.sakuramemorial.spire.tooltip.gen_total", "Final Output: %s AE/t");
        add("gui.sakuramemorial.spire.tooltip.gen_passive", "Passive: %s AE/t (%s %s)");
        add("gui.sakuramemorial.spire.tooltip.gen_fuel", "Fuel: +%s AE/t");
        add("gui.sakuramemorial.spire.tooltip.gen_coolant", "Coolant: %s (%s)");
        add("gui.sakuramemorial.spire.jade.coolant", "Active Coolant: %s (%s)");
        add("gui.sakuramemorial.spire.jade.ae_total", "AE Total: %s / %s AE (%s)");
        add("gui.sakuramemorial.spire.jade.fe_total", "FE Total: %s / %s FE (%s)");
        add("gui.sakuramemorial.spire.jade.ae_infinite", "AE: ∞+ / ∞+ (Genesis)");
        add("gui.sakuramemorial.spire.jade.fe_infinite", "FE: ∞+ / ∞+ (Genesis)");
        add("gui.sakuramemorial.spire.coolant.disabled_genesis", "Coolant: Disabled (Genesis Mode)");
        add("gui.sakuramemorial.spire.error.genesis_exclusive", "Only 1 Genesis %s cell is allowed and cannot be mixed with other cells of the same type");
        add("gui.sakuramemorial.spire.download.title", "Download Unit Auto-Pull");
        add("gui.sakuramemorial.spire.download.tab", "Download Unit Settings");
        add("gui.sakuramemorial.spire.download.tab_ready", "Click to configure ME auto-pull for coolants & fuels");
        add("gui.sakuramemorial.spire.download.tab_missing", "Install a Download Unit in the 8 core slots around the controller to enable");
        add("gui.sakuramemorial.spire.download.apply", "Apply");
        add("gui.sakuramemorial.spire.download.back", "Back");
        add("gui.sakuramemorial.spire.download.sec_coolant", "Coolants (T3 / T2 / T1 target mB)");
        add("gui.sakuramemorial.spire.download.interval", "Interval:");
        add("gui.sakuramemorial.spire.download.batch", "Per pull:");
        add("gui.sakuramemorial.spire.download.solid", "Solid");
        add("gui.sakuramemorial.spire.download.fluid", "Fluid");
        add("gui.sakuramemorial.spire.download.chem", "Chem");
        add("gui.sakuramemorial.spire.download.whitelist", "Fuel whitelist (click w/ item)");
        add("gui.sakuramemorial.spire.download.fluid_hint", "Click slot w/ fluid bucket/tank");
        add("gui.sakuramemorial.spire.download.chem_hint", "Click slot w/ chemical container");
        add("gui.sakuramemorial.spire.download.chem_missing", "Requires Mekanism + Applied Mekanistics");
        add("gui.sakuramemorial.spire.download.filter_clear", "Right-click or click empty to clear");
        add("gui.sakuramemorial.spire.download.filter_solid_empty", "Solid Fuel Filter: click with fuel item");
        add("gui.sakuramemorial.spire.download.filter_fluid_empty", "Fluid Fuel Filter: click with fluid container");
        add("gui.sakuramemorial.spire.download.filter_chem_empty", "Chemical Fuel Filter: click with chemical container");
        add("gui.sakuramemorial.spire.upload.active", "Upload Unit: Exporting coolant byproducts to ME Network");
        add("gui.sakuramemorial.spire.upload.no_appflux", "Upload Unit requires Applied Flux (appflux) to push FE to ME");
        add("gui.sakuramemorial.spire.coolant.none", "None");
        add("gui.sakuramemorial.spire.coolant.t1", "T1 Coolant: Water");
        add("gui.sakuramemorial.spire.coolant.t2", "T2 Coolant: Glacial Aether");
        add("gui.sakuramemorial.spire.coolant.t3", "T3 Coolant: Stellar Permafrost");
        add("gui.sakuramemorial.spire.dim.overworld_day", "Overworld Day");
        add("gui.sakuramemorial.spire.dim.overworld_night", "Overworld Night");
        add("gui.sakuramemorial.spire.dim.nether_roof", "Nether Roof (Y >= 128)");
        add("gui.sakuramemorial.spire.dim.nether_below", "Under Nether Roof");
        add("gui.sakuramemorial.spire.dim.end", "The End");
        add("gui.sakuramemorial.spire.dim.other_sky", "Other Dimension (Open Sky)");
        add("gui.sakuramemorial.spire.dim.other_indoor", "Other Dimension (Covered)");
        add("gui.sakuramemorial.spire.expected.back_cell", "Spire AE/FE Energy Cell or Blank Unit");
        add("gui.sakuramemorial.spire.expected.back_coolant", "Spire Coolant Unit or Blank Unit");
        add("gui.sakuramemorial.spire.expected.anchor_slot", "Spire Anchor Unit or Blank Unit");
        add("gui.sakuramemorial.link_unit.power", "Idle Draw: 22 AE/t");
        add("gui.sakuramemorial.link_unit.status.unformed", "Structure not formed");
        add("gui.sakuramemorial.link_unit.status.empty", "Insert entangled singularity");
        add("gui.sakuramemorial.link_unit.status.invalid", "Invalid singularity");
        add("gui.sakuramemorial.link_unit.status.waiting", "Waiting for paired link...");
        add("gui.sakuramemorial.link_unit.status.linked", "Quantum Link Connected");
        add("gui.sakuramemorial.link_unit.status.conflict", "Frequency conflict!");
        add("gui.sakuramemorial.spire.expected.side_wall", "Spire Fuel Unit, AE/FE Cell, or Blank Unit");
        add("gui.sakuramemorial.spire.expected.core_air", "Air (Central Star-Abyss & Dyson Core Space)");
        add("gui.sakuramemorial.spire.error.block_mismatch", "Mismatch at %s: expected %s");
        add("gui.sakuramemorial.spire.error.missing_ae_cell", "Requires at least 1 Astral Spire AE Energy Cell (Sakura–Genesis)");
        add("gui.sakuramemorial.spire.error.missing_coolant_unit", "Requires at least 1 Astral Spire Coolant Unit in the 8 core slots");
        add("jei.sakuramemorial.astral_convergence_spire", "Astral Convergence Spire: Fuels & Coolants");
        add("jei.sakuramemorial.sakura_generator", "Sakura Generator: Fuels & Coolants");
        add("gui.sakuramemorial.generator.jei.role.coolant", "Generator Coolant");
        add("gui.sakuramemorial.generator.jei.coolant_note", "Multiplies total generator output while supplied");
        add("gui.sakuramemorial.generator.jei.fuel_note", "Base rate before Coolant multiplier (up to ×16)");
        add("gui.sakuramemorial.jei.annihilation.weeping_rime.desc_dynamic", "Yield scales by Spire coolant multiplier: %s × coolant multiplier");
        add("gui.sakuramemorial.jei.annihilation.weeping_rime.desc_layers", "Also harvests Powder Snow blocks, liquid chemical coolants, and Snow layers (× layer count)");
        add("gui.sakuramemorial.spire.jei.coolant_t3_note", "Spire Exclusive · Consumed once per second · Highest priority");
        add("gui.sakuramemorial.spire.jei.coolant_t2_note", "Auto-switches when T3 is empty · Consumed continuously");
        add("gui.sakuramemorial.spire.jei.coolant_t1_note", "Auto-switches when T2/T3 are empty · Consumed continuously");
        add("gui.sakuramemorial.spire.jei.byproduct_rate", "Byproduct Output: %s");
        add("gui.sakuramemorial.spire.jei.exclusive_fuel", "Spire High-Tier Fuel");
        add("gui.sakuramemorial.spire.jei.fuel_coolant_note", "Base rate before Coolant multiplier (up to ×64)");
        add("gui.sakuramemorial.spire.jei.role.coolant_t3", "T3 Coolant");
        add("gui.sakuramemorial.jei.annihilation_harvest", "Special Material & AE Key Acquisition");
        add("gui.sakuramemorial.jei.annihilation.sky_dust.title", "Sky Stone Dust (AE2)");
        add("gui.sakuramemorial.jei.annihilation.sky_dust.desc1", "Place an upward-facing ME Annihilation Plane at the Overworld build-height limit (Y = max - 1).");
        add("gui.sakuramemorial.jei.annihilation.sky_dust.desc2", "Generates 1 Sky Stone Dust every 10s directly into the ME Network.");
        add("gui.sakuramemorial.jei.annihilation.astral_dust.title", "Astral Dust");
        add("gui.sakuramemorial.jei.annihilation.astral_dust.desc1", "Place an upward-facing ME Annihilation Plane at the Nether build-height limit (Y = max - 1).");
        add("gui.sakuramemorial.jei.annihilation.astral_dust.desc2", "Generates 1 Astral Dust every 10s directly into the ME Network.");
        add("gui.sakuramemorial.jei.annihilation.firmament_dust.title", "Firmament Dust (AE2 Lightning Tech)");
        add("gui.sakuramemorial.jei.annihilation.firmament_dust.desc1", "Place an upward-facing ME Annihilation Plane at the End build-height limit (Y = max - 1).");
        add("gui.sakuramemorial.jei.annihilation.firmament_dust.desc2", "Generates 1 Firmament Dust every 10s directly into the ME Network.");
        add("gui.sakuramemorial.jei.annihilation.floating_matter.title", "Floating Matter (AE2 Lightning Tech)");
        add("gui.sakuramemorial.jei.annihilation.floating_matter.desc1", "Enchant an ME Annihilation Plane with Silk Touch and face it toward incoming Shulker Bullets.");
        add("gui.sakuramemorial.jei.annihilation.floating_matter.desc2", "Captures each impacting Shulker Bullet directly into 1 Floating Matter.");
        add("gui.sakuramemorial.jei.annihilation.ethereal_haze.desc1", "Mountain biomes, facing Air at Y > 128 (below world top).");
        add("gui.sakuramemorial.jei.annihilation.ethereal_haze.desc2", "Yield: %s every %ss.");
        add("gui.sakuramemorial.jei.annihilation.abyssal_dread.desc1", "Deep Dark facing Air: %s every %ss.");
        add("gui.sakuramemorial.jei.annihilation.abyssal_dread.desc2", "Soul Sand Valley facing Air: %s every %ss.");
        add("gui.sakuramemorial.jei.annihilation.blight_ichor.desc1", "Swamp / Mangrove Swamp biomes, facing Air above sea level (below world top).");
        add("gui.sakuramemorial.jei.annihilation.blight_ichor.desc2", "Yield: %s every %ss.");
        add("gui.sakuramemorial.jei.annihilation.weeping_rime.desc1", "Cold biomes, facing cold fluids or ice/snow blocks.");
        add("gui.sakuramemorial.jei.annihilation.weeping_rime.desc2", "Fluids: Water %s | Glacial Aether %s | Stellar Permafrost %s");
        add("gui.sakuramemorial.jei.annihilation.weeping_rime.desc3", "Blocks: Snow %s | Ice %s | Packed %s | Blue %s | Glacial Prism %s");
        add("gui.sakuramemorial.jei.annihilation.vitality_prima.desc1", "Flower Forest biome, facing Flowers, Saplings, or Leaves (excludes Logs).");
        add("gui.sakuramemorial.jei.annihilation.vitality_prima.desc2", "Yield: Flower %s | Sapling %s | Leaves %s");
        add("gui.sakuramemorial.jei.annihilation.radiant_gleam.desc1", "Any biome, facing any non-Sakura Memorial light-emitting block (light > 0).");
        add("gui.sakuramemorial.jei.annihilation.radiant_gleam.desc2", "Formula: Light × %s × Rarity (Common ×1 / Uncommon ×4 / Rare ×16 / Epic ×64).");
        add("gui.sakuramemorial.jei.annihilation.chrono_echo.desc1", "Any biome, facing a Liquid Experience source block.");
        add("gui.sakuramemorial.jei.annihilation.chrono_echo.desc2", "Yield: %s per 1,000 mB source block.");
        add("gui.sakuramemorial.jei.annihilation.sakura_memorial.desc1", "Sakura Wonderland byproduct: every %s completed crafts injects %s into the ME Network.");
        add("gui.sakuramemorial.jei.annihilation.genesis_quintessence.desc1", "Endgame aspect synthesized in the Permafrost Pantheon (press R for full recipes).");
        add("gui.sakuramemorial.jei.annihilation.ecop_singularity.desc1", "Install the ECO - L1 Singularity Matrix into an ECO / L1 Drive to passively accumulate Singularities.");
        add("gui.sakuramemorial.jei.annihilation.ecop_singularity.desc2", "Self-producing stock builds over time; extract directly from your ME network.");
        add("gui.sakuramemorial.jei.annihilation.ecop_sky_dust.desc1", "Install the ECO - L1 Sky Stone Dust Matrix into an ECO / L1 Drive to passively produce Sky Stone Dust.");
        add("gui.sakuramemorial.jei.annihilation.ecop_sky_dust.desc2", "Self-producing stock builds over time; extract directly from your ME network.");
        add("gui.sakuramemorial.jei.annihilation.ecop_lightning.desc1", "Install the Lightning Self-Supply Matrix into an ECO Drive to periodically refill HV / EHV Lightning quota.");
        add("gui.sakuramemorial.jei.annihilation.ecop_lightning.desc2", "Refuses insertions; unused refill budget is preserved.");
        add("gui.sakuramemorial.jei.annihilation.ecop_kjs_supply.desc1", "Custom ECO Supply Matrix — install into an ECO Drive for continuous supply.");
        add("gui.sakuramemorial.jei.annihilation.ecop_kjs_supply.desc2", "Configured by the modpack.");
        add("gui.sakuramemorial.jei.annihilation.ecop_music.desc1", "NeoECOPrototype × Data Energistics Music AE Key, collected via acoustic/music sources.");
        add("gui.sakuramemorial.jei.annihilation.ae2lt_lightning.desc1", "Harvested by AE2 Lightning Tech Lightning Collectors / Lightning Rods during thunderstorms or via Lightning Assembly.");
        add("gui.sakuramemorial.jei.annihilation.ae2lt_lightning.desc2", "Can also be self-supplied via ECOP Lightning Self-Supply Matrix or infinite lightning cells.");
        add("gui.sakuramemorial.jei.annihilation.ae2ltpp_maid.desc1", "AE2LT Packaged × Touhou Little Maid Power AE Key, gathered from maid power sources.");
        add("gui.sakuramemorial.jei.annihilation.de_data_flow.desc1", "Data Energistics Data Flow AE Key — collected via Data Extractor or Data Sanctum.");
        add("gui.sakuramemorial.jei.annihilation.de_binary.desc1", "Data Energistics Binary AE Key — collected via Radix Containment Sphere or ME Vacuum.");
        add("gui.sakuramemorial.jei.annihilation.de_echo.desc1", "Data Energistics Echo AE Key — harvested from sculk using the Amethyst Tuning Fork.");
        add("gui.sakuramemorial.jei.annihilation.de_stellar_flux.desc1", "Data Energistics Stellar Flux AE Key — collected via Astronomical Observatory and Astronomical Mirror.");
        add("gui.sakuramemorial.jei.annihilation.de_blood.desc1", "Data Energistics Blood AE Key — obtained by killing mobs with the Data Extractor.");
        add("gui.sakuramemorial.jei.annihilation.de_experience.desc1", "Data Energistics Experience AE Key — obtained by killing mobs with the Data Extractor.");
        add("gui.sakuramemorial.jei.annihilation.de_common.desc2", "Also infinitely supplied by the Data Energistics Infinite Data Cell.");
        add("gui.sakuramemorial.jei.annihilation.ae2gvt_graviton.desc1", "AE2 Gravity Tech Graviton AE Key — collected by placing a Graviton Collector with a Black Hole.");
        add("gui.sakuramemorial.jei.annihilation.ae2gvt_antigraviton.desc1", "AE2 Gravity Tech Antigraviton AE Key — collected by placing a Graviton Collector with a White Hole.");
        add("gui.sakuramemorial.jei.annihilation.ae2gvt_graviton.desc2", "Also infinitely supplied by the Infinite ME Graviton Storage Cell.");
        add("gui.sakuramemorial.jei.annihilation.ae2gvt_fe.desc1", "AE2 Gravity Tech internal FE Energy AE Key — fed into ME storage via AE2GVT energy interfaces.");
        add("gui.sakuramemorial.jei.annihilation.omni_star_signal.desc1", "Omnisequence Star Signal AE Key — collected by the Star Sea Calculation Mainframe multiblock.");
        add("gui.sakuramemorial.jei.annihilation.omni_star_signal.desc2", "Also infinitely supplied by the Creative Star Signal Disk.");
        add("gui.sakuramemorial.jei.annihilation.ae2ts_time.desc1", "AE2 Time Tech Time AE Key — accumulated over time via Time Tech accelerators / collectors.");
        add("gui.sakuramemorial.jei.annihilation.ae2ts_time.desc2", "Also infinitely supplied by the Creative Time Cell.");
        add("gui.sakuramemorial.jei.annihilation.appflux_fe.desc1", "AppliedFlux FE Energy AE Key — inject FE into ME storage via Flux Accessor or Induction Card.");
        add("gui.sakuramemorial.jei.annihilation.appflux_fe.desc2", "Stored inside FE Storage Cells or ECO FE Storage Matrices.");
        add("gui.sakuramemorial.jei.annihilation.pigmee_note.desc1", "Complete the Research Note requirements to obtain the Hyperdimensional Pigmee.");
        add("gui.sakuramemorial.jei.annihilation.pigmee_note.desc2", "Research Notes can be obtained as a rare reward from AE2LT Mysterious Cells.");
        add("gui.sakuramemorial.jei.infinite_resources", "Infinite Resource Sources");
        add("gui.sakuramemorial.jei.infinite_resources.cell_tip", "Infinite Storage Cell — supplies %s infinite resource(s) inside any ME Drive.");
        add("gui.sakuramemorial.jei.infinite_resources.unit_tip", "Mnemosyne Athenaeum Infinite Unit — supplies %s infinite resource(s) on 1F Storage Walls.");
        add("gui.sakuramemorial.jei.infinite_resources.kjs_cell_tip", "KubeJS Custom Infinite Cell — supplies %s custom infinite resource(s).");
        add("gui.sakuramemorial.jei.infinite_resources.kjs_unit_tip", "KubeJS Custom Infinite Unit — supplies %s custom infinite resource(s) on 1F Storage Walls.");
        add("gui.sakuramemorial.jei.infinite_resources.creative_sakura_tip1", "Creative Sakura Memorial Cell — dynamically supplies all %s Sakura Memorial AE Key(s) infinitely.");
        add("gui.sakuramemorial.jei.infinite_resources.creative_sakura_tip2", "Also absorbs unlimited incoming Sakura Memorial AE Keys in any ME Drive.");
        add("gui.sakuramemorial.jei.infinite_resources.everything_tip1", "Creative-only omnipotent unit — supplies EVERY registered Item, Fluid, Chemical & AE Key infinitely.");
        add("gui.sakuramemorial.jei.infinite_resources.everything_tip2", "Also absorbs unlimited incoming resources of any type.");
        add("gui.sakuramemorial.jei.infinite_resources.everything_examples", "Right-side icons are showcase examples only (all registered resources are supported).");
        add("gui.sakuramemorial.jei.infinite_resources.external_cell_tip", "Addon Infinite Storage Cell — supplies %s infinite resource(s) inside an ME / ECO Drive.");
        add("gui.sakuramemorial.jei.infinite_resources.ecop_all_tip1", "Creative-only ECO/ECOP Matrix — supplies EVERY NeoECOAE & NeoECOPrototype item infinitely.");
        add("gui.sakuramemorial.jei.infinite_resources.ecop_all_tip2", "Does not absorb incoming items from other storage cells.");
        add("gui.sakuramemorial.jei.infinite_resources.ecop_all_examples", "Right-side icons are showcase examples only (all ECO & ECOP items are supported).");
        add("gui.sakuramemorial.jei.infinite_resources.zero_ae", "0 AE/t idle · Unlimited supply in terminals & autocrafting.");
        add("gui.sakuramemorial.spire.jei.role.coolant_t2", "T2 Coolant");
        add("gui.sakuramemorial.spire.jei.role.coolant_t1", "T1 Coolant");
        add("gui.sakuramemorial.spire.jei.role.solid_fuel", "Solid Fuel");
        add("gui.sakuramemorial.spire.jei.role.fluid_fuel", "Fluid Fuel");
        add("gui.sakuramemorial.spire.jei.role.chemical_fuel", "Chemical Fuel");
        add("gui.sakuramemorial.spire.jei.cost", "Cost: %s");
        add("gui.sakuramemorial.spire.jei.cost_solid", "1 / %s t");
        add("gui.sakuramemorial.spire.jei.output", "Output: %s");
        add("gui.sakuramemorial.spire.jei.multiplier", "Multiplier: %s");
        add("gui.sakuramemorial.spire.jei.total_energy", "Total: %s AE (%s t / %s s)");
        add("gui.sakuramemorial.jei.duration", "Duration: %ss (%s ticks)");
        add("gui.sakuramemorial.drive.summary.title", "Storage Cells (%s / 40)");
        add("gui.sakuramemorial.drive.summary.empty", "Empty: %s");
        add("gui.sakuramemorial.drive.summary.active", "In Use: %s");
        add("gui.sakuramemorial.drive.summary.types_full", "Types Full: %s");
        add("gui.sakuramemorial.drive.summary.full", "Full: %s");
        add("gui.sakuramemorial.slot.battery.title", "Energy Discharge Slot");
        add("gui.sakuramemorial.slot.battery.desc", "Insert AE/FE energy items to power this machine directly.");
        add("gui.sakuramemorial.slot.catalyst.title", "Catalyst Slot");
        add("gui.sakuramemorial.slot.catalyst.desc", "Unconsumed catalyst or seed item required by active recipes.");
        add("gui.sakuramemorial.slot.fishing_rod.title", "Fishing Rod Slot");
        add("gui.sakuramemorial.slot.fishing_rod.desc", "Insert a Fishing Rod (enchants like Luck of the Sea / Lure apply without durability loss).");
        add("gui.sakuramemorial.wonderland.me_full", "! ME Storage Full");
        add("gui.sakuramemorial.wonderland.pattern_status.illegal", "Illegal or duplicate pattern — inactive until removed.");
        add("gui.sakuramemorial.wonderland.clear_illegal_unit", "Eject Illegal Patterns");
        add("gui.sakuramemorial.wonderland.clear_illegal_unit.tip", "Click to return %s illegal/duplicate pattern(s) to your inventory.");
        add("gui.sakuramemorial.wonderland.clear_illegal_unit.none", "No illegal patterns in this unit.");
        add("message.sakuramemorial.wonderland.cleared_illegal_unit", "Returned %s illegal pattern(s) from this Pattern Unit.");
        add("gui.sakuramemorial.planisphere.cancel_all_confirm", "Click again to confirm cancelling ALL active crafting jobs!");
        add("gui.sakuramemorial.planisphere.tip.pause", "Pause this crafting job");
        add("gui.sakuramemorial.planisphere.tip.resume", "Resume this crafting job");
        add("gui.sakuramemorial.planisphere.tip.cancel_job", "Cancel this crafting job");
        add("gui.sakuramemorial.planisphere.tip.click_inspect", "Click row to inspect job items");
        add("gui.sakuramemorial.planisphere.tip.suspended", "❚❚ Suspended");
        add("gui.sakuramemorial.planisphere.tip.crafting", "⚙ Crafting: %s");
        add("gui.sakuramemorial.planisphere.tip.scheduled", "⏳ Scheduled: %s");
        add("gui.sakuramemorial.planisphere.tip.stored", "✔ Stored: %s");
        add("gui.sakuramemorial.planisphere.confirm.qty_label", "×Qty:");
        add("gui.sakuramemorial.planisphere.confirm.jei_missing", "JEI is not installed");
        add("gui.sakuramemorial.planisphere.confirm.jei_tip", "Bookmark target item in JEI");
        add("gui.sakuramemorial.planisphere.confirm.start_disabled_no_target", "Select a craftable item first");
        add("gui.sakuramemorial.planisphere.confirm.start_disabled_missing", "Missing ingredients — cannot start crafting");
        add("gui.sakuramemorial.planisphere.confirm.tip.click_select", "Click to plan this item");
        add("gui.sakuramemorial.planisphere.confirm.tip.missing", "! Missing: %s");
        add("gui.sakuramemorial.planisphere.confirm.tip.to_craft", "⚙ To Craft: %s");
        add("gui.sakuramemorial.planisphere.confirm.tip.stored", "✔ Stored: %s");
        add("gui.sakuramemorial.planisphere.confirm.tip.cycle_loops", "%s × %s loops");
        add("gui.sakuramemorial.planisphere.confirm.tip.cycle_seed_steps", "Seed: %s · %s steps");
        add("jei.sakuramemorial.multiblocks.name.mnemosyne", "Mnemosyne Athenaeum");
        add("jei.sakuramemorial.multiblocks.lbl.tier", "Tier");
        add("jei.sakuramemorial.multiblocks.lbl.st_item", "Item");
        add("jei.sakuramemorial.multiblocks.lbl.st_fluid", "Fluid");
        add("jei.sakuramemorial.multiblocks.lbl.st_chem", "Chem");
        add("jei.sakuramemorial.multiblocks.lbl.st_special", "Spec");
        add("jei.sakuramemorial.multiblocks.lbl.st_unstack", "Unstk");
        add("jei.sakuramemorial.multiblocks.lbl.st_bulk", "Bulk");
        add("jei.sakuramemorial.multiblocks.lbl.st_overflow", "Ovrflw");
        add("jei.sakuramemorial.multiblocks.lbl.st_omniverse", "Omni");
        add("jei.sakuramemorial.multiblocks.lbl.request", "Req");
        add("jei.sakuramemorial.multiblocks.lbl.quantum", "Quant");
        add("jei.sakuramemorial.multiblocks.lbl.channel", "Chan");
        add("jei.sakuramemorial.multiblocks.lbl.cabin", "Cabin");
        add("jei.sakuramemorial.multiblocks.lbl.anchor", "Anchor");
        add("jei.sakuramemorial.multiblocks.lbl.apothic", "Apoth");
        add("jei.sakuramemorial.multiblocks.tip.apothic_missing", "Requires Apothic Enchanting mod");
        add("tooltip.sakuramemorial.astral_convergence_spire_core.role", "Role: Generator & Energy Storage");

        // Permafrost Pantheon (Endgame Multiblock — ordered after Astral Convergence Spire)
        add("gui.sakuramemorial.multiblock.expected.vfx_air", "Air (Reserved VFX Volume — Must Be Clear)");
        add("gui.sakuramemorial.multiblock.vfx.on", "VFX Rendering: ON");
        add("gui.sakuramemorial.multiblock.vfx.off", "VFX Rendering: OFF");
        add("gui.sakuramemorial.multiblock.vfx.short_on", "VFX:ON");
        add("gui.sakuramemorial.multiblock.vfx.short_off", "VFX:OFF");
        add("gui.sakuramemorial.multiblock.vfx.tip", "Toggle visual effects only. Reserved VFX air space is always required for formation.");
        add("tooltip.sakuramemorial.permafrost_pantheon_core.role", "Role: All-in-One Processing Pattern Workstation");
        add("config.jade.plugin_sakuramemorial.permafrost_pantheon_info", "Permafrost Pantheon Info");
        add("jei.sakuramemorial.permafrost_pantheon", "Permafrost Pantheon");
        add("jei.sakuramemorial.multiblocks", "Multiblock Materials");
        add("jei.sakuramemorial.multiblocks.name.spire", "Astral Convergence Spire");
        add("jei.sakuramemorial.multiblocks.name.pantheon", "Permafrost Pantheon");
        add("jei.sakuramemorial.multiblocks.name.planisphere", "Somnium Planisphere");
        add("jei.sakuramemorial.multiblocks.name.wonderland", "Sakura Wonderland");
        add("jei.sakuramemorial.multiblocks.btn.reset", "Min");
        add("jei.sakuramemorial.multiblocks.tip.reset", "Reset to minimum formable configuration");
        add("jei.sakuramemorial.multiblocks.tier.none", "None");
        add("jei.sakuramemorial.multiblocks.tier.sakura", "Sakura");
        add("jei.sakuramemorial.multiblocks.tier.glacial", "Glacial");
        add("jei.sakuramemorial.multiblocks.tier.astral", "Astral");
        add("jei.sakuramemorial.multiblocks.tier.memorial", "Memorial");
        add("jei.sakuramemorial.multiblocks.tier.miracle", "Miracle");
        add("jei.sakuramemorial.multiblocks.tier.fathomless", "Fathomless");
        add("jei.sakuramemorial.multiblocks.tier.genesis", "Genesis");
        add("jei.sakuramemorial.multiblocks.lbl.coolant", "Coolant");
        add("jei.sakuramemorial.multiblocks.lbl.solid", "Solid");
        add("jei.sakuramemorial.multiblocks.lbl.fluid", "Fluid");
        add("jei.sakuramemorial.multiblocks.lbl.chem", "Chem");
        add("jei.sakuramemorial.multiblocks.lbl.download", "DL");
        add("jei.sakuramemorial.multiblocks.lbl.upload", "UL");
        add("jei.sakuramemorial.multiblocks.lbl.speed", "Speed");
        add("jei.sakuramemorial.multiblocks.lbl.parallel", "Parallel");
        add("jei.sakuramemorial.multiblocks.lbl.thread", "Thread");
        add("jei.sakuramemorial.multiblocks.lbl.storage", "Storage");
        add("jei.sakuramemorial.multiblocks.lbl.pattern", "Pattern");
        add("jei.sakuramemorial.multiblocks.lbl.module", "Module");
        add("jei.sakuramemorial.multiblocks.lbl.catalyst", "Catalyst");
        add("jei.sakuramemorial.multiblocks.lbl.item_in", "Item In");
        add("jei.sakuramemorial.multiblocks.lbl.item_out", "Item Out");
        add("jei.sakuramemorial.multiblocks.lbl.fluid_in", "Fluid In");
        add("jei.sakuramemorial.multiblocks.lbl.fluid_out", "Fluid Out");
        add("jei.sakuramemorial.multiblocks.lbl.bays", "Unit Bays");
        add("jei.sakuramemorial.multiblocks.on", "On");
        add("jei.sakuramemorial.multiblocks.off", "Off");
        add("jei.sakuramemorial.multiblocks.tip.tier", "Left-click: next tier · Right-click: previous tier");
        add("jei.sakuramemorial.multiblocks.tip.toggle", "Click to toggle this optional unit");
        add("jei.sakuramemorial.multiblocks.tip.count", "Left +1 · Right -1 · Shift ×10");
        add("jei.sakuramemorial.multiblocks.tip.spire_ae_cnt", "AE Cell count (Genesis locked to 1). Left +1 / Right -1 / Shift ×10");
        add("jei.sakuramemorial.multiblocks.tip.spire_fe_cnt", "FE Cell count (Genesis locked to 1). Left +1 / Right -1 / Shift ×10");
        add("jei.sakuramemorial.multiblocks.tip.bays", "Total functional unit bays occupied (remaining filled with Blank Units)");
        add("jei.sakuramemorial.multiblocks.tip.book_output", "Named Written Book for JEI fake-craft / AE2 pattern ordering");
        add("jei.sakuramemorial.multiblocks.book_label", "Checklist");
        add("jei.sakuramemorial.multiblocks.book.size", "Size: %s");
        add("jei.sakuramemorial.multiblocks.book.materials_header", "Materials (%s/%s)");
        add("jei.sakuramemorial.multiblocks.footer", "L:+1 / R:-1 · Shift:×10");
        add("jei.sakuramemorial.multiblocks.btn.preview3d", "3D");
        add("jei.sakuramemorial.multiblocks.btn.materials", "List");
        add("jei.sakuramemorial.multiblocks.btn.reset_view", "Reset");
        add("jei.sakuramemorial.multiblocks.tip.preview3d", "Toggle interactive 3D multiblock projection");
        add("jei.sakuramemorial.multiblocks.tip.materials", "Return to bill-of-materials & unit configurator");
        add("jei.sakuramemorial.multiblocks.tip.reset_view", "Reset camera angle, zoom, pan, and layer slice");
        add("jei.sakuramemorial.multiblocks.preview.auto_on", "↻ Auto");
        add("jei.sakuramemorial.multiblocks.preview.auto_off", "⏸ Hold");
        add("jei.sakuramemorial.multiblocks.preview.tip_auto", "Toggle automatic turntable rotation");
        add("jei.sakuramemorial.multiblocks.preview.mode_all", "All");
        add("jei.sakuramemorial.multiblocks.preview.mode_cut", "Cut ≤Y");
        add("jei.sakuramemorial.multiblocks.preview.mode_single", "Layer =Y");
        add("jei.sakuramemorial.multiblocks.preview.tip_slice_mode", "Cycle layer view: Full / Cutaway (≤Y) / Single Layer (=Y)");
        add("jei.sakuramemorial.multiblocks.preview.tip_layer_step", "Adjust visible Y layer (Shift: ±5 · Shift+Scroll in viewport)");
        add("jei.sakuramemorial.multiblocks.preview.tip_layer_reset", "Click to show all layers");
        add("jei.sakuramemorial.multiblocks.preview.tip_zoom", "Zoom in/out (or scroll mouse wheel in viewport)");
        add("jei.sakuramemorial.multiblocks.preview.hint", "L-Drag: Rotate · R-Drag: Pan · Scroll: Zoom · Shift+Scroll: Layer");
        add("jei.sakuramemorial.multiblocks.preview.blocks", "%s blocks");
        add("gui.sakuramemorial.pantheon.tier.none", "Base");
        add("gui.sakuramemorial.pantheon.tier.sakura", "Sakura");
        add("gui.sakuramemorial.pantheon.tier.glacial", "Glacial");
        add("gui.sakuramemorial.pantheon.tier.astral", "Astral");
        add("gui.sakuramemorial.pantheon.tier.memorial", "Memorial");
        add("gui.sakuramemorial.pantheon.tier.miracle", "Miracle");
        add("gui.sakuramemorial.pantheon.tier.fathomless", "Fathomless");
        add("gui.sakuramemorial.pantheon.tier.genesis", "Genesis");
        add("gui.sakuramemorial.pantheon.status.formed", "Structure: Formed");
        add("gui.sakuramemorial.pantheon.status.unformed", "Structure: Incomplete");
        add("gui.sakuramemorial.pantheon.unformed_hint", "Assemble the full Permafrost Pantheon structure (43×35×47) to activate.");
        add("gui.sakuramemorial.pantheon.stat.speed", "Speed: %s (%s)");
        add("gui.sakuramemorial.pantheon.stat.parallel", "Parallel: %s (%s)");
        add("gui.sakuramemorial.pantheon.stat.thread", "Threads: %s (%s)");
        add("gui.sakuramemorial.pantheon.stat.units", "Pattern Units: %s (%s slots) | Module Units: %s");
        add("gui.sakuramemorial.pantheon.energy.network_header", "ME Network Total Energy");
        add("gui.sakuramemorial.pantheon.energy.reserve_label", "Min Reserve: %s AE");
        add("gui.sakuramemorial.pantheon.energy.no_network", "No active ME Network connected");
        add("gui.sakuramemorial.pantheon.energy.bar_tip", "ME Network Energy: %s / %s AE");
        add("gui.sakuramemorial.pantheon.energy.reserve_tip", "Reserved Floor: %s AE (only excess energy may be used)");
        add("gui.sakuramemorial.pantheon.tasks.header", "Active Crafts (%s / %s threads)");
        add("gui.sakuramemorial.pantheon.tasks.idle", "Idle — awaiting ME pattern orders or manual Input Unit items/fluids.");
        add("gui.sakuramemorial.pantheon.tasks.blocked_ae", "Blocked: ME Storage Full");
        add("gui.sakuramemorial.pantheon.tasks.blocked_io", "Blocked: Output Unit Full");
        add("gui.sakuramemorial.pantheon.tasks.waiting_power", "Waiting for Power");
        add("gui.sakuramemorial.pantheon.terminal_slots", "Pattern Units: %s (%s slots)");
        add("gui.sakuramemorial.pantheon.expected.shrine_wall", "Pattern Unit, Module Unit, Catalyst Unit, or Blank Unit");
        add("gui.sakuramemorial.pantheon.pattern_status.invalid", "Illegal / unsupported Pantheon processing pattern");
        add("gui.sakuramemorial.pantheon.pattern_status.missing_module", "Missing required Module in Module Units");
        add("gui.sakuramemorial.pantheon.pattern_status.missing_catalyst", "Missing required Catalyst in Catalyst Units");
        add("gui.sakuramemorial.pantheon.expected.fluid_input", "Fluid Input Unit, Blank Unit, or Casing");
        add("gui.sakuramemorial.pantheon.expected.item_input", "Item Input Unit, Blank Unit, or Casing");
        add("gui.sakuramemorial.pantheon.expected.item_output", "Item Output Unit, Blank Unit, or Casing");
        add("gui.sakuramemorial.pantheon.expected.fluid_output", "Fluid Output Unit, Blank Unit, or Casing");
        add("gui.sakuramemorial.pantheon.expected.anchor_slot", "Anchor Unit, Blank Unit, or Casing");
        add("gui.sakuramemorial.pantheon.expected.perf_slot", "Speed / Parallel / Thread / Upload / Link / Anchor Unit (max 1 each) or Blank Unit");
        add("gui.sakuramemorial.pantheon.expected.addon_perf_slot", "Lightning Collapse Matrix / Multiplication Unit (max 1 each), Blank Unit, or Casing");
        add("gui.sakuramemorial.pantheon.expected.quantum_access", "Air, Trapdoor, or any access cover above Quantum Link");
        add("gui.sakuramemorial.pantheon.error.block_mismatch", "Mismatch at %s: expected %s");
        add("gui.sakuramemorial.pantheon.error.duplicate_io", "Duplicate I/O unit (%s) at %s — at most 1 of each I/O unit type is allowed!");
        add("gui.sakuramemorial.pantheon.error.duplicate_perf", "Duplicate performance unit (%s) at %s — only 1 unit per category is allowed!");
        add("gui.sakuramemorial.pantheon.jade.tiers", "Speed %s (%s) | Parallel %s (%s) | Threads %s (%s)");
        add("gui.sakuramemorial.pantheon.jade.network_energy", "ME Energy: %s / %s AE (Reserve: %s)");
        add("gui.sakuramemorial.pantheon.jade.module_units", "Module Units: %s (%s/%s)");
        add("gui.sakuramemorial.pantheon.jade.catalyst_units", "Catalyst Units: %s (%s/%s)");
        add("gui.sakuramemorial.multiblock.jade.formed", "Structure: Formed");
        add("gui.sakuramemorial.multiblock.jade.unformed", "Structure: Incomplete");
        add("gui.sakuramemorial.multiblock.jade.pattern_units", "Pattern Units: %s (%s/%s)");
        add("gui.sakuramemorial.multiblock.jade.this_unit", "This Unit: %s/%s");
        add("gui.sakuramemorial.multiblock.jade.me_energy", "ME Energy: %s / %s AE (%s)");
        add("gui.sakuramemorial.multiblock.jade.me_energy_infinite", "ME Energy: ∞ / ∞ AE");
        add("gui.sakuramemorial.planisphere.jade.pool", "Storage Pool: %s");
        add("gui.sakuramemorial.planisphere.jade.threads", "Threads: %s");
        add("gui.sakuramemorial.mnemosyne.jade.channels", "Channels: %s");
        add("gui.sakuramemorial.pantheon.jei.speed_by_tier", "Time: 250t → 0t (by Speed Unit)");
        add("gui.sakuramemorial.pantheon.jei.tier_time_tip", "Base 250t | Sakura 200t | Glacial 160t | Astral 100t | Memorial 50t | Miracle 5t | Fathomless 1t | Genesis 0t (×4)");
        add("gui.sakuramemorial.pantheon.jei.req.fathomless_short", "Fathomless+ Full");
        add("gui.sakuramemorial.pantheon.jei.req.genesis_short", "Genesis Full");
        add("gui.sakuramemorial.pantheon.jei.req.fathomless_title", "Requires Full Pantheon (Fathomless or Genesis)");
        add("gui.sakuramemorial.pantheon.jei.req.genesis_title", "Requires Full Genesis Pantheon");
        add("gui.sakuramemorial.pantheon.jei.req.rule_no_blank", "• No Blank Units allowed anywhere");
        add("gui.sakuramemorial.pantheon.jei.req.rule_full_sides", "• All 288 side slots must be Pattern/Module/Catalyst Units");
        add("gui.sakuramemorial.pantheon.jei.req.rule_no_io", "• No Item/Fluid I/O Units (replace front slots with Casing)");
        add("gui.sakuramemorial.pantheon.jei.req.no_multiplier", "• Exempt from Genesis Speed ×4 multiplier");
        add("gui.sakuramemorial.pantheon.jei.min_tier_short", "Min Tier: %s");
        add("gui.sakuramemorial.pantheon.jei.min_tier_title", "Requires Pantheon Tier: %s+");
        add("gui.sakuramemorial.pantheon.jei.min_tier_desc", "• Speed, Parallel, and Thread Units must all be at least %s tier.");
        add("gui.sakuramemorial.pantheon.jei.basic_title", "Requires Pantheon Tier: Base");
        add("gui.sakuramemorial.pantheon.jei.basic_desc", "• Craftable in any formed Permafrost Pantheon.");

        // Somnium Planisphere (Endgame Dynamic Crafting CPU Multiblock — ordered after Permafrost Pantheon)
        add("tooltip.sakuramemorial.somnium_planisphere_core.role", "Role: Large Crafting CPU");
        add("config.jade.plugin_sakuramemorial.somnium_planisphere_info", "Somnium Planisphere Info");
        add("gui.sakuramemorial.planisphere.tier.none", "Base");
        add("gui.sakuramemorial.planisphere.tier.sakura", "Sakura");
        add("gui.sakuramemorial.planisphere.tier.glacial", "Glacial");
        add("gui.sakuramemorial.planisphere.tier.astral", "Astral");
        add("gui.sakuramemorial.planisphere.tier.memorial", "Memorial");
        add("gui.sakuramemorial.planisphere.tier.miracle", "Miracle");
        add("gui.sakuramemorial.planisphere.tier.fathomless", "Fathomless");
        add("gui.sakuramemorial.planisphere.tier.genesis", "Genesis");
        add("gui.sakuramemorial.planisphere.status.formed", "Structure: Formed");
        add("gui.sakuramemorial.planisphere.status.unformed", "Structure: Incomplete");
        add("gui.sakuramemorial.planisphere.unformed_hint", "Assemble the full Somnium Planisphere structure (45×27×45) to activate.");
        add("gui.sakuramemorial.planisphere.stat.parallel", "Co-Processors: %s (%s)");
        add("gui.sakuramemorial.planisphere.stat.threads", "Threads: %s / %s");
        add("gui.sakuramemorial.planisphere.stat.power", "Power: %s AE/t");
        add("gui.sakuramemorial.planisphere.stat.storage_units", "Storage Units: %s (%s)");
        add("gui.sakuramemorial.planisphere.storage.header", "Shared Storage Pool (Dynamic Sub-CPU Splitting)");
        add("gui.sakuramemorial.planisphere.storage.available", "Available: %s / %s");
        add("gui.sakuramemorial.planisphere.storage.infinite", "∞ Infinite Pool (Fathomless — Never Deducted)");
        add("gui.sakuramemorial.planisphere.storage.genesis", "∞+ Transcendent Pool (Genesis — Never Deducted)");
        add("gui.sakuramemorial.planisphere.storage.none", "0 B (Install Storage Units on the inner ring)");
        add("gui.sakuramemorial.planisphere.mode.label", "Order Mode: %s");
        add("gui.sakuramemorial.planisphere.mode.any", "Any");
        add("gui.sakuramemorial.planisphere.mode.player", "Players Only");
        add("gui.sakuramemorial.planisphere.mode.machine", "Machines Only");
        add("gui.sakuramemorial.planisphere.cancel_all", "Cancel All");
        add("gui.sakuramemorial.planisphere.subcpus.header", "Active Split Sub-CPUs (%s)");
        add("gui.sakuramemorial.planisphere.subcpus.idle", "Idle — awaiting AE2 crafting orders (100 AE/t standby).");
        add("gui.sakuramemorial.planisphere.draining", "Returning Items to ME Network...");
        add("gui.sakuramemorial.planisphere.expected.unit_slot", "Somnium Planisphere Functional Unit or Blank Unit");
        add("gui.sakuramemorial.planisphere.expected.anchor_slot", "Anchor Unit, Blank Unit, or Casing");
        add("gui.sakuramemorial.planisphere.expected.quantum_access", "Air, Trapdoor, or any access cover above Quantum Link");
        add("gui.sakuramemorial.planisphere.error.block_mismatch", "Mismatch at %s: expected %s");
        add("gui.sakuramemorial.planisphere.error.fathomless_exclusive", "Illegal Storage Layout: Fathomless Storage Unit is strictly mutually exclusive (found %s storage units, max 1 allowed)!");
        add("gui.sakuramemorial.planisphere.error.genesis_exclusive", "Illegal Storage Layout: Genesis Storage Unit is strictly mutually exclusive (found %s storage units, max 1 allowed)!");
        add("gui.sakuramemorial.planisphere.error.storage_overflow", "Illegal Storage Capacity (%s): total %s exceeds next-tier single-unit cap of %s!");
        add("gui.sakuramemorial.planisphere.jade.stats", "Pool %s | Parallel %s | Threads %s");
        add("gui.sakuramemorial.planisphere.storage.infinite_long", "%s B (Fathomless — Never Deducted)");
        add("gui.sakuramemorial.planisphere.ignore_unit.clear", "Clear");
        add("gui.sakuramemorial.planisphere.ignore_unit.slot_empty_hint", "Click with item, Shift-click from inventory, or drag from JEI");
        add("gui.sakuramemorial.planisphere.ignore_unit.slot_clear_hint", "Right-click or click with empty hand to clear");
        add("gui.sakuramemorial.planisphere.ignore_unit.exclude_modules_hint", "Sakura Memorial modules cannot be added");
        add("gui.sakuramemorial.planisphere.rail.title", "CPUs (%s Split)");
        add("gui.sakuramemorial.planisphere.rail.main", "Planisphere Main");
        add("gui.sakuramemorial.planisphere.rail.empty", "No split jobs");
        add("gui.sakuramemorial.planisphere.open_order", "New Order");
        add("gui.sakuramemorial.planisphere.hook.order", "★ Planisphere");
        add("gui.sakuramemorial.planisphere.hook.order_tip", "Open Somnium Planisphere 330×260 Order Console (supports circular crafting)");
        add("gui.sakuramemorial.planisphere.hook.status", "★ Planisphere");
        add("gui.sakuramemorial.planisphere.hook.status_tip", "Open Somnium Planisphere 427×226 Status Console");
        add("gui.sakuramemorial.planisphere.confirm.title", "Somnium Planisphere — Order Confirmation");
        add("gui.sakuramemorial.planisphere.confirm.search_hint", "Search craftables...");
        add("gui.sakuramemorial.planisphere.confirm.pick_item", "Pick Item");
        add("gui.sakuramemorial.planisphere.confirm.view_plan", "View Plan");
        add("gui.sakuramemorial.planisphere.confirm.picker_hint", "Select a craftable item from the ME network:");
        add("gui.sakuramemorial.planisphere.confirm.no_craftables", "No craftable patterns found on this ME network.");
        add("gui.sakuramemorial.planisphere.confirm.report_hdr", "Material & Step Report (%s)");
        add("gui.sakuramemorial.planisphere.confirm.no_plan", "No plan computed yet.");
        add("gui.sakuramemorial.planisphere.confirm.cycles_title", "Cycles (%s)");
        add("gui.sakuramemorial.planisphere.confirm.no_cycles", "No circular loops used (standard acyclic DAG plan).");
        add("gui.sakuramemorial.planisphere.confirm.cycles_disabled", "Circular crafting is disabled.");
        add("gui.sakuramemorial.planisphere.confirm.cpu_line", "Parallel: %s | Pool: %s");
        add("gui.sakuramemorial.planisphere.confirm.bytes_line", "Required Storage: %s");
        add("gui.sakuramemorial.planisphere.confirm.back", "Back");
        add("gui.sakuramemorial.planisphere.confirm.replan", "Replan");
        add("gui.sakuramemorial.planisphere.confirm.cycle_on", "Cycles: ON");
        add("gui.sakuramemorial.planisphere.confirm.cycle_off", "Cycles: OFF");
        add("gui.sakuramemorial.planisphere.confirm.start", "Start");
        add("gui.sakuramemorial.planisphere.confirm.err_missing", "Missing items or seed");
        add("gui.sakuramemorial.planisphere.confirm.err_offline", "ME network offline");
        add("message.sakuramemorial.planisphere.none_online", "No formed & online Somnium Planisphere found on this ME network.");

        // Sakura Wonderland (Endgame Molecular Assembly Multiblock — ordered after Somnium Planisphere)
        add("tooltip.sakuramemorial.sakura_wonderland_core.role", "Role: Large Molecular Assembly Chamber");
        add("config.jade.plugin_sakuramemorial.sakura_wonderland_info", "Sakura Wonderland Info");
        add("gui.sakuramemorial.wonderland.tier.none", "Base");
        add("gui.sakuramemorial.wonderland.tier.sakura", "Sakura");
        add("gui.sakuramemorial.wonderland.tier.glacial", "Glacial");
        add("gui.sakuramemorial.wonderland.tier.astral", "Astral");
        add("gui.sakuramemorial.wonderland.tier.memorial", "Memorial");
        add("gui.sakuramemorial.wonderland.tier.miracle", "Miracle");
        add("gui.sakuramemorial.wonderland.tier.fathomless", "Fathomless");
        add("gui.sakuramemorial.wonderland.tier.genesis", "Genesis");
        add("gui.sakuramemorial.wonderland.vfx.on", "VFX: ON");
        add("gui.sakuramemorial.wonderland.vfx.off", "VFX: OFF");
        add("gui.sakuramemorial.wonderland.reserve_short", "Res: %s");
        add("gui.sakuramemorial.wonderland.status.formed", "Structure: Formed");
        add("gui.sakuramemorial.wonderland.status.unformed", "Structure: Incomplete");
        add("gui.sakuramemorial.wonderland.unformed_hint", "Assemble the full Sakura Wonderland structure (31×29×31) to activate.");
        add("gui.sakuramemorial.wonderland.stat.speed", "Spd: %s (%s)");
        add("gui.sakuramemorial.wonderland.stat.parallel", "Par: %s");
        add("gui.sakuramemorial.wonderland.stat.thread", "Thr: %s/%s");
        add("gui.sakuramemorial.wonderland.stat.patterns", "Patterns: %s / %s (%s units)");
        add("gui.sakuramemorial.wonderland.upload.on", "Upload: Active");
        add("gui.sakuramemorial.wonderland.upload.off", "Upload: None");
        add("gui.sakuramemorial.wonderland.catalysis.on", "Weeping Rime: ON");
        add("gui.sakuramemorial.wonderland.catalysis.off", "Weeping Rime: OFF");
        add("gui.sakuramemorial.wonderland.catalysis.disabled", "Weeping Rime: Disabled");
        add("gui.sakuramemorial.wonderland.catalysis.disabled_tip", "Weeping Rime Catalysis is disabled by server configuration.");
        add("gui.sakuramemorial.wonderland.catalysis.tip_1", "Weeping Rime Catalysis (100 Weeping Rime / craft)");
        add("gui.sakuramemorial.wonderland.catalysis.tip_2", "ME Network Stock: %s Weeping Rime");
        add("gui.sakuramemorial.wonderland.catalysis.tip_3", "Boosts T0–T5 by +1 tier (auto-falls back if < 100; T6 uses 0 Rime; T5 catalyzed 1t still simulates).");
        add("gui.sakuramemorial.wonderland.clear_illegal", "Clear Illegal (%s)");
        add("gui.sakuramemorial.wonderland.clear_illegal.tip_1", "Extract all invalid/broken patterns to your inventory");
        add("gui.sakuramemorial.wonderland.clear_illegal.tip_2", "Overflow drops at your feet and refreshes ME pattern cache.");
        add("gui.sakuramemorial.wonderland.byproduct", "Sakura Memorial Byproduct: %s/%s (+%s) | Total: %s");
        add("gui.sakuramemorial.wonderland.byproduct.total", "Total Produced: %s");
        add("gui.sakuramemorial.wonderland.deposit_short", "Drop");
        add("gui.sakuramemorial.wonderland.deposit.tip_1", "Quick Pattern Deposit");
        add("gui.sakuramemorial.wonderland.deposit.tip_2", "Click or Shift-Click encoded molecular patterns to route into Pattern Units (auto-deduplicated).");
        add("gui.sakuramemorial.wonderland.tasks.header", "Active Assembly Threads (%s)");
        add("gui.sakuramemorial.wonderland.tasks.idle", "Idle — awaiting ME molecular assembly orders (100 AE/t standby).");
        add("gui.sakuramemorial.wonderland.terminal_slots", "%s Pattern Units (%s slots)");
        add("gui.sakuramemorial.wonderland.expected.func_slot", "Sakura Wonderland Speed / Parallel / Thread / Upload / Link / Anchor Unit (max 1 each), Blank Unit, or Border Block");
        add("gui.sakuramemorial.wonderland.error.duplicate_func", "Duplicate functional unit (%s) at %s — only 1 unit per category is allowed!");
        add("gui.sakuramemorial.wonderland.expected.speed_slot", "Sakura Wonderland Speed Unit (T1–T6) or Blank Unit");
        add("gui.sakuramemorial.wonderland.expected.parallel_slot", "Sakura Wonderland Parallel Unit (T1–T6) or Blank Unit");
        add("gui.sakuramemorial.wonderland.expected.thread_slot", "Sakura Wonderland Thread Unit (T1–T6) or Blank Unit");
        add("gui.sakuramemorial.wonderland.expected.upload_slot", "Sakura Wonderland Upload Unit or Blank Unit");
        add("gui.sakuramemorial.wonderland.expected.pattern_slot", "Sakura Wonderland Pattern Unit or Blank Unit");
        add("gui.sakuramemorial.wonderland.expected.anchor_slot", "Anchor Unit, Blank Unit, or Lime Stained Glass");
        add("gui.sakuramemorial.wonderland.expected.quantum_access", "Air, Trapdoor, or any access cover in front of Quantum Link");
        add("gui.sakuramemorial.wonderland.error.block_mismatch", "Mismatch at %s: expected %s");
        add("gui.sakuramemorial.wonderland.jade.stats", "Speed %s | Parallel %s | Threads %s");
        add("gui.sakuramemorial.wonderland.jade.byproduct", "Sakura Memorial Byproduct: %s/%s (+%s)");
        add("gui.sakuramemorial.wonderland.jade.patterns", "Patterns %s/%s | Byproduct %s/%s");
        add("gui.sakuramemorial.wonderland.jade.illegal", "Illegal Patterns Quarantined: %s");
        add("message.sakuramemorial.wonderland.duplicate_pattern", "Duplicate pattern rejected: identical input/output pattern already exists in Sakura Wonderland!");
        add("message.sakuramemorial.wonderland.invalid_pattern", "Unsupported or invalid pattern: only legal molecular assembler patterns are accepted.");
        add("message.sakuramemorial.wonderland.pattern_units_full", "All installed Sakura Wonderland Pattern Units are full!");
        add("message.sakuramemorial.wonderland.not_formed", "Sakura Wonderland is not formed yet.");
        add("message.sakuramemorial.wonderland.pattern_deposited", "Pattern deposited into Sakura Wonderland Pattern Unit.");
        add("message.sakuramemorial.wonderland.no_illegal_patterns", "All stored patterns are valid — no illegal patterns found.");
        add("message.sakuramemorial.wonderland.cleared_illegal_patterns", "Cleared %s illegal pattern(s) from Sakura Wonderland.");

        addDualModuleTranslations(false, false);
        addMnemosyneTranslations(false, false);
        addLocalizedUiTranslations(false, false);
        addConfigTranslations(false, false);
        addAdvancementTranslations(false, false);
    }

    private void addSimplifiedChineseTranslations() {
        Map<String, String> translations = new HashMap<>();

        // 創造模式標籤
        translations.put("itemGroup.sakuramemorial", "AE2: 繁樱幻忆");
        translations.put("sakuramemorial.mod_name", "AE2：繁樱幻忆");
        translations.put("creativetab.sakuramemorial.items_tab", "AE2: 繁樱幻忆");
        translations.put("creativetab.sakuramemorial.tools_tab", "AE2: 繁樱幻忆 - 升级与模具");

        // 方塊
        translations.put("block.sakuramemorial.astral_block", "星宇块");
        translations.put("block.sakuramemorial.enlightened_astral_block", "辉光星宇块");
        translations.put("block.sakuramemorial.astral_tiles", "星宇瓦");
        translations.put("block.sakuramemorial.cracked_astral_tiles", "裂纹星宇瓦");
        translations.put("block.sakuramemorial.astral_pillar", "星宇柱");
        translations.put("block.sakuramemorial.chiseled_astral_block", "雕纹星宇块");
        translations.put("block.sakuramemorial.astral_stairs", "星宇楼梯");
        translations.put("block.sakuramemorial.astral_slab", "星宇台阶");
        translations.put("block.sakuramemorial.astral_wall", "星宇墙");
        translations.put("block.sakuramemorial.astral_trapdoor", "星宇活板门");
        translations.put("block.sakuramemorial.astral_door", "星宇门");

        translations.put("block.sakuramemorial.sakura_block", "繁樱块");
        translations.put("block.sakuramemorial.galvanized_sakura_block", "凝能繁樱块");
        translations.put("block.sakuramemorial.sakura_tiles", "繁樱瓦");
        translations.put("block.sakuramemorial.cracked_sakura_tiles", "裂纹繁樱瓦");
        translations.put("block.sakuramemorial.sakura_pillar", "繁樱柱");
        translations.put("block.sakuramemorial.chiseled_sakura_block", "雕纹繁樱块");
        translations.put("block.sakuramemorial.sakura_stairs", "繁樱楼梯");
        translations.put("block.sakuramemorial.sakura_slab", "繁樱台阶");
        translations.put("block.sakuramemorial.sakura_wall", "繁樱墙");
        translations.put("block.sakuramemorial.sakura_trapdoor", "繁樱活板门");
        translations.put("block.sakuramemorial.sakura_door", "繁樱门");

        translations.put("block.sakuramemorial.sakura_crystal_block", "繁樱水晶块");
        translations.put("block.sakuramemorial.galvanized_sakura_crystal_block", "凝能繁樱水晶块");
        translations.put("block.sakuramemorial.sakura_crystal_tiles", "繁樱水晶瓦");
        translations.put("block.sakuramemorial.sakura_crystal_pillar", "繁樱水晶柱");
        translations.put("block.sakuramemorial.chiseled_sakura_crystal_block", "雕纹繁樱水晶块");
        translations.put("block.sakuramemorial.sakura_crystal_stairs", "繁樱水晶楼梯");
        translations.put("block.sakuramemorial.sakura_crystal_slab", "繁樱水晶台阶");
        translations.put("block.sakuramemorial.sakura_crystal_fence", "繁樱水晶栅栏");
        translations.put("block.sakuramemorial.sakura_crystal_fence_gate", "繁樱水晶栅栏门");
        translations.put("block.sakuramemorial.sakura_crystal_wall", "繁樱水晶墙");

        translations.put("block.sakuramemorial.damaged_budding_sakura_crystal", "破损的繁樱水晶母岩");
        translations.put("block.sakuramemorial.chipped_budding_sakura_crystal", "开裂的繁樱水晶母岩");
        translations.put("block.sakuramemorial.flawed_budding_sakura_crystal", "有瑕的繁樱水晶母岩");
        translations.put("block.sakuramemorial.flawless_budding_sakura_crystal", "无瑕的繁樱水晶母岩");
        translations.put("block.sakuramemorial.small_sakura_crystal_bud", "小型繁樱水晶芽");
        translations.put("block.sakuramemorial.medium_sakura_crystal_bud", "中型繁樱水晶芽");
        translations.put("block.sakuramemorial.large_sakura_crystal_bud", "大型繁樱水晶芽");
        translations.put("block.sakuramemorial.sakura_crystal_cluster", "繁樱水晶簇");

        translations.put("block.sakuramemorial.sakura_pearl_block", "繁樱珍珠块");
        translations.put("block.sakuramemorial.galvanized_sakura_pearl_block", "凝能繁樱珍珠块");
        translations.put("block.sakuramemorial.sakura_pearl_tiles", "繁樱珍珠瓦");
        translations.put("block.sakuramemorial.sakura_pearl_pillar", "繁樱珍珠柱");
        translations.put("block.sakuramemorial.chiseled_sakura_pearl_block", "雕纹繁樱珍珠块");
        translations.put("block.sakuramemorial.sakura_pearl_stairs", "繁樱珍珠楼梯");
        translations.put("block.sakuramemorial.sakura_pearl_slab", "繁樱珍珠台阶");
        translations.put("block.sakuramemorial.sakura_pearl_fence", "繁樱珍珠栅栏");
        translations.put("block.sakuramemorial.sakura_pearl_fence_gate", "繁樱珍珠栅栏门");
        translations.put("block.sakuramemorial.sakura_pearl_wall", "繁樱珍珠墙");

        translations.put("block.sakuramemorial.glacial_prism_block", "霜华灵髓块");
        translations.put("block.sakuramemorial.glacial_prism_lamp", "霜华灵髓灯");
        translations.put("block.sakuramemorial.glacial_prism_pillar", "霜华灵髓柱");
        translations.put("block.sakuramemorial.chiseled_glacial_prism_block", "雕纹霜华灵髓块");
        translations.put("block.sakuramemorial.glacial_prism_stairs", "霜华灵髓楼梯");
        translations.put("block.sakuramemorial.glacial_prism_slab", "霜华灵髓台阶");
        translations.put("block.sakuramemorial.glacial_prism_wall", "霜华灵髓墙");

        translations.put("block.sakuramemorial.sakura_memorial_block", "繁樱幻忆块");
        translations.put("block.sakuramemorial.sakura_riuri", "繁樱琉璃");
        translations.put("block.sakuramemorial.sakura_riuri_pane", "繁樱琉璃片");
        translations.put("block.sakuramemorial.sakura_riuri_trapdoor", "繁樱琉璃活板门");
        translations.put("block.sakuramemorial.sakura_riuri_door", "繁樱琉璃门");
        translations.put("block.sakuramemorial.sakura_memorial_riuri_pane", "繁樱幻忆琉璃片");
        translations.put("block.sakuramemorial.sakura_memorial_riuri_trapdoor", "繁樱幻忆琉璃活板门");
        translations.put("block.sakuramemorial.sakura_memorial_riuri_door", "繁樱幻忆琉璃门");

        translations.put("block.sakuramemorial.astral_pedestal", "星空展示台");
        translations.put("block.sakuramemorial.sakura_monolith", "樱花塔柱");
        translations.put("block.sakuramemorial.frost_monolith", "雪花塔柱");
        translations.put("block.sakuramemorial.stardust_monolith", "星尘塔柱");
        translations.put("message.sakuramemorial.monolith.radius", "粒子扩散半径：%s 格");
        translations.put("message.sakuramemorial.astral_pedestal.rotation_on", "展示旋转：已开启");
        translations.put("message.sakuramemorial.astral_pedestal.rotation_off", "展示旋转：已暂停");

        // 模具

        // 壓印模板
        translations.put("item.sakuramemorial.enlightened_astral_press", "辉光星宇压印模板");
        translations.put("item.sakuramemorial.sakura_memorial_press", "繁樱幻忆压印模板");
        translations.put("item.sakuramemorial.cosmilite_press", "寰宇压印模板");

        // 粉塵
        translations.put("item.sakuramemorial.astral_dust", "星宇粉");
        translations.put("item.sakuramemorial.sakura_dust", "繁樱粉");
        translations.put("item.sakuramemorial.sakura_crystal_dust", "繁樱水晶粉");
        translations.put("item.sakuramemorial.sakura_pearl_dust", "繁樱珍珠粉");
        translations.put("item.sakuramemorial.glacial_dust", "霜华灵髓粉");
        translations.put("item.sakuramemorial.sakura_memorial_dust", "繁樱幻忆粉");

        // 粒
        translations.put("item.sakuramemorial.astral_nugget", "星宇粒");
        translations.put("item.sakuramemorial.sakura_nugget", "繁樱粒");
        translations.put("item.sakuramemorial.sakura_memorial_nugget", "繁樱幻忆粒");

        // 錠/合金
        translations.put("item.sakuramemorial.astral_ingot", "星宇锭");
        translations.put("item.sakuramemorial.enlightened_astral_ingot", "辉光星宇锭");
        translations.put("item.sakuramemorial.sakura_ingot", "繁樱锭");
        translations.put("item.sakuramemorial.galvanized_sakura_ingot", "凝能繁樱锭");
        translations.put("item.sakuramemorial.sakura_memorial_alloy", "繁樱幻忆合金");

        // 寶石與特殊核心材料
        translations.put("item.sakuramemorial.sakura_crystal", "繁樱水晶");
        translations.put("item.sakuramemorial.galvanized_sakura_crystal", "凝能繁樱水晶");
        translations.put("item.sakuramemorial.sakura_pearl", "繁樱珍珠");
        translations.put("item.sakuramemorial.galvanized_sakura_pearl", "凝能繁樱珍珠");
        translations.put("item.sakuramemorial.glacial_prism", "霜华灵髓");
        translations.put("item.sakuramemorial.stardust_shard", "星辉碎晶");
        translations.put("item.sakuramemorial.memorial_folio", "幻忆典页");
        translations.put("item.sakuramemorial.miracle_matter", "奇迹物质");
        translations.put("item.sakuramemorial.acolyte_relic", "初信·虔信圣契");
        translations.put("item.sakuramemorial.sakura_relic", "侍祭·繁樱誓章");
        translations.put("item.sakuramemorial.glacial_relic", "司祭·霜华圣徽");
        translations.put("item.sakuramemorial.astral_relic", "星使·星宇圣印");
        translations.put("item.sakuramemorial.memorial_relic", "圣徒·幻忆圣匣");
        translations.put("item.sakuramemorial.miracle_relic", "神谕·奇迹圣冕");
        translations.put("item.sakuramemorial.fathomless_sigil", "溟瀚铭印");
        translations.put("item.sakuramemorial.genesis_codex", "创世原典");

        // 電路
        translations.put("item.sakuramemorial.printed_enlightened_astral_circuit", "印刷辉光星宇电路");
        translations.put("item.sakuramemorial.printed_sakura_memorial_circuit", "印刷繁樱幻忆电路");
        translations.put("item.sakuramemorial.sakura_memorial_processor", "繁樱幻忆处理器");
        translations.put("item.sakuramemorial.miracle_wafer", "奇迹晶圆");
        translations.put("item.sakuramemorial.miracle_processor", "奇迹处理器");

        // 染料
        translations.put("item.sakuramemorial.sakura_dye", "繁樱染料");

        // 硬币（依进度排序）
        translations.put("item.sakuramemorial.copper_coin", "铜硬币");
        translations.put("item.sakuramemorial.iron_coin", "铁硬币");
        translations.put("item.sakuramemorial.gold_coin", "金硬币");
        translations.put("item.sakuramemorial.sakura_coin", "繁樱硬币");
        translations.put("item.sakuramemorial.diamond_coin", "钻石硬币");
        translations.put("item.sakuramemorial.glacial_coin", "霜华硬币");
        translations.put("item.sakuramemorial.netherite_coin", "下界合金硬币");
        translations.put("item.sakuramemorial.sakura_memorial_coin", "繁樱幻忆硬币");
        translations.put("item.sakuramemorial.miracle_coin", "奇迹硬币");
        translations.put("item.sakuramemorial.fathomless_coin", "溟瀚硬币");

        // 流体与流体桶（依进度排序）
        translations.put("fluid_type.sakuramemorial.magma", "熔融岩浆");
        translations.put("fluid.sakuramemorial.magma", "熔融岩浆");
        translations.put("block.sakuramemorial.magma_fluid_block", "熔融岩浆");
        translations.put("fluid_type.sakuramemorial.slime", "熔融黏液");
        translations.put("fluid.sakuramemorial.slime", "熔融黏液");
        translations.put("block.sakuramemorial.slime_fluid_block", "熔融黏液");
        translations.put("fluid_type.sakuramemorial.powder_snow", "细雪流体");
        translations.put("fluid.sakuramemorial.powder_snow", "细雪流体");
        translations.put("block.sakuramemorial.powder_snow_fluid_block", "细雪流体");
        translations.put("fluid_type.sakuramemorial.molten_sakura", "熔融繁樱");
        translations.put("fluid.sakuramemorial.molten_sakura", "熔融繁樱");
        translations.put("block.sakuramemorial.molten_sakura_fluid_block", "熔融繁樱");
        translations.put("fluid_type.sakuramemorial.glacial_aether", "霜华灵液");
        translations.put("fluid.sakuramemorial.glacial_aether", "霜华灵液");
        translations.put("block.sakuramemorial.glacial_aether_fluid_block", "霜华灵液");
        translations.put("fluid_type.sakuramemorial.molten_astral", "熔融星宇");
        translations.put("fluid.sakuramemorial.molten_astral", "熔融星宇");
        translations.put("block.sakuramemorial.molten_astral_fluid_block", "熔融星宇");
        translations.put("fluid_type.sakuramemorial.molten_sakura_memorial", "熔融繁樱幻忆");
        translations.put("fluid.sakuramemorial.molten_sakura_memorial", "熔融繁樱幻忆");
        translations.put("block.sakuramemorial.molten_sakura_memorial_fluid_block", "熔融繁樱幻忆");
        translations.put("fluid_type.sakuramemorial.liquid_memory", "幻忆灵泉");
        translations.put("fluid.sakuramemorial.liquid_memory", "幻忆灵泉");
        translations.put("block.sakuramemorial.liquid_memory_fluid_block", "幻忆灵泉");
        translations.put("fluid_type.sakuramemorial.stellar_permafrost", "永冻星霜");
        translations.put("fluid.sakuramemorial.stellar_permafrost", "永冻星霜");
        translations.put("block.sakuramemorial.stellar_permafrost_fluid_block", "永冻星霜");
        translations.put("item.sakuramemorial.magma_bucket", "熔融岩浆桶");
        translations.put("item.sakuramemorial.slime_bucket", "熔融黏液桶");
        translations.put("item.sakuramemorial.powder_snow_bucket", "细雪流体桶");
        translations.put("item.sakuramemorial.molten_sakura_bucket", "熔融繁樱桶");
        translations.put("item.sakuramemorial.glacial_aether_bucket", "霜华灵液桶");
        translations.put("item.sakuramemorial.molten_astral_bucket", "熔融星宇桶");
        translations.put("item.sakuramemorial.molten_sakura_memorial_bucket", "熔融繁樱幻忆桶");
        translations.put("item.sakuramemorial.liquid_memory_bucket", "幻忆灵泉桶");
        translations.put("item.sakuramemorial.stellar_permafrost_bucket", "永冻星霜桶");

        // 新增基础元件与材料
        translations.put("block.sakuramemorial.sakura_memorial_riuri", "繁樱幻忆琉璃");
        translations.put("block.sakuramemorial.sakura_machine_core", "繁樱机器核心");
        translations.put("block.sakuramemorial.frost_sakura_core", "霜樱晶核");
        translations.put("block.sakuramemorial.sakura_memorial_machine_core", "繁樱幻忆机器核心");

        // 机器升级卡
        translations.put("item.sakuramemorial.sakura_acceleration_card", "繁樱加速卡");
        translations.put("item.sakuramemorial.glacial_acceleration_card", "霜华加速卡");
        translations.put("item.sakuramemorial.astral_acceleration_card", "星宇加速卡");
        translations.put("item.sakuramemorial.memorial_acceleration_card", "幻忆加速卡");
        translations.put("item.sakuramemorial.miracle_acceleration_card", "奇迹加速卡");
        translations.put("item.sakuramemorial.fathomless_acceleration_card", "溟瀚加速卡");
        translations.put("item.sakuramemorial.genesis_acceleration_card", "创世加速卡");
        translations.put("item.sakuramemorial.sakura_energy_card", "繁樱能量卡");
        translations.put("item.sakuramemorial.glacial_energy_card", "霜华能量卡");
        translations.put("item.sakuramemorial.astral_energy_card", "星宇能量卡");
        translations.put("item.sakuramemorial.memorial_energy_card", "幻忆能量卡");
        translations.put("item.sakuramemorial.miracle_energy_card", "奇迹能量卡");
        translations.put("item.sakuramemorial.fathomless_energy_card", "溟瀚能量卡");
        translations.put("item.sakuramemorial.genesis_energy_card", "创世能量卡");
        translations.put("item.sakuramemorial.sakura_capacity_card", "繁樱容量卡");
        translations.put("item.sakuramemorial.glacial_capacity_card", "霜华容量卡");
        translations.put("item.sakuramemorial.astral_capacity_card", "星宇容量卡");
        translations.put("item.sakuramemorial.memorial_capacity_card", "幻忆容量卡");
        translations.put("item.sakuramemorial.miracle_capacity_card", "奇迹容量卡");
        translations.put("item.sakuramemorial.fathomless_capacity_card", "溟瀚容量卡");
        translations.put("item.sakuramemorial.genesis_capacity_card", "创世容量卡");
        translations.put("item.sakuramemorial.sakura_parallel_card", "繁樱并行卡");
        translations.put("item.sakuramemorial.glacial_parallel_card", "霜华并行卡");
        translations.put("item.sakuramemorial.astral_parallel_card", "星宇并行卡");
        translations.put("item.sakuramemorial.memorial_parallel_card", "幻忆并行卡");
        translations.put("item.sakuramemorial.miracle_parallel_card", "奇迹并行卡");
        translations.put("item.sakuramemorial.fathomless_parallel_card", "溟瀚并行卡");
        translations.put("item.sakuramemorial.genesis_parallel_card", "创世并行卡");
        translations.put("gui.sakuramemorial.reserve.title", "ME 预留能量");
        translations.put("gui.sakuramemorial.gui_length.title", "界面长度: %s");
        translations.put("gui.sakuramemorial.gui_length.short", "短");
        translations.put("gui.sakuramemorial.gui_length.medium", "中");
        translations.put("gui.sakuramemorial.gui_length.tall", "长");
        translations.put("gui.sakuramemorial.gui_length.full", "全展开");
        translations.put("gui.sakuramemorial.gui_length.hint", "左键切换下一长度 | 右键切换上一长度");
        translations.put("gui.sakuramemorial.reserve.input", "预留数值");
        translations.put("gui.sakuramemorial.reserve.hint", "点击打开手动输入与快捷预设（0..8E）");
        translations.put("item.sakuramemorial.ae_output_card", "AE输出卡");
        translations.put("item.sakuramemorial.biome_card", "群系卡");
        translations.put("item.sakuramemorial.dimension_card", "维度卡");
        translations.put("item.sakuramemorial.height_card", "高度卡");

        // 功能模块
        translations.put("item.sakuramemorial.memorial_staff", "幻忆手杖");
        translations.put("item.sakuramemorial.cryo_saber", "霜华光剑");
        translations.put("item.sakuramemorial.aurora_bow", "棱光晶弓");
        translations.put("item.sakuramemorial.cosmilite_omni_tool", "寰宇全能工具");
        translations.put("item.sakuramemorial.memorial_riuri_veil", "幻忆琉璃纱");
        translations.put("item.sakuramemorial.memorial_riuri_plume", "幻忆琉璃羽衣");
        translations.put("item.sakuramemorial.memorial_riuri_silks", "幻忆琉璃轻裳");
        translations.put("item.sakuramemorial.memorial_riuri_chimes", "幻忆琉璃铃");
        translations.put("item.sakuramemorial.cryo_soul", "仙剑冰魂");
        translations.put("item.sakuramemorial.dreamwand", "幻梦法杖");
        translations.put("curios.identifier.cryo_soul", "霜华之魂");
        translations.put("curios.modifiers.cryo_soul", "装备在霜华之魂槽位时：");
        translations.put("curios.identifier.mnemosyne_terminal", "幻忆无线终端");
        translations.put("curios.modifiers.mnemosyne_terminal", "装备在幻忆无线终端槽位时:");
        translations.put("curios.identifier.pocket_watch", "怀表");
        translations.put("curios.modifiers.pocket_watch", "装备在怀表槽位时:");
        translations.put("item.sakuramemorial.sakura_placeholder", "繁樱占位符");
        translations.put("item.sakuramemorial.sakura_memorial_card", "繁樱幻忆卡");
        translations.put("block.sakuramemorial.sakura_galvanizer", "繁樱凝能仪");
        translations.put("block.sakuramemorial.sakura_generator", "繁樱聚能仪");
        translations.put("block.sakuramemorial.sakura_forger", "繁樱匠作站");
        translations.put("block.sakuramemorial.sakura_mixer", "繁樱混合仪");
        translations.put("block.sakuramemorial.sakura_bottling_station", "繁樱灌装站");
        translations.put("block.sakuramemorial.sakura_tideveil", "繁樱汐影仪");
        translations.put("block.sakuramemorial.sakura_harmonizer", "繁樱共鸣仪");
        translations.put("block.sakuramemorial.sakura_emporium", "繁樱百汇仪");
        translations.put("block.sakuramemorial.sakura_starbreaker", "繁樱碎星仪");
        translations.put("block.sakuramemorial.sakura_fabricator", "繁樱构筑仪");
        translations.put("block.sakuramemorial.sakura_polymerizer", "繁樱汇铸仪");
        translations.put("block.sakuramemorial.sakura_refluentor", "繁樱回流仪");
        translations.put("block.sakuramemorial.sakura_calciner", "繁樱锻冶仪");
        translations.put("block.sakuramemorial.sakura_germinator", "繁樱培育仪");
        translations.put("block.sakuramemorial.sakura_disintegrator", "繁樱解络仪");
        translations.put("block.sakuramemorial.sakura_phasor", "繁樱嬗变仪");
        translations.put("block.sakuramemorial.sakura_synthesizer", "繁樱模造仪");
        translations.put("block.sakuramemorial.sakura_collapsor", "繁樱坍缩仪");
        translations.put("block.sakuramemorial.sakura_memorial_drive", "繁樱幻忆驱动器");
        translations.put("block.sakuramemorial.sakura_memorial_pattern_provider", "繁樱幻忆样板供应器");
        translations.put("block.sakuramemorial.sakura_memorial_interface", "繁樱幻忆接口");
        translations.put("block.sakuramemorial.energy_cell_sakura", "繁樱能量单元");
        translations.put("block.sakuramemorial.energy_cell_glacial", "霜华能量单元");
        translations.put("block.sakuramemorial.energy_cell_astral", "星宇能量单元");
        translations.put("block.sakuramemorial.energy_cell_memorial", "幻忆能量单元");
        translations.put("block.sakuramemorial.energy_cell_miracle", "奇迹能量单元");
        translations.put("block.sakuramemorial.energy_cell_fathomless", "溟瀚能量单元");
        translations.put("block.sakuramemorial.energy_cell_genesis", "创世能量单元");
        translations.put("config.jade.plugin_sakuramemorial.energy_cell_info", "繁樱能量单元信息");
        translations.put("config.jade.plugin_sakuramemorial.structure_protected", "结构保护提示");
        translations.put("tooltip.sakuramemorial.jade.from_structure.sakura_block", "重点文物保护单位，严禁盗采。");
        translations.put("tooltip.sakuramemorial.jade.from_structure.astral_block", "失事舰体残骸，结构崩解不可回收。");
        translations.put("gui.sakuramemorial.energy_cell.stored", "已存储: %s / %s AE (%s)");
        translations.put("gui.sakuramemorial.jade.gen_rate", "当前发电: %s AE/t");
        translations.put("gui.sakuramemorial.jade.gen_parallel", "并行燃烧份数: %sx");
        translations.put("gui.sakuramemorial.jade.gen_burn", "剩余燃烧时间: %s ticks");
        translations.put("gui.sakuramemorial.jade.gen_fluid", "燃料流体: %s (%s mB)");
        translations.put("gui.sakuramemorial.jade.gen_coolant", "冷却液效率: %sx");
        translations.put("gui.sakuramemorial.slot.generator_fuel.title", "固体燃料槽");
        translations.put("gui.sakuramemorial.slot.generator_fuel.desc", "可放入任意固体燃料（煤炭、木炭、烈焰棒等）");
        translations.put("gui.sakuramemorial.slot.generator_fuel.no_bucket", "拒绝桶装燃料与容器物品，请使用左侧流体槽");
        translations.put("tooltip.sakuramemorial.memorial_staff.energy", "AE 能量：%s / %s AE");
        translations.put("tooltip.sakuramemorial.memorial_staff.chain_status", "连锁采集：%s (上限：%s 格)");
        translations.put("tooltip.sakuramemorial.memorial_staff.desc", "右键或潜行右键无损采集特殊方块与精准采集方块");
        translations.put("tooltip.sakuramemorial.memorial_staff.hint_gui", "右键或潜行右键空气：打开连锁配置界面");
        translations.put("tooltip.sakuramemorial.dreamwand.mode.none", "无（关闭预览）");
        translations.put("tooltip.sakuramemorial.dreamwand.mode.astral_convergence_spire", "星界聚能塔");
        translations.put("tooltip.sakuramemorial.dreamwand.mode.permafrost_pantheon", "永冻圣殿");
        translations.put("tooltip.sakuramemorial.dreamwand.mode.somnium_planisphere", "织梦星盘");
        translations.put("tooltip.sakuramemorial.dreamwand.mode.sakura_wonderland", "繁樱幻梦仙境");
        translations.put("tooltip.sakuramemorial.dreamwand.mode", "当前蓝图：%s");
        translations.put("tooltip.sakuramemorial.dreamwand.preview_pos", "预览坐标：[%s, %s, %s]");
        translations.put("tooltip.sakuramemorial.dreamwand.preview_none", "预览坐标：未锁定");
        translations.put("tooltip.sakuramemorial.dreamwand.network_online", "ME 网络：已绑定 (%s, %s, %s) — 在线");
        translations.put("tooltip.sakuramemorial.dreamwand.network_offline", "ME 网络：已绑定 (%s, %s, %s) — 离线");
        translations.put("tooltip.sakuramemorial.dreamwand.network_unlinked", "ME 网络：未绑定");
        translations.put("tooltip.sakuramemorial.dreamwand.hint_sneak", "潜行右键：绑定无线访问点 / 对控制器搭建或拆除 / 打开配置界面");
        translations.put("tooltip.sakuramemorial.dreamwand.hint_right_click", "普通右键：锁定预览(控制器或上方1格) / 解除预览");
        translations.put("tooltip.sakuramemorial.dreamwand.no_energy", "无需电量 · 不消耗能量");
        translations.put("tooltip.sakuramemorial.dreamwand.tool_mode", "当前模式：%s");
        translations.put("tooltip.sakuramemorial.dreamwand.tool_mode.build", "建筑");
        translations.put("tooltip.sakuramemorial.dreamwand.tool_mode.dismantle", "拆除");
        translations.put("gui.sakuramemorial.dreamwand.title", "幻梦法杖配置");
        translations.put("gui.sakuramemorial.dreamwand.mode_label", "操作模式：");
        translations.put("gui.sakuramemorial.dreamwand.blueprint_label", "蓝图选择：");
        translations.put("gui.sakuramemorial.dreamwand.anim_label", "建造与拆除动画（20~1200 ticks）：");
        translations.put("gui.sakuramemorial.dreamwand.anim_ticks_label", "动画时长 (ticks)");
        translations.put("tooltip.sakuramemorial.dreamwand.anim.instant", "瞬间建筑");
        translations.put("tooltip.sakuramemorial.dreamwand.anim.minimal", "极简微光");
        translations.put("tooltip.sakuramemorial.dreamwand.anim.sakura_ring", "落樱幻阵");
        translations.put("tooltip.sakuramemorial.dreamwand.anim.star_stream", "星轨织梦");
        translations.put("tooltip.sakuramemorial.dreamwand.anim_status_instant", "动画：瞬间建筑");
        translations.put("tooltip.sakuramemorial.dreamwand.anim_status_timed", "动画：%1$s（%3$s 秒／%2$s ticks）");
        translations.put("gui.sakuramemorial.dreamwand.clear_preview", "清除预览");
        translations.put("gui.sakuramemorial.dreamwand.preview_locked_short", "锚点: [%s, %s, %s]");
        translations.put("gui.sakuramemorial.dreamwand.dismantle_hint", "拆除模式会保留核心（请用扳手拆除），背包与ME空间不足时自动停止。");
        translations.put("message.sakuramemorial.dreamwand.linked", "幻梦法杖已绑定至无线访问点 [%s, %s, %s]");
        translations.put("message.sakuramemorial.dreamwand.mode_switched", "幻梦法杖蓝图: %s");
        translations.put("message.sakuramemorial.dreamwand.config_saved", "幻梦法杖已切换至 %s 模式 · 蓝图: %s · 动画: %s");
        translations.put("message.sakuramemorial.dreamwand.preview_locked", "已锁定 %s 预览于 [%s, %s, %s]");
        translations.put("message.sakuramemorial.dreamwand.preview_locked_controller", "已自动对齐控制器并锁定 %s 预览于 [%s, %s, %s]");
        translations.put("message.sakuramemorial.dreamwand.preview_cleared", "已解除幻梦法杖预览");
        translations.put("message.sakuramemorial.dreamwand.build_already_running", "该控制器已有正在执行的搭建或拆除任务！");
        translations.put("message.sakuramemorial.dreamwand.build_started", "已开始从底层自动搭建 %s……");
        translations.put("message.sakuramemorial.dreamwand.build_done", "%s 自动搭建完成：已放置 %s 个方块，跳过 %s 个阻挡方块。");
        translations.put("message.sakuramemorial.dreamwand.build_unloaded", "已跳过 %s 个位于未加载区块的方块。");
        translations.put("message.sakuramemorial.dreamwand.build_missing_header", "缺少以下 %s 种材料：");
        translations.put("message.sakuramemorial.dreamwand.build_missing_line", "  - %s ×%s");
        translations.put("message.sakuramemorial.dreamwand.build_missing_more", "  ……其余 %s 种材料已省略。");
        translations.put("message.sakuramemorial.dreamwand.dismantle_already_running", "该控制器已有正在执行的搭建或拆除任务！");
        translations.put("message.sakuramemorial.dreamwand.dismantle_started", "已开始安全拆除 %s（保留核心）……");
        translations.put("message.sakuramemorial.dreamwand.dismantle_done", "%s 拆除完成：已拆除 %s 个方块，跳过 %s 个。");
        translations.put("message.sakuramemorial.dreamwand.dismantle_stopped_full", "%s 在拆除 %s 个方块后停止：背包与 ME 空间不足！核心已保留。");
        translations.put("message.sakuramemorial.memorial_staff.no_energy", "AE 能量不足（需要 1,000 AE）");
        translations.put("message.sakuramemorial.memorial_staff.harvested_chain", "已连锁采集 %s 个方块");
        translations.put("gui.sakuramemorial.memorial_staff.title", "幻忆手杖配置");
        translations.put("gui.sakuramemorial.memorial_staff.chain_toggle", "开启连锁采集");
        translations.put("gui.sakuramemorial.memorial_staff.chain_hint", "按住 Ctrl 强制连锁采集");
        translations.put("gui.sakuramemorial.memorial_staff.chain_limit", "连锁数量");
        translations.put("gui.sakuramemorial.memorial_staff.chain_limit_label", "单次连锁上限 (%s - %s)：");
        translations.put("gui.sakuramemorial.memorial_staff.chain_limit_value", "上限: %s 格");
        translations.put("tooltip.sakuramemorial.cryo_saber.quote", "『冰的光芒划破黑暗、冰的温度冻结生命、冰的剑刃左右世界』");
        translations.put("tooltip.sakuramemorial.cryo_saber.energy", "AE 能量：%s / %s AE");
        translations.put("tooltip.sakuramemorial.cryo_saber.fluid", "霜华灵液：%s / %s mB");
        translations.put("tooltip.sakuramemorial.cryo_saber.state_full", "状态：拥有冰魂之力");
        translations.put("tooltip.sakuramemorial.cryo_saber.state_lost", "状态：失去灵气");
        translations.put("tooltip.sakuramemorial.cryo_saber.wireless_linked", "无线访问点：已绑定（自动补充 AE 与霜华灵液）");
        translations.put("tooltip.sakuramemorial.cryo_saber.wireless_unlinked", "可放入 AE2 无线访问点绑定，自动补充 AE 与霜华灵液");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_iaijutsu", "居合斩：%s");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_burst", "冰气爆发：%s");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_icy", "召唤冰儿：%s");
        translations.put("tooltip.sakuramemorial.cryo_saber.icy_ready", "可召唤");
        translations.put("tooltip.sakuramemorial.cryo_saber.icy_active", "已召唤");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_hint_iaijutsu", "(短按右键)");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_hint_burst", "(潜行右键)");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_hint_icy_summon", "(蓄力右键)");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_hint_icy_recall", "(蓄力右键收回)");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_icy_lonely", "召唤冰儿：主人…你在哪…冰儿好孤独…");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_ready", "可释放");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_cooldown", "%2$s 秒（%1$s ticks）");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_unavailable", "无法释放");
        translations.put("tooltip.sakuramemorial.cryo_soul.quote", "『凝极地之心，铸霜华之魂。』");
        translations.put("tooltip.sakuramemorial.cryo_soul.energy", "AE 能量：%s / %s AE");
        translations.put("tooltip.sakuramemorial.cryo_soul.state_active", "状态：冰魂共鸣");
        translations.put("tooltip.sakuramemorial.cryo_soul.state_unpowered", "状态：失去灵气");
        translations.put("tooltip.sakuramemorial.cryo_soul.icy_totem", "冰儿图腾：%s");
        translations.put("tooltip.sakuramemorial.cryo_soul.totem_unsummoned", "未召唤");
        translations.put("tooltip.sakuramemorial.cryo_soul.totem_active", "可用");
        translations.put("tooltip.sakuramemorial.cryo_soul.totem_used", "已消耗");
        translations.put("message.sakuramemorial.cryo_saber.no_energy_skill", "AE 能量不足（需要 80,000 AE）");
        translations.put("message.sakuramemorial.cryo_saber.no_fluid_burst", "霜华灵液不足（需要 1,000 mB）");
        translations.put("message.sakuramemorial.cryo_saber.no_energy_icy", "AE 能量不足（需要 > 100,000 AE）");
        translations.put("message.sakuramemorial.cryo_saber.no_fluid_icy", "霜华灵液不足（需要 >= 8,000 mB）");
        translations.put("message.sakuramemorial.cryo_saber.burst_cooldown", "冰气爆发冷却中：剩余 %s 秒");
        translations.put("message.sakuramemorial.cryo_saber.iaijutsu_cooldown", "居合斩冷却中：剩余 %s 秒");
        translations.put("message.sakuramemorial.cryo_saber.icy_summoned", "已召唤冰儿");
        translations.put("message.sakuramemorial.cryo_saber.icy_recalled", "已收回冰儿");
        translations.put("message.sakuramemorial.cryo_saber.icy_unloaded", "冰儿位于未加载区块，无法收回…");
        translations.put("message.sakuramemorial.icy.retreated_to_saber", "冰儿撑不住啦，先缩回霜华光剑里缓一缓！");
        translations.put("entity.sakuramemorial.icy", "冰儿");
        translations.put("entity.sakuramemorial.icy_bolt", "冰气弹");
        translations.put("tooltip.sakuramemorial.aurora_bow.quote", "『棱光裂穹、晶矢如雨，极昼之辉照彻长空』");
        translations.put("tooltip.sakuramemorial.aurora_bow.energy", "AE 能量：%s / %s AE");
        translations.put("tooltip.sakuramemorial.aurora_bow.state_powered", "状态：棱光充盈");
        translations.put("tooltip.sakuramemorial.aurora_bow.state_offline", "状态：能量耗尽");
        translations.put("tooltip.sakuramemorial.aurora_bow.skill_explosive", "爆炸箭：%s");
        translations.put("tooltip.sakuramemorial.aurora_bow.skill_rebound", "反冲箭：%s");
        translations.put("tooltip.sakuramemorial.aurora_bow.skill_sky", "天箭：%s");
        translations.put("tooltip.sakuramemorial.aurora_bow.skill_hint_explosive", "(短按右键)");
        translations.put("tooltip.sakuramemorial.aurora_bow.skill_hint_rebound", "(潜行右键)");
        translations.put("tooltip.sakuramemorial.aurora_bow.skill_hint_sky", "(蓄力右键)");
        translations.put("message.sakuramemorial.aurora_bow.no_energy_normal", "AE 能量不足（需要 %s AE）");
        translations.put("message.sakuramemorial.aurora_bow.no_energy_explosive", "AE 能量不足（需要 16,000 AE）");
        translations.put("message.sakuramemorial.aurora_bow.no_energy_rebound", "AE 能量不足（需要 16,000 AE）");
        translations.put("message.sakuramemorial.aurora_bow.no_energy_sky", "AE 能量不足（至少需要 10,000 AE）");
        translations.put("message.sakuramemorial.aurora_bow.explosive_cooldown", "爆炸箭冷却中：剩余 %s 秒");
        translations.put("message.sakuramemorial.aurora_bow.rebound_cooldown", "反冲箭冷却中：剩余 %s 秒");
        translations.put("message.sakuramemorial.aurora_bow.sky_cooldown", "天箭冷却中：剩余 %s 秒");
        translations.put("entity.sakuramemorial.crystal_arrow", "水晶矢");
        translations.put("entity.sakuramemorial.explosive_arrow", "爆炸箭");
        translations.put("entity.sakuramemorial.rebound_arrow", "反冲箭");
        translations.put("entity.sakuramemorial.sky_arrow", "天箭");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.energy", "AE 能量：%s / %s AE");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.unpowered", "能量不足，仅有扳手功能可用");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.mining_speed", "挖掘速度：%s");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.enchant_mode_silk_touch", "模式：精准采集");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.enchant_mode_fortune", "模式：时运 %s");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.auto_smelt", "自动熔炼：%s");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.chain_status", "连锁挖掘：%s（%s，上限：%s）");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.mode.pickaxe", "[镐]");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.mode.axe", "[斧]");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.mode.shovel", "[铲]");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.mode.hoe", "[锄]");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.mode.shears", "[剪]");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.mode.brush", "[刷]");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.mode.wrench", "[扳手]");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.mode.flint_and_steel", "[打火石]");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.wireless_linked", "无线访问点：已绑定（自动补充 AE）");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.wireless_unlinked", "可放入 AE2 无线访问点绑定，自动补充 AE 能量");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.hint_gui", "潜行右键空气开启子工具与挖掘速度配置界面");
        translations.put("message.sakuramemorial.cosmilite_omni_tool.no_energy_blink", "AE 能量不足（需要 50,000 AE）");
        translations.put("message.sakuramemorial.cosmilite_omni_tool.mined_chain", "已连锁挖掘 %s 个方块");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.title", "寰宇全能工具配置");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.subtools_label", "子工具开关：");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.toggle.pickaxe", "镐");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.toggle.axe", "斧");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.toggle.shovel", "铲");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.toggle.hoe", "锄");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.toggle.shears", "剪刀");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.toggle.brush", "刷子");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.toggle.wrench", "扳手");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.toggle.flint_and_steel", "打火石");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.priority_hint", "优先级：刷子 > 剪刀 > 斧 > 铲 > 锄 > 扳手 > 打火石");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.enchant_mode_label", "内置挖掘模式（互斥）：");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.silk_touch_on", "精准采集：开");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.silk_touch_off", "精准采集：关");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.fortune_off", "时运：关");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.fortune_level", "时运：%s");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.toggle.auto_smelt", "自动熔炼（×4 能耗）");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.speed", "挖掘速度");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.speed_label", "挖掘速度 (%s - %s)：");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.speed_value", "速度: %s");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.chain_section_label", "连锁挖掘：");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.chain_toggle", "开启连锁挖掘");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.chain_shape_button", "形状：%s");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.chain_limit", "连锁上限");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.chain_limit_label", "连锁数量上限 (%s - %s)：");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.chain_limit_value", "上限: %s 格");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.chain_ctrl_hint", "按住 Ctrl 强制连锁挖掘");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.shape.shapeless", "无形状");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.shape.tunnel_1x2", "标准矿道 (1×2)");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.shape.tunnel_3x3", "大型隧道 (3×3)");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.shape.staircase_up", "向上阶梯 (1×3)");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.shape.staircase_down", "向下阶梯 (1×3)");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.shape.horizontal_plane", "水平面 (同 Y 矩形)");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.shape.vertical_plane", "垂直面 (矩形墙面)");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.shape.cube_9x9x9", "立方体 (9×9×9)");
        translations.put("hud.sakuramemorial.cosmilite_omni_tool.chain_active", "连锁: %s | 选区 %s / %s 格");
        translations.put("hud.sakuramemorial.cosmilite_omni_tool.chain_active_ctrl", "连锁 [Ctrl]: %s | 选区 %s / %s 格");
        translations.put("hud.sakuramemorial.cosmilite_omni_tool.chain_idle", "连锁: %s | 上限 %s 格");
        translations.put("hud.sakuramemorial.cosmilite_omni_tool.chain_idle_ctrl", "连锁 [Ctrl]: %s | 上限 %s 格");
        translations.put("tooltip.sakuramemorial.memorial_riuri_armor.energy", "AE 能量：%s / %s AE");
        translations.put("tooltip.sakuramemorial.memorial_riuri_armor.unpowered", "未充能：附魔与套装效果已失效");
        translations.put("message.sakuramemorial.memorial_riuri_armor.shield_absorbed", "幻忆护盾抵消了 %s 点伤害 (-%s AE)");
        translations.put("tooltip.sakuramemorial.memorial_riuri_armor.dreams_blessing", "梦想庇佑：");
        translations.put("tooltip.sakuramemorial.memorial_riuri_armor.status_active", "已激活");
        translations.put("tooltip.sakuramemorial.memorial_riuri_armor.status_inactive", "未激活");
        translations.put("tooltip.sakuramemorial.memorial_riuri_armor.phantom_of_the_past", "往昔幻影：");
        translations.put("tooltip.sakuramemorial.memorial_riuri_armor.phantom_ready", "可用");
        translations.put("tooltip.sakuramemorial.memorial_riuri_armor.phantom_cooldown", "%2$s 秒（%1$s ticks）");
        translations.put("gui.sakuramemorial.slot.function.title", "功能槽");
        translations.put("gui.sakuramemorial.slot.function.accepts", "可放入的模块 / 模具:");
        translations.put("gui.sakuramemorial.slot.function.molds", "各类成型 / 打包 / 拆解模具");
        translations.put("gui.sakuramemorial.slot.function.presses", "压印模板（AE2 与繁樱幻忆）");
        translations.put("gui.sakuramemorial.slot.function.world_triggers", "装满的流体桶 / 微型 TNT");
        translations.put("gui.sakuramemorial.slot.function.more", "……以及其余 %s 种模块");
        translations.put("gui.sakuramemorial.slot.tool.title", "工具槽");
        translations.put("gui.sakuramemorial.slot.tool.desc", "可放入任意原版或模组工具（镐、斧、锹、锄、剪刀、AIOT/Paxel、通用机械工具等）");
        translations.put("gui.sakuramemorial.slot.tool.no_cost", "不消耗工具耐久，也不消耗工具自身电量（FE / J / AE）");
        translations.put("gui.sakuramemorial.starbreaker.status.need_ae_output_card", "缺失条件：需安装 AE 输出卡");
        translations.put("gui.sakuramemorial.starbreaker.status.need_me_network", "缺失条件：需接入在线的 ME 网络");
        translations.put("gui.sakuramemorial.starbreaker.status.need_silk_touch", "缺失条件：产出漂浮物质需要带精准采集的破坏面板");
        translations.put("gui.sakuramemorial.starbreaker.status.plane_condition_unmet", "缺失条件：请检查群系、Y 轴高度（粉尘需最顶层）或合法输入（也可在输入区放入已读取的群系卡／高度卡／维度卡）");
        translations.put("gui.sakuramemorial.starbreaker.status.need_lightning_input", "缺失条件：需输入充能雪球、避雷针或雷暴凝核");
        translations.put("gui.sakuramemorial.starbreaker.status.need_hole_catalyst", "缺失条件：需在输入区放入黑洞或白洞（不消耗）");
        translations.put("gui.sakuramemorial.starbreaker.status.need_graviton_junk", "缺失条件：需放入任意垃圾物品以转化为引力子／反引力子");
        translations.put("gui.sakuramemorial.starbreaker.status.need_night_or_signal_realm", "缺失条件：仅限露天夜晚、离讯之境（星讯界），或放入已读取对应维度的维度卡");
        translations.put("gui.sakuramemorial.starbreaker.status.need_data_extractor_input", "缺失条件：请在输入格放入盔甲架或刷怪蛋");
        translations.put("gui.sakuramemorial.starbreaker.status.need_data_sanctum_junk", "缺失条件：请在输入格放入任意垃圾物品");
        translations.put("gui.sakuramemorial.starbreaker.status.me_storage_full", "已暂停：ME 网络无法接收产出");
        translations.put("gui.sakuramemorial.starbreaker.status.output_full", "已暂停：输出格已满（无法返还容器）");
        translations.put("gui.sakuramemorial.slot.ae_output.title", "AE 输出卡槽");
        translations.put("gui.sakuramemorial.slot.upgrade.title", "升级卡槽");
        translations.put("gui.sakuramemorial.slot.upgrade.accepts", "支持的升级卡:");
        translations.put("gui.sakuramemorial.slot.upgrade.entry", "• %s（上限: %s 张）");
        translations.put("gui.sakuramemorial.slot.upgrade.cat.acceleration", "加速卡系列");
        translations.put("gui.sakuramemorial.slot.upgrade.cat.parallel", "并行卡系列");
        translations.put("gui.sakuramemorial.slot.upgrade.cat.energy", "能量卡系列");
        translations.put("gui.sakuramemorial.slot.upgrade.cat.capacity", "容量卡系列");
        translations.put("tooltip.sakuramemorial.upgrade.supported_machines", "可放入机器：");
        translations.put("tooltip.sakuramemorial.upgrade.supported_machines_collapsed", "可放入 %s 台繁樱机器（按住 Shift 查看全部）");
        translations.put("tooltip.sakuramemorial.module.compatible_machines", "适配机器：%s");
        translations.put("tooltip.sakuramemorial.fusion_module.energy_overdrive", "繁樱构筑仪装有至少 1 张创世级能量卡时：电量上限提升至 %s AE");
        translations.put("gui.sakuramemorial.chemical_input", "化学品输入槽");
        translations.put("gui.sakuramemorial.chemical_fuel_tank", "化学燃料槽");
        translations.put("gui.sakuramemorial.chemical_output", "化学品输出槽");
        translations.put("gui.sakuramemorial.priority", "优先级");
        translations.put("gui.sakuramemorial.export_input_ae", "将输入栏输出至 AE 网络");
        translations.put("gui.sakuramemorial.export_output_ae", "将输出栏输出至 AE 网络");
        translations.put("gui.sakuramemorial.ae_export_priority.ae_first", "导出优先: 优先输出至 ME 网络");
        translations.put("gui.sakuramemorial.ae_export_priority.io_first", "导出优先: 优先尊重机器侧面 IO");
        translations.put("gui.sakuramemorial.ae_export_priority.hint", "点击切换导出优先级");
        translations.put("gui.sakuramemorial.clear_tank", "清空槽位");
        translations.put("gui.sakuramemorial.clear_tank.confirm", "再次点击以确认清空");
        translations.put("gui.sakuramemorial.clear_tank.shift_hint", "Shift + 左键极速清空");
        translations.put("gui.sakuramemorial.redstone.title", "红石模式: %s");
        translations.put("gui.sakuramemorial.redstone.hint", "左键/右键循环切换");
        translations.put("gui.sakuramemorial.redstone.ignore", "忽略");
        translations.put("gui.sakuramemorial.redstone.high", "有信号时激活");
        translations.put("gui.sakuramemorial.redstone.low", "无信号时激活");
        translations.put("gui.sakuramemorial.redstone.pulse", "脉冲激活");
        translations.put("gui.sakuramemorial.whitelist.title", "配方白名单（16 格）");
        translations.put("gui.sakuramemorial.whitelist.active", "已启用（已屏蔽默认匹配）");
        translations.put("gui.sakuramemorial.whitelist.inactive", "未配置（使用全局预排序默认匹配）");
        translations.put("gui.sakuramemorial.whitelist.empty_slot", "空白名单槽位");
        translations.put("gui.sakuramemorial.whitelist.slot_hint", "左键设定/替换 | 右键清空 | 支持 JEI 拖放");
        translations.put("gui.sakuramemorial.whitelist.match_components.on", "匹配组件");
        translations.put("gui.sakuramemorial.whitelist.match_components.off", "忽略组件");
        translations.put("gui.sakuramemorial.whitelist.match_components.desc_on", "白名单中带自定义组件的物品将严格比对组件数据。");
        translations.put("gui.sakuramemorial.whitelist.match_components.desc_off", "普通物品仅比对物品 ID，忽略耐久、电量、改名等附加数据。");
        translations.put("gui.sakuramemorial.whitelist.match_components.forced_hint", "本质靠组件区分的物品（模块、药水、奇点、刷怪笼等）始终严格比对组件。");
        translations.put("gui.sakuramemorial.auto_balance.on", "自动均分: 开启");
        translations.put("gui.sakuramemorial.auto_balance.off", "自动均分: 关闭");
        translations.put("tooltip.sakuramemorial.common.on", "开启");
        translations.put("tooltip.sakuramemorial.common.off", "关闭");
        translations.put("tooltip.sakuramemorial.machine.saved_config", "已保存配置");
        translations.put("tooltip.sakuramemorial.sakura_generator", "被动提供 100 AE/tick，也可以燃烧固体或流体燃料的发电机。");
        translations.put("tooltip.sakuramemorial.sakura_galvanizer", "能同时为所有格子内支持 FE 与 AE 能量的物品与工具充能。");
        translations.put("tooltip.sakuramemorial.sakura_forger", "用于制造各类繁樱机器的功能模块。");
        translations.put("tooltip.sakuramemorial.sakura_vacuum_station", "从桶、储罐等容器中抽离流体与化学品至内部储槽。");
        translations.put("tooltip.sakuramemorial.sakura_bottling_station", "将内部流体或化学品高速灌装至空桶与各类容器中。");
        translations.put("tooltip.sakuramemorial.sakura_mixer", "消耗水与酿造材料，全自动批量酿造各类药水。");
        translations.put("tooltip.sakuramemorial.sakura_tideveil", "消耗水自动模拟钓鱼，放入附魔钓竿可继承海之眷顾与饵钓。");
        translations.put("tooltip.sakuramemorial.sakura_harmonizer", "将同标签或同矿物词典的物品统一转换为指定版本。");
        translations.put("tooltip.sakuramemorial.sakura_emporium", "装入职业模块即可全自动批量执行村民交易配方。");
        translations.put("tooltip.sakuramemorial.sakura_starbreaker", "使用内置工具自动破坏输入方块，支持时运与精准采集附魔。");
        translations.put("tooltip.sakuramemorial.sakura_polymerizer", "用于制造合金或合成处理器。");
        translations.put("tooltip.sakuramemorial.sakura_refluentor", "用于处理所有充能类配方和各模组的世界交互配方。");
        translations.put("tooltip.sakuramemorial.sakura_calciner", "装入对应模块即可高速执行熔炼、高炉、烟熏与营火烹饪等烧炼类配方。");
        translations.put("tooltip.sakuramemorial.sakura_germinator", "用于量产各类树木、农作物或珊瑚等植物，以及水晶相关的物品。");
        translations.put("tooltip.sakuramemorial.sakura_disintegrator", "高速粉碎物品或拆解模块，高效提取粉末与副产物。");
        translations.put("tooltip.sakuramemorial.sakura_phasor", "用于处理三态或形态转换配方，并支持部分通用机械的配方。");
        translations.put("tooltip.sakuramemorial.sakura_synthesizer", "用于处理所有需要压印模板或模具的配方。");
        translations.put("tooltip.sakuramemorial.sakura_collapsor", "将大量多余物品与流体坍缩压缩为物质球、奇点。");
        translations.put("tooltip.sakuramemorial.sakura_dreamweaver", "用于处理包含 AE 键或多流体/化学品输入输出的配方。");
        translations.put("tooltip.sakuramemorial.sakura_fabricator", "搭载 9x9 超大输入阵列，支持龙之研究聚合合成、无尽贪婪或合成拓展等需要极端多材料输入的配方。");
        translations.put("tooltip.sakuramemorial.sakura_memorial_drive", "拥有 40 格大空间的 ME 驱动器。");
        translations.put("tooltip.sakuramemorial.sakura_memorial_pattern_provider", "拥有 54 槽与整批原子发配的样板供应器，原生兼容繁樱幻忆机器与自定义 AE 键。");
        translations.put("tooltip.sakuramemorial.sakura_memorial_interface", "拥有 36 组（9×4）设定/缓存槽的通用接口，支持物品、流体、化学品、繁樱幻忆键与 CPU 优先回流。");
        translations.put("gui.sakuramemorial.pattern_provider.blocking_on", "阻挡模式：开启（跳过非空目标）");
        translations.put("gui.sakuramemorial.pattern_provider.blocking_off", "阻挡模式：关闭");
        translations.put("gui.sakuramemorial.pattern_provider.lock_none", "锁定模式：关闭");
        translations.put("gui.sakuramemorial.pattern_provider.lock_until_returned", "锁定模式：等待产物返回");
        translations.put("gui.sakuramemorial.pattern_provider.lock_until_redstone_high", "锁定模式：等待红石高电平");
        translations.put("gui.sakuramemorial.pattern_provider.lock_until_redstone_low", "锁定模式：等待红石低电平");
        translations.put("gui.sakuramemorial.pattern_provider.dir_facing", "发配方向：仅朝向面");
        translations.put("gui.sakuramemorial.pattern_provider.dir_all", "发配方向：全方向（优先朝向面）");
        translations.put("gui.sakuramemorial.pattern_provider.terminal_visible", "样板访问终端：显示");
        translations.put("gui.sakuramemorial.pattern_provider.terminal_hidden", "样板访问终端：隐藏");
        translations.put("gui.sakuramemorial.pattern_provider.unlock", "点击解除当前锁定");
        translations.put("gui.sakuramemorial.encoding.upload_wonderland", "上传样板至繁樱幻梦仙境");
        translations.put("gui.sakuramemorial.encoding.upload_wonderland_no_unit", "繁樱幻梦仙境未安装上传单元");
        translations.put("gui.sakuramemorial.encoding.upload_pantheon", "上传样板至永冻圣殿");
        translations.put("gui.sakuramemorial.encoding.upload_pantheon_no_unit", "永冻圣殿未安装上传单元");
        translations.put("message.sakuramemorial.upload.empty", "样板输出槽中没有已编码的样板。");
        translations.put("message.sakuramemorial.upload.wonderland_success", "已将样板上传至繁樱幻梦仙境。");
        translations.put("message.sakuramemorial.upload.wonderland_duplicate", "已跳过上传：繁樱幻梦仙境内已存在完全相同的样板。");
        translations.put("message.sakuramemorial.upload.wonderland_invalid", "上传失败：不是繁樱幻梦仙境接受的分子装配样板。");
        translations.put("message.sakuramemorial.upload.wonderland_full", "上传失败：繁樱幻梦仙境所有样板单元均已满。");
        translations.put("message.sakuramemorial.upload.wonderland_no_unit", "上传失败：繁樱幻梦仙境未安装上传单元。");
        translations.put("message.sakuramemorial.upload.wonderland_offline", "上传失败：当前网络未找到已成型并在线的繁樱幻梦仙境。");
        translations.put("message.sakuramemorial.upload.pantheon_success", "已将样板上传至永冻圣殿。");
        translations.put("message.sakuramemorial.upload.pantheon_duplicate", "已跳过上传：永冻圣殿内已存在完全相同的样板。");
        translations.put("message.sakuramemorial.upload.pantheon_invalid", "上传失败：不是永冻圣殿接受的处理样板。");
        translations.put("message.sakuramemorial.upload.pantheon_missing_module", "上传失败：永冻圣殿缺少此样板所需的模块。");
        translations.put("message.sakuramemorial.upload.pantheon_missing_catalyst", "上传失败：永冻圣殿缺少此样板所需的催化剂。");
        translations.put("message.sakuramemorial.upload.pantheon_auto_module", "已自动从 ME 网络补入所需模块：%s");
        translations.put("message.sakuramemorial.upload.pantheon_auto_catalyst", "已自动从 ME 网络补入所需催化剂：%s");
        translations.put("message.sakuramemorial.upload.pantheon_missing_module_detail", "缺少模块：%s");
        translations.put("message.sakuramemorial.upload.pantheon_missing_module_any", "缺少模块（需要其中之一）：%s");
        translations.put("message.sakuramemorial.upload.pantheon_missing_catalyst_detail", "缺少催化剂：%s");
        translations.put("message.sakuramemorial.upload.pantheon_missing_catalyst_any", "缺少催化剂（需要其中之一）：%s");
        translations.put("message.sakuramemorial.upload.pantheon_open_craft", "检测到可合成前置物品 %s，已打开下单界面（合成完成后将自动补入圣殿）。");
        translations.put("message.sakuramemorial.upload.pantheon_auto_module_pos", "自动补入模块：%s（%s｜本单元余 %s／总余 %s）");
        translations.put("message.sakuramemorial.upload.pantheon_auto_catalyst_pos", "自动补入催化剂：%s（%s｜本单元余 %s／总余 %s）");
        translations.put("message.sakuramemorial.upload.pos_slots", "坐标 (%s)｜本单元余 %s／总余 %s");
        translations.put("message.sakuramemorial.upload.quantum_full", "所有忆海秘阁量子合成单元均已满。");
        translations.put("message.sakuramemorial.upload.quantum_invalid", "不是可放入分子装配室的合法样板（仅接受合成／切石／锻造样板）。");
        translations.put("message.sakuramemorial.upload.quantum_duplicate", "忆海秘阁量子合成单元内已存在完全相同的样板。");
        translations.put("message.sakuramemorial.upload.no_blank_pattern", "终端与 ME 网络中均没有空白样板。");
        translations.put("message.sakuramemorial.upload.toast.success_wonderland", "[繁樱幻忆] 已上传样板至 繁樱幻梦仙境");
        translations.put("message.sakuramemorial.upload.toast.success_pantheon", "[繁樱幻忆] 已上传样板至 永冻圣殿");
        translations.put("message.sakuramemorial.upload.toast.success_quantum", "[繁樱幻忆] 已上传样板至 忆海秘阁・量子合成单元");
        translations.put("message.sakuramemorial.upload.toast.pantheon_post_craft", "[繁樱幻忆] 永冻圣殿 已自动补入前置");
        translations.put("message.sakuramemorial.upload.toast.fail_wonderland", "[繁樱幻忆] 上传至 繁樱幻梦仙境 失败");
        translations.put("message.sakuramemorial.upload.toast.fail_pantheon", "[繁樱幻忆] 上传至 永冻圣殿 失败");
        translations.put("message.sakuramemorial.upload.toast.fail_quantum", "[繁樱幻忆] 上传至 忆海秘阁・量子合成单元 失败");
        translations.put("message.sakuramemorial.upload.chat.success_pantheon", "[繁樱幻忆] 已上传样板至 永冻圣殿 (%s)｜本单元余 %s／总余 %s");
        translations.put("message.sakuramemorial.upload.chat.pantheon_post_craft_module", "[繁樱幻忆] 永冻圣殿 已自动补入模块：%s（%s｜本单元余 %s／总余 %s）");
        translations.put("message.sakuramemorial.upload.chat.pantheon_post_craft_catalyst", "[繁樱幻忆] 永冻圣殿 已自动补入催化剂：%s（%s｜本单元余 %s／总余 %s）");
        translations.put("message.sakuramemorial.upload.chat.fail_prefix", "%s：%s");
        translations.put("message.sakuramemorial.upload.pantheon_full", "上传失败：永冻圣殿所有样板单元均已满。");
        translations.put("message.sakuramemorial.upload.pantheon_no_unit", "上传失败：永冻圣殿未安装上传单元。");
        translations.put("message.sakuramemorial.upload.pantheon_offline", "上传失败：当前网络未找到已成型并在线的永冻圣殿。");
        translations.put("gui.sakuramemorial.interface.config", "设定过滤");
        translations.put("gui.sakuramemorial.interface.storage", "内部缓存");
        translations.put("gui.sakuramemorial.interface.config_hint", "中键或齿轮设置数量｜滚轮微调（Shift=64，Ctrl=1000）｜右键清空");
        translations.put("gui.sakuramemorial.interface.config_empty_hint", "手持物品点击（右键容器设流体）或从 JEI 拖入");
        translations.put("gui.sakuramemorial.interface.set_amount", "设定目标数量");
        translations.put("gui.sakuramemorial.interface.target_amount", "目标: %s");
        translations.put("gui.sakuramemorial.interface.stored_amount", "缓存: %s");
        translations.put("gui.sakuramemorial.interface.clear", "清空");
        translations.put("gui.sakuramemorial.interface.cancel", "取消");
        translations.put("gui.sakuramemorial.interface.confirm", "确定");
        translations.put("gui.sakuramemorial.interface.cpu_priority_on", "CPU 优先回流：开启");
        translations.put("gui.sakuramemorial.interface.cpu_priority_off", "CPU 优先回流：关闭");
        translations.put("gui.sakuramemorial.interface.auto_return_on", "多余自动回存：开启");
        translations.put("gui.sakuramemorial.interface.auto_return_off", "多余自动回存：关闭");
        translations.put("gui.sakuramemorial.planisphere.confirm.bookmarked", "已添加至 JEI 书签");
        translations.put("gui.sakuramemorial.planisphere.confirm.bookmark_failed", "无法添加至 JEI 书签");
        translations.put("tooltip.sakuramemorial.machine.whitelist_count", "白名单：%s/%s");
        translations.put("tooltip.sakuramemorial.machine.hold_shift", "按住 [Shift] 查看详情");
        translations.put("tooltip.sakuramemorial.machine.io_summary", "IO 配置：%s 面 | 自动输入：%s | 自动输出：%s");
        translations.put("tooltip.sakuramemorial.machine.stored_items", "内部物品：");
        translations.put("tooltip.sakuramemorial.machine.stored_fluids", "内部流体：");
        translations.put("tooltip.sakuramemorial.machine.more_entries", "  ……以及其他 %s 项");
        translations.put("gui.sakuramemorial.memory_card.title", "繁樱幻忆卡配置");
        translations.put("gui.sakuramemorial.memory_card.section_sync", "选择同步项目：");
        translations.put("gui.sakuramemorial.memory_card.sync_io", "IO 配置");
        translations.put("gui.sakuramemorial.memory_card.sync_whitelist", "白名单");
        translations.put("gui.sakuramemorial.memory_card.sync_redstone", "红石模式");
        translations.put("gui.sakuramemorial.memory_card.sync_auto_balance", "自动均分");
        translations.put("gui.sakuramemorial.memory_card.sync_upgrades", "升级卡槽");
        translations.put("gui.sakuramemorial.memory_card.sync_module", "模块槽");
        translations.put("gui.sakuramemorial.memory_card.paste_mode_exact", "粘贴模式：精准（仅同种机器）");
        translations.put("gui.sakuramemorial.memory_card.paste_mode_fuzzy", "粘贴模式：模糊（本模组任意机器）");
        translations.put("gui.sakuramemorial.memory_card.chain_toggle", "开启连锁粘贴");
        translations.put("gui.sakuramemorial.memory_card.chain_hint", "按住 Ctrl 强制连锁粘贴");
        translations.put("gui.sakuramemorial.memory_card.chain_limit", "连锁上限");
        translations.put("gui.sakuramemorial.memory_card.chain_limit_label", "单次连锁上限 (%s - %s)：");
        translations.put("gui.sakuramemorial.memory_card.chain_limit_value", "上限: %s 台");
        translations.put("tooltip.sakuramemorial.memory_card.stored", "已保存配置：%s");
        translations.put("tooltip.sakuramemorial.memory_card.empty", "尚未保存机器配置");
        translations.put("tooltip.sakuramemorial.memory_card.wireless_linked", "已连结无线访问点：[%s, %s, %s] (%s)");
        translations.put("tooltip.sakuramemorial.memory_card.wireless_unlinked", "无线网络：未连结");
        translations.put("tooltip.sakuramemorial.memory_card.sync_items", "同步项：%s");
        translations.put("tooltip.sakuramemorial.memory_card.paste_mode", "粘贴模式：%s");
        translations.put("tooltip.sakuramemorial.memory_card.paste_mode.exact", "精准");
        translations.put("tooltip.sakuramemorial.memory_card.paste_mode.fuzzy", "模糊");
        translations.put("tooltip.sakuramemorial.memory_card.chain_status", "连锁粘贴：%s (上限：%s 台)");
        translations.put("tooltip.sakuramemorial.memory_card.hint_gui", "Shift + 右键空气：打开配置界面");
        translations.put("tooltip.sakuramemorial.memory_card.hint_use", "Shift+右键保存 | 右键粘贴 | Ctrl+右键连锁");
        translations.put("message.sakuramemorial.memory_card.saved", "已保存 %s 的配置");
        translations.put("message.sakuramemorial.memory_card.no_config", "繁樱幻忆卡尚未保存配置");
        translations.put("message.sakuramemorial.memory_card.no_sync_option", "未勾选任何同步项目");
        translations.put("message.sakuramemorial.memory_card.machine_mismatch", "机器类型不匹配（精准模式仅允许粘贴至 %s）");
        translations.put("message.sakuramemorial.memory_card.applied_single", "已将配置套用至 1 台机器");
        translations.put("message.sakuramemorial.memory_card.applied_chain", "连锁粘贴完成：已配置 %s 台机器");
        translations.put("message.sakuramemorial.memory_card.applied_single_missing", "已套用配置至 1 台机器（缺少 %s 件物品未装入）");
        translations.put("message.sakuramemorial.memory_card.applied_chain_missing", "连锁粘贴完成：已配置 %s 台机器（缺少 %s 件物品未装入）");
        translations.put("gui.sakuramemorial.exact_count", "精确数量: %s");
        translations.put("gui.sakuramemorial.not_consumed", "不消耗");
        translations.put("jei.sakuramemorial.collapsor.any_item", "任意垃圾物品（排除物质球／奇点／工具／盔甲／容器／元件／珍贵物品，可在配置中调整）");
        translations.put("jei.sakuramemorial.collapsor.any_fluid", "任意液体");
        translations.put("gui.sakuramemorial.show_recipes", "显示配方");
        translations.put("gui.sakuramemorial.jade.module", "功能模块: %s");
        translations.put("gui.sakuramemorial.jade.none", "无");
        translations.put("gui.sakuramemorial.jade.progress", "进度: %s");
        translations.put("gui.sakuramemorial.jade.recipe_label", "当前配方: ");
        translations.put("gui.sakuramemorial.jade.recipe_text", "当前配方: %s");
        translations.put("gui.sakuramemorial.jade.remaining_time", "剩余时间: %s");
        translations.put("gui.sakuramemorial.jade.overclock_1t", "⚡ 超频 · 1t");
        translations.put("gui.sakuramemorial.jade.whitelist", "白名单已启用: %s/%s");
        translations.put("gui.sakuramemorial.jade.whitelist_match_components", "(匹配组件)");
        translations.put("gui.sakuramemorial.jade.whitelist_ignore_components", "(忽略组件)");
        translations.put("gui.sakuramemorial.output_chance", "产出概率: %s");
        translations.put("gui.sakuramemorial.slot.dreamweaver_multiplication.title", "倍增卡槽");
        translations.put("gui.sakuramemorial.slot.dreamweaver_multiplication.desc", "可放入: 倍增卡（数据能源学）");
        translations.put("gui.sakuramemorial.slot.dreamweaver_lightning.title", "闪电坍缩矩阵槽");
        translations.put("gui.sakuramemorial.slot.dreamweaver_lightning.desc", "可放入: 闪电坍缩矩阵（AE2LT）");
        translations.put("gui.sakuramemorial.jade.drive_slots", "存储元件: %s / %s");
        translations.put("config.jade.plugin_sakuramemorial.machine_info", "繁樱机器信息");
        translations.put("config.jade.plugin_sakuramemorial.drive_info", "繁樱驱动器信息");
        translations.put("config.jade.plugin_sakuramemorial.pattern_provider_info", "繁樱幻忆样板供应器信息");
        translations.put("config.jade.plugin_sakuramemorial.interface_info", "繁樱幻忆接口信息");
        translations.put("gui.sakuramemorial.energy", "AE 能量: %s / %s AE");
        translations.put("gui.sakuramemorial.grid_online", "ME 网络: 在线");
        translations.put("gui.sakuramemorial.big_amount.digits", "%s 位数");
        translations.put("gui.sakuramemorial.grid_offline", "ME 网络: 离线");
        translations.put("gui.sakuramemorial.fluid_input", "流体输入槽");
        translations.put("gui.sakuramemorial.fluid_output", "流体输出槽");
        translations.put("gui.sakuramemorial.fluid_fuel", "燃料流体槽");
        translations.put("gui.sakuramemorial.fluid_coolant", "冷却液槽");
        translations.put("gui.sakuramemorial.fluid_coolant_hint", "水: 1.5× | 霜华灵液: 16×");
        translations.put("gui.sakuramemorial.fluid_coolant_mult", "发电效率倍率: %s×");
        translations.put("gui.sakuramemorial.fluid_empty", "空 (0 / %s mB)");
        translations.put("gui.sakuramemorial.current_mode", "模式: %s");
        translations.put("gui.sakuramemorial.jei.any_mode", "任意模式");
        translations.put("gui.sakuramemorial.mode.solid_to_fluid", "固 -> 液（熔融）");
        translations.put("gui.sakuramemorial.mode.fluid_to_solid", "液 -> 固（凝固）");
        translations.put("gui.sakuramemorial.mode.vaporization", "液 -> 气（蒸发）");
        translations.put("gui.sakuramemorial.mode.condensation", "气 -> 液（冷凝）");
        translations.put("gui.sakuramemorial.mode.sublimation", "固 -> 气（升华）");
        translations.put("gui.sakuramemorial.mode.deposition", "气 -> 固（凝华）");
        translations.put("gui.sakuramemorial.mode.smelting", "熔炉烧炼");
        translations.put("gui.sakuramemorial.mode.blasting", "高炉冶炼");
        translations.put("gui.sakuramemorial.mode.smoking", "烟熏烹调");
        translations.put("gui.sakuramemorial.mode.campfire", "营火烹饪");
        translations.put("gui.sakuramemorial.mode.crystal_growth", "水晶培育");
        translations.put("gui.sakuramemorial.mode.plant_growth", "植物种植");
        translations.put("gui.sakuramemorial.mode.condense", "坍缩聚合");
        translations.put("gui.sakuramemorial.mode.inscribe", "模造压印");
        translations.put("gui.sakuramemorial.mode.crushing", "粉碎");
        translations.put("gui.sakuramemorial.mode.decompose", "分解");
        translations.put("gui.sakuramemorial.mode.polymerize", "汇铸合金");
        translations.put("gui.sakuramemorial.mode.ae_charger", "AE 充能");
        translations.put("gui.sakuramemorial.mode.powah_energizing", "Powah 充能");
        translations.put("gui.sakuramemorial.mode.fluid_infusion", "流体注能");
        translations.put("gui.sakuramemorial.mode.dyeing", "染色");
        translations.put("gui.sakuramemorial.mode.enlightening", "辉光注入");
        translations.put("gui.sakuramemorial.mode.atomic_reconstructor", "原子再构");
        translations.put("gui.sakuramemorial.mode.empowerer", "赋能");
        translations.put("gui.sakuramemorial.mode.world_transform", "AE 世界交互");
        translations.put("gui.sakuramemorial.mode.gravity_transform", "引力转换");
        translations.put("gui.sakuramemorial.mode.lightning_transform", "闪电交互");
        translations.put("gui.sakuramemorial.mode.data_conversion", "数据能源转化");
        translations.put("gui.sakuramemorial.mode.crystal_fixer", "水晶修复");
        translations.put("gui.sakuramemorial.mode.brewing", "药水酿造");
        translations.put("gui.sakuramemorial.mode.fusion_crafting", "聚合合成");
        translations.put("gui.sakuramemorial.mode.bottling", "灌装");
        translations.put("gui.sakuramemorial.mode.vacuum", "抽真空");
        translations.put("block.sakuramemorial.sakura_vacuum_station", "繁樱真空站");
        translations.put("gui.sakuramemorial.jade.active_recipe", "当前配方: %s");
        translations.put("gui.sakuramemorial.jade.idle", "闲置");
        translations.put("gui.sakuramemorial.jade.cat_processor", "压印器处理器");
        translations.put("gui.sakuramemorial.open_guide", "打开指南");
        translations.put("item.sakuramemorial.guide", "繁樱幻忆指南");
        translations.put("gui.sakuramemorial.chemical_disabled", "未启用（未安装 Mekanism）");
        translations.put("gui.sakuramemorial.requires_mekanism", "需要安装 Mekanism");
        translations.put("key_type.sakuramemorial.memorial_key", "特殊材料");
        translations.put("ae_key.sakuramemorial.sakura_memorial", "繁樱幻忆");
        translations.put("ae_key.sakuramemorial.voltaic_surge", "天霆电弧");
        translations.put("ae_key.sakuramemorial.cosmic_reverie", "星河残梦");
        translations.put("ae_key.sakuramemorial.mortal_devotion", "众生愿力");
        translations.put("ae_key.sakuramemorial.chrono_echo", "岁月残响");
        translations.put("ae_key.sakuramemorial.ethereal_haze", "缥缈薄霭");
        translations.put("ae_key.sakuramemorial.weeping_rime", "泣霜结晶");
        translations.put("ae_key.sakuramemorial.abyssal_dread", "冥渊梦魇");
        translations.put("ae_key.sakuramemorial.vitality_prima", "生机原质");
        translations.put("ae_key.sakuramemorial.blight_ichor", "腐蚀瘴髓");
        translations.put("ae_key.sakuramemorial.radiant_gleam", "圣辉流光");
        translations.put("ae_key.sakuramemorial.genesis_quintessence", "创世灵萃");
        translations.put("tooltip.sakuramemorial.ae_key.no_usage", "暂无获取途径与用途");
        translations.put("tooltip.sakuramemorial.ae_key.sakura_memorial", "仙境每 64 次合成产 1,000；用于织梦仪与终局合成。");
        translations.put("tooltip.sakuramemorial.ae_key.voltaic_surge", "星界聚能塔每发电 16M AE 产 1,000；用于 AE2LT 闪电与创世灵萃。");
        translations.put("tooltip.sakuramemorial.ae_key.cosmic_reverie", "织梦星盘每发配 64 组材料产 1,000；用于奇迹圣冕与创世灵萃。");
        translations.put("tooltip.sakuramemorial.ae_key.mortal_devotion", "永冻圣殿每完成 32 次加工产 1,000；用于奇迹物质、圣冕与创世灵萃。");
        translations.put("tooltip.sakuramemorial.ae_key.chrono_echo", "织梦仪附魔瓶(1→10)或破坏面板液态经验；作经验使用。");
        translations.put("tooltip.sakuramemorial.ae_key.ethereal_haze", "高山群系(Y>128)破坏面板采空气；用于溟瀚铭印。");
        translations.put("tooltip.sakuramemorial.ae_key.weeping_rime", "寒冷群系破坏面板采雪/冰/冷却液（霜华块 8×）。");
        translations.put("tooltip.sakuramemorial.ae_key.abyssal_dread", "深暗/灵魂沙谷采空气，或 F&A 灵魂(1:10)。");
        translations.put("tooltip.sakuramemorial.ae_key.vitality_prima", "繁花森林采花/苗/叶，或 F&A 鲜血(1:1)。");
        translations.put("tooltip.sakuramemorial.ae_key.blight_ichor", "沼泽(Y>海平面)采空气；用于溟瀚铭印。");
        translations.put("tooltip.sakuramemorial.ae_key.radiant_gleam", "破坏面板采非本模组发光块，或 F&A 辉光(1:1)。");
        translations.put("tooltip.sakuramemorial.ae_key.genesis_quintessence", "魔源(1:1)或永冻圣殿批量合成(×1,024k)。");
        translations.put("tooltip.sakuramemorial.storage_cell.whitelist", "仅限存储繁樱幻忆专属 AE 键");
        translations.put("tooltip.sakuramemorial.creative_cell.desc", "创造模式专用：无限提供本模组所有繁樱幻忆 AE 键");
        translations.put("item.sakuramemorial.sakura_memorial_cell_housing", "繁樱幻忆元件外壳");
        translations.put("item.sakuramemorial.creative_sakura_memorial_cell", "创造繁樱幻忆磁盘");
        translations.put("block.sakuramemorial.sakura_dreamweaver", "繁樱织梦仪");
        translations.put("gui.sakuramemorial.mode.forging", "匠作");
        translations.put("gui.sakuramemorial.mode.dreamweaving", "织梦合成");
        translations.put("gui.sakuramemorial.mode.fishing", "自动钓鱼");
        translations.put("gui.sakuramemorial.mode.harmonizing", "词典转换");
        translations.put("gui.sakuramemorial.mode.trading", "自动交易");
        translations.put("gui.sakuramemorial.mode.starbreaking", "方块破坏");
        translations.put("jei.sakuramemorial.tideveil.rod_hint", "钓竿可选（不消耗；海之眷顾与饵钓附魔生效）");
        translations.put("gui.sakuramemorial.ae_key_input", "AE 键输入（仅预览）");
        translations.put("gui.sakuramemorial.ae_key_output", "AE 键输出（仅预览）");
        translations.put("gui.sakuramemorial.ae_key_empty", "空");
        for (com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier tier : com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier.values()) {
            translations.put("item.sakuramemorial.sakura_memorial_storage_component_" + tier.suffix(),
                    tier.displaySuffix() + " 繁樱幻忆存储组件");
            translations.put("item.sakuramemorial.sakura_memorial_storage_cell_" + tier.suffix(),
                    tier.displaySuffix() + " 繁樱幻忆存储元件");
            translations.put("item.sakuramemorial.portable_sakura_memorial_cell_" + tier.suffix(),
                    tier.displaySuffix() + " 繁樱幻忆便携存储元件");
        }
        translations.put("gui.sakuramemorial.io.title", "侧面输入/输出配置");
        translations.put("gui.sakuramemorial.io.auto_input", "自动输入: %s");
        translations.put("gui.sakuramemorial.io.auto_output", "自动输出: %s");
        translations.put("gui.sakuramemorial.io.on", "开启");
        translations.put("gui.sakuramemorial.io.off", "关闭");
        translations.put("gui.sakuramemorial.io.reset", "重置所有 IO 配置");
        translations.put("gui.sakuramemorial.io.side_header", "%s (%s)");
        translations.put("gui.sakuramemorial.io.mode_line", "模式: %s");
        translations.put("gui.sakuramemorial.io.neighbor", "相邻方块: %s");
        translations.put("gui.sakuramemorial.io.click_hint", "左键/右键切换模式");
        translations.put("gui.sakuramemorial.io.mode.none", "阻止所有");
        translations.put("gui.sakuramemorial.io.mode.input", "可输入");
        translations.put("gui.sakuramemorial.io.mode.output", "可输出");
        translations.put("gui.sakuramemorial.io.mode.both", "双向（输入与输出）");
        translations.put("gui.sakuramemorial.io.side.top", "上方");
        translations.put("gui.sakuramemorial.io.side.bottom", "下方");
        translations.put("gui.sakuramemorial.io.side.front", "前方");
        translations.put("gui.sakuramemorial.io.side.back", "后方");
        translations.put("gui.sakuramemorial.io.side.left", "左侧");
        translations.put("gui.sakuramemorial.io.side.right", "右侧");
        translations.put("gui.sakuramemorial.io.dir.up", "上");
        translations.put("gui.sakuramemorial.io.dir.down", "下");
        translations.put("gui.sakuramemorial.io.dir.north", "北");
        translations.put("gui.sakuramemorial.io.dir.south", "南");
        translations.put("gui.sakuramemorial.io.dir.west", "西");
        translations.put("gui.sakuramemorial.io.dir.east", "东");

        translations.put("item.sakuramemorial.blank_module", "空白模块");
        translations.put("item.sakuramemorial.filled_module", "已填充模块");

        // 星界聚能塔（终局大型多方块结构）
        translations.put("block.sakuramemorial.astral_convergence_spire_casing", "星界聚能塔外壳");
        translations.put("block.sakuramemorial.astral_convergence_spire_core", "星界聚能塔核心");
        translations.put("block.sakuramemorial.astral_convergence_spire_blank_unit", "星界聚能塔空白单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_coolant_unit", "星界聚能塔冷却液单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_solid_fuel_unit", "星界聚能塔固体燃料单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_fluid_fuel_unit", "星界聚能塔液体燃料单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_chemical_fuel_unit", "星界聚能塔化学品燃料单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_download_unit", "星界聚能塔下载单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_upload_unit", "星界聚能塔上传单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_link_unit", "星界聚能塔链结单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_anchor_unit", "星界聚能塔锚点单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_ae_cell_sakura", "星界聚能塔繁樱 AE 能量单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_ae_cell_glacial", "星界聚能塔霜华 AE 能量单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_ae_cell_astral", "星界聚能塔星宇 AE 能量单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_ae_cell_memorial", "星界聚能塔幻忆 AE 能量单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_ae_cell_miracle", "星界聚能塔奇迹 AE 能量单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_ae_cell_fathomless", "星界聚能塔溟瀚 AE 能量单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_ae_cell_genesis", "星界聚能塔创世 AE 能量单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_fe_cell_sakura", "星界聚能塔繁樱 FE 能量单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_fe_cell_glacial", "星界聚能塔霜华 FE 能量单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_fe_cell_astral", "星界聚能塔星宇 FE 能量单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_fe_cell_memorial", "星界聚能塔幻忆 FE 能量单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_fe_cell_miracle", "星界聚能塔奇迹 FE 能量单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_fe_cell_fathomless", "星界聚能塔溟瀚 FE 能量单元");
        translations.put("block.sakuramemorial.astral_convergence_spire_fe_cell_genesis", "星界聚能塔创世 FE 能量单元");
        translations.put("config.jade.plugin_sakuramemorial.astral_spire_info", "星界聚能塔信息");
        translations.put("tooltip.sakuramemorial.spire_cell.stored", "已存储：%s / %s %s (%s)");
        translations.put("tooltip.sakuramemorial.spire_cell.infinite", "容量：∞ %s");
        translations.put("tooltip.sakuramemorial.spire_cell.genesis_note", "提供无限 AE/FE，并停用冷却液机制");
        translations.put("tooltip.sakuramemorial.spire_cell.exclusive_hint", "同类型（%s）最多只能放置 1 颗创世级能量单元，且不可与其他同类型单元混装");
        translations.put("gui.sakuramemorial.spire.status.formed", "结构状态: 已成型");
        translations.put("gui.sakuramemorial.spire.status.unformed", "结构状态: 未成型");
        translations.put("gui.sakuramemorial.spire.net.online", "在线");
        translations.put("gui.sakuramemorial.spire.net.offline", "离线");
        translations.put("gui.sakuramemorial.spire.unformed_hint", "请按蓝图完整搭建星界聚能塔结构以激活。");
        translations.put("gui.sakuramemorial.spire.no_fe_cells", "FE: 未安装 FE 能量单元");
        translations.put("gui.sakuramemorial.spire.passive_only", "仅被动发电");
        translations.put("gui.sakuramemorial.spire.genesis_mode", "创世无限模式");
        translations.put("gui.sakuramemorial.spire.fuel_slots", "燃料输入 (4×4)");
        translations.put("gui.sakuramemorial.spire.slot.appflux_ready", "已检测到 Applied Flux：放入 AE 输出卡可将 FE 主动推入 ME 网络");
        translations.put("gui.sakuramemorial.spire.slot.appflux_missing", "需安装 Applied Flux (appflux) 才能将 FE 直接存入 ME 网络");
        translations.put("gui.sakuramemorial.spire.slot.upgrade_supported", "控制器无电池槽/功能槽，本槽保留给兼容升级卡");
        translations.put("gui.sakuramemorial.spire.slot.no_energy_card", "不支持能量卡（请在功能墙上安装 AE/FE 能量单元）");
        translations.put("gui.sakuramemorial.spire.tooltip.ae_total", "AE 总储能: %s / %s AE (%s)");
        translations.put("gui.sakuramemorial.spire.tooltip.fe_total", "FE 总储能: %s / %s FE (%s)");
        translations.put("gui.sakuramemorial.spire.tooltip.gen_total", "当前总发电: %s AE/t");
        translations.put("gui.sakuramemorial.spire.tooltip.gen_passive", "被动发电: %s AE/t（%s %s）");
        translations.put("gui.sakuramemorial.spire.tooltip.gen_fuel", "燃料发电: +%s AE/t");
        translations.put("gui.sakuramemorial.spire.tooltip.gen_coolant", "当前冷却液: %s（%s）");
        translations.put("gui.sakuramemorial.spire.jade.coolant", "当前冷却液: %s（%s）");
        translations.put("gui.sakuramemorial.spire.jade.ae_total", "AE 总储量: %s / %s AE (%s)");
        translations.put("gui.sakuramemorial.spire.jade.fe_total", "FE 总储量: %s / %s FE (%s)");
        translations.put("gui.sakuramemorial.spire.jade.ae_infinite", "AE: ∞+ / ∞+（创世）");
        translations.put("gui.sakuramemorial.spire.jade.fe_infinite", "FE: ∞+ / ∞+（创世）");
        translations.put("gui.sakuramemorial.spire.coolant.disabled_genesis", "冷却液: 已停用（创世模式）");
        translations.put("gui.sakuramemorial.spire.error.genesis_exclusive", "同类型（%s）最多只能放置 1 颗创世级能量单元，且不可与其他同类型单元混装");
        translations.put("gui.sakuramemorial.spire.download.title", "下载单元自动拉取设置");
        translations.put("gui.sakuramemorial.spire.download.tab", "下载单元设置");
        translations.put("gui.sakuramemorial.spire.download.tab_ready", "点击配置从 ME 网络自动拉取冷却液与燃料");
        translations.put("gui.sakuramemorial.spire.download.tab_missing", "请在核心周围 8 格核心槽安装下载单元以启用");
        translations.put("gui.sakuramemorial.spire.download.apply", "应用");
        translations.put("gui.sakuramemorial.spire.download.back", "返回");
        translations.put("gui.sakuramemorial.spire.download.sec_coolant", "冷却液（各阶目标存量 mB）");
        translations.put("gui.sakuramemorial.spire.download.interval", "间隔:");
        translations.put("gui.sakuramemorial.spire.download.batch", "单次:");
        translations.put("gui.sakuramemorial.spire.download.solid", "固体");
        translations.put("gui.sakuramemorial.spire.download.fluid", "流体");
        translations.put("gui.sakuramemorial.spire.download.chem", "化学品");
        translations.put("gui.sakuramemorial.spire.download.whitelist", "白名单（手持燃料点击设置）");
        translations.put("gui.sakuramemorial.spire.download.fluid_hint", "手持流体容器点击槽位设置");
        translations.put("gui.sakuramemorial.spire.download.chem_hint", "手持化学品容器点击槽位设置");
        translations.put("gui.sakuramemorial.spire.download.chem_missing", "需安装通用机械与 Applied Mekanistics");
        translations.put("gui.sakuramemorial.spire.download.filter_clear", "右键或空手点击清除");
        translations.put("gui.sakuramemorial.spire.download.filter_solid_empty", "固体燃料过滤：手持燃料物品点击");
        translations.put("gui.sakuramemorial.spire.download.filter_fluid_empty", "流体燃料过滤：手持流体容器点击");
        translations.put("gui.sakuramemorial.spire.download.filter_chem_empty", "化学品燃料过滤：手持化学品容器点击");
        translations.put("gui.sakuramemorial.spire.upload.active", "上传单元：正将冷却液副产物回传至 ME 网络");
        translations.put("gui.sakuramemorial.spire.upload.no_appflux", "上传单元需安装 Applied Flux 才能将 FE 存入 ME 网络");
        translations.put("gui.sakuramemorial.spire.coolant.none", "无冷却液");
        translations.put("gui.sakuramemorial.spire.coolant.t1", "T1 冷却液：水");
        translations.put("gui.sakuramemorial.spire.coolant.t2", "T2 冷却液：霜华灵液");
        translations.put("gui.sakuramemorial.spire.coolant.t3", "T3 冷却液：永冻星霜");
        translations.put("gui.sakuramemorial.spire.dim.overworld_day", "主世界白昼");
        translations.put("gui.sakuramemorial.spire.dim.overworld_night", "主世界夜晚");
        translations.put("gui.sakuramemorial.spire.dim.nether_roof", "下界基岩层上方 (Y >= 128)");
        translations.put("gui.sakuramemorial.spire.dim.nether_below", "下界基岩层下方");
        translations.put("gui.sakuramemorial.spire.dim.end", "末地");
        translations.put("gui.sakuramemorial.spire.dim.other_sky", "其他维度（露天）");
        translations.put("gui.sakuramemorial.spire.dim.other_indoor", "其他维度（遮蔽）");
        translations.put("gui.sakuramemorial.spire.expected.back_cell", "聚能塔 AE/FE 能量单元 或 空白单元");
        translations.put("gui.sakuramemorial.spire.expected.back_coolant", "聚能塔冷却液单元 或 空白单元");
        translations.put("gui.sakuramemorial.spire.expected.anchor_slot", "聚能塔锚点单元 或 空白单元");
        translations.put("gui.sakuramemorial.link_unit.power", "基础耗电: 22 AE/t");
        translations.put("gui.sakuramemorial.link_unit.status.unformed", "结构未成型");
        translations.put("gui.sakuramemorial.link_unit.status.empty", "请放入量子纠缠奇点");
        translations.put("gui.sakuramemorial.link_unit.status.invalid", "无效的奇点");
        translations.put("gui.sakuramemorial.link_unit.status.waiting", "等待配对端连接…");
        translations.put("gui.sakuramemorial.link_unit.status.linked", "量子链结已连接");
        translations.put("gui.sakuramemorial.link_unit.status.conflict", "奇点频率冲突！");
        translations.put("gui.sakuramemorial.spire.expected.side_wall", "聚能塔燃料单元、AE/FE 能量单元 或 空白单元");
        translations.put("gui.sakuramemorial.spire.expected.core_air", "空气（中央星渊光柱与戴森核心预留空间必须中空）");
        translations.put("gui.sakuramemorial.spire.error.block_mismatch", "位置 %s 方块不符：应为 %s");
        translations.put("gui.sakuramemorial.spire.error.missing_ae_cell", "至少需要 1 颗任意阶级（繁樱~创世）的星界聚能塔 AE 能量单元");
        translations.put("gui.sakuramemorial.spire.error.missing_coolant_unit", "核心周围 8 格核心槽至少需要 1 个星界聚能塔冷却液单元");
        translations.put("jei.sakuramemorial.astral_convergence_spire", "星界聚能塔：专属燃料与冷却液");
        translations.put("jei.sakuramemorial.sakura_generator", "繁樱聚能仪：燃料与冷却液");
        translations.put("gui.sakuramemorial.generator.jei.role.coolant", "聚能仪冷却液");
        translations.put("gui.sakuramemorial.generator.jei.coolant_note", "供应冷却液时按倍率放大总发电量");
        translations.put("gui.sakuramemorial.generator.jei.fuel_note", "基础发电量（未乘冷却液倍率，最高 ×16）");
        translations.put("gui.sakuramemorial.jei.annihilation.weeping_rime.desc_dynamic", "按星界聚能塔冷却倍率动态产出：基础 %s × 冷却倍率");
        translations.put("gui.sakuramemorial.jei.annihilation.weeping_rime.desc_layers", "同时支持采集方块态细雪、化学冷却剂对应液体，以及雪片（单片产出 × 层数）");
        translations.put("gui.sakuramemorial.spire.jei.coolant_t3_note", "聚能塔专属 · 每秒消耗一次 · 最高优先级");
        translations.put("gui.sakuramemorial.spire.jei.coolant_t2_note", "T3 耗尽时自动切换 · 持续消耗");
        translations.put("gui.sakuramemorial.spire.jei.coolant_t1_note", "T2/T3 耗尽时自动切换 · 持续消耗");
        translations.put("gui.sakuramemorial.spire.jei.byproduct_rate", "副产物产出：%s");
        translations.put("gui.sakuramemorial.spire.jei.exclusive_fuel", "聚能塔高阶燃料");
        translations.put("gui.sakuramemorial.spire.jei.fuel_coolant_note", "基础发电量（未乘冷却液倍率，最高 ×64）");
        translations.put("gui.sakuramemorial.spire.jei.role.coolant_t3", "T3 冷却液");
        translations.put("gui.sakuramemorial.jei.annihilation_harvest", "特殊材料与 AE 键获取");
        translations.put("gui.sakuramemorial.jei.annihilation.sky_dust.title", "陨石粉（AE2）");
        translations.put("gui.sakuramemorial.jei.annihilation.sky_dust.desc1", "在主世界建筑高度上限（Y = max - 1）放置朝上的 ME 破坏面板。");
        translations.put("gui.sakuramemorial.jei.annihilation.sky_dust.desc2", "每 10 秒直接向 ME 网络产出 1 个陨石粉。");
        translations.put("gui.sakuramemorial.jei.annihilation.astral_dust.title", "星宇粉");
        translations.put("gui.sakuramemorial.jei.annihilation.astral_dust.desc1", "在下界建筑高度上限（Y = max - 1）放置朝上的 ME 破坏面板。");
        translations.put("gui.sakuramemorial.jei.annihilation.astral_dust.desc2", "每 10 秒直接向 ME 网络产出 1 个星宇粉。");
        translations.put("gui.sakuramemorial.jei.annihilation.firmament_dust.title", "苍穹粉（闪电科技 AE2LT）");
        translations.put("gui.sakuramemorial.jei.annihilation.firmament_dust.desc1", "在末地建筑高度上限（Y = max - 1）放置朝上的 ME 破坏面板。");
        translations.put("gui.sakuramemorial.jei.annihilation.firmament_dust.desc2", "每 10 秒直接向 ME 网络产出 1 个苍穹粉。");
        translations.put("gui.sakuramemorial.jei.annihilation.floating_matter.title", "漂浮物质（闪电科技 AE2LT）");
        translations.put("gui.sakuramemorial.jei.annihilation.floating_matter.desc1", "为 ME 破坏面板附魔精准采集，并将正面朝向潜影贝子弹。");
        translations.put("gui.sakuramemorial.jei.annihilation.floating_matter.desc2", "潜影贝子弹撞击面板正面时会被直接捕获为 1 个漂浮物质。");
        translations.put("gui.sakuramemorial.jei.annihilation.ethereal_haze.desc1", "山地生物群系，Y > 128 且低于世界顶层，朝向空气。");
        translations.put("gui.sakuramemorial.jei.annihilation.ethereal_haze.desc2", "产量：%s／每 %s 秒。");
        translations.put("gui.sakuramemorial.jei.annihilation.abyssal_dread.desc1", "深暗之域朝向空气：%s／每 %s 秒。");
        translations.put("gui.sakuramemorial.jei.annihilation.abyssal_dread.desc2", "灵魂沙峡谷朝向空气：%s／每 %s 秒。");
        translations.put("gui.sakuramemorial.jei.annihilation.blight_ichor.desc1", "沼泽／红树林沼泽生物群系，高于海平面且低于世界顶层，朝向空气。");
        translations.put("gui.sakuramemorial.jei.annihilation.blight_ichor.desc2", "产量：%s／每 %s 秒。");
        translations.put("gui.sakuramemorial.jei.annihilation.weeping_rime.desc1", "寒冷生物群系，朝向冷流体或冰雪类方块。");
        translations.put("gui.sakuramemorial.jei.annihilation.weeping_rime.desc2", "流体：水 %s | 霜华灵液 %s | 永冻星霜 %s");
        translations.put("gui.sakuramemorial.jei.annihilation.weeping_rime.desc3", "方块：雪块 %s | 冰 %s | 浮冰 %s | 蓝冰 %s | 霜华灵髓块 %s");
        translations.put("gui.sakuramemorial.jei.annihilation.vitality_prima.desc1", "繁花森林群系，朝向花朵、树苗或树叶（不含原木）。");
        translations.put("gui.sakuramemorial.jei.annihilation.vitality_prima.desc2", "产量：花 %s | 树苗 %s | 树叶 %s");
        translations.put("gui.sakuramemorial.jei.annihilation.radiant_gleam.desc1", "任意群系，朝向任意非本模组发光方块（光照 > 0）。");
        translations.put("gui.sakuramemorial.jei.annihilation.radiant_gleam.desc2", "公式：光照 × %s × 稀有度（普通 ×1 / 少见 ×4 / 稀有 ×16 / 史诗 ×64）。");
        translations.put("gui.sakuramemorial.jei.annihilation.chrono_echo.desc1", "任意生物群系，朝向液态经验源方块。");
        translations.put("gui.sakuramemorial.jei.annihilation.chrono_echo.desc2", "产量：每 1,000 mB 源方块产出 %s。");
        translations.put("gui.sakuramemorial.jei.annihilation.sakura_memorial.desc1", "繁樱幻梦仙境合成副产物：每完成 %s 次合成自动向 ME 网络注入 %s。");
        translations.put("gui.sakuramemorial.jei.annihilation.genesis_quintessence.desc1", "终局精华，于永冻圣殿合成获取（按 R 查看完整配方）。");
        translations.put("gui.sakuramemorial.jei.annihilation.ecop_singularity.desc1", "将 ECO - L1 奇点矩阵装入 ECO / L1 驱动器即可随时间自动积累奇点。");
        translations.put("gui.sakuramemorial.jei.annihilation.ecop_singularity.desc2", "自产库存随时间增长，可直接从 ME 网络提取。");
        translations.put("gui.sakuramemorial.jei.annihilation.ecop_sky_dust.desc1", "将 ECO - L1 陨石粉矩阵装入 ECO / L1 驱动器即可随时间自动产出陨石粉。");
        translations.put("gui.sakuramemorial.jei.annihilation.ecop_sky_dust.desc2", "自产库存随时间增长，可直接从 ME 网络提取。");
        translations.put("gui.sakuramemorial.jei.annihilation.ecop_lightning.desc1", "将闪电自产矩阵装入 ECO 驱动器即可定时补充高压／极高压闪电额度。");
        translations.put("gui.sakuramemorial.jei.annihilation.ecop_lightning.desc2", "拒收存入，未使用的补充额度会保留。");
        translations.put("gui.sakuramemorial.jei.annihilation.ecop_kjs_supply.desc1", "自定义 ECO 自产矩阵 — 装入 ECO 驱动器即可持续供应对应资源。");
        translations.put("gui.sakuramemorial.jei.annihilation.ecop_kjs_supply.desc2", "由整合包自定义配置。");
        translations.put("gui.sakuramemorial.jei.annihilation.ecop_music.desc1", "ECOP × 数据能源联动的音乐 AE 键，通过唱片机／音乐来源采集。");
        translations.put("gui.sakuramemorial.jei.annihilation.ae2lt_lightning.desc1", "闪电科技闪电 AE 键，通过雷雨天气避雷针／闪电收集器或闪电装配获取。");
        translations.put("gui.sakuramemorial.jei.annihilation.ae2lt_lightning.desc2", "也可由 ECOP 闪电自产矩阵或无限闪电元件供应。");
        translations.put("gui.sakuramemorial.jei.annihilation.ae2ltpp_maid.desc1", "AE2LT 打包扩展 × 车万女仆联动的女仆能量 AE 键，从女仆能量来源采集。");
        translations.put("gui.sakuramemorial.jei.annihilation.de_data_flow.desc1", "数据能源数据流 AE 键 — 通过数据提取仪或数据圣所采集。");
        translations.put("gui.sakuramemorial.jei.annihilation.de_binary.desc1", "数据能源二进制 AE 键 — 通过进制收容球体或 ME 吸尘器获取。");
        translations.put("gui.sakuramemorial.jei.annihilation.de_echo.desc1", "数据能源回响 AE 键 — 使用紫水晶音叉从幽匿设施采集。");
        translations.put("gui.sakuramemorial.jei.annihilation.de_stellar_flux.desc1", "数据能源耀星流 AE 键 — 通过天文台与天文反射镜采集。");
        translations.put("gui.sakuramemorial.jei.annihilation.de_blood.desc1", "数据能源血液 AE 键 — 使用数据提取仪击杀生物获取。");
        translations.put("gui.sakuramemorial.jei.annihilation.de_experience.desc1", "数据能源经验 AE 键 — 使用数据提取仪击杀生物获取。");
        translations.put("gui.sakuramemorial.jei.annihilation.de_common.desc2", "也可由数据能源无限数据元件无限供应。");
        translations.put("gui.sakuramemorial.jei.annihilation.ae2gvt_graviton.desc1", "引力科技引力子 AE 键 — 由引力子收集器配合黑洞采集。");
        translations.put("gui.sakuramemorial.jei.annihilation.ae2gvt_antigraviton.desc1", "引力科技反引力子 AE 键 — 由引力子收集器配合白洞采集。");
        translations.put("gui.sakuramemorial.jei.annihilation.ae2gvt_graviton.desc2", "也可由无限 ME 引力子存储元件无限供应。");
        translations.put("gui.sakuramemorial.jei.annihilation.ae2gvt_fe.desc1", "引力科技内部 FE 能量 AE 键 — 通过引力科技能源接口接入 ME 网络。");
        translations.put("gui.sakuramemorial.jei.annihilation.omni_star_signal.desc1", "万象构序星讯 AE 键 — 由星海解算主楼多方块主控采集。");
        translations.put("gui.sakuramemorial.jei.annihilation.omni_star_signal.desc2", "也可由创造星讯磁盘无限供应。");
        translations.put("gui.sakuramemorial.jei.annihilation.ae2ts_time.desc1", "时间科技时间 AE 键 — 通过时间科技采集／加速设备随时间累积获取。");
        translations.put("gui.sakuramemorial.jei.annihilation.ae2ts_time.desc2", "也可由创造时间元件无限供应。");
        translations.put("gui.sakuramemorial.jei.annihilation.appflux_fe.desc1", "AppliedFlux 通量 FE 能量 AE 键 — 通过通量访问器或感应卡将 FE 存入 ME 网络。");
        translations.put("gui.sakuramemorial.jei.annihilation.appflux_fe.desc2", "可存放于 FE 存储元件或 ECO FE 存储矩阵中。");
        translations.put("gui.sakuramemorial.jei.annihilation.pigmee_note.desc1", "完成研究笔记中的随机提交目标即可获得超维猪咪。");
        translations.put("gui.sakuramemorial.jei.annihilation.pigmee_note.desc2", "研究笔记可通过解析闪电科技的神秘元件稀有掉落获取。");
        translations.put("gui.sakuramemorial.jei.infinite_resources", "无限资源来源");
        translations.put("gui.sakuramemorial.jei.infinite_resources.cell_tip", "无限存储元件 — 放入任意 ME 驱动器即可提供 %s 种无限资源。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.unit_tip", "幻忆秘阁无限单元 — 放入 1F 存储墙即可提供 %s 种无限资源。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.kjs_cell_tip", "KubeJS 自定义无限存储元件 — 提供 %s 种自定义无限资源。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.kjs_unit_tip", "KubeJS 自定义无限单元 — 放入 1F 存储墙即可提供 %s 种自定义无限资源。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.creative_sakura_tip1", "创造繁樱幻忆磁盘 — 动态无限供应本模组全部 %s 种繁樱幻忆 AE 键。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.creative_sakura_tip2", "放入任意 ME 驱动器即可使用，并可无限吸收输入的本模组 AE 键。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.everything_tip1", "创造模式专属全能单元 — 无限供应游戏中所有已注册的物品、流体、化学品与 AE 键。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.everything_tip2", "同时可无限吸收任意类型的输入资源。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.everything_examples", "右侧图标仅为展示示例（实际支持全部已注册资源）。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.external_cell_tip", "附属模组无限存储元件 — 放入 ME / ECO 驱动器即可提供 %s 种无限资源。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.ecop_all_tip1", "创造模式专属全物品存储矩阵 — 无限供应 NeoECOAE 与 NeoECOPrototype 全部物品。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.ecop_all_tip2", "不会吸收存入物品，避免抽走其他存储矩阵中的库存。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.ecop_all_examples", "右侧图标仅为展示示例（实际支持全部 ECO 与 ECOP 物品）。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.zero_ae", "待机 0 AE/t · 终端与自动合成无限供应。");
        translations.put("gui.sakuramemorial.spire.jei.role.coolant_t2", "T2 冷却液");
        translations.put("gui.sakuramemorial.spire.jei.role.coolant_t1", "T1 冷却液");
        translations.put("gui.sakuramemorial.spire.jei.role.solid_fuel", "固体燃料");
        translations.put("gui.sakuramemorial.spire.jei.role.fluid_fuel", "流体燃料");
        translations.put("gui.sakuramemorial.spire.jei.role.chemical_fuel", "化学品燃料");
        translations.put("gui.sakuramemorial.spire.jei.cost", "消耗: %s");
        translations.put("gui.sakuramemorial.spire.jei.cost_solid", "1 个 / %s t");
        translations.put("gui.sakuramemorial.spire.jei.output", "发电: %s");
        translations.put("gui.sakuramemorial.spire.jei.multiplier", "倍率: %s");
        translations.put("gui.sakuramemorial.spire.jei.total_energy", "总发电: %s AE（%s t / %s 秒）");
        translations.put("gui.sakuramemorial.jei.duration", "耗时：%s 秒（%s ticks）");
        translations.put("gui.sakuramemorial.drive.summary.title", "存储元件（%s / 40）");
        translations.put("gui.sakuramemorial.drive.summary.empty", "空元件：%s");
        translations.put("gui.sakuramemorial.drive.summary.active", "使用中：%s");
        translations.put("gui.sakuramemorial.drive.summary.types_full", "种类已满：%s");
        translations.put("gui.sakuramemorial.drive.summary.full", "容量已满：%s");
        translations.put("gui.sakuramemorial.slot.battery.title", "能源放电槽");
        translations.put("gui.sakuramemorial.slot.battery.desc", "放入可放电的 AE/FE 能源物品直接为机器供电。");
        translations.put("gui.sakuramemorial.slot.catalyst.title", "催化剂槽");
        translations.put("gui.sakuramemorial.slot.catalyst.desc", "放置配方所需的不消耗催化剂或母种物品。");
        translations.put("gui.sakuramemorial.slot.fishing_rod.title", "钓鱼竿槽");
        translations.put("gui.sakuramemorial.slot.fishing_rod.desc", "放入钓鱼竿（海之眷顾、饵钓等附魔生效且不消耗耐久）。");
        translations.put("gui.sakuramemorial.wonderland.me_full", "! ME 存储已满");
        translations.put("gui.sakuramemorial.wonderland.pattern_status.illegal", "非法或重复样板——移除前不会生效。");
        translations.put("gui.sakuramemorial.wonderland.clear_illegal_unit", "弹出非法样板");
        translations.put("gui.sakuramemorial.wonderland.clear_illegal_unit.tip", "点击将本单元中 %s 张非法／重复样板退回背包。");
        translations.put("gui.sakuramemorial.wonderland.clear_illegal_unit.none", "本单元当前没有非法样板。");
        translations.put("message.sakuramemorial.wonderland.cleared_illegal_unit", "已从该样板单元退回 %s 张非法样板。");
        translations.put("gui.sakuramemorial.planisphere.cancel_all_confirm", "再次点击以确认取消全部进行中的合成任务！");
        translations.put("gui.sakuramemorial.planisphere.tip.pause", "暂停该合成任务");
        translations.put("gui.sakuramemorial.planisphere.tip.resume", "继续该合成任务");
        translations.put("gui.sakuramemorial.planisphere.tip.cancel_job", "取消该合成任务");
        translations.put("gui.sakuramemorial.planisphere.tip.click_inspect", "点击查看此任务物料明细");
        translations.put("gui.sakuramemorial.planisphere.tip.suspended", "❚❚ 已暂停");
        translations.put("gui.sakuramemorial.planisphere.tip.crafting", "⚙ 合成中：%s");
        translations.put("gui.sakuramemorial.planisphere.tip.scheduled", "⏳ 排程中：%s");
        translations.put("gui.sakuramemorial.planisphere.tip.stored", "✔ 已存储：%s");
        translations.put("gui.sakuramemorial.planisphere.confirm.qty_label", "×数量:");
        translations.put("gui.sakuramemorial.planisphere.confirm.jei_missing", "未安装 JEI");
        translations.put("gui.sakuramemorial.planisphere.confirm.jei_tip", "将目标物品加入 JEI 书签");
        translations.put("gui.sakuramemorial.planisphere.confirm.start_disabled_no_target", "请先选择要合成的物品");
        translations.put("gui.sakuramemorial.planisphere.confirm.start_disabled_missing", "缺少必要材料，无法开始合成");
        translations.put("gui.sakuramemorial.planisphere.confirm.tip.click_select", "点击规划此物品的合成方案");
        translations.put("gui.sakuramemorial.planisphere.confirm.tip.missing", "! 缺少：%s");
        translations.put("gui.sakuramemorial.planisphere.confirm.tip.to_craft", "⚙ 待合成：%s");
        translations.put("gui.sakuramemorial.planisphere.confirm.tip.stored", "✔ 已有：%s");
        translations.put("gui.sakuramemorial.planisphere.confirm.tip.cycle_loops", "%s × %s 次循环");
        translations.put("gui.sakuramemorial.planisphere.confirm.tip.cycle_seed_steps", "种子：%s · %s 步");
        translations.put("jei.sakuramemorial.multiblocks.name.mnemosyne", "幻忆秘阁");
        translations.put("jei.sakuramemorial.multiblocks.lbl.tier", "阶级");
        translations.put("jei.sakuramemorial.multiblocks.lbl.st_item", "物品");
        translations.put("jei.sakuramemorial.multiblocks.lbl.st_fluid", "流体");
        translations.put("jei.sakuramemorial.multiblocks.lbl.st_chem", "化学");
        translations.put("jei.sakuramemorial.multiblocks.lbl.st_special", "特殊");
        translations.put("jei.sakuramemorial.multiblocks.lbl.st_unstack", "不可堆叠");
        translations.put("jei.sakuramemorial.multiblocks.lbl.st_bulk", "大宗");
        translations.put("jei.sakuramemorial.multiblocks.lbl.st_overflow", "溢位");
        translations.put("jei.sakuramemorial.multiblocks.lbl.st_omniverse", "万象");
        translations.put("jei.sakuramemorial.multiblocks.lbl.request", "请求");
        translations.put("jei.sakuramemorial.multiblocks.lbl.quantum", "量子");
        translations.put("jei.sakuramemorial.multiblocks.lbl.channel", "频道");
        translations.put("jei.sakuramemorial.multiblocks.lbl.cabin", "舱室");
        translations.put("jei.sakuramemorial.multiblocks.lbl.anchor", "锚点");
        translations.put("jei.sakuramemorial.multiblocks.lbl.apothic", "神化");
        translations.put("jei.sakuramemorial.multiblocks.tip.apothic_missing", "需要安装神化附魔模组（Apothic Enchanting）");

        // 永冻圣殿（终局多方块结构，排在星界聚能塔之后）
        translations.put("gui.sakuramemorial.multiblock.expected.vfx_air", "空气（预留特效空间，必须清空）");
        translations.put("gui.sakuramemorial.multiblock.vfx.on", "特效渲染: 开启");
        translations.put("gui.sakuramemorial.multiblock.vfx.off", "特效渲染: 关闭");
        translations.put("gui.sakuramemorial.multiblock.vfx.short_on", "特效:开");
        translations.put("gui.sakuramemorial.multiblock.vfx.short_off", "特效:关");
        translations.put("gui.sakuramemorial.multiblock.vfx.tip", "仅切换视觉特效显示；成型时始终强制校验预留空间必须为空气。");
        translations.put("block.sakuramemorial.permafrost_pantheon_casing", "永冻圣殿外壳");
        translations.put("block.sakuramemorial.permafrost_pantheon_blank_unit", "永冻圣殿空白单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_iridescent_glass", "永冻圣殿虹彩琉璃");
        translations.put("block.sakuramemorial.permafrost_pantheon_core", "永冻圣殿核心");
        translations.put("tooltip.sakuramemorial.astral_convergence_spire_core.role", "主要功能：发电机与蓄电池");
        translations.put("tooltip.sakuramemorial.permafrost_pantheon_core.role", "主要功能：综合型处理样板工作站");
        translations.put("tooltip.sakuramemorial.somnium_planisphere_core.role", "主要功能：大型合成 CPU");
        translations.put("tooltip.sakuramemorial.sakura_wonderland_core.role", "主要功能：大型分子装配室");
        translations.put("block.sakuramemorial.permafrost_pantheon_item_input_unit", "永冻圣殿物品输入单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_item_output_unit", "永冻圣殿物品输出单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_fluid_input_unit", "永冻圣殿流体输入单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_fluid_output_unit", "永冻圣殿流体输出单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_pattern_unit", "永冻圣殿样板单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_module_unit", "永冻圣殿模块单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_catalyst_unit", "永冻圣殿催化剂单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_upload_unit", "永冻圣殿上传单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_link_unit", "永冻圣殿链结单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_anchor_unit", "永冻圣殿锚点单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_speed_unit_sakura", "永冻圣殿繁樱速度单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_speed_unit_glacial", "永冻圣殿霜华速度单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_speed_unit_astral", "永冻圣殿星宇速度单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_speed_unit_memorial", "永冻圣殿幻忆速度单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_speed_unit_miracle", "永冻圣殿奇迹速度单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_speed_unit_fathomless", "永冻圣殿溟瀚速度单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_speed_unit_genesis", "永冻圣殿创世速度单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_parallel_unit_sakura", "永冻圣殿繁樱并行单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_parallel_unit_glacial", "永冻圣殿霜华并行单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_parallel_unit_astral", "永冻圣殿星宇并行单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_parallel_unit_memorial", "永冻圣殿幻忆并行单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_parallel_unit_miracle", "永冻圣殿奇迹并行单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_parallel_unit_fathomless", "永冻圣殿溟瀚并行单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_parallel_unit_genesis", "永冻圣殿创世并行单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_thread_unit_sakura", "永冻圣殿繁樱线程单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_thread_unit_glacial", "永冻圣殿霜华线程单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_thread_unit_astral", "永冻圣殿星宇线程单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_thread_unit_memorial", "永冻圣殿幻忆线程单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_thread_unit_miracle", "永冻圣殿奇迹线程单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_thread_unit_fathomless", "永冻圣殿溟瀚线程单元");
        translations.put("block.sakuramemorial.permafrost_pantheon_thread_unit_genesis", "永冻圣殿创世线程单元");
        translations.put("config.jade.plugin_sakuramemorial.permafrost_pantheon_info", "永冻圣殿信息");
        translations.put("jei.sakuramemorial.permafrost_pantheon", "永冻圣殿");
        translations.put("jei.sakuramemorial.multiblocks", "多方块材料清单");
        translations.put("jei.sakuramemorial.multiblocks.name.spire", "星界聚能塔");
        translations.put("jei.sakuramemorial.multiblocks.name.pantheon", "永冻圣殿");
        translations.put("jei.sakuramemorial.multiblocks.name.planisphere", "织梦星盘");
        translations.put("jei.sakuramemorial.multiblocks.name.wonderland", "繁樱幻梦仙境");
        translations.put("jei.sakuramemorial.multiblocks.btn.reset", "最低");
        translations.put("jei.sakuramemorial.multiblocks.tip.reset", "重置为最低可成型配置");
        translations.put("jei.sakuramemorial.multiblocks.tier.none", "无");
        translations.put("jei.sakuramemorial.multiblocks.tier.sakura", "繁樱");
        translations.put("jei.sakuramemorial.multiblocks.tier.glacial", "霜华");
        translations.put("jei.sakuramemorial.multiblocks.tier.astral", "星宇");
        translations.put("jei.sakuramemorial.multiblocks.tier.memorial", "幻忆");
        translations.put("jei.sakuramemorial.multiblocks.tier.miracle", "奇迹");
        translations.put("jei.sakuramemorial.multiblocks.tier.fathomless", "溟瀚");
        translations.put("jei.sakuramemorial.multiblocks.tier.genesis", "创世");
        translations.put("jei.sakuramemorial.multiblocks.lbl.coolant", "冷却液");
        translations.put("jei.sakuramemorial.multiblocks.lbl.solid", "固体燃料");
        translations.put("jei.sakuramemorial.multiblocks.lbl.fluid", "流体燃料");
        translations.put("jei.sakuramemorial.multiblocks.lbl.chem", "化学燃料");
        translations.put("jei.sakuramemorial.multiblocks.lbl.download", "下载");
        translations.put("jei.sakuramemorial.multiblocks.lbl.upload", "上传");
        translations.put("jei.sakuramemorial.multiblocks.lbl.speed", "速度");
        translations.put("jei.sakuramemorial.multiblocks.lbl.parallel", "并行");
        translations.put("jei.sakuramemorial.multiblocks.lbl.thread", "线程");
        translations.put("jei.sakuramemorial.multiblocks.lbl.storage", "算力");
        translations.put("jei.sakuramemorial.multiblocks.lbl.pattern", "样板");
        translations.put("jei.sakuramemorial.multiblocks.lbl.module", "模块");
        translations.put("jei.sakuramemorial.multiblocks.lbl.catalyst", "催化");
        translations.put("jei.sakuramemorial.multiblocks.lbl.item_in", "物入");
        translations.put("jei.sakuramemorial.multiblocks.lbl.item_out", "物出");
        translations.put("jei.sakuramemorial.multiblocks.lbl.fluid_in", "液入");
        translations.put("jei.sakuramemorial.multiblocks.lbl.fluid_out", "液出");
        translations.put("jei.sakuramemorial.multiblocks.lbl.bays", "槽位");
        translations.put("jei.sakuramemorial.multiblocks.on", "开");
        translations.put("jei.sakuramemorial.multiblocks.off", "关");
        translations.put("jei.sakuramemorial.multiblocks.tip.tier", "左键切换下一阶 · 右键切换上一阶");
        translations.put("jei.sakuramemorial.multiblocks.tip.toggle", "点击切换是否安装此选配单元");
        translations.put("jei.sakuramemorial.multiblocks.tip.count", "左键 +1 · 右键 -1 · Shift ×10");
        translations.put("jei.sakuramemorial.multiblocks.tip.spire_ae_cnt", "AE 能量单元数量（创世级锁定为 1）。左键 +1 / 右键 -1 / Shift ×10");
        translations.put("jei.sakuramemorial.multiblocks.tip.spire_fe_cnt", "FE 能量单元数量（创世级锁定为 1）。左键 +1 / 右键 -1 / Shift ×10");
        translations.put("jei.sakuramemorial.multiblocks.tip.bays", "已占用的功能槽位总数（其余自动填空白单元）");
        translations.put("jei.sakuramemorial.multiblocks.tip.book_output", "以多方块命名的清单成书，供 JEI 假合成与 AE2 样板下单");
        translations.put("jei.sakuramemorial.multiblocks.book_label", "清单书");
        translations.put("jei.sakuramemorial.multiblocks.book.size", "尺寸: %s");
        translations.put("jei.sakuramemorial.multiblocks.book.materials_header", "材料清单 (%s/%s)");
        translations.put("jei.sakuramemorial.multiblocks.footer", "左键:+1 / 右键:-1 · Shift:×10");
        translations.put("jei.sakuramemorial.multiblocks.btn.preview3d", "3D");
        translations.put("jei.sakuramemorial.multiblocks.btn.materials", "材料");
        translations.put("jei.sakuramemorial.multiblocks.btn.reset_view", "重置");
        translations.put("jei.sakuramemorial.multiblocks.tip.preview3d", "切换交互式 3D 多方块投影");
        translations.put("jei.sakuramemorial.multiblocks.tip.materials", "返回材料清单与功能单元配置");
        translations.put("jei.sakuramemorial.multiblocks.tip.reset_view", "重置视角、缩放、平移与分层切片");
        translations.put("jei.sakuramemorial.multiblocks.preview.auto_on", "↻ 旋转");
        translations.put("jei.sakuramemorial.multiblocks.preview.auto_off", "⏸ 暂停");
        translations.put("jei.sakuramemorial.multiblocks.preview.tip_auto", "开关自动旋转预览");
        translations.put("jei.sakuramemorial.multiblocks.preview.mode_all", "全部");
        translations.put("jei.sakuramemorial.multiblocks.preview.mode_cut", "剖面 ≤Y");
        translations.put("jei.sakuramemorial.multiblocks.preview.mode_single", "单层 =Y");
        translations.put("jei.sakuramemorial.multiblocks.preview.tip_slice_mode", "切换分层模式：完整 / 剖面 (≤Y) / 单层 (=Y)");
        translations.put("jei.sakuramemorial.multiblocks.preview.tip_layer_step", "调整显示层高（Shift: ±5 · 视口内 Shift+滚轮）");
        translations.put("jei.sakuramemorial.multiblocks.preview.tip_layer_reset", "点击恢复显示全部层");
        translations.put("jei.sakuramemorial.multiblocks.preview.tip_zoom", "缩放预览（也可在视口内滚动滚轮）");
        translations.put("jei.sakuramemorial.multiblocks.preview.hint", "左键拖动: 旋转 · 右键拖动: 平移 · 滚轮: 缩放 · Shift+滚轮: 分层");
        translations.put("jei.sakuramemorial.multiblocks.preview.blocks", "%s 方块");
        translations.put("gui.sakuramemorial.pantheon.tier.none", "基础");
        translations.put("gui.sakuramemorial.pantheon.tier.sakura", "繁樱阶");
        translations.put("gui.sakuramemorial.pantheon.tier.glacial", "霜华阶");
        translations.put("gui.sakuramemorial.pantheon.tier.astral", "星宇阶");
        translations.put("gui.sakuramemorial.pantheon.tier.memorial", "幻忆阶");
        translations.put("gui.sakuramemorial.pantheon.tier.miracle", "奇迹阶");
        translations.put("gui.sakuramemorial.pantheon.tier.fathomless", "溟瀚阶");
        translations.put("gui.sakuramemorial.pantheon.tier.genesis", "创世级");
        translations.put("gui.sakuramemorial.pantheon.status.formed", "结构状态: 已成型");
        translations.put("gui.sakuramemorial.pantheon.status.unformed", "结构状态: 未成型");
        translations.put("gui.sakuramemorial.pantheon.unformed_hint", "请按蓝图完整搭建永冻圣殿（43×35×47）以激活。");
        translations.put("gui.sakuramemorial.pantheon.stat.speed", "速度: %s (%s)");
        translations.put("gui.sakuramemorial.pantheon.stat.parallel", "并行: %s (%s)");
        translations.put("gui.sakuramemorial.pantheon.stat.thread", "线程: %s (%s)");
        translations.put("gui.sakuramemorial.pantheon.stat.units", "样板单元: %s（%s格）| 模块单元: %s");
        translations.put("gui.sakuramemorial.pantheon.energy.network_header", "ME 网络总电量");
        translations.put("gui.sakuramemorial.pantheon.energy.reserve_label", "至少保留: %s AE");
        translations.put("gui.sakuramemorial.pantheon.energy.no_network", "未连接有效 ME 网络");
        translations.put("gui.sakuramemorial.pantheon.energy.bar_tip", "ME 网络电量: %s / %s AE");
        translations.put("gui.sakuramemorial.pantheon.energy.reserve_tip", "保留底线: %s AE（仅使用超出部分）");
        translations.put("gui.sakuramemorial.pantheon.tasks.header", "当前制作中的配方 (%s / %s 线程)");
        translations.put("gui.sakuramemorial.pantheon.tasks.idle", "待机中 — 等待 ME 样板下单或输入单元手动投入原料。");
        translations.put("gui.sakuramemorial.pantheon.tasks.blocked_ae", "阻塞：ME 网络存储空间不足");
        translations.put("gui.sakuramemorial.pantheon.tasks.blocked_io", "阻塞：输出单元空间不足");
        translations.put("gui.sakuramemorial.pantheon.tasks.waiting_power", "等待供电中");
        translations.put("gui.sakuramemorial.pantheon.terminal_slots", "样板单元: %s（共 %s 格）");
        translations.put("gui.sakuramemorial.pantheon.expected.shrine_wall", "样板单元、模块单元、催化剂单元或空白单元");
        translations.put("gui.sakuramemorial.pantheon.pattern_status.invalid", "非法／不支持的圣殿处理样板");
        translations.put("gui.sakuramemorial.pantheon.pattern_status.missing_module", "模块单元中缺少所需模块");
        translations.put("gui.sakuramemorial.pantheon.pattern_status.missing_catalyst", "催化剂单元中缺少所需催化剂");
        translations.put("gui.sakuramemorial.pantheon.expected.fluid_input", "流体输入单元、空白单元或外壳");
        translations.put("gui.sakuramemorial.pantheon.expected.item_input", "物品输入单元、空白单元或外壳");
        translations.put("gui.sakuramemorial.pantheon.expected.item_output", "物品输出单元、空白单元或外壳");
        translations.put("gui.sakuramemorial.pantheon.expected.fluid_output", "流体输出单元、空白单元或外壳");
        translations.put("gui.sakuramemorial.pantheon.expected.anchor_slot", "锚点单元、空白单元或外壳");
        translations.put("gui.sakuramemorial.pantheon.expected.perf_slot", "速度／并行／线程／上传／链结／锚点单元（各至多1个）或空白单元");
        translations.put("gui.sakuramemorial.pantheon.expected.addon_perf_slot", "闪电坍缩矩阵／倍增单元（各至多1个，左右可互换）、空白单元或外壳");
        translations.put("gui.sakuramemorial.pantheon.expected.quantum_access", "空气、活板门或任意方块（量子舱室上方入口）");
        translations.put("gui.sakuramemorial.pantheon.error.block_mismatch", "位置 %s 方块不符：应为 %s");
        translations.put("gui.sakuramemorial.pantheon.error.duplicate_io", "在 %s 检测到重复的输入/输出单元（%s）——每种 I/O 单元至多放置 1 个！");
        translations.put("gui.sakuramemorial.pantheon.error.duplicate_perf", "在 %s 检测到重复的功能单元（%s）——每类仅允许放置 1 个最高级单元！");
        translations.put("gui.sakuramemorial.pantheon.jade.tiers", "速度 %s(%s) | 并行 %s(%s) | 线程 %s(%s)");
        translations.put("gui.sakuramemorial.pantheon.jade.network_energy", "ME 电量: %s / %s AE（保留: %s）");
        translations.put("gui.sakuramemorial.pantheon.jade.module_units", "模块单元: %s (%s/%s)");
        translations.put("gui.sakuramemorial.pantheon.jade.catalyst_units", "催化剂单元: %s (%s/%s)");
        translations.put("gui.sakuramemorial.multiblock.jade.formed", "结构：已成型");
        translations.put("gui.sakuramemorial.multiblock.jade.unformed", "结构：未成型");
        translations.put("gui.sakuramemorial.multiblock.jade.pattern_units", "样板单元: %s (%s/%s)");
        translations.put("gui.sakuramemorial.multiblock.jade.this_unit", "当前单元: %s/%s");
        translations.put("gui.sakuramemorial.multiblock.jade.me_energy", "ME 电量：%s / %s AE（%s）");
        translations.put("gui.sakuramemorial.multiblock.jade.me_energy_infinite", "ME 电量：∞ / ∞ AE");
        translations.put("gui.sakuramemorial.planisphere.jade.pool", "算力池：%s");
        translations.put("gui.sakuramemorial.planisphere.jade.threads", "线程：%s");
        translations.put("gui.sakuramemorial.mnemosyne.jade.channels", "频道容量：%s");
        translations.put("gui.sakuramemorial.pantheon.jei.speed_by_tier", "耗时：250t → 0t（由速度单元决定）");
        translations.put("gui.sakuramemorial.pantheon.jei.tier_time_tip", "基础 250t | 繁樱 200t | 霜华 160t | 星宇 100t | 幻忆 50t | 奇迹 5t | 溟瀚 1t | 创世 0t(×4)");
        translations.put("gui.sakuramemorial.pantheon.jei.req.fathomless_short", "满配溟瀚+");
        translations.put("gui.sakuramemorial.pantheon.jei.req.genesis_short", "满配创世级");
        translations.put("gui.sakuramemorial.pantheon.jei.req.fathomless_title", "需满配永冻圣殿（溟瀚或创世级）");
        translations.put("gui.sakuramemorial.pantheon.jei.req.genesis_title", "需创世级满配永冻圣殿");
        translations.put("gui.sakuramemorial.pantheon.jei.req.rule_no_blank", "• 不可包含任何空白单元占位");
        translations.put("gui.sakuramemorial.pantheon.jei.req.rule_full_sides", "• 两侧 288 槽位须全数塞满样板／模块／催化剂单元");
        translations.put("gui.sakuramemorial.pantheon.jei.req.rule_no_io", "• 不可包含物品／流体 I/O 单元（前排请用外壳）");
        translations.put("gui.sakuramemorial.pantheon.jei.req.no_multiplier", "• 特例产物：不触发创世速度 ×4 倍率");
        translations.put("gui.sakuramemorial.pantheon.jei.min_tier_short", "等级要求：%s");
        translations.put("gui.sakuramemorial.pantheon.jei.min_tier_title", "需要圣殿等级：%s+");
        translations.put("gui.sakuramemorial.pantheon.jei.min_tier_desc", "• 速度、并行、线程单元均需达到至少 %s。");
        translations.put("gui.sakuramemorial.pantheon.jei.basic_title", "需要圣殿等级：基础");
        translations.put("gui.sakuramemorial.pantheon.jei.basic_desc", "• 任意已成型的永冻圣殿均可合成。");

        // 织梦星盘（终局动态分裂合成 CPU 多方块结构，紧接永冻圣殿之后）
        translations.put("block.sakuramemorial.somnium_planisphere_casing", "织梦星盘外壳");
        translations.put("block.sakuramemorial.somnium_planisphere_core", "织梦星盘核心");
        translations.put("block.sakuramemorial.somnium_planisphere_blank_unit", "织梦星盘空白单元");
        translations.put("block.sakuramemorial.somnium_planisphere_storage_unit_sakura", "织梦星盘繁樱算力单元");
        translations.put("block.sakuramemorial.somnium_planisphere_storage_unit_glacial", "织梦星盘霜华算力单元");
        translations.put("block.sakuramemorial.somnium_planisphere_storage_unit_astral", "织梦星盘星宇算力单元");
        translations.put("block.sakuramemorial.somnium_planisphere_storage_unit_memorial", "织梦星盘幻忆算力单元");
        translations.put("block.sakuramemorial.somnium_planisphere_storage_unit_miracle", "织梦星盘奇迹算力单元");
        translations.put("block.sakuramemorial.somnium_planisphere_storage_unit_fathomless", "织梦星盘溟瀚算力单元");
        translations.put("block.sakuramemorial.somnium_planisphere_storage_unit_genesis", "织梦星盘创世算力单元");
        translations.put("block.sakuramemorial.somnium_planisphere_parallel_unit_sakura", "织梦星盘繁樱并行单元");
        translations.put("block.sakuramemorial.somnium_planisphere_parallel_unit_glacial", "织梦星盘霜华并行单元");
        translations.put("block.sakuramemorial.somnium_planisphere_parallel_unit_astral", "织梦星盘星宇并行单元");
        translations.put("block.sakuramemorial.somnium_planisphere_parallel_unit_memorial", "织梦星盘幻忆并行单元");
        translations.put("block.sakuramemorial.somnium_planisphere_parallel_unit_miracle", "织梦星盘奇迹并行单元");
        translations.put("block.sakuramemorial.somnium_planisphere_parallel_unit_fathomless", "织梦星盘溟瀚并行单元");
        translations.put("block.sakuramemorial.somnium_planisphere_parallel_unit_genesis", "织梦星盘创世并行单元");
        translations.put("block.sakuramemorial.somnium_planisphere_thread_unit", "织梦星盘线程单元");
        translations.put("block.sakuramemorial.somnium_planisphere_link_unit", "织梦星盘链结单元");
        translations.put("block.sakuramemorial.somnium_planisphere_anchor_unit", "织梦星盘锚点单元");
        translations.put("block.sakuramemorial.somnium_planisphere_ignore_component_unit", "织梦星盘无视组件单元");
        translations.put("gui.sakuramemorial.planisphere.ignore_unit.clear", "清空");
        translations.put("gui.sakuramemorial.planisphere.ignore_unit.slot_empty_hint", "手持物品点击、Shift+点击背包物品，或从 JEI 拖入");
        translations.put("gui.sakuramemorial.planisphere.ignore_unit.slot_clear_hint", "右键或空手点击可清除此槽位");
        translations.put("gui.sakuramemorial.planisphere.ignore_unit.exclude_modules_hint", "无法加入本模组的任何模块");
        translations.put("config.jade.plugin_sakuramemorial.somnium_planisphere_info", "织梦星盘信息");
        translations.put("gui.sakuramemorial.planisphere.tier.none", "基础");
        translations.put("gui.sakuramemorial.planisphere.tier.sakura", "繁樱阶");
        translations.put("gui.sakuramemorial.planisphere.tier.glacial", "霜华阶");
        translations.put("gui.sakuramemorial.planisphere.tier.astral", "星宇阶");
        translations.put("gui.sakuramemorial.planisphere.tier.memorial", "幻忆阶");
        translations.put("gui.sakuramemorial.planisphere.tier.miracle", "奇迹阶");
        translations.put("gui.sakuramemorial.planisphere.tier.fathomless", "溟瀚阶");
        translations.put("gui.sakuramemorial.planisphere.tier.genesis", "创世级");
        translations.put("gui.sakuramemorial.planisphere.status.formed", "结构状态: 已成型");
        translations.put("gui.sakuramemorial.planisphere.status.unformed", "结构状态: 未成型");
        translations.put("gui.sakuramemorial.planisphere.unformed_hint", "请按蓝图完整搭建织梦星盘（45×27×45）以激活。");
        translations.put("gui.sakuramemorial.planisphere.stat.parallel", "并行处理: %s (%s)");
        translations.put("gui.sakuramemorial.planisphere.stat.threads", "活跃线程: %s / %s");
        translations.put("gui.sakuramemorial.planisphere.stat.power", "当前耗电: %s AE/t");
        translations.put("gui.sakuramemorial.planisphere.stat.storage_units", "算力单元: %s（%s）");
        translations.put("gui.sakuramemorial.planisphere.storage.header", "共享算力池（动态分裂子 CPU）");
        translations.put("gui.sakuramemorial.planisphere.storage.available", "可用算力: %s / %s");
        translations.put("gui.sakuramemorial.planisphere.storage.infinite", "∞ 无限算力池（溟瀚阶 — 永不扣减）");
        translations.put("gui.sakuramemorial.planisphere.storage.genesis", "∞+ 超越算力池（创世级 — 永不扣减）");
        translations.put("gui.sakuramemorial.planisphere.storage.none", "0 B（请在内环槽位安装算力单元）");
        translations.put("gui.sakuramemorial.planisphere.mode.label", "接单模式: %s");
        translations.put("gui.sakuramemorial.planisphere.mode.any", "全部允许");
        translations.put("gui.sakuramemorial.planisphere.mode.player", "仅限玩家");
        translations.put("gui.sakuramemorial.planisphere.mode.machine", "仅限机器");
        translations.put("gui.sakuramemorial.planisphere.cancel_all", "取消全部任务");
        translations.put("gui.sakuramemorial.planisphere.subcpus.header", "运行中的分裂子 CPU (%s)");
        translations.put("gui.sakuramemorial.planisphere.subcpus.idle", "待机中 — 等待 AE2 合成下单（待机功耗 100 AE/t）。");
        translations.put("gui.sakuramemorial.planisphere.draining", "正在将物品归还至 ME 网络...");
        translations.put("gui.sakuramemorial.planisphere.expected.unit_slot", "织梦星盘功能单元或空白单元");
        translations.put("gui.sakuramemorial.planisphere.expected.anchor_slot", "锚点单元、空白单元或外壳");
        translations.put("gui.sakuramemorial.planisphere.expected.quantum_access", "空气、活板门或任意方块（量子舱室上方入口）");
        translations.put("gui.sakuramemorial.planisphere.error.block_mismatch", "位置 %s 方块不符：应为 %s");
        translations.put("gui.sakuramemorial.planisphere.error.fathomless_exclusive", "算力单元排布不合法：溟瀚阶算力单元严格互斥，全结构仅允许存在这 1 个算力单元（当前共检测到 %s 个）！");
        translations.put("gui.sakuramemorial.planisphere.error.genesis_exclusive", "算力单元排布不合法：创世级算力单元严格互斥，全结构仅允许存在这 1 个算力单元（当前共检测到 %s 个）！");
        translations.put("gui.sakuramemorial.planisphere.error.storage_overflow", "算力单元总容量超上限（%s）：当前累计 %s 超过了下一阶单颗上限 %s！");
        translations.put("gui.sakuramemorial.planisphere.jade.stats", "算力 %s | 并行 %s | 线程 %s");
        translations.put("gui.sakuramemorial.planisphere.storage.infinite_long", "%s B（溟瀚阶 — 永不扣减）");
        translations.put("gui.sakuramemorial.planisphere.rail.title", "CPU 列表（%s 分裂）");
        translations.put("gui.sakuramemorial.planisphere.rail.main", "星盘主核心");
        translations.put("gui.sakuramemorial.planisphere.rail.empty", "暂无分裂任务");
        translations.put("gui.sakuramemorial.planisphere.open_order", "星盘下单");
        translations.put("gui.sakuramemorial.planisphere.hook.order", "★ 星盘");
        translations.put("gui.sakuramemorial.planisphere.hook.order_tip", "打开织梦星盘 330×260 专属下单界面（支持循环合成）");
        translations.put("gui.sakuramemorial.planisphere.hook.status", "★ 星盘");
        translations.put("gui.sakuramemorial.planisphere.hook.status_tip", "打开织梦星盘 427×226 专属任务状态界面");
        translations.put("gui.sakuramemorial.planisphere.confirm.title", "织梦星盘 — 合成下单确认");
        translations.put("gui.sakuramemorial.planisphere.confirm.search_hint", "搜索可合成产物...");
        translations.put("gui.sakuramemorial.planisphere.confirm.pick_item", "选择产物");
        translations.put("gui.sakuramemorial.planisphere.confirm.view_plan", "查看计划");
        translations.put("gui.sakuramemorial.planisphere.confirm.picker_hint", "选择要通过星盘合成的 ME 产物：");
        translations.put("gui.sakuramemorial.planisphere.confirm.no_craftables", "当前 ME 网络未找到可用样板。");
        translations.put("gui.sakuramemorial.planisphere.confirm.report_hdr", "材料与步骤清单 (%s)");
        translations.put("gui.sakuramemorial.planisphere.confirm.no_plan", "尚未生成合成计划。");
        translations.put("gui.sakuramemorial.planisphere.confirm.cycles_title", "循环路径 (%s)");
        translations.put("gui.sakuramemorial.planisphere.confirm.no_cycles", "未使用循环合成（标准无环 DAG 计划）。");
        translations.put("gui.sakuramemorial.planisphere.confirm.cycles_disabled", "已关闭循环合成。");
        translations.put("gui.sakuramemorial.planisphere.confirm.cpu_line", "并行: %s | 算力: %s");
        translations.put("gui.sakuramemorial.planisphere.confirm.bytes_line", "所需算力: %s");
        translations.put("gui.sakuramemorial.planisphere.confirm.back", "返回");
        translations.put("gui.sakuramemorial.planisphere.confirm.replan", "重算");
        translations.put("gui.sakuramemorial.planisphere.confirm.cycle_on", "循环: 开");
        translations.put("gui.sakuramemorial.planisphere.confirm.cycle_off", "循环: 关");
        translations.put("gui.sakuramemorial.planisphere.confirm.start", "开始");
        translations.put("gui.sakuramemorial.planisphere.confirm.err_missing", "缺少材料或种子");
        translations.put("gui.sakuramemorial.planisphere.confirm.err_offline", "ME 网络离线");
        translations.put("message.sakuramemorial.planisphere.none_online", "当前 ME 网络未检测到已成型且在线的织梦星盘。");

        // 繁樱幻梦仙境（终局分子装配样板矩阵多方块结构，紧接织梦星盘之后）
        translations.put("block.sakuramemorial.sakura_wonderland_border_block", "繁樱幻梦仙境边境方块");
        translations.put("block.sakuramemorial.sakura_wonderland_border_barrier", "繁樱幻梦仙境边境屏障");
        translations.put("block.sakuramemorial.sakura_wonderland_core", "繁樱幻梦仙境核心");
        translations.put("block.sakuramemorial.sakura_wonderland_blank_unit", "繁樱幻梦仙境空白单元");
        translations.put("block.sakuramemorial.sakura_wonderland_pattern_unit", "繁樱幻梦仙境样板单元");
        translations.put("block.sakuramemorial.sakura_wonderland_upload_unit", "繁樱幻梦仙境上传单元");
        translations.put("block.sakuramemorial.sakura_wonderland_link_unit", "繁樱幻梦仙境链结单元");
        translations.put("block.sakuramemorial.sakura_wonderland_anchor_unit", "繁樱幻梦仙境锚点单元");
        translations.put("block.sakuramemorial.sakura_wonderland_speed_unit_sakura", "繁樱幻梦仙境繁樱速度单元");
        translations.put("block.sakuramemorial.sakura_wonderland_speed_unit_glacial", "繁樱幻梦仙境霜华速度单元");
        translations.put("block.sakuramemorial.sakura_wonderland_speed_unit_astral", "繁樱幻梦仙境星宇速度单元");
        translations.put("block.sakuramemorial.sakura_wonderland_speed_unit_memorial", "繁樱幻梦仙境幻忆速度单元");
        translations.put("block.sakuramemorial.sakura_wonderland_speed_unit_miracle", "繁樱幻梦仙境奇迹速度单元");
        translations.put("block.sakuramemorial.sakura_wonderland_speed_unit_fathomless", "繁樱幻梦仙境溟瀚速度单元");
        translations.put("block.sakuramemorial.sakura_wonderland_speed_unit_genesis", "繁樱幻梦仙境创世速度单元");
        translations.put("block.sakuramemorial.sakura_wonderland_parallel_unit_sakura", "繁樱幻梦仙境繁樱并行单元");
        translations.put("block.sakuramemorial.sakura_wonderland_parallel_unit_glacial", "繁樱幻梦仙境霜华并行单元");
        translations.put("block.sakuramemorial.sakura_wonderland_parallel_unit_astral", "繁樱幻梦仙境星宇并行单元");
        translations.put("block.sakuramemorial.sakura_wonderland_parallel_unit_memorial", "繁樱幻梦仙境幻忆并行单元");
        translations.put("block.sakuramemorial.sakura_wonderland_parallel_unit_miracle", "繁樱幻梦仙境奇迹并行单元");
        translations.put("block.sakuramemorial.sakura_wonderland_parallel_unit_fathomless", "繁樱幻梦仙境溟瀚并行单元");
        translations.put("block.sakuramemorial.sakura_wonderland_parallel_unit_genesis", "繁樱幻梦仙境创世并行单元");
        translations.put("block.sakuramemorial.sakura_wonderland_thread_unit_sakura", "繁樱幻梦仙境繁樱线程单元");
        translations.put("block.sakuramemorial.sakura_wonderland_thread_unit_glacial", "繁樱幻梦仙境霜华线程单元");
        translations.put("block.sakuramemorial.sakura_wonderland_thread_unit_astral", "繁樱幻梦仙境星宇线程单元");
        translations.put("block.sakuramemorial.sakura_wonderland_thread_unit_memorial", "繁樱幻梦仙境幻忆线程单元");
        translations.put("block.sakuramemorial.sakura_wonderland_thread_unit_miracle", "繁樱幻梦仙境奇迹线程单元");
        translations.put("block.sakuramemorial.sakura_wonderland_thread_unit_fathomless", "繁樱幻梦仙境溟瀚线程单元");
        translations.put("block.sakuramemorial.sakura_wonderland_thread_unit_genesis", "繁樱幻梦仙境创世线程单元");
        translations.put("config.jade.plugin_sakuramemorial.sakura_wonderland_info", "繁樱幻梦仙境信息");
        translations.put("gui.sakuramemorial.wonderland.tier.none", "基础");
        translations.put("gui.sakuramemorial.wonderland.tier.sakura", "繁樱阶");
        translations.put("gui.sakuramemorial.wonderland.tier.glacial", "霜华阶");
        translations.put("gui.sakuramemorial.wonderland.tier.astral", "星宇阶");
        translations.put("gui.sakuramemorial.wonderland.tier.memorial", "幻忆阶");
        translations.put("gui.sakuramemorial.wonderland.tier.miracle", "奇迹阶");
        translations.put("gui.sakuramemorial.wonderland.tier.fathomless", "溟瀚阶");
        translations.put("gui.sakuramemorial.wonderland.tier.genesis", "创世级");
        translations.put("gui.sakuramemorial.wonderland.vfx.on", "特效: 开");
        translations.put("gui.sakuramemorial.wonderland.vfx.off", "特效: 关");
        translations.put("gui.sakuramemorial.wonderland.reserve_short", "保留: %s");
        translations.put("gui.sakuramemorial.wonderland.status.formed", "结构状态: 已成型");
        translations.put("gui.sakuramemorial.wonderland.status.unformed", "结构状态: 未成型");
        translations.put("gui.sakuramemorial.wonderland.unformed_hint", "请按蓝图完整搭建繁樱幻梦仙境（31×29×31）以激活。");
        translations.put("gui.sakuramemorial.wonderland.stat.speed", "速度: %s (%s)");
        translations.put("gui.sakuramemorial.wonderland.stat.parallel", "并行: %s");
        translations.put("gui.sakuramemorial.wonderland.stat.thread", "线程: %s/%s");
        translations.put("gui.sakuramemorial.wonderland.stat.patterns", "合法样板: %s / %s（%s 单元）");
        translations.put("gui.sakuramemorial.wonderland.upload.on", "自动上传: 开启");
        translations.put("gui.sakuramemorial.wonderland.upload.off", "自动上传: 未安装");
        translations.put("gui.sakuramemorial.wonderland.catalysis.on", "泣雪催化: 开启");
        translations.put("gui.sakuramemorial.wonderland.catalysis.off", "泣雪催化: 关闭");
        translations.put("gui.sakuramemorial.wonderland.catalysis.disabled", "泣雪催化: 已禁用");
        translations.put("gui.sakuramemorial.wonderland.catalysis.disabled_tip", "服务器配置已禁止使用泣雪结晶催化。");
        translations.put("gui.sakuramemorial.wonderland.catalysis.tip_1", "泣雪结晶催化（每次合成消耗 100 泣雪结晶）");
        translations.put("gui.sakuramemorial.wonderland.catalysis.tip_2", "当前 ME 网络库存: %s 泣雪结晶");
        translations.put("gui.sakuramemorial.wonderland.catalysis.tip_3", "T0–T5 视为下一阶（不足 100 自动回退）；T6 不消耗；T5 催化至 1t 仍走常规模拟。");
        translations.put("gui.sakuramemorial.wonderland.clear_illegal", "清除非法样板 (%s)");
        translations.put("gui.sakuramemorial.wonderland.clear_illegal.tip_1", "一键取出全部非法／失效样板至玩家背包");
        translations.put("gui.sakuramemorial.wonderland.clear_illegal.tip_2", "背包满时掉落于脚下，并立即刷新 ME 网络样板缓存。");
        translations.put("gui.sakuramemorial.wonderland.byproduct", "繁樱幻忆副产物：%s/%s（+%s） | 累计产出：%s");
        translations.put("gui.sakuramemorial.wonderland.byproduct.total", "累计产出：%s");
        translations.put("gui.sakuramemorial.wonderland.deposit_short", "存入");
        translations.put("gui.sakuramemorial.wonderland.deposit.tip_1", "快捷存入分子装配样板");
        translations.put("gui.sakuramemorial.wonderland.deposit.tip_2", "点击或 Shift 点击放入样板，自动去重并分配至空样板单元。");
        translations.put("gui.sakuramemorial.wonderland.tasks.header", "运行中的装配线程 (%s)");
        translations.put("gui.sakuramemorial.wonderland.tasks.idle", "待机中 — 等待 ME 分子装配下单（待机功耗 100 AE/t）。");
        translations.put("gui.sakuramemorial.wonderland.terminal_slots", "%s 个样板单元（共 %s 格）");
        translations.put("gui.sakuramemorial.wonderland.expected.func_slot", "繁樱幻梦仙境速度／并行／线程／上传／链接／锚点单元（各至多1个）、空白单元或边界方块");
        translations.put("gui.sakuramemorial.wonderland.error.duplicate_func", "在 %s 检测到重复的功能单元（%s）——每类仅允许放置 1 个！");
        translations.put("gui.sakuramemorial.wonderland.expected.speed_slot", "繁樱幻梦仙境速度单元（T1–T6）或空白单元");
        translations.put("gui.sakuramemorial.wonderland.expected.parallel_slot", "繁樱幻梦仙境并行单元（T1–T6）或空白单元");
        translations.put("gui.sakuramemorial.wonderland.expected.thread_slot", "繁樱幻梦仙境线程单元（T1–T6）或空白单元");
        translations.put("gui.sakuramemorial.wonderland.expected.upload_slot", "繁樱幻梦仙境上传单元或空白单元");
        translations.put("gui.sakuramemorial.wonderland.expected.pattern_slot", "繁樱幻梦仙境样板单元或空白单元");
        translations.put("gui.sakuramemorial.wonderland.expected.anchor_slot", "锚点单元、空白单元或黄绿色染色玻璃");
        translations.put("gui.sakuramemorial.wonderland.expected.quantum_access", "空气、活板门或任意方块（量子舱室前方入口）");
        translations.put("gui.sakuramemorial.wonderland.error.block_mismatch", "位置 %s 方块不符：应为 %s");
        translations.put("gui.sakuramemorial.wonderland.jade.stats", "速度 %s | 并行 %s | 线程 %s");
        translations.put("gui.sakuramemorial.wonderland.jade.byproduct", "繁樱幻忆副产物：%s/%s（+%s）");
        translations.put("gui.sakuramemorial.wonderland.jade.patterns", "样板 %s/%s | 副产物 %s/%s");
        translations.put("gui.sakuramemorial.wonderland.jade.illegal", "已隔离非法样板: %s");
        translations.put("message.sakuramemorial.wonderland.duplicate_pattern", "样板已存在：仙境内已有输入与输出完全一致的样板，已拒绝重复放入！");
        translations.put("message.sakuramemorial.wonderland.invalid_pattern", "不支持或失效的样板：仅接受合法的分子装配样板。");
        translations.put("message.sakuramemorial.wonderland.pattern_units_full", "所有已安装的繁樱幻梦仙境样板单元均已满！");
        translations.put("message.sakuramemorial.wonderland.not_formed", "繁樱幻梦仙境尚未成型。");
        translations.put("message.sakuramemorial.wonderland.pattern_deposited", "已成功将样板存入繁樱幻梦仙境样板单元。");
        translations.put("message.sakuramemorial.wonderland.no_illegal_patterns", "所有已存样板均合法，无需清理。");
        translations.put("message.sakuramemorial.wonderland.cleared_illegal_patterns", "已从繁樱幻梦仙境清除 %s 张非法样板。");

        translations.forEach(this::add);
        addDualModuleTranslations(true, false);
        addMnemosyneTranslations(true, false);
        addLocalizedUiTranslations(true, false);
        addConfigTranslations(true, false);
        addAdvancementTranslations(true, false);
    }

    private void addTraditionalChineseTranslations() {
        Map<String, String> translations = new HashMap<>();

        // 創造模式標籤
        translations.put("itemGroup.sakuramemorial", "AE2: 繁櫻幻憶");
        translations.put("sakuramemorial.mod_name", "AE2：繁櫻幻憶");
        translations.put("creativetab.sakuramemorial.items_tab", "AE2: 繁櫻幻憶");
        translations.put("creativetab.sakuramemorial.tools_tab", "AE2: 繁櫻幻憶 - 升級與模具");

        // 方塊
        translations.put("block.sakuramemorial.astral_block", "星宇塊");
        translations.put("block.sakuramemorial.enlightened_astral_block", "輝光星宇塊");
        translations.put("block.sakuramemorial.astral_tiles", "星宇瓦");
        translations.put("block.sakuramemorial.cracked_astral_tiles", "裂紋星宇瓦");
        translations.put("block.sakuramemorial.astral_pillar", "星宇柱");
        translations.put("block.sakuramemorial.chiseled_astral_block", "雕紋星宇塊");
        translations.put("block.sakuramemorial.astral_stairs", "星宇階梯");
        translations.put("block.sakuramemorial.astral_slab", "星宇半磚");
        translations.put("block.sakuramemorial.astral_wall", "星宇牆");
        translations.put("block.sakuramemorial.astral_trapdoor", "星宇地板門");
        translations.put("block.sakuramemorial.astral_door", "星宇門");

        translations.put("block.sakuramemorial.sakura_block", "繁櫻塊");
        translations.put("block.sakuramemorial.galvanized_sakura_block", "凝能繁櫻塊");
        translations.put("block.sakuramemorial.sakura_tiles", "繁櫻瓦");
        translations.put("block.sakuramemorial.cracked_sakura_tiles", "裂紋繁櫻瓦");
        translations.put("block.sakuramemorial.sakura_pillar", "繁櫻柱");
        translations.put("block.sakuramemorial.chiseled_sakura_block", "雕紋繁櫻塊");
        translations.put("block.sakuramemorial.sakura_stairs", "繁櫻階梯");
        translations.put("block.sakuramemorial.sakura_slab", "繁櫻半磚");
        translations.put("block.sakuramemorial.sakura_wall", "繁櫻牆");
        translations.put("block.sakuramemorial.sakura_trapdoor", "繁櫻地板門");
        translations.put("block.sakuramemorial.sakura_door", "繁櫻門");

        translations.put("block.sakuramemorial.sakura_crystal_block", "繁櫻水晶塊");
        translations.put("block.sakuramemorial.galvanized_sakura_crystal_block", "凝能繁櫻水晶塊");
        translations.put("block.sakuramemorial.sakura_crystal_tiles", "繁櫻水晶瓦");
        translations.put("block.sakuramemorial.sakura_crystal_pillar", "繁櫻水晶柱");
        translations.put("block.sakuramemorial.chiseled_sakura_crystal_block", "雕紋繁櫻水晶塊");
        translations.put("block.sakuramemorial.sakura_crystal_stairs", "繁櫻水晶階梯");
        translations.put("block.sakuramemorial.sakura_crystal_slab", "繁櫻水晶半磚");
        translations.put("block.sakuramemorial.sakura_crystal_fence", "繁櫻水晶柵欄");
        translations.put("block.sakuramemorial.sakura_crystal_fence_gate", "繁櫻水晶柵欄門");
        translations.put("block.sakuramemorial.sakura_crystal_wall", "繁櫻水晶牆");

        translations.put("block.sakuramemorial.damaged_budding_sakura_crystal", "破損的繁櫻水晶母岩");
        translations.put("block.sakuramemorial.chipped_budding_sakura_crystal", "開裂的繁櫻水晶母岩");
        translations.put("block.sakuramemorial.flawed_budding_sakura_crystal", "有瑕的繁櫻水晶母岩");
        translations.put("block.sakuramemorial.flawless_budding_sakura_crystal", "無瑕的繁櫻水晶母岩");
        translations.put("block.sakuramemorial.small_sakura_crystal_bud", "小型繁櫻水晶芽");
        translations.put("block.sakuramemorial.medium_sakura_crystal_bud", "中型繁櫻水晶芽");
        translations.put("block.sakuramemorial.large_sakura_crystal_bud", "大型繁櫻水晶芽");
        translations.put("block.sakuramemorial.sakura_crystal_cluster", "繁櫻水晶簇");

        translations.put("block.sakuramemorial.sakura_pearl_block", "繁櫻珍珠塊");
        translations.put("block.sakuramemorial.galvanized_sakura_pearl_block", "凝能繁櫻珍珠塊");
        translations.put("block.sakuramemorial.sakura_pearl_tiles", "繁櫻珍珠瓦");
        translations.put("block.sakuramemorial.sakura_pearl_pillar", "繁櫻珍珠柱");
        translations.put("block.sakuramemorial.chiseled_sakura_pearl_block", "雕紋繁櫻珍珠塊");
        translations.put("block.sakuramemorial.sakura_pearl_stairs", "繁櫻珍珠階梯");
        translations.put("block.sakuramemorial.sakura_pearl_slab", "繁櫻珍珠半磚");
        translations.put("block.sakuramemorial.sakura_pearl_fence", "繁櫻珍珠柵欄");
        translations.put("block.sakuramemorial.sakura_pearl_fence_gate", "繁櫻珍珠柵欄門");
        translations.put("block.sakuramemorial.sakura_pearl_wall", "繁櫻珍珠牆");

        translations.put("block.sakuramemorial.glacial_prism_block", "霜華靈髓塊");
        translations.put("block.sakuramemorial.glacial_prism_lamp", "霜華靈髓燈");
        translations.put("block.sakuramemorial.glacial_prism_pillar", "霜華靈髓柱");
        translations.put("block.sakuramemorial.chiseled_glacial_prism_block", "雕紋霜華靈髓塊");
        translations.put("block.sakuramemorial.glacial_prism_stairs", "霜華靈髓階梯");
        translations.put("block.sakuramemorial.glacial_prism_slab", "霜華靈髓半磚");
        translations.put("block.sakuramemorial.glacial_prism_wall", "霜華靈髓牆");

        translations.put("block.sakuramemorial.sakura_memorial_block", "繁櫻幻憶塊");
        translations.put("block.sakuramemorial.sakura_riuri", "繁櫻琉璃");
        translations.put("block.sakuramemorial.sakura_riuri_pane", "繁櫻琉璃片");
        translations.put("block.sakuramemorial.sakura_riuri_trapdoor", "繁櫻琉璃地板門");
        translations.put("block.sakuramemorial.sakura_riuri_door", "繁櫻琉璃門");
        translations.put("block.sakuramemorial.sakura_memorial_riuri_pane", "繁櫻幻憶琉璃片");
        translations.put("block.sakuramemorial.sakura_memorial_riuri_trapdoor", "繁櫻幻憶琉璃地板門");
        translations.put("block.sakuramemorial.sakura_memorial_riuri_door", "繁櫻幻憶琉璃門");

        translations.put("block.sakuramemorial.astral_pedestal", "星空展示台");
        translations.put("block.sakuramemorial.sakura_monolith", "櫻花塔柱");
        translations.put("block.sakuramemorial.frost_monolith", "雪花塔柱");
        translations.put("block.sakuramemorial.stardust_monolith", "星塵塔柱");
        translations.put("message.sakuramemorial.monolith.radius", "粒子擴散半徑：%s 格");
        translations.put("message.sakuramemorial.astral_pedestal.rotation_on", "展示旋轉：已開啟");
        translations.put("message.sakuramemorial.astral_pedestal.rotation_off", "展示旋轉：已暫停");

        // 模具

        // 壓印模板
        translations.put("item.sakuramemorial.enlightened_astral_press", "輝光星宇壓印模板");
        translations.put("item.sakuramemorial.sakura_memorial_press", "繁櫻幻憶壓印模板");
        translations.put("item.sakuramemorial.cosmilite_press", "寰宇壓印模板");

        // 粉塵
        translations.put("item.sakuramemorial.astral_dust", "星宇粉");
        translations.put("item.sakuramemorial.sakura_dust", "繁櫻粉");
        translations.put("item.sakuramemorial.sakura_crystal_dust", "繁櫻水晶粉");
        translations.put("item.sakuramemorial.sakura_pearl_dust", "繁櫻珍珠粉");
        translations.put("item.sakuramemorial.glacial_dust", "霜華靈髓粉");
        translations.put("item.sakuramemorial.sakura_memorial_dust", "繁櫻幻憶粉");

        // 粒
        translations.put("item.sakuramemorial.astral_nugget", "星宇粒");
        translations.put("item.sakuramemorial.sakura_nugget", "繁櫻粒");
        translations.put("item.sakuramemorial.sakura_memorial_nugget", "繁櫻幻憶粒");

        // 錠/合金
        translations.put("item.sakuramemorial.astral_ingot", "星宇錠");
        translations.put("item.sakuramemorial.enlightened_astral_ingot", "輝光星宇錠");
        translations.put("item.sakuramemorial.sakura_ingot", "繁櫻錠");
        translations.put("item.sakuramemorial.galvanized_sakura_ingot", "凝能繁櫻錠");
        translations.put("item.sakuramemorial.sakura_memorial_alloy", "繁櫻幻憶合金");

        // 寶石與特殊核心材料
        translations.put("item.sakuramemorial.sakura_crystal", "繁櫻水晶");
        translations.put("item.sakuramemorial.galvanized_sakura_crystal", "凝能繁櫻水晶");
        translations.put("item.sakuramemorial.sakura_pearl", "繁櫻珍珠");
        translations.put("item.sakuramemorial.galvanized_sakura_pearl", "凝能繁櫻珍珠");
        translations.put("item.sakuramemorial.glacial_prism", "霜華靈髓");
        translations.put("item.sakuramemorial.stardust_shard", "星輝碎晶");
        translations.put("item.sakuramemorial.memorial_folio", "幻憶典頁");
        translations.put("item.sakuramemorial.miracle_matter", "奇蹟物質");
        translations.put("item.sakuramemorial.acolyte_relic", "初信·虔信聖契");
        translations.put("item.sakuramemorial.sakura_relic", "侍祭·繁櫻誓章");
        translations.put("item.sakuramemorial.glacial_relic", "司祭·霜華聖徽");
        translations.put("item.sakuramemorial.astral_relic", "星使·星宇聖印");
        translations.put("item.sakuramemorial.memorial_relic", "聖徒·幻憶聖匣");
        translations.put("item.sakuramemorial.miracle_relic", "神諭·奇蹟聖冕");
        translations.put("item.sakuramemorial.fathomless_sigil", "溟瀚銘印");
        translations.put("item.sakuramemorial.genesis_codex", "創世原典");

        // 電路
        translations.put("item.sakuramemorial.printed_enlightened_astral_circuit", "印刷輝光星宇電路");
        translations.put("item.sakuramemorial.printed_sakura_memorial_circuit", "印刷繁櫻幻憶電路");
        translations.put("item.sakuramemorial.sakura_memorial_processor", "繁櫻幻憶處理器");
        translations.put("item.sakuramemorial.miracle_wafer", "奇蹟晶圓");
        translations.put("item.sakuramemorial.miracle_processor", "奇蹟處理器");

        // 染料
        translations.put("item.sakuramemorial.sakura_dye", "繁櫻染料");

        // 硬幣（依進度排序）
        translations.put("item.sakuramemorial.copper_coin", "銅硬幣");
        translations.put("item.sakuramemorial.iron_coin", "鐵硬幣");
        translations.put("item.sakuramemorial.gold_coin", "金硬幣");
        translations.put("item.sakuramemorial.sakura_coin", "繁櫻硬幣");
        translations.put("item.sakuramemorial.diamond_coin", "鑽石硬幣");
        translations.put("item.sakuramemorial.glacial_coin", "霜華硬幣");
        translations.put("item.sakuramemorial.netherite_coin", "獄髓硬幣");
        translations.put("item.sakuramemorial.sakura_memorial_coin", "繁櫻幻憶硬幣");
        translations.put("item.sakuramemorial.miracle_coin", "奇蹟硬幣");
        translations.put("item.sakuramemorial.fathomless_coin", "溟瀚硬幣");

        // 流體與流體桶（依進度排序）
        translations.put("fluid_type.sakuramemorial.magma", "熔融岩漿");
        translations.put("fluid.sakuramemorial.magma", "熔融岩漿");
        translations.put("block.sakuramemorial.magma_fluid_block", "熔融岩漿");
        translations.put("fluid_type.sakuramemorial.slime", "熔融黏液");
        translations.put("fluid.sakuramemorial.slime", "熔融黏液");
        translations.put("block.sakuramemorial.slime_fluid_block", "熔融黏液");
        translations.put("fluid_type.sakuramemorial.powder_snow", "細雪流體");
        translations.put("fluid.sakuramemorial.powder_snow", "細雪流體");
        translations.put("block.sakuramemorial.powder_snow_fluid_block", "細雪流體");
        translations.put("fluid_type.sakuramemorial.molten_sakura", "熔融繁櫻");
        translations.put("fluid.sakuramemorial.molten_sakura", "熔融繁櫻");
        translations.put("block.sakuramemorial.molten_sakura_fluid_block", "熔融繁櫻");
        translations.put("fluid_type.sakuramemorial.glacial_aether", "霜華靈液");
        translations.put("fluid.sakuramemorial.glacial_aether", "霜華靈液");
        translations.put("block.sakuramemorial.glacial_aether_fluid_block", "霜華靈液");
        translations.put("fluid_type.sakuramemorial.molten_astral", "熔融星宇");
        translations.put("fluid.sakuramemorial.molten_astral", "熔融星宇");
        translations.put("block.sakuramemorial.molten_astral_fluid_block", "熔融星宇");
        translations.put("fluid_type.sakuramemorial.molten_sakura_memorial", "熔融繁櫻幻憶");
        translations.put("fluid.sakuramemorial.molten_sakura_memorial", "熔融繁櫻幻憶");
        translations.put("block.sakuramemorial.molten_sakura_memorial_fluid_block", "熔融繁櫻幻憶");
        translations.put("fluid_type.sakuramemorial.liquid_memory", "幻憶靈泉");
        translations.put("fluid.sakuramemorial.liquid_memory", "幻憶靈泉");
        translations.put("block.sakuramemorial.liquid_memory_fluid_block", "幻憶靈泉");
        translations.put("fluid_type.sakuramemorial.stellar_permafrost", "永凍星霜");
        translations.put("fluid.sakuramemorial.stellar_permafrost", "永凍星霜");
        translations.put("block.sakuramemorial.stellar_permafrost_fluid_block", "永凍星霜");
        translations.put("item.sakuramemorial.magma_bucket", "熔融岩漿桶");
        translations.put("item.sakuramemorial.slime_bucket", "熔融黏液桶");
        translations.put("item.sakuramemorial.powder_snow_bucket", "細雪流體桶");
        translations.put("item.sakuramemorial.molten_sakura_bucket", "熔融繁櫻桶");
        translations.put("item.sakuramemorial.glacial_aether_bucket", "霜華靈液桶");
        translations.put("item.sakuramemorial.molten_astral_bucket", "熔融星宇桶");
        translations.put("item.sakuramemorial.molten_sakura_memorial_bucket", "熔融繁櫻幻憶桶");
        translations.put("item.sakuramemorial.liquid_memory_bucket", "幻憶靈泉桶");
        translations.put("item.sakuramemorial.stellar_permafrost_bucket", "永凍星霜桶");

        // 新增基礎元件與材料
        translations.put("block.sakuramemorial.sakura_memorial_riuri", "繁櫻幻憶琉璃");
        translations.put("block.sakuramemorial.sakura_machine_core", "繁櫻機器核心");
        translations.put("block.sakuramemorial.frost_sakura_core", "霜櫻晶核");
        translations.put("block.sakuramemorial.sakura_memorial_machine_core", "繁櫻幻憶機器核心");

        // 機器升級卡
        translations.put("item.sakuramemorial.sakura_acceleration_card", "繁櫻加速卡");
        translations.put("item.sakuramemorial.glacial_acceleration_card", "霜華加速卡");
        translations.put("item.sakuramemorial.astral_acceleration_card", "星宇加速卡");
        translations.put("item.sakuramemorial.memorial_acceleration_card", "幻憶加速卡");
        translations.put("item.sakuramemorial.miracle_acceleration_card", "奇蹟加速卡");
        translations.put("item.sakuramemorial.fathomless_acceleration_card", "溟瀚加速卡");
        translations.put("item.sakuramemorial.genesis_acceleration_card", "創世加速卡");
        translations.put("item.sakuramemorial.sakura_energy_card", "繁櫻能量卡");
        translations.put("item.sakuramemorial.glacial_energy_card", "霜華能量卡");
        translations.put("item.sakuramemorial.astral_energy_card", "星宇能量卡");
        translations.put("item.sakuramemorial.memorial_energy_card", "幻憶能量卡");
        translations.put("item.sakuramemorial.miracle_energy_card", "奇蹟能量卡");
        translations.put("item.sakuramemorial.fathomless_energy_card", "溟瀚能量卡");
        translations.put("item.sakuramemorial.genesis_energy_card", "創世能量卡");
        translations.put("item.sakuramemorial.sakura_capacity_card", "繁櫻容量卡");
        translations.put("item.sakuramemorial.glacial_capacity_card", "霜華容量卡");
        translations.put("item.sakuramemorial.astral_capacity_card", "星宇容量卡");
        translations.put("item.sakuramemorial.memorial_capacity_card", "幻憶容量卡");
        translations.put("item.sakuramemorial.miracle_capacity_card", "奇蹟容量卡");
        translations.put("item.sakuramemorial.fathomless_capacity_card", "溟瀚容量卡");
        translations.put("item.sakuramemorial.genesis_capacity_card", "創世容量卡");
        translations.put("item.sakuramemorial.sakura_parallel_card", "繁櫻並行卡");
        translations.put("item.sakuramemorial.glacial_parallel_card", "霜華並行卡");
        translations.put("item.sakuramemorial.astral_parallel_card", "星宇並行卡");
        translations.put("item.sakuramemorial.memorial_parallel_card", "幻憶並行卡");
        translations.put("item.sakuramemorial.miracle_parallel_card", "奇蹟並行卡");
        translations.put("item.sakuramemorial.fathomless_parallel_card", "溟瀚並行卡");
        translations.put("item.sakuramemorial.genesis_parallel_card", "創世並行卡");
        translations.put("gui.sakuramemorial.reserve.title", "ME 預留能量");
        translations.put("gui.sakuramemorial.gui_length.title", "介面長度: %s");
        translations.put("gui.sakuramemorial.gui_length.short", "短");
        translations.put("gui.sakuramemorial.gui_length.medium", "中");
        translations.put("gui.sakuramemorial.gui_length.tall", "長");
        translations.put("gui.sakuramemorial.gui_length.full", "全展開");
        translations.put("gui.sakuramemorial.gui_length.hint", "左鍵切換下一長度 | 右鍵切換上一長度");
        translations.put("gui.sakuramemorial.reserve.input", "預留數值");
        translations.put("gui.sakuramemorial.reserve.hint", "點擊開啟手動輸入與快捷預設（0..8E）");
        translations.put("item.sakuramemorial.ae_output_card", "AE輸出卡");
        translations.put("item.sakuramemorial.biome_card", "群系卡");
        translations.put("item.sakuramemorial.dimension_card", "維度卡");
        translations.put("item.sakuramemorial.height_card", "高度卡");

        // 功能模塊
        translations.put("item.sakuramemorial.memorial_staff", "幻憶手杖");
        translations.put("item.sakuramemorial.cryo_saber", "霜華光劍");
        translations.put("item.sakuramemorial.aurora_bow", "稜光晶弓");
        translations.put("item.sakuramemorial.cosmilite_omni_tool", "寰宇全能工具");
        translations.put("item.sakuramemorial.memorial_riuri_veil", "幻憶琉璃紗");
        translations.put("item.sakuramemorial.memorial_riuri_plume", "幻憶琉璃羽衣");
        translations.put("item.sakuramemorial.memorial_riuri_silks", "幻憶琉璃輕裳");
        translations.put("item.sakuramemorial.memorial_riuri_chimes", "幻憶琉璃鈴");
        translations.put("item.sakuramemorial.cryo_soul", "仙劍冰魂");
        translations.put("item.sakuramemorial.dreamwand", "幻夢法杖");
        translations.put("curios.identifier.cryo_soul", "霜華之魂");
        translations.put("curios.modifiers.cryo_soul", "裝備在霜華之魂槽位時：");
        translations.put("curios.identifier.mnemosyne_terminal", "幻憶無線終端");
        translations.put("curios.modifiers.mnemosyne_terminal", "裝備在幻憶無線終端槽位時:");
        translations.put("curios.identifier.pocket_watch", "懷錶");
        translations.put("curios.modifiers.pocket_watch", "裝備在懷錶槽位時:");
        translations.put("item.sakuramemorial.sakura_placeholder", "繁櫻占位符");
        translations.put("item.sakuramemorial.sakura_memorial_card", "繁櫻幻憶卡");
        translations.put("block.sakuramemorial.sakura_galvanizer", "繁櫻凝能儀");
        translations.put("block.sakuramemorial.sakura_generator", "繁櫻聚能儀");
        translations.put("block.sakuramemorial.sakura_forger", "繁櫻匠作站");
        translations.put("block.sakuramemorial.sakura_mixer", "繁櫻混合儀");
        translations.put("block.sakuramemorial.sakura_bottling_station", "繁櫻灌裝站");
        translations.put("block.sakuramemorial.sakura_tideveil", "繁櫻汐影儀");
        translations.put("block.sakuramemorial.sakura_harmonizer", "繁櫻共鳴儀");
        translations.put("block.sakuramemorial.sakura_emporium", "繁櫻百匯儀");
        translations.put("block.sakuramemorial.sakura_starbreaker", "繁櫻碎星儀");
        translations.put("block.sakuramemorial.sakura_fabricator", "繁櫻構築儀");
        translations.put("block.sakuramemorial.sakura_polymerizer", "繁櫻匯鑄儀");
        translations.put("block.sakuramemorial.sakura_refluentor", "繁櫻迴流儀");
        translations.put("block.sakuramemorial.sakura_calciner", "繁櫻鍛冶儀");
        translations.put("block.sakuramemorial.sakura_germinator", "繁櫻培育儀");
        translations.put("block.sakuramemorial.sakura_disintegrator", "繁櫻解絡儀");
        translations.put("block.sakuramemorial.sakura_phasor", "繁櫻嬗變儀");
        translations.put("block.sakuramemorial.sakura_synthesizer", "繁櫻模造儀");
        translations.put("block.sakuramemorial.sakura_collapsor", "繁櫻坍縮儀");
        translations.put("block.sakuramemorial.sakura_memorial_drive", "繁櫻幻憶驅動器");
        translations.put("block.sakuramemorial.sakura_memorial_pattern_provider", "繁櫻幻憶樣板供應器");
        translations.put("block.sakuramemorial.sakura_memorial_interface", "繁櫻幻憶接口");
        translations.put("block.sakuramemorial.energy_cell_sakura", "繁櫻能量單元");
        translations.put("block.sakuramemorial.energy_cell_glacial", "霜華能量單元");
        translations.put("block.sakuramemorial.energy_cell_astral", "星宇能量單元");
        translations.put("block.sakuramemorial.energy_cell_memorial", "幻憶能量單元");
        translations.put("block.sakuramemorial.energy_cell_miracle", "奇蹟能量單元");
        translations.put("block.sakuramemorial.energy_cell_fathomless", "溟瀚能量單元");
        translations.put("block.sakuramemorial.energy_cell_genesis", "創世能量單元");
        translations.put("config.jade.plugin_sakuramemorial.energy_cell_info", "繁櫻能量單元資訊");
        translations.put("config.jade.plugin_sakuramemorial.structure_protected", "結構保護提示");
        translations.put("tooltip.sakuramemorial.jade.from_structure.sakura_block", "重點文物保護單位，嚴禁盜採。");
        translations.put("tooltip.sakuramemorial.jade.from_structure.astral_block", "失事艦體殘骸，結構崩解不可回收。");
        translations.put("gui.sakuramemorial.energy_cell.stored", "已儲存: %s / %s AE (%s)");
        translations.put("gui.sakuramemorial.jade.gen_rate", "當前發電: %s AE/t");
        translations.put("gui.sakuramemorial.jade.gen_parallel", "並行燃燒份數: %sx");
        translations.put("gui.sakuramemorial.jade.gen_burn", "剩餘燃燒時間: %s ticks");
        translations.put("gui.sakuramemorial.jade.gen_fluid", "燃料流體: %s (%s mB)");
        translations.put("gui.sakuramemorial.jade.gen_coolant", "冷卻液效率: %sx");
        translations.put("gui.sakuramemorial.slot.generator_fuel.title", "固體燃料槽");
        translations.put("gui.sakuramemorial.slot.generator_fuel.desc", "可放入任意固體燃料（煤炭、木炭、烈焰棒等）");
        translations.put("gui.sakuramemorial.slot.generator_fuel.no_bucket", "拒絕桶裝燃料與容器物品，請使用左側流體槽");
        translations.put("tooltip.sakuramemorial.memorial_staff.energy", "AE 能量：%s / %s AE");
        translations.put("tooltip.sakuramemorial.memorial_staff.chain_status", "連鎖採集：%s (上限：%s 格)");
        translations.put("tooltip.sakuramemorial.memorial_staff.desc", "右鍵或潛行右鍵無損採集特殊方塊與絲綢之觸方塊");
        translations.put("tooltip.sakuramemorial.memorial_staff.hint_gui", "右鍵或潛行右鍵空氣：開啟連鎖配置介面");
        translations.put("tooltip.sakuramemorial.dreamwand.mode.none", "無（關閉預覽）");
        translations.put("tooltip.sakuramemorial.dreamwand.mode.astral_convergence_spire", "星界聚能塔");
        translations.put("tooltip.sakuramemorial.dreamwand.mode.permafrost_pantheon", "永凍聖殿");
        translations.put("tooltip.sakuramemorial.dreamwand.mode.somnium_planisphere", "織夢星盤");
        translations.put("tooltip.sakuramemorial.dreamwand.mode.sakura_wonderland", "繁櫻幻夢仙境");
        translations.put("tooltip.sakuramemorial.dreamwand.mode", "當前藍圖：%s");
        translations.put("tooltip.sakuramemorial.dreamwand.preview_pos", "預覽座標：[%s, %s, %s]");
        translations.put("tooltip.sakuramemorial.dreamwand.preview_none", "預覽座標：未鎖定");
        translations.put("tooltip.sakuramemorial.dreamwand.network_online", "ME 網路：已綁定 (%s, %s, %s) — 在線");
        translations.put("tooltip.sakuramemorial.dreamwand.network_offline", "ME 網路：已綁定 (%s, %s, %s) — 離線");
        translations.put("tooltip.sakuramemorial.dreamwand.network_unlinked", "ME 網路：未綁定");
        translations.put("tooltip.sakuramemorial.dreamwand.hint_sneak", "潛行右鍵：綁定無線存取點 / 對控制器搭建或拆除 / 開啟設定介面");
        translations.put("tooltip.sakuramemorial.dreamwand.hint_right_click", "普通右鍵：鎖定預覽(控制器或上方1格) / 解除預覽");
        translations.put("tooltip.sakuramemorial.dreamwand.no_energy", "無需電量 · 不消耗能量");
        translations.put("tooltip.sakuramemorial.dreamwand.tool_mode", "當前模式：%s");
        translations.put("tooltip.sakuramemorial.dreamwand.tool_mode.build", "建築");
        translations.put("tooltip.sakuramemorial.dreamwand.tool_mode.dismantle", "拆除");
        translations.put("gui.sakuramemorial.dreamwand.title", "幻夢法杖設定");
        translations.put("gui.sakuramemorial.dreamwand.mode_label", "操作模式：");
        translations.put("gui.sakuramemorial.dreamwand.blueprint_label", "藍圖選擇：");
        translations.put("gui.sakuramemorial.dreamwand.anim_label", "建造與拆除動畫（20~1200 ticks）：");
        translations.put("gui.sakuramemorial.dreamwand.anim_ticks_label", "動畫時長 (ticks)");
        translations.put("tooltip.sakuramemorial.dreamwand.anim.instant", "瞬間建築");
        translations.put("tooltip.sakuramemorial.dreamwand.anim.minimal", "極簡微光");
        translations.put("tooltip.sakuramemorial.dreamwand.anim.sakura_ring", "落櫻幻陣");
        translations.put("tooltip.sakuramemorial.dreamwand.anim.star_stream", "星軌織夢");
        translations.put("tooltip.sakuramemorial.dreamwand.anim_status_instant", "動畫：瞬間建築");
        translations.put("tooltip.sakuramemorial.dreamwand.anim_status_timed", "動畫：%1$s（%3$s 秒／%2$s ticks）");
        translations.put("gui.sakuramemorial.dreamwand.clear_preview", "清除預覽");
        translations.put("gui.sakuramemorial.dreamwand.preview_locked_short", "錨點: [%s, %s, %s]");
        translations.put("gui.sakuramemorial.dreamwand.dismantle_hint", "拆除模式會保留核心（請用扳手拆除），背包與ME空間不足時自動停止。");
        translations.put("message.sakuramemorial.dreamwand.linked", "幻夢法杖已綁定至無線存取點 [%s, %s, %s]");
        translations.put("message.sakuramemorial.dreamwand.mode_switched", "幻夢法杖藍圖: %s");
        translations.put("message.sakuramemorial.dreamwand.config_saved", "幻夢法杖已切換至 %s 模式 · 藍圖: %s · 動畫: %s");
        translations.put("message.sakuramemorial.dreamwand.preview_locked", "已鎖定 %s 預覽於 [%s, %s, %s]");
        translations.put("message.sakuramemorial.dreamwand.preview_locked_controller", "已自動對齊控制器並鎖定 %s 預覽於 [%s, %s, %s]");
        translations.put("message.sakuramemorial.dreamwand.preview_cleared", "已解除幻夢法杖預覽");
        translations.put("message.sakuramemorial.dreamwand.build_already_running", "該控制器已有正在執行的搭建或拆除任務！");
        translations.put("message.sakuramemorial.dreamwand.build_started", "已開始從底層自動搭建 %s……");
        translations.put("message.sakuramemorial.dreamwand.build_done", "%s 自動搭建完成：已放置 %s 個方塊，跳過 %s 個阻擋方塊。");
        translations.put("message.sakuramemorial.dreamwand.build_unloaded", "已跳過 %s 個位於未載入區塊的方塊。");
        translations.put("message.sakuramemorial.dreamwand.build_missing_header", "缺少以下 %s 種材料：");
        translations.put("message.sakuramemorial.dreamwand.build_missing_line", "  - %s ×%s");
        translations.put("message.sakuramemorial.dreamwand.build_missing_more", "  ……其餘 %s 種材料已省略。");
        translations.put("message.sakuramemorial.dreamwand.dismantle_already_running", "該控制器已有正在執行的搭建或拆除任務！");
        translations.put("message.sakuramemorial.dreamwand.dismantle_started", "已開始安全拆除 %s（保留核心）……");
        translations.put("message.sakuramemorial.dreamwand.dismantle_done", "%s 拆除完成：已拆除 %s 個方塊，跳過 %s 個。");
        translations.put("message.sakuramemorial.dreamwand.dismantle_stopped_full", "%s 在拆除 %s 個方塊後停止：背包與 ME 空間不足！核心已保留。");
        translations.put("message.sakuramemorial.memorial_staff.no_energy", "AE 能量不足（需要 1,000 AE）");
        translations.put("message.sakuramemorial.memorial_staff.harvested_chain", "已連鎖採集 %s 個方塊");
        translations.put("gui.sakuramemorial.memorial_staff.title", "幻憶手杖配置");
        translations.put("gui.sakuramemorial.memorial_staff.chain_toggle", "開啟連鎖採集");
        translations.put("gui.sakuramemorial.memorial_staff.chain_hint", "按住 Ctrl 強制連鎖採集");
        translations.put("gui.sakuramemorial.memorial_staff.chain_limit", "連鎖數量");
        translations.put("gui.sakuramemorial.memorial_staff.chain_limit_label", "單次連鎖上限 (%s - %s)：");
        translations.put("gui.sakuramemorial.memorial_staff.chain_limit_value", "上限: %s 格");
        translations.put("tooltip.sakuramemorial.cryo_saber.quote", "『冰的光芒劃破黑暗、冰的溫度凍結生命、冰的劍刃左右世界』");
        translations.put("tooltip.sakuramemorial.cryo_saber.energy", "AE 能量：%s / %s AE");
        translations.put("tooltip.sakuramemorial.cryo_saber.fluid", "霜華靈液：%s / %s mB");
        translations.put("tooltip.sakuramemorial.cryo_saber.state_full", "狀態：擁有冰魂之力");
        translations.put("tooltip.sakuramemorial.cryo_saber.state_lost", "狀態：失去靈氣");
        translations.put("tooltip.sakuramemorial.cryo_saber.wireless_linked", "無線存取點：已綁定（自動補充 AE 與霜華靈液）");
        translations.put("tooltip.sakuramemorial.cryo_saber.wireless_unlinked", "可放入 AE2 無線存取點綁定，自動補充 AE 與霜華靈液");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_iaijutsu", "居合斬：%s");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_burst", "冰氣爆發：%s");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_icy", "召喚冰兒：%s");
        translations.put("tooltip.sakuramemorial.cryo_saber.icy_ready", "可召喚");
        translations.put("tooltip.sakuramemorial.cryo_saber.icy_active", "已召喚");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_hint_iaijutsu", "(短按右鍵)");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_hint_burst", "(潛行右鍵)");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_hint_icy_summon", "(蓄力右鍵)");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_hint_icy_recall", "(蓄力右鍵收回)");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_icy_lonely", "召喚冰兒：主人…你在哪…冰兒好孤獨…");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_ready", "可釋放");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_cooldown", "%2$s 秒（%1$s ticks）");
        translations.put("tooltip.sakuramemorial.cryo_saber.skill_unavailable", "無法釋放");
        translations.put("tooltip.sakuramemorial.cryo_soul.quote", "『凝極地之心，鑄霜華之魂。』");
        translations.put("tooltip.sakuramemorial.cryo_soul.energy", "AE 能量：%s / %s AE");
        translations.put("tooltip.sakuramemorial.cryo_soul.state_active", "狀態：冰魂共鳴");
        translations.put("tooltip.sakuramemorial.cryo_soul.state_unpowered", "狀態：失去靈氣");
        translations.put("tooltip.sakuramemorial.cryo_soul.icy_totem", "冰兒圖騰：%s");
        translations.put("tooltip.sakuramemorial.cryo_soul.totem_unsummoned", "未召喚");
        translations.put("tooltip.sakuramemorial.cryo_soul.totem_active", "可用");
        translations.put("tooltip.sakuramemorial.cryo_soul.totem_used", "已消耗");
        translations.put("message.sakuramemorial.cryo_saber.no_energy_skill", "AE 能量不足（需要 80,000 AE）");
        translations.put("message.sakuramemorial.cryo_saber.no_fluid_burst", "霜華靈液不足（需要 1,000 mB）");
        translations.put("message.sakuramemorial.cryo_saber.no_energy_icy", "AE 能量不足（需要 > 100,000 AE）");
        translations.put("message.sakuramemorial.cryo_saber.no_fluid_icy", "霜華靈液不足（需要 >= 8,000 mB）");
        translations.put("message.sakuramemorial.cryo_saber.burst_cooldown", "冰氣爆發冷卻中：剩餘 %s 秒");
        translations.put("message.sakuramemorial.cryo_saber.iaijutsu_cooldown", "居合斬冷卻中：剩餘 %s 秒");
        translations.put("message.sakuramemorial.cryo_saber.icy_summoned", "已召喚冰兒");
        translations.put("message.sakuramemorial.cryo_saber.icy_recalled", "已收回冰兒");
        translations.put("message.sakuramemorial.cryo_saber.icy_unloaded", "冰兒位於未載入區塊，無法收回…");
        translations.put("message.sakuramemorial.icy.retreated_to_saber", "冰兒撐不住啦，先縮回霜華光劍裡緩一緩！");
        translations.put("entity.sakuramemorial.icy", "冰兒");
        translations.put("entity.sakuramemorial.icy_bolt", "冰氣彈");
        translations.put("tooltip.sakuramemorial.aurora_bow.quote", "『稜光裂穹、晶矢如雨，極晝之輝照徹長空』");
        translations.put("tooltip.sakuramemorial.aurora_bow.energy", "AE 能量：%s / %s AE");
        translations.put("tooltip.sakuramemorial.aurora_bow.state_powered", "狀態：稜光充盈");
        translations.put("tooltip.sakuramemorial.aurora_bow.state_offline", "狀態：能量耗盡");
        translations.put("tooltip.sakuramemorial.aurora_bow.skill_explosive", "爆炸箭：%s");
        translations.put("tooltip.sakuramemorial.aurora_bow.skill_rebound", "反衝箭：%s");
        translations.put("tooltip.sakuramemorial.aurora_bow.skill_sky", "天箭：%s");
        translations.put("tooltip.sakuramemorial.aurora_bow.skill_hint_explosive", "(短按右鍵)");
        translations.put("tooltip.sakuramemorial.aurora_bow.skill_hint_rebound", "(潛行右鍵)");
        translations.put("tooltip.sakuramemorial.aurora_bow.skill_hint_sky", "(蓄力右鍵)");
        translations.put("message.sakuramemorial.aurora_bow.no_energy_normal", "AE 能量不足（需要 %s AE）");
        translations.put("message.sakuramemorial.aurora_bow.no_energy_explosive", "AE 能量不足（需要 16,000 AE）");
        translations.put("message.sakuramemorial.aurora_bow.no_energy_rebound", "AE 能量不足（需要 16,000 AE）");
        translations.put("message.sakuramemorial.aurora_bow.no_energy_sky", "AE 能量不足（至少需要 10,000 AE）");
        translations.put("message.sakuramemorial.aurora_bow.explosive_cooldown", "爆炸箭冷卻中：剩餘 %s 秒");
        translations.put("message.sakuramemorial.aurora_bow.rebound_cooldown", "反衝箭冷卻中：剩餘 %s 秒");
        translations.put("message.sakuramemorial.aurora_bow.sky_cooldown", "天箭冷卻中：剩餘 %s 秒");
        translations.put("entity.sakuramemorial.crystal_arrow", "水晶矢");
        translations.put("entity.sakuramemorial.explosive_arrow", "爆炸箭");
        translations.put("entity.sakuramemorial.rebound_arrow", "反衝箭");
        translations.put("entity.sakuramemorial.sky_arrow", "天箭");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.energy", "AE 能量：%s / %s AE");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.unpowered", "能量不足，僅有扳手功能可用");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.mining_speed", "挖掘速度：%s");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.enchant_mode_silk_touch", "模式：絲綢之觸");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.enchant_mode_fortune", "模式：幸運 %s");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.auto_smelt", "自動熔煉：%s");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.chain_status", "連鎖挖掘：%s（%s，上限：%s）");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.mode.pickaxe", "[鎬]");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.mode.axe", "[斧]");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.mode.shovel", "[鏟]");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.mode.hoe", "[鋤]");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.mode.shears", "[剪]");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.mode.brush", "[刷]");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.mode.wrench", "[扳手]");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.mode.flint_and_steel", "[打火石]");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.wireless_linked", "無線存取點：已綁定（自動補充 AE）");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.wireless_unlinked", "可放入 AE2 無線存取點綁定，自動補充 AE 能量");
        translations.put("tooltip.sakuramemorial.cosmilite_omni_tool.hint_gui", "潛行右鍵空氣開啟子工具與挖掘速度配置介面");
        translations.put("message.sakuramemorial.cosmilite_omni_tool.no_energy_blink", "AE 能量不足（需要 50,000 AE）");
        translations.put("message.sakuramemorial.cosmilite_omni_tool.mined_chain", "已連鎖挖掘 %s 個方塊");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.title", "寰宇全能工具配置");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.subtools_label", "子工具開關：");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.toggle.pickaxe", "鎬");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.toggle.axe", "斧");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.toggle.shovel", "鏟");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.toggle.hoe", "鋤");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.toggle.shears", "剪刀");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.toggle.brush", "刷子");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.toggle.wrench", "扳手");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.toggle.flint_and_steel", "打火石");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.priority_hint", "優先順序：刷子 > 剪刀 > 斧 > 鏟 > 鋤 > 扳手 > 打火石");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.enchant_mode_label", "內建挖掘模式（互斥）：");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.silk_touch_on", "絲綢之觸：開");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.silk_touch_off", "絲綢之觸：關");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.fortune_off", "幸運：關");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.fortune_level", "幸運：%s");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.toggle.auto_smelt", "自動熔煉（×4 能耗）");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.speed", "挖掘速度");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.speed_label", "挖掘速度 (%s - %s)：");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.speed_value", "速度: %s");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.chain_section_label", "連鎖挖掘：");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.chain_toggle", "開啟連鎖挖掘");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.chain_shape_button", "形狀：%s");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.chain_limit", "連鎖上限");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.chain_limit_label", "連鎖數量上限 (%s - %s)：");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.chain_limit_value", "上限: %s 格");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.chain_ctrl_hint", "按住 Ctrl 強制連鎖挖掘");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.shape.shapeless", "無形狀");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.shape.tunnel_1x2", "標準礦道 (1×2)");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.shape.tunnel_3x3", "大型隧道 (3×3)");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.shape.staircase_up", "向上階梯 (1×3)");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.shape.staircase_down", "向下階梯 (1×3)");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.shape.horizontal_plane", "水平面 (同 Y 矩形)");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.shape.vertical_plane", "垂直面 (矩形牆面)");
        translations.put("gui.sakuramemorial.cosmilite_omni_tool.shape.cube_9x9x9", "立方體 (9×9×9)");
        translations.put("hud.sakuramemorial.cosmilite_omni_tool.chain_active", "連鎖: %s | 選區 %s / %s 格");
        translations.put("hud.sakuramemorial.cosmilite_omni_tool.chain_active_ctrl", "連鎖 [Ctrl]: %s | 選區 %s / %s 格");
        translations.put("hud.sakuramemorial.cosmilite_omni_tool.chain_idle", "連鎖: %s | 上限 %s 格");
        translations.put("hud.sakuramemorial.cosmilite_omni_tool.chain_idle_ctrl", "連鎖 [Ctrl]: %s | 上限 %s 格");
        translations.put("tooltip.sakuramemorial.memorial_riuri_armor.energy", "AE 能量：%s / %s AE");
        translations.put("tooltip.sakuramemorial.memorial_riuri_armor.unpowered", "未充能：附魔與套裝效果已失效");
        translations.put("message.sakuramemorial.memorial_riuri_armor.shield_absorbed", "幻憶護盾抵消了 %s 點傷害 (-%s AE)");
        translations.put("tooltip.sakuramemorial.memorial_riuri_armor.dreams_blessing", "夢想庇祐：");
        translations.put("tooltip.sakuramemorial.memorial_riuri_armor.status_active", "已啟用");
        translations.put("tooltip.sakuramemorial.memorial_riuri_armor.status_inactive", "未啟用");
        translations.put("tooltip.sakuramemorial.memorial_riuri_armor.phantom_of_the_past", "往昔幻影：");
        translations.put("tooltip.sakuramemorial.memorial_riuri_armor.phantom_ready", "可用");
        translations.put("tooltip.sakuramemorial.memorial_riuri_armor.phantom_cooldown", "%2$s 秒（%1$s ticks）");
        translations.put("gui.sakuramemorial.slot.function.title", "功能槽");
        translations.put("gui.sakuramemorial.slot.function.accepts", "可放入的模塊 / 模具:");
        translations.put("gui.sakuramemorial.slot.function.molds", "各類成型 / 打包 / 拆解模具");
        translations.put("gui.sakuramemorial.slot.function.presses", "壓印模板（AE2 與繁櫻幻憶）");
        translations.put("gui.sakuramemorial.slot.function.world_triggers", "裝滿的流體桶 / 微型 TNT");
        translations.put("gui.sakuramemorial.slot.function.more", "……以及其餘 %s 種模塊");
        translations.put("gui.sakuramemorial.slot.tool.title", "工具槽");
        translations.put("gui.sakuramemorial.slot.tool.desc", "可放入任意原版或模組工具（鎬、斧、鍬、鋤、剪刀、AIOT/Paxel、Mekanism 工具等）");
        translations.put("gui.sakuramemorial.slot.tool.no_cost", "不消耗工具耐久，也不消耗工具本身電量（FE / J / AE）");
        translations.put("gui.sakuramemorial.starbreaker.status.need_ae_output_card", "缺失條件：需安裝 AE 輸出卡");
        translations.put("gui.sakuramemorial.starbreaker.status.need_me_network", "缺失條件：需接入在線的 ME 網路");
        translations.put("gui.sakuramemorial.starbreaker.status.need_silk_touch", "缺失條件：產出漂浮物質需要帶絲綢之觸的破壞面板");
        translations.put("gui.sakuramemorial.starbreaker.status.plane_condition_unmet", "缺失條件：請檢查群系、Y 軸高度（粉塵需最頂層）或合法輸入（也可在輸入區放入已讀取的群系卡／高度卡／維度卡）");
        translations.put("gui.sakuramemorial.starbreaker.status.need_lightning_input", "缺失條件：需輸入帶電雪球、避雷針或雷暴凝核");
        translations.put("gui.sakuramemorial.starbreaker.status.need_hole_catalyst", "缺失條件：需在輸入區放入黑洞或白洞（不消耗）");
        translations.put("gui.sakuramemorial.starbreaker.status.need_graviton_junk", "缺失條件：需放入任意垃圾物品以轉化為引力子／反引力子");
        translations.put("gui.sakuramemorial.starbreaker.status.need_night_or_signal_realm", "缺失條件：僅限露天夜晚、離訊之境（星訊界），或放入已讀取對應維度的維度卡");
        translations.put("gui.sakuramemorial.starbreaker.status.need_data_extractor_input", "缺失條件：請在輸入格放入盔甲架或生怪蛋");
        translations.put("gui.sakuramemorial.starbreaker.status.need_data_sanctum_junk", "缺失條件：請在輸入格放入任意垃圾物品");
        translations.put("gui.sakuramemorial.starbreaker.status.me_storage_full", "已暫停：ME 網路無法接收產出");
        translations.put("gui.sakuramemorial.starbreaker.status.output_full", "已暫停：輸出格已滿（無法返還容器）");
        translations.put("gui.sakuramemorial.slot.ae_output.title", "AE 輸出卡槽");
        translations.put("gui.sakuramemorial.slot.upgrade.title", "升級卡槽");
        translations.put("gui.sakuramemorial.slot.upgrade.accepts", "支援的升級卡:");
        translations.put("gui.sakuramemorial.slot.upgrade.entry", "• %s（上限: %s 張）");
        translations.put("gui.sakuramemorial.slot.upgrade.cat.acceleration", "加速卡系列");
        translations.put("gui.sakuramemorial.slot.upgrade.cat.parallel", "並行卡系列");
        translations.put("gui.sakuramemorial.slot.upgrade.cat.energy", "能量卡系列");
        translations.put("gui.sakuramemorial.slot.upgrade.cat.capacity", "容量卡系列");
        translations.put("tooltip.sakuramemorial.upgrade.supported_machines", "可放入機器：");
        translations.put("tooltip.sakuramemorial.upgrade.supported_machines_collapsed", "可放入 %s 台繁櫻機器（按住 Shift 查看全部）");
        translations.put("tooltip.sakuramemorial.module.compatible_machines", "適配機器：%s");
        translations.put("tooltip.sakuramemorial.fusion_module.energy_overdrive", "繁櫻構築儀裝有至少 1 張創世級能量卡時：電量上限提升至 %s AE");
        translations.put("gui.sakuramemorial.chemical_input", "化學品輸入槽");
        translations.put("gui.sakuramemorial.chemical_fuel_tank", "化學燃料槽");
        translations.put("gui.sakuramemorial.chemical_output", "化學品輸出槽");
        translations.put("gui.sakuramemorial.priority", "優先權");
        translations.put("gui.sakuramemorial.export_input_ae", "將輸入欄輸出至 AE 網路");
        translations.put("gui.sakuramemorial.export_output_ae", "將輸出欄輸出至 AE 網路");
        translations.put("gui.sakuramemorial.ae_export_priority.ae_first", "匯出優先: 優先輸出至 ME 網路");
        translations.put("gui.sakuramemorial.ae_export_priority.io_first", "匯出優先: 優先尊重機器側面 IO");
        translations.put("gui.sakuramemorial.ae_export_priority.hint", "點擊切換匯出優先權");
        translations.put("gui.sakuramemorial.clear_tank", "清空槽位");
        translations.put("gui.sakuramemorial.clear_tank.confirm", "再次點擊以確認清空");
        translations.put("gui.sakuramemorial.clear_tank.shift_hint", "Shift + 左鍵極速清空");
        translations.put("gui.sakuramemorial.redstone.title", "紅石模式: %s");
        translations.put("gui.sakuramemorial.redstone.hint", "左鍵/右鍵循環切換");
        translations.put("gui.sakuramemorial.redstone.ignore", "忽略");
        translations.put("gui.sakuramemorial.redstone.high", "有訊號時啟用");
        translations.put("gui.sakuramemorial.redstone.low", "無訊號時啟用");
        translations.put("gui.sakuramemorial.redstone.pulse", "脈衝啟用");
        translations.put("gui.sakuramemorial.whitelist.title", "配方白名單（16 格）");
        translations.put("gui.sakuramemorial.whitelist.active", "已啟用（已屏蔽預設匹配）");
        translations.put("gui.sakuramemorial.whitelist.inactive", "未配置（使用全局預排序預設匹配）");
        translations.put("gui.sakuramemorial.whitelist.empty_slot", "空白名單槽位");
        translations.put("gui.sakuramemorial.whitelist.slot_hint", "左鍵設定/替換 | 右鍵清空 | 支援 JEI 拖曳");
        translations.put("gui.sakuramemorial.whitelist.match_components.on", "匹配組件");
        translations.put("gui.sakuramemorial.whitelist.match_components.off", "忽略組件");
        translations.put("gui.sakuramemorial.whitelist.match_components.desc_on", "白名單中帶自訂組件的物品將嚴格比對組件資料。");
        translations.put("gui.sakuramemorial.whitelist.match_components.desc_off", "普通物品僅比對物品 ID，忽略耐久、電量、改名等附加資料。");
        translations.put("gui.sakuramemorial.whitelist.match_components.forced_hint", "本質靠組件區分的物品（模塊、藥水、奇點、刷怪籠等）始終嚴格比對組件。");
        translations.put("gui.sakuramemorial.auto_balance.on", "自動均分: 開啟");
        translations.put("gui.sakuramemorial.auto_balance.off", "自動均分: 關閉");
        translations.put("tooltip.sakuramemorial.common.on", "開啟");
        translations.put("tooltip.sakuramemorial.common.off", "關閉");
        translations.put("tooltip.sakuramemorial.machine.saved_config", "已保存配置");
        translations.put("tooltip.sakuramemorial.sakura_generator", "被動提供 100 AE/tick，也可以燃燒固體或流體燃料的發電機。");
        translations.put("tooltip.sakuramemorial.sakura_galvanizer", "能同時為所有格子內支援 FE 與 AE 能量的物品與工具充能。");
        translations.put("tooltip.sakuramemorial.sakura_forger", "用於製造各類繁櫻機器的功能模塊。");
        translations.put("tooltip.sakuramemorial.sakura_vacuum_station", "從桶、儲罐等容器中抽離流體與化學品至內部儲槽。");
        translations.put("tooltip.sakuramemorial.sakura_bottling_station", "將內部流體或化學品高速灌裝至空桶與各類容器中。");
        translations.put("tooltip.sakuramemorial.sakura_mixer", "消耗水與釀造材料，全自動批次釀造各類藥水。");
        translations.put("tooltip.sakuramemorial.sakura_tideveil", "消耗水自動模擬釣魚，放入附魔釣竿可繼承海之眷顧與餌釣。");
        translations.put("tooltip.sakuramemorial.sakura_harmonizer", "將同標籤或同礦物詞典的物品統一轉換為指定版本。");
        translations.put("tooltip.sakuramemorial.sakura_emporium", "裝入職業模塊即可全自動批次執行村民交易配方。");
        translations.put("tooltip.sakuramemorial.sakura_starbreaker", "使用內置工具自動破壞輸入方塊，支援幸運與絲綢之觸附魔。");
        translations.put("tooltip.sakuramemorial.sakura_polymerizer", "用於製造合金或合成處理器。");
        translations.put("tooltip.sakuramemorial.sakura_refluentor", "用於處理所有充能類配方和各模組的世界交互配方。");
        translations.put("tooltip.sakuramemorial.sakura_calciner", "裝入對應模塊即可高速執行熔煉、高爐、煙燻與營火烹飪等燒煉類配方。");
        translations.put("tooltip.sakuramemorial.sakura_germinator", "用於量產各類樹木、農作物或珊瑚等植物，以及水晶相關的物品。");
        translations.put("tooltip.sakuramemorial.sakura_disintegrator", "高速粉碎物品或拆解模塊，高效提取粉末與副產物。");
        translations.put("tooltip.sakuramemorial.sakura_phasor", "用於處理三態或形態轉換配方，並支援部分通用機械的配方。");
        translations.put("tooltip.sakuramemorial.sakura_synthesizer", "用於處理所有需要壓印模板或模具的配方。");
        translations.put("tooltip.sakuramemorial.sakura_collapsor", "將大量多餘物品與流體坍縮壓縮為物質球、奇點。");
        translations.put("tooltip.sakuramemorial.sakura_dreamweaver", "用於處理包含 AE 鍵或多流體/化學品輸入輸出的配方。");
        translations.put("tooltip.sakuramemorial.sakura_fabricator", "搭載 9x9 超大輸入陣列，支援龍之研究聚合合成、無盡貪婪或合成拓展等需要極端多材料輸入的配方。");
        translations.put("tooltip.sakuramemorial.sakura_memorial_drive", "擁有 40 格大空間的 ME 驅動器。");
        translations.put("tooltip.sakuramemorial.sakura_memorial_pattern_provider", "擁有 54 槽與整批原子發配的樣板供應器，原生相容繁櫻幻憶機器與自訂 AE 鍵。");
        translations.put("tooltip.sakuramemorial.sakura_memorial_interface", "擁有 36 組（9×4）設定／快取槽的通用接口，支援物品、流體、化學品、繁櫻幻憶鍵與 CPU 優先回流。");
        translations.put("gui.sakuramemorial.pattern_provider.blocking_on", "阻擋模式：開啟（跳過非空目標）");
        translations.put("gui.sakuramemorial.pattern_provider.blocking_off", "阻擋模式：關閉");
        translations.put("gui.sakuramemorial.pattern_provider.lock_none", "鎖定模式：關閉");
        translations.put("gui.sakuramemorial.pattern_provider.lock_until_returned", "鎖定模式：等待產物返回");
        translations.put("gui.sakuramemorial.pattern_provider.lock_until_redstone_high", "鎖定模式：等待紅石高電平");
        translations.put("gui.sakuramemorial.pattern_provider.lock_until_redstone_low", "鎖定模式：等待紅石低電平");
        translations.put("gui.sakuramemorial.pattern_provider.dir_facing", "發配方向：僅朝向面");
        translations.put("gui.sakuramemorial.pattern_provider.dir_all", "發配方向：全方向（優先朝向面）");
        translations.put("gui.sakuramemorial.pattern_provider.terminal_visible", "樣板訪問終端：顯示");
        translations.put("gui.sakuramemorial.pattern_provider.terminal_hidden", "樣板訪問終端：隱藏");
        translations.put("gui.sakuramemorial.pattern_provider.unlock", "點擊解除目前鎖定");
        translations.put("gui.sakuramemorial.encoding.upload_wonderland", "上傳樣板至繁櫻幻夢仙境");
        translations.put("gui.sakuramemorial.encoding.upload_wonderland_no_unit", "繁櫻幻夢仙境未安裝上傳單元");
        translations.put("gui.sakuramemorial.encoding.upload_pantheon", "上傳樣板至永凍聖殿");
        translations.put("gui.sakuramemorial.encoding.upload_pantheon_no_unit", "永凍聖殿未安裝上傳單元");
        translations.put("message.sakuramemorial.upload.empty", "樣板輸出槽中沒有已編碼的樣板。");
        translations.put("message.sakuramemorial.upload.wonderland_success", "已將樣板上傳至繁櫻幻夢仙境。");
        translations.put("message.sakuramemorial.upload.wonderland_duplicate", "已跳過上傳：繁櫻幻夢仙境內已存在完全相同的樣板。");
        translations.put("message.sakuramemorial.upload.wonderland_invalid", "上傳失敗：不是繁櫻幻夢仙境接受的分子裝配樣板。");
        translations.put("message.sakuramemorial.upload.wonderland_full", "上傳失敗：繁櫻幻夢仙境所有樣板單元均已滿。");
        translations.put("message.sakuramemorial.upload.wonderland_no_unit", "上傳失敗：繁櫻幻夢仙境未安裝上傳單元。");
        translations.put("message.sakuramemorial.upload.wonderland_offline", "上傳失敗：目前網路未找到已成型並在線的繁櫻幻夢仙境。");
        translations.put("message.sakuramemorial.upload.pantheon_success", "已將樣板上傳至永凍聖殿。");
        translations.put("message.sakuramemorial.upload.pantheon_duplicate", "已跳過上傳：永凍聖殿內已存在完全相同的樣板。");
        translations.put("message.sakuramemorial.upload.pantheon_invalid", "上傳失敗：不是永凍聖殿接受的處理樣板。");
        translations.put("message.sakuramemorial.upload.pantheon_missing_module", "上傳失敗：永凍聖殿缺少此樣板所需的模塊。");
        translations.put("message.sakuramemorial.upload.pantheon_missing_catalyst", "上傳失敗：永凍聖殿缺少此樣板所需的催化劑。");
        translations.put("message.sakuramemorial.upload.pantheon_auto_module", "已自動從 ME 網路補入所需模塊：%s");
        translations.put("message.sakuramemorial.upload.pantheon_auto_catalyst", "已自動從 ME 網路補入所需催化劑：%s");
        translations.put("message.sakuramemorial.upload.pantheon_missing_module_detail", "缺少模塊：%s");
        translations.put("message.sakuramemorial.upload.pantheon_missing_module_any", "缺少模塊（需要其中之一）：%s");
        translations.put("message.sakuramemorial.upload.pantheon_missing_catalyst_detail", "缺少催化劑：%s");
        translations.put("message.sakuramemorial.upload.pantheon_missing_catalyst_any", "缺少催化劑（需要其中之一）：%s");
        translations.put("message.sakuramemorial.upload.pantheon_open_craft", "偵測到可合成前置物品 %s，已開啟下單介面（合成完成後將自動補入聖殿）。");
        translations.put("message.sakuramemorial.upload.pantheon_auto_module_pos", "自動補入模塊：%s（%s｜本單元餘 %s／總餘 %s）");
        translations.put("message.sakuramemorial.upload.pantheon_auto_catalyst_pos", "自動補入催化劑：%s（%s｜本單元餘 %s／總餘 %s）");
        translations.put("message.sakuramemorial.upload.pos_slots", "座標 (%s)｜本單元餘 %s／總餘 %s");
        translations.put("message.sakuramemorial.upload.quantum_full", "所有憶海秘閣量子合成單元均已滿。");
        translations.put("message.sakuramemorial.upload.quantum_invalid", "不是可放入分子裝配室的合法樣板（僅接受合成／切石／鍛造樣板）。");
        translations.put("message.sakuramemorial.upload.quantum_duplicate", "憶海秘閣量子合成單元內已存在完全相同的樣板。");
        translations.put("message.sakuramemorial.upload.no_blank_pattern", "終端與 ME 網路中均沒有空白樣板。");
        translations.put("message.sakuramemorial.upload.toast.success_wonderland", "[繁櫻幻憶] 已上傳樣板至 繁櫻幻夢仙境");
        translations.put("message.sakuramemorial.upload.toast.success_pantheon", "[繁櫻幻憶] 已上傳樣板至 永凍聖殿");
        translations.put("message.sakuramemorial.upload.toast.success_quantum", "[繁櫻幻憶] 已上傳樣板至 憶海秘閣・量子合成單元");
        translations.put("message.sakuramemorial.upload.toast.pantheon_post_craft", "[繁櫻幻憶] 永凍聖殿 已自動補入前置");
        translations.put("message.sakuramemorial.upload.toast.fail_wonderland", "[繁櫻幻憶] 上傳至 繁櫻幻夢仙境 失敗");
        translations.put("message.sakuramemorial.upload.toast.fail_pantheon", "[繁櫻幻憶] 上傳至 永凍聖殿 失敗");
        translations.put("message.sakuramemorial.upload.toast.fail_quantum", "[繁櫻幻憶] 上傳至 憶海秘閣・量子合成單元 失敗");
        translations.put("message.sakuramemorial.upload.chat.success_pantheon", "[繁櫻幻憶] 已上傳樣板至 永凍聖殿 (%s)｜本單元餘 %s／總餘 %s");
        translations.put("message.sakuramemorial.upload.chat.pantheon_post_craft_module", "[繁櫻幻憶] 永凍聖殿 已自動補入模塊：%s（%s｜本單元餘 %s／總餘 %s）");
        translations.put("message.sakuramemorial.upload.chat.pantheon_post_craft_catalyst", "[繁櫻幻憶] 永凍聖殿 已自動補入催化劑：%s（%s｜本單元餘 %s／總餘 %s）");
        translations.put("message.sakuramemorial.upload.chat.fail_prefix", "%s：%s");
        translations.put("message.sakuramemorial.upload.pantheon_full", "上傳失敗：永凍聖殿所有樣板單元均已滿。");
        translations.put("message.sakuramemorial.upload.pantheon_no_unit", "上傳失敗：永凍聖殿未安裝上傳單元。");
        translations.put("message.sakuramemorial.upload.pantheon_offline", "上傳失敗：目前網路未找到已成型並在線的永凍聖殿。");
        translations.put("gui.sakuramemorial.interface.config", "設定過濾");
        translations.put("gui.sakuramemorial.interface.storage", "內部快取");
        translations.put("gui.sakuramemorial.interface.config_hint", "中鍵或齒輪設定數量｜滾輪微調（Shift=64，Ctrl=1000）｜右鍵清空");
        translations.put("gui.sakuramemorial.interface.config_empty_hint", "手持物品點擊（右鍵容器設流體）或從 JEI 拖入");
        translations.put("gui.sakuramemorial.interface.set_amount", "設定目標數量");
        translations.put("gui.sakuramemorial.interface.target_amount", "目標: %s");
        translations.put("gui.sakuramemorial.interface.stored_amount", "快取：%s");
        translations.put("gui.sakuramemorial.interface.clear", "清空");
        translations.put("gui.sakuramemorial.interface.cancel", "取消");
        translations.put("gui.sakuramemorial.interface.confirm", "確定");
        translations.put("gui.sakuramemorial.interface.cpu_priority_on", "CPU 優先回流：開啟");
        translations.put("gui.sakuramemorial.interface.cpu_priority_off", "CPU 優先回流：關閉");
        translations.put("gui.sakuramemorial.interface.auto_return_on", "多餘自動回存：開啟");
        translations.put("gui.sakuramemorial.interface.auto_return_off", "多餘自動回存：關閉");
        translations.put("gui.sakuramemorial.planisphere.confirm.bookmarked", "已加入 JEI 書籤");
        translations.put("gui.sakuramemorial.planisphere.confirm.bookmark_failed", "無法加入 JEI 書籤");
        translations.put("tooltip.sakuramemorial.machine.whitelist_count", "白名單：%s/%s");
        translations.put("tooltip.sakuramemorial.machine.hold_shift", "按住 [Shift] 查看詳情");
        translations.put("tooltip.sakuramemorial.machine.io_summary", "IO 配置：%s 面 | 自動輸入：%s | 自動輸出：%s");
        translations.put("tooltip.sakuramemorial.machine.stored_items", "內部物品：");
        translations.put("tooltip.sakuramemorial.machine.stored_fluids", "內部流體：");
        translations.put("tooltip.sakuramemorial.machine.more_entries", "  ……以及其他 %s 項");
        translations.put("gui.sakuramemorial.memory_card.title", "繁櫻幻憶卡配置");
        translations.put("gui.sakuramemorial.memory_card.section_sync", "選擇同步項目：");
        translations.put("gui.sakuramemorial.memory_card.sync_io", "IO 配置");
        translations.put("gui.sakuramemorial.memory_card.sync_whitelist", "白名單");
        translations.put("gui.sakuramemorial.memory_card.sync_redstone", "紅石模式");
        translations.put("gui.sakuramemorial.memory_card.sync_auto_balance", "自動均分");
        translations.put("gui.sakuramemorial.memory_card.sync_upgrades", "升級卡槽");
        translations.put("gui.sakuramemorial.memory_card.sync_module", "模塊槽");
        translations.put("gui.sakuramemorial.memory_card.paste_mode_exact", "貼上模式：精準（僅同種機器）");
        translations.put("gui.sakuramemorial.memory_card.paste_mode_fuzzy", "貼上模式：模糊（本模組任意機器）");
        translations.put("gui.sakuramemorial.memory_card.chain_toggle", "開啟連鎖貼上");
        translations.put("gui.sakuramemorial.memory_card.chain_hint", "按住 Ctrl 強制連鎖貼上");
        translations.put("gui.sakuramemorial.memory_card.chain_limit", "連鎖上限");
        translations.put("gui.sakuramemorial.memory_card.chain_limit_label", "單次連鎖上限 (%s - %s)：");
        translations.put("gui.sakuramemorial.memory_card.chain_limit_value", "上限: %s 台");
        translations.put("tooltip.sakuramemorial.memory_card.stored", "已保存配置：%s");
        translations.put("tooltip.sakuramemorial.memory_card.empty", "尚未保存機器配置");
        translations.put("tooltip.sakuramemorial.memory_card.wireless_linked", "已連結無線存取點：[%s, %s, %s] (%s)");
        translations.put("tooltip.sakuramemorial.memory_card.wireless_unlinked", "無線網路：未連結");
        translations.put("tooltip.sakuramemorial.memory_card.sync_items", "同步項：%s");
        translations.put("tooltip.sakuramemorial.memory_card.paste_mode", "貼上模式：%s");
        translations.put("tooltip.sakuramemorial.memory_card.paste_mode.exact", "精準");
        translations.put("tooltip.sakuramemorial.memory_card.paste_mode.fuzzy", "模糊");
        translations.put("tooltip.sakuramemorial.memory_card.chain_status", "連鎖貼上：%s (上限：%s 台)");
        translations.put("tooltip.sakuramemorial.memory_card.hint_gui", "Shift + 右鍵空氣：開啟配置介面");
        translations.put("tooltip.sakuramemorial.memory_card.hint_use", "Shift+右鍵保存 | 右鍵貼上 | Ctrl+右鍵連鎖");
        translations.put("message.sakuramemorial.memory_card.saved", "已保存 %s 的配置");
        translations.put("message.sakuramemorial.memory_card.no_config", "繁櫻幻憶卡尚未保存配置");
        translations.put("message.sakuramemorial.memory_card.no_sync_option", "未勾選任何同步項目");
        translations.put("message.sakuramemorial.memory_card.machine_mismatch", "機器類型不符（精準模式僅允許貼上至 %s）");
        translations.put("message.sakuramemorial.memory_card.applied_single", "已將配置套用至 1 台機器");
        translations.put("message.sakuramemorial.memory_card.applied_chain", "連鎖貼上完成：已配置 %s 台機器");
        translations.put("message.sakuramemorial.memory_card.applied_single_missing", "已套用配置至 1 台機器（缺少 %s 件物品未裝入）");
        translations.put("message.sakuramemorial.memory_card.applied_chain_missing", "連鎖貼上完成：已配置 %s 台機器（缺少 %s 件物品未裝入）");
        translations.put("gui.sakuramemorial.exact_count", "精確數量: %s");
        translations.put("gui.sakuramemorial.not_consumed", "不消耗");
        translations.put("jei.sakuramemorial.collapsor.any_item", "任意垃圾物品（排除物質球／奇點／工具／盔甲／容器／元件／珍貴物品，可在設定中調整）");
        translations.put("jei.sakuramemorial.collapsor.any_fluid", "任意液體");
        translations.put("gui.sakuramemorial.show_recipes", "顯示配方");
        translations.put("gui.sakuramemorial.jade.module", "功能模塊: %s");
        translations.put("gui.sakuramemorial.jade.none", "無");
        translations.put("gui.sakuramemorial.jade.progress", "進度: %s");
        translations.put("gui.sakuramemorial.jade.recipe_label", "當前配方: ");
        translations.put("gui.sakuramemorial.jade.recipe_text", "當前配方: %s");
        translations.put("gui.sakuramemorial.jade.remaining_time", "剩餘時間: %s");
        translations.put("gui.sakuramemorial.jade.overclock_1t", "⚡ 超頻 · 1t");
        translations.put("gui.sakuramemorial.jade.whitelist", "白名單已啟用: %s/%s");
        translations.put("gui.sakuramemorial.jade.whitelist_match_components", "(匹配組件)");
        translations.put("gui.sakuramemorial.jade.whitelist_ignore_components", "(忽略組件)");
        translations.put("gui.sakuramemorial.output_chance", "產出機率: %s");
        translations.put("gui.sakuramemorial.slot.dreamweaver_multiplication.title", "倍增卡槽");
        translations.put("gui.sakuramemorial.slot.dreamweaver_multiplication.desc", "可放入: 倍增卡（數據能源學）");
        translations.put("gui.sakuramemorial.slot.dreamweaver_lightning.title", "閃電坍縮矩陣槽");
        translations.put("gui.sakuramemorial.slot.dreamweaver_lightning.desc", "可放入: 閃電坍縮矩陣（AE2LT）");
        translations.put("gui.sakuramemorial.jade.drive_slots", "存儲元件: %s / %s");
        translations.put("config.jade.plugin_sakuramemorial.machine_info", "繁櫻機器資訊");
        translations.put("config.jade.plugin_sakuramemorial.drive_info", "繁櫻驅動器資訊");
        translations.put("config.jade.plugin_sakuramemorial.pattern_provider_info", "繁櫻幻憶樣板供應器資訊");
        translations.put("config.jade.plugin_sakuramemorial.interface_info", "繁櫻幻憶接口資訊");
        translations.put("gui.sakuramemorial.energy", "AE 能量: %s / %s AE");
        translations.put("gui.sakuramemorial.grid_online", "ME 網路: 在線");
        translations.put("gui.sakuramemorial.big_amount.digits", "%s 位數");
        translations.put("gui.sakuramemorial.grid_offline", "ME 網路: 離線");
        translations.put("gui.sakuramemorial.fluid_input", "流體輸入槽");
        translations.put("gui.sakuramemorial.fluid_output", "流體輸出槽");
        translations.put("gui.sakuramemorial.fluid_fuel", "燃料流體槽");
        translations.put("gui.sakuramemorial.fluid_coolant", "冷卻液槽");
        translations.put("gui.sakuramemorial.fluid_coolant_hint", "水: 1.5× | 霜華靈液: 16×");
        translations.put("gui.sakuramemorial.fluid_coolant_mult", "發電效率倍率: %s×");
        translations.put("gui.sakuramemorial.fluid_empty", "空 (0 / %s mB)");
        translations.put("gui.sakuramemorial.current_mode", "模式: %s");
        translations.put("gui.sakuramemorial.jei.any_mode", "任意模式");
        translations.put("gui.sakuramemorial.mode.solid_to_fluid", "固 -> 液（熔融）");
        translations.put("gui.sakuramemorial.mode.fluid_to_solid", "液 -> 固（凝固）");
        translations.put("gui.sakuramemorial.mode.vaporization", "液 -> 氣（蒸發）");
        translations.put("gui.sakuramemorial.mode.condensation", "氣 -> 液（冷凝）");
        translations.put("gui.sakuramemorial.mode.sublimation", "固 -> 氣（昇華）");
        translations.put("gui.sakuramemorial.mode.deposition", "氣 -> 固（凝華）");
        translations.put("gui.sakuramemorial.mode.smelting", "熔爐燒煉");
        translations.put("gui.sakuramemorial.mode.blasting", "高爐冶煉");
        translations.put("gui.sakuramemorial.mode.smoking", "煙熏烹調");
        translations.put("gui.sakuramemorial.mode.campfire", "營火烹飪");
        translations.put("gui.sakuramemorial.mode.crystal_growth", "水晶培育");
        translations.put("gui.sakuramemorial.mode.plant_growth", "植物種植");
        translations.put("gui.sakuramemorial.mode.condense", "坍縮聚合");
        translations.put("gui.sakuramemorial.mode.inscribe", "模造壓印");
        translations.put("gui.sakuramemorial.mode.crushing", "粉碎");
        translations.put("gui.sakuramemorial.mode.decompose", "分解");
        translations.put("gui.sakuramemorial.mode.polymerize", "匯鑄合金");
        translations.put("gui.sakuramemorial.mode.ae_charger", "AE 充能");
        translations.put("gui.sakuramemorial.mode.powah_energizing", "Powah 充能");
        translations.put("gui.sakuramemorial.mode.fluid_infusion", "流體注能");
        translations.put("gui.sakuramemorial.mode.dyeing", "染色");
        translations.put("gui.sakuramemorial.mode.enlightening", "輝光注入");
        translations.put("gui.sakuramemorial.mode.atomic_reconstructor", "原子再構");
        translations.put("gui.sakuramemorial.mode.empowerer", "賦能");
        translations.put("gui.sakuramemorial.mode.world_transform", "AE 世界交互");
        translations.put("gui.sakuramemorial.mode.gravity_transform", "引力轉換");
        translations.put("gui.sakuramemorial.mode.lightning_transform", "閃電交互");
        translations.put("gui.sakuramemorial.mode.data_conversion", "數據能源轉化");
        translations.put("gui.sakuramemorial.mode.crystal_fixer", "水晶修復");
        translations.put("gui.sakuramemorial.mode.brewing", "藥水釀造");
        translations.put("gui.sakuramemorial.mode.fusion_crafting", "聚合合成");
        translations.put("gui.sakuramemorial.mode.bottling", "灌裝");
        translations.put("gui.sakuramemorial.mode.vacuum", "抽真空");
        translations.put("block.sakuramemorial.sakura_vacuum_station", "繁櫻真空站");
        translations.put("gui.sakuramemorial.jade.active_recipe", "當前配方: %s");
        translations.put("gui.sakuramemorial.jade.idle", "閒置");
        translations.put("gui.sakuramemorial.jade.cat_processor", "壓印器處理器");
        translations.put("gui.sakuramemorial.open_guide", "開啟指南");
        translations.put("item.sakuramemorial.guide", "繁櫻幻憶指南");
        translations.put("gui.sakuramemorial.chemical_disabled", "未啟用（未安裝 Mekanism）");
        translations.put("gui.sakuramemorial.requires_mekanism", "需要安裝 Mekanism");
        translations.put("key_type.sakuramemorial.memorial_key", "特殊材料");
        translations.put("ae_key.sakuramemorial.sakura_memorial", "繁櫻幻憶");
        translations.put("ae_key.sakuramemorial.voltaic_surge", "天霆電弧");
        translations.put("ae_key.sakuramemorial.cosmic_reverie", "星河殘夢");
        translations.put("ae_key.sakuramemorial.mortal_devotion", "眾生願力");
        translations.put("ae_key.sakuramemorial.chrono_echo", "歲月殘響");
        translations.put("ae_key.sakuramemorial.ethereal_haze", "縹緲薄靄");
        translations.put("ae_key.sakuramemorial.weeping_rime", "泣霜結晶");
        translations.put("ae_key.sakuramemorial.abyssal_dread", "冥淵夢魘");
        translations.put("ae_key.sakuramemorial.vitality_prima", "生機原質");
        translations.put("ae_key.sakuramemorial.blight_ichor", "腐蝕瘴髓");
        translations.put("ae_key.sakuramemorial.radiant_gleam", "聖輝流光");
        translations.put("ae_key.sakuramemorial.genesis_quintessence", "創世靈萃");
        translations.put("tooltip.sakuramemorial.ae_key.no_usage", "暫無獲取途徑與用途");
        translations.put("tooltip.sakuramemorial.ae_key.sakura_memorial", "仙境每 64 次合成產 1,000；用於織夢儀與終局合成。");
        translations.put("tooltip.sakuramemorial.ae_key.voltaic_surge", "星界聚能塔每發電 16M AE 產 1,000；用於 AE2LT 閃電與創世靈萃。");
        translations.put("tooltip.sakuramemorial.ae_key.cosmic_reverie", "織夢星盤每發配 64 組材料產 1,000；用於奇蹟聖冕與創世靈萃。");
        translations.put("tooltip.sakuramemorial.ae_key.mortal_devotion", "永凍聖殿每完成 32 次加工產 1,000；用於奇蹟物質、聖冕與創世靈萃。");
        translations.put("tooltip.sakuramemorial.ae_key.chrono_echo", "織夢儀附魔瓶(1→10)或破壞面板液態經驗；作經驗使用。");
        translations.put("tooltip.sakuramemorial.ae_key.ethereal_haze", "高山群系(Y>128)破壞面板採空氣；用於溟瀚銘印。");
        translations.put("tooltip.sakuramemorial.ae_key.weeping_rime", "寒冷群系破壞面板採雪/冰/冷卻液（霜華塊 8×）。");
        translations.put("tooltip.sakuramemorial.ae_key.abyssal_dread", "深暗/靈魂沙谷採空氣，或 F&A 靈魂(1:10)。");
        translations.put("tooltip.sakuramemorial.ae_key.vitality_prima", "繁花森林採花/苗/葉，或 F&A 鮮血(1:1)。");
        translations.put("tooltip.sakuramemorial.ae_key.blight_ichor", "沼澤(Y>海平面)採空氣；用於溟瀚銘印。");
        translations.put("tooltip.sakuramemorial.ae_key.radiant_gleam", "破壞面板採非本模組發光塊，或 F&A 輝光(1:1)。");
        translations.put("tooltip.sakuramemorial.ae_key.genesis_quintessence", "魔源(1:1)或永凍聖殿批量合成(×1,024k)。");
        translations.put("tooltip.sakuramemorial.storage_cell.whitelist", "僅限存儲繁櫻幻憶專屬 AE 鍵");
        translations.put("tooltip.sakuramemorial.creative_cell.desc", "創造模式專用：無限提供本模組所有繁櫻幻憶 AE 鍵");
        translations.put("item.sakuramemorial.sakura_memorial_cell_housing", "繁櫻幻憶元件外殼");
        translations.put("item.sakuramemorial.creative_sakura_memorial_cell", "創造繁櫻幻憶磁盤");
        translations.put("block.sakuramemorial.sakura_dreamweaver", "繁櫻織夢儀");
        translations.put("gui.sakuramemorial.mode.forging", "匠作");
        translations.put("gui.sakuramemorial.mode.dreamweaving", "織夢合成");
        translations.put("gui.sakuramemorial.mode.fishing", "自動釣魚");
        translations.put("gui.sakuramemorial.mode.harmonizing", "詞典轉換");
        translations.put("gui.sakuramemorial.mode.trading", "自動交易");
        translations.put("gui.sakuramemorial.mode.starbreaking", "方塊破壞");
        translations.put("jei.sakuramemorial.tideveil.rod_hint", "釣竿可選（不消耗；海之眷顧與餌釣附魔生效）");
        translations.put("gui.sakuramemorial.ae_key_input", "AE 鍵輸入（僅預覽）");
        translations.put("gui.sakuramemorial.ae_key_output", "AE 鍵輸出（僅預覽）");
        translations.put("gui.sakuramemorial.ae_key_empty", "空");
        for (com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier tier : com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier.values()) {
            translations.put("item.sakuramemorial.sakura_memorial_storage_component_" + tier.suffix(),
                    tier.displaySuffix() + " 繁櫻幻憶存儲組件");
            translations.put("item.sakuramemorial.sakura_memorial_storage_cell_" + tier.suffix(),
                    tier.displaySuffix() + " 繁櫻幻憶存儲元件");
            translations.put("item.sakuramemorial.portable_sakura_memorial_cell_" + tier.suffix(),
                    tier.displaySuffix() + " 繁櫻幻憶便攜存儲元件");
        }
        translations.put("gui.sakuramemorial.io.title", "側面輸入/輸出配置");
        translations.put("gui.sakuramemorial.io.auto_input", "自動輸入: %s");
        translations.put("gui.sakuramemorial.io.auto_output", "自動輸出: %s");
        translations.put("gui.sakuramemorial.io.on", "開啟");
        translations.put("gui.sakuramemorial.io.off", "關閉");
        translations.put("gui.sakuramemorial.io.reset", "重設所有 IO 配置");
        translations.put("gui.sakuramemorial.io.side_header", "%s (%s)");
        translations.put("gui.sakuramemorial.io.mode_line", "模式: %s");
        translations.put("gui.sakuramemorial.io.neighbor", "相鄰方塊: %s");
        translations.put("gui.sakuramemorial.io.click_hint", "左鍵/右鍵切換模式");
        translations.put("gui.sakuramemorial.io.mode.none", "阻止所有");
        translations.put("gui.sakuramemorial.io.mode.input", "可輸入");
        translations.put("gui.sakuramemorial.io.mode.output", "可輸出");
        translations.put("gui.sakuramemorial.io.mode.both", "雙向（輸入與輸出）");
        translations.put("gui.sakuramemorial.io.side.top", "上方");
        translations.put("gui.sakuramemorial.io.side.bottom", "下方");
        translations.put("gui.sakuramemorial.io.side.front", "前方");
        translations.put("gui.sakuramemorial.io.side.back", "後方");
        translations.put("gui.sakuramemorial.io.side.left", "左側");
        translations.put("gui.sakuramemorial.io.side.right", "右側");
        translations.put("gui.sakuramemorial.io.dir.up", "上");
        translations.put("gui.sakuramemorial.io.dir.down", "下");
        translations.put("gui.sakuramemorial.io.dir.north", "北");
        translations.put("gui.sakuramemorial.io.dir.south", "南");
        translations.put("gui.sakuramemorial.io.dir.west", "西");
        translations.put("gui.sakuramemorial.io.dir.east", "東");

        translations.put("item.sakuramemorial.blank_module", "空白模塊");
        translations.put("item.sakuramemorial.filled_module", "已填充模塊");

        // 星界聚能塔（終局大型多方塊結構）
        translations.put("block.sakuramemorial.astral_convergence_spire_casing", "星界聚能塔外殼");
        translations.put("block.sakuramemorial.astral_convergence_spire_core", "星界聚能塔核心");
        translations.put("block.sakuramemorial.astral_convergence_spire_blank_unit", "星界聚能塔空白單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_coolant_unit", "星界聚能塔冷卻液單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_solid_fuel_unit", "星界聚能塔固體燃料單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_fluid_fuel_unit", "星界聚能塔液體燃料單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_chemical_fuel_unit", "星界聚能塔化學品燃料單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_download_unit", "星界聚能塔下載單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_upload_unit", "星界聚能塔上傳單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_link_unit", "星界聚能塔鏈結單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_anchor_unit", "星界聚能塔錨點單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_ae_cell_sakura", "星界聚能塔繁櫻 AE 能量單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_ae_cell_glacial", "星界聚能塔霜華 AE 能量單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_ae_cell_astral", "星界聚能塔星宇 AE 能量單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_ae_cell_memorial", "星界聚能塔幻憶 AE 能量單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_ae_cell_miracle", "星界聚能塔奇蹟 AE 能量單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_ae_cell_fathomless", "星界聚能塔溟瀚 AE 能量單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_ae_cell_genesis", "星界聚能塔創世 AE 能量單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_fe_cell_sakura", "星界聚能塔繁櫻 FE 能量單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_fe_cell_glacial", "星界聚能塔霜華 FE 能量單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_fe_cell_astral", "星界聚能塔星宇 FE 能量單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_fe_cell_memorial", "星界聚能塔幻憶 FE 能量單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_fe_cell_miracle", "星界聚能塔奇蹟 FE 能量單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_fe_cell_fathomless", "星界聚能塔溟瀚 FE 能量單元");
        translations.put("block.sakuramemorial.astral_convergence_spire_fe_cell_genesis", "星界聚能塔創世 FE 能量單元");
        translations.put("config.jade.plugin_sakuramemorial.astral_spire_info", "星界聚能塔資訊");
        translations.put("tooltip.sakuramemorial.spire_cell.stored", "已儲存：%s / %s %s (%s)");
        translations.put("tooltip.sakuramemorial.spire_cell.infinite", "容量：∞ %s");
        translations.put("tooltip.sakuramemorial.spire_cell.genesis_note", "提供無限 AE/FE，並停用冷卻液機制");
        translations.put("tooltip.sakuramemorial.spire_cell.exclusive_hint", "同類型（%s）最多只能放置 1 顆創世級能量單元，且不可與其他同類型單元混裝");
        translations.put("gui.sakuramemorial.spire.status.formed", "結構狀態: 已成型");
        translations.put("gui.sakuramemorial.spire.status.unformed", "結構狀態: 未成型");
        translations.put("gui.sakuramemorial.spire.net.online", "在線");
        translations.put("gui.sakuramemorial.spire.net.offline", "離線");
        translations.put("gui.sakuramemorial.spire.unformed_hint", "請依藍圖完整搭建星界聚能塔結構以啟用。");
        translations.put("gui.sakuramemorial.spire.no_fe_cells", "FE: 未安裝 FE 能量單元");
        translations.put("gui.sakuramemorial.spire.passive_only", "僅被動發電");
        translations.put("gui.sakuramemorial.spire.genesis_mode", "創世無限模式");
        translations.put("gui.sakuramemorial.spire.fuel_slots", "燃料輸入 (4×4)");
        translations.put("gui.sakuramemorial.spire.slot.appflux_ready", "已偵測到 Applied Flux：放入 AE 輸出卡可將 FE 主動推入 ME 網路");
        translations.put("gui.sakuramemorial.spire.slot.appflux_missing", "需安裝 Applied Flux (appflux) 才能將 FE 直接存入 ME 網路");
        translations.put("gui.sakuramemorial.spire.slot.upgrade_supported", "控制器無電池槽/功能槽，本槽保留給相容升級卡");
        translations.put("gui.sakuramemorial.spire.slot.no_energy_card", "不支援能量卡（請在功能牆上安裝 AE/FE 能量單元）");
        translations.put("gui.sakuramemorial.spire.tooltip.ae_total", "AE 總儲能: %s / %s AE (%s)");
        translations.put("gui.sakuramemorial.spire.tooltip.fe_total", "FE 總儲能: %s / %s FE (%s)");
        translations.put("gui.sakuramemorial.spire.tooltip.gen_total", "當前總發電: %s AE/t");
        translations.put("gui.sakuramemorial.spire.tooltip.gen_passive", "被動發電: %s AE/t（%s %s）");
        translations.put("gui.sakuramemorial.spire.tooltip.gen_fuel", "燃料發電: +%s AE/t");
        translations.put("gui.sakuramemorial.spire.tooltip.gen_coolant", "當前冷卻液: %s（%s）");
        translations.put("gui.sakuramemorial.spire.jade.coolant", "當前冷卻液: %s（%s）");
        translations.put("gui.sakuramemorial.spire.jade.ae_total", "AE 總儲量: %s / %s AE (%s)");
        translations.put("gui.sakuramemorial.spire.jade.fe_total", "FE 總儲量: %s / %s FE (%s)");
        translations.put("gui.sakuramemorial.spire.jade.ae_infinite", "AE: ∞+ / ∞+（創世）");
        translations.put("gui.sakuramemorial.spire.jade.fe_infinite", "FE: ∞+ / ∞+（創世）");
        translations.put("gui.sakuramemorial.spire.coolant.disabled_genesis", "冷卻液: 已停用（創世模式）");
        translations.put("gui.sakuramemorial.spire.error.genesis_exclusive", "同類型（%s）最多只能放置 1 顆創世級能量單元，且不可與其他同類型單元混裝");
        translations.put("gui.sakuramemorial.spire.download.title", "下載單元自動拉取設定");
        translations.put("gui.sakuramemorial.spire.download.tab", "下載單元設定");
        translations.put("gui.sakuramemorial.spire.download.tab_ready", "點擊設定從 ME 網路自動拉取冷卻液與燃料");
        translations.put("gui.sakuramemorial.spire.download.tab_missing", "請在核心周圍 8 格核心槽安裝下載單元以啟用");
        translations.put("gui.sakuramemorial.spire.download.apply", "套用");
        translations.put("gui.sakuramemorial.spire.download.back", "返回");
        translations.put("gui.sakuramemorial.spire.download.sec_coolant", "冷卻液（各階目標存量 mB）");
        translations.put("gui.sakuramemorial.spire.download.interval", "間隔:");
        translations.put("gui.sakuramemorial.spire.download.batch", "單次:");
        translations.put("gui.sakuramemorial.spire.download.solid", "固體");
        translations.put("gui.sakuramemorial.spire.download.fluid", "流體");
        translations.put("gui.sakuramemorial.spire.download.chem", "化學品");
        translations.put("gui.sakuramemorial.spire.download.whitelist", "白名單（手持燃料點擊設定）");
        translations.put("gui.sakuramemorial.spire.download.fluid_hint", "手持流體容器點擊槽位設定");
        translations.put("gui.sakuramemorial.spire.download.chem_hint", "手持化學品容器點擊槽位設定");
        translations.put("gui.sakuramemorial.spire.download.chem_missing", "需安裝通用機械與 Applied Mekanistics");
        translations.put("gui.sakuramemorial.spire.download.filter_clear", "右鍵或空手點擊清除");
        translations.put("gui.sakuramemorial.spire.download.filter_solid_empty", "固體燃料過濾：手持燃料物品點擊");
        translations.put("gui.sakuramemorial.spire.download.filter_fluid_empty", "流體燃料過濾：手持流體容器點擊");
        translations.put("gui.sakuramemorial.spire.download.filter_chem_empty", "化學品燃料過濾：手持化學品容器點擊");
        translations.put("gui.sakuramemorial.spire.upload.active", "上傳單元：正將冷卻液副產物回傳至 ME 網路");
        translations.put("gui.sakuramemorial.spire.upload.no_appflux", "上傳單元需安裝 Applied Flux 才能將 FE 存入 ME 網路");
        translations.put("gui.sakuramemorial.spire.coolant.none", "無冷卻液");
        translations.put("gui.sakuramemorial.spire.coolant.t1", "T1 冷卻液：水");
        translations.put("gui.sakuramemorial.spire.coolant.t2", "T2 冷卻液：霜華靈液");
        translations.put("gui.sakuramemorial.spire.coolant.t3", "T3 冷卻液：永凍星霜");
        translations.put("gui.sakuramemorial.spire.dim.overworld_day", "主世界白晝");
        translations.put("gui.sakuramemorial.spire.dim.overworld_night", "主世界夜晚");
        translations.put("gui.sakuramemorial.spire.dim.nether_roof", "地獄基岩層上方 (Y >= 128)");
        translations.put("gui.sakuramemorial.spire.dim.nether_below", "地獄基岩層下方");
        translations.put("gui.sakuramemorial.spire.dim.end", "終界");
        translations.put("gui.sakuramemorial.spire.dim.other_sky", "其他維度（露天）");
        translations.put("gui.sakuramemorial.spire.dim.other_indoor", "其他維度（遮蔽）");
        translations.put("gui.sakuramemorial.spire.expected.back_cell", "聚能塔 AE/FE 能量單元 或 空白單元");
        translations.put("gui.sakuramemorial.spire.expected.back_coolant", "聚能塔冷卻液單元 或 空白單元");
        translations.put("gui.sakuramemorial.spire.expected.anchor_slot", "聚能塔錨點單元 或 空白單元");
        translations.put("gui.sakuramemorial.link_unit.power", "基礎耗電: 22 AE/t");
        translations.put("gui.sakuramemorial.link_unit.status.unformed", "結構未成型");
        translations.put("gui.sakuramemorial.link_unit.status.empty", "請放入量子糾纏奇點");
        translations.put("gui.sakuramemorial.link_unit.status.invalid", "無效的奇點");
        translations.put("gui.sakuramemorial.link_unit.status.waiting", "等待配對端連線…");
        translations.put("gui.sakuramemorial.link_unit.status.linked", "量子鏈結已連線");
        translations.put("gui.sakuramemorial.link_unit.status.conflict", "奇點頻率衝突！");
        translations.put("gui.sakuramemorial.spire.expected.side_wall", "聚能塔燃料單元、AE/FE 能量單元 或 空白單元");
        translations.put("gui.sakuramemorial.spire.expected.core_air", "空氣（中央星淵光柱與戴森核心預留空間必須中空）");
        translations.put("gui.sakuramemorial.spire.error.block_mismatch", "位置 %s 方塊不符：應為 %s");
        translations.put("gui.sakuramemorial.spire.error.missing_ae_cell", "至少需要 1 顆任意階級（繁櫻~創世）的星界聚能塔 AE 能量單元");
        translations.put("gui.sakuramemorial.spire.error.missing_coolant_unit", "核心周圍 8 格核心槽至少需要 1 個星界聚能塔冷卻液單元");
        translations.put("jei.sakuramemorial.astral_convergence_spire", "星界聚能塔：專屬燃料與冷卻液");
        translations.put("jei.sakuramemorial.sakura_generator", "繁櫻聚能儀：燃料與冷卻液");
        translations.put("gui.sakuramemorial.generator.jei.role.coolant", "聚能儀冷卻液");
        translations.put("gui.sakuramemorial.generator.jei.coolant_note", "供應冷卻液時按倍率放大總發電量");
        translations.put("gui.sakuramemorial.generator.jei.fuel_note", "基礎發電量（未乘冷卻液倍率，最高 ×16）");
        translations.put("gui.sakuramemorial.jei.annihilation.weeping_rime.desc_dynamic", "按星界聚能塔冷卻倍率動態產出：基礎 %s × 冷卻倍率");
        translations.put("gui.sakuramemorial.jei.annihilation.weeping_rime.desc_layers", "同時支援採集方塊態細雪、化學冷卻劑對應液體，以及雪片（單片產出 × 層數）");
        translations.put("gui.sakuramemorial.spire.jei.coolant_t3_note", "聚能塔專屬 · 每秒消耗一次 · 最高優先權");
        translations.put("gui.sakuramemorial.spire.jei.coolant_t2_note", "T3 耗盡時自動切換 · 持續消耗");
        translations.put("gui.sakuramemorial.spire.jei.coolant_t1_note", "T2/T3 耗盡時自動切換 · 持續消耗");
        translations.put("gui.sakuramemorial.spire.jei.byproduct_rate", "副產物產出：%s");
        translations.put("gui.sakuramemorial.spire.jei.exclusive_fuel", "聚能塔高階燃料");
        translations.put("gui.sakuramemorial.spire.jei.fuel_coolant_note", "基礎發電量（未乘冷卻液倍率，最高 ×64）");
        translations.put("gui.sakuramemorial.spire.jei.role.coolant_t3", "T3 冷卻液");
        translations.put("gui.sakuramemorial.jei.annihilation_harvest", "特殊材料與 AE 鍵獲取");
        translations.put("gui.sakuramemorial.jei.annihilation.sky_dust.title", "隕石粉（AE2）");
        translations.put("gui.sakuramemorial.jei.annihilation.sky_dust.desc1", "在主世界建築高度上限（Y = max - 1）放置朝上的 ME 破壞面板。");
        translations.put("gui.sakuramemorial.jei.annihilation.sky_dust.desc2", "每 10 秒直接向 ME 網路產出 1 個隕石粉。");
        translations.put("gui.sakuramemorial.jei.annihilation.astral_dust.title", "星宇粉");
        translations.put("gui.sakuramemorial.jei.annihilation.astral_dust.desc1", "在地獄建築高度上限（Y = max - 1）放置朝上的 ME 破壞面板。");
        translations.put("gui.sakuramemorial.jei.annihilation.astral_dust.desc2", "每 10 秒直接向 ME 網路產出 1 個星宇粉。");
        translations.put("gui.sakuramemorial.jei.annihilation.firmament_dust.title", "蒼穹粉（閃電科技 AE2LT）");
        translations.put("gui.sakuramemorial.jei.annihilation.firmament_dust.desc1", "在終界建築高度上限（Y = max - 1）放置朝上的 ME 破壞面板。");
        translations.put("gui.sakuramemorial.jei.annihilation.firmament_dust.desc2", "每 10 秒直接向 ME 網路產出 1 個蒼穹粉。");
        translations.put("gui.sakuramemorial.jei.annihilation.floating_matter.title", "漂浮物質（閃電科技 AE2LT）");
        translations.put("gui.sakuramemorial.jei.annihilation.floating_matter.desc1", "為 ME 破壞面板附魔絲綢之觸，並將正面朝向界伏蚌子彈。");
        translations.put("gui.sakuramemorial.jei.annihilation.floating_matter.desc2", "界伏蚌子彈撞擊面板正面時會被直接捕獲為 1 個漂浮物質。");
        translations.put("gui.sakuramemorial.jei.annihilation.ethereal_haze.desc1", "山地生態域，Y > 128 且低於世界頂層，朝向空氣。");
        translations.put("gui.sakuramemorial.jei.annihilation.ethereal_haze.desc2", "產量：%s／每 %s 秒。");
        translations.put("gui.sakuramemorial.jei.annihilation.abyssal_dread.desc1", "深暗之域朝向空氣：%s／每 %s 秒。");
        translations.put("gui.sakuramemorial.jei.annihilation.abyssal_dread.desc2", "靈魂砂谷朝向空氣：%s／每 %s 秒。");
        translations.put("gui.sakuramemorial.jei.annihilation.blight_ichor.desc1", "沼澤／紅樹林沼澤生態域，高於海平面且低於世界頂層，朝向空氣。");
        translations.put("gui.sakuramemorial.jei.annihilation.blight_ichor.desc2", "產量：%s／每 %s 秒。");
        translations.put("gui.sakuramemorial.jei.annihilation.weeping_rime.desc1", "寒冷生態域，朝向冷流體或冰雪類方塊。");
        translations.put("gui.sakuramemorial.jei.annihilation.weeping_rime.desc2", "流體：水 %s | 霜華靈液 %s | 永凍星霜 %s");
        translations.put("gui.sakuramemorial.jei.annihilation.weeping_rime.desc3", "方塊：雪塊 %s | 冰 %s | 冰磚 %s | 藍冰 %s | 霜華靈髓塊 %s");
        translations.put("gui.sakuramemorial.jei.annihilation.vitality_prima.desc1", "繁花森林生態域，朝向花朵、樹苗或樹葉（不含原木）。");
        translations.put("gui.sakuramemorial.jei.annihilation.vitality_prima.desc2", "產量：花 %s | 樹苗 %s | 樹葉 %s");
        translations.put("gui.sakuramemorial.jei.annihilation.radiant_gleam.desc1", "任意生態域，朝向任意非本模組發光方塊（光照 > 0）。");
        translations.put("gui.sakuramemorial.jei.annihilation.radiant_gleam.desc2", "公式：光照 × %s × 稀有度（普通 ×1 / 少見 ×4 / 稀有 ×16 / 史詩 ×64）。");
        translations.put("gui.sakuramemorial.jei.annihilation.chrono_echo.desc1", "任意生態域，朝向液態經驗源方塊。");
        translations.put("gui.sakuramemorial.jei.annihilation.chrono_echo.desc2", "產量：每 1,000 mB 源方塊產出 %s。");
        translations.put("gui.sakuramemorial.jei.annihilation.sakura_memorial.desc1", "繁櫻幻夢仙境合成副產物：每完成 %s 次合成自動向 ME 網路注入 %s。");
        translations.put("gui.sakuramemorial.jei.annihilation.genesis_quintessence.desc1", "終局精華，於永凍聖殿合成取得（按 R 查看完整配方）。");
        translations.put("gui.sakuramemorial.jei.annihilation.ecop_singularity.desc1", "將 ECO - L1 奇點矩陣裝入 ECO / L1 磁碟機即可隨時間自動累積奇點。");
        translations.put("gui.sakuramemorial.jei.annihilation.ecop_singularity.desc2", "自產庫存隨時間增長，可直接從 ME 網路提取。");
        translations.put("gui.sakuramemorial.jei.annihilation.ecop_sky_dust.desc1", "將 ECO - L1 隕石粉矩陣裝入 ECO / L1 磁碟機即可隨時間自動產出隕石粉。");
        translations.put("gui.sakuramemorial.jei.annihilation.ecop_sky_dust.desc2", "自產庫存隨時間增長，可直接從 ME 網路提取。");
        translations.put("gui.sakuramemorial.jei.annihilation.ecop_lightning.desc1", "將閃電自產矩陣裝入 ECO 磁碟機即可定時補充高壓／極高壓閃電額度。");
        translations.put("gui.sakuramemorial.jei.annihilation.ecop_lightning.desc2", "拒收存入，未使用的補充額度會保留。");
        translations.put("gui.sakuramemorial.jei.annihilation.ecop_kjs_supply.desc1", "自訂 ECO 自產矩陣 — 裝入 ECO 磁碟機即可持續供應對應資源。");
        translations.put("gui.sakuramemorial.jei.annihilation.ecop_kjs_supply.desc2", "由整合包自訂設定。");
        translations.put("gui.sakuramemorial.jei.annihilation.ecop_music.desc1", "ECOP × 數據能源聯動的音樂 AE 鍵，透過唱片機／音樂來源採集。");
        translations.put("gui.sakuramemorial.jei.annihilation.ae2lt_lightning.desc1", "閃電科技閃電 AE 鍵，透過雷雨天氣避雷針／閃電收集器或閃電裝配獲取。");
        translations.put("gui.sakuramemorial.jei.annihilation.ae2lt_lightning.desc2", "也可由 ECOP 閃電自產矩陣或無限閃電元件供應。");
        translations.put("gui.sakuramemorial.jei.annihilation.ae2ltpp_maid.desc1", "AE2LT 打包擴展 × 車萬女僕聯動的女僕能量 AE 鍵，從女僕能量來源採集。");
        translations.put("gui.sakuramemorial.jei.annihilation.de_data_flow.desc1", "數據能源數據流 AE 鍵 — 透過數據提取儀或數據聖所採集。");
        translations.put("gui.sakuramemorial.jei.annihilation.de_binary.desc1", "數據能源二進制 AE 鍵 — 透過進制收容球體或 ME 吸塵器獲取。");
        translations.put("gui.sakuramemorial.jei.annihilation.de_echo.desc1", "數據能源回響 AE 鍵 — 使用紫水晶音叉從伏聆設施採集。");
        translations.put("gui.sakuramemorial.jei.annihilation.de_stellar_flux.desc1", "數據能源耀星流 AE 鍵 — 透過天文台與天文反射鏡採集。");
        translations.put("gui.sakuramemorial.jei.annihilation.de_blood.desc1", "數據能源血液 AE 鍵 — 使用數據提取儀擊殺生物獲取。");
        translations.put("gui.sakuramemorial.jei.annihilation.de_experience.desc1", "數據能源經驗 AE 鍵 — 使用數據提取儀擊殺生物獲取。");
        translations.put("gui.sakuramemorial.jei.annihilation.de_common.desc2", "也可由數據能源無限數據元件無限供應。");
        translations.put("gui.sakuramemorial.jei.annihilation.ae2gvt_graviton.desc1", "引力科技引力子 AE 鍵 — 由引力子收集器配合黑洞採集。");
        translations.put("gui.sakuramemorial.jei.annihilation.ae2gvt_antigraviton.desc1", "引力科技反引力子 AE 鍵 — 由引力子收集器配合白洞採集。");
        translations.put("gui.sakuramemorial.jei.annihilation.ae2gvt_graviton.desc2", "也可由無限 ME 引力子存儲元件無限供應。");
        translations.put("gui.sakuramemorial.jei.annihilation.ae2gvt_fe.desc1", "引力科技內部 FE 能量 AE 鍵 — 透過引力科技能源介面接入 ME 網路。");
        translations.put("gui.sakuramemorial.jei.annihilation.omni_star_signal.desc1", "萬象構序星訊 AE 鍵 — 由星海解算主樓多方塊主控採集。");
        translations.put("gui.sakuramemorial.jei.annihilation.omni_star_signal.desc2", "也可由創造星訊磁盤無限供應。");
        translations.put("gui.sakuramemorial.jei.annihilation.ae2ts_time.desc1", "時間科技時間 AE 鍵 — 透過時間科技採集／加速設備隨時間累積獲取。");
        translations.put("gui.sakuramemorial.jei.annihilation.ae2ts_time.desc2", "也可由創造時間元件無限供應。");
        translations.put("gui.sakuramemorial.jei.annihilation.appflux_fe.desc1", "AppliedFlux 通量 FE 能量 AE 鍵 — 透過通量存取器或感應卡將 FE 存入 ME 網路。");
        translations.put("gui.sakuramemorial.jei.annihilation.appflux_fe.desc2", "可存放於 FE 存儲元件或 ECO FE 存儲矩陣中。");
        translations.put("gui.sakuramemorial.jei.annihilation.pigmee_note.desc1", "完成研究筆記中的隨機提交目標即可獲得超維豬咪。");
        translations.put("gui.sakuramemorial.jei.annihilation.pigmee_note.desc2", "研究筆記可透過解析閃電科技的神秘元件稀有掉落獲取。");
        translations.put("gui.sakuramemorial.jei.infinite_resources", "無限資源來源");
        translations.put("gui.sakuramemorial.jei.infinite_resources.cell_tip", "無限存儲元件 — 放入任意 ME 磁碟機即可提供 %s 種無限資源。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.unit_tip", "幻憶秘閣無限單元 — 放入 1F 存儲牆即可提供 %s 種無限資源。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.kjs_cell_tip", "KubeJS 自訂無限存儲元件 — 提供 %s 種自訂無限資源。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.kjs_unit_tip", "KubeJS 自訂無限單元 — 放入 1F 存儲牆即可提供 %s 種自訂無限資源。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.creative_sakura_tip1", "創造繁櫻幻憶磁盤 — 動態無限供應本模組全部 %s 種繁櫻幻憶 AE 鍵。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.creative_sakura_tip2", "放入任意 ME 磁碟機即可使用，並可無限吸收輸入的本模組 AE 鍵。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.everything_tip1", "創造模式專屬全能單元 — 無限供應遊戲中所有已註冊的物品、流體、化學品與 AE 鍵。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.everything_tip2", "同時可無限吸收任意類型的輸入資源。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.everything_examples", "右側圖示僅為展示範例（實際支援全部已註冊資源）。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.external_cell_tip", "附屬模組無限存儲元件 — 放入 ME / ECO 磁碟機即可提供 %s 種無限資源。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.ecop_all_tip1", "創造模式專屬全物品存儲矩陣 — 無限供應 NeoECOAE 與 NeoECOPrototype 全部物品。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.ecop_all_tip2", "不會吸收存入物品，避免抽走其他存儲矩陣中的庫存。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.ecop_all_examples", "右側圖示僅為展示範例（實際支援全部 ECO 與 ECOP 物品）。");
        translations.put("gui.sakuramemorial.jei.infinite_resources.zero_ae", "待機 0 AE/t · 終端與自動合成無限供應。");
        translations.put("gui.sakuramemorial.spire.jei.role.coolant_t2", "T2 冷卻液");
        translations.put("gui.sakuramemorial.spire.jei.role.coolant_t1", "T1 冷卻液");
        translations.put("gui.sakuramemorial.spire.jei.role.solid_fuel", "固體燃料");
        translations.put("gui.sakuramemorial.spire.jei.role.fluid_fuel", "流體燃料");
        translations.put("gui.sakuramemorial.spire.jei.role.chemical_fuel", "化學品燃料");
        translations.put("gui.sakuramemorial.spire.jei.cost", "消耗: %s");
        translations.put("gui.sakuramemorial.spire.jei.cost_solid", "1 個 / %s t");
        translations.put("gui.sakuramemorial.spire.jei.output", "發電: %s");
        translations.put("gui.sakuramemorial.spire.jei.multiplier", "倍率: %s");
        translations.put("gui.sakuramemorial.spire.jei.total_energy", "總發電: %s AE（%s t / %s 秒）");
        translations.put("gui.sakuramemorial.jei.duration", "耗時：%s 秒（%s ticks）");
        translations.put("gui.sakuramemorial.drive.summary.title", "儲存元件（%s / 40）");
        translations.put("gui.sakuramemorial.drive.summary.empty", "空元件：%s");
        translations.put("gui.sakuramemorial.drive.summary.active", "使用中：%s");
        translations.put("gui.sakuramemorial.drive.summary.types_full", "種類已滿：%s");
        translations.put("gui.sakuramemorial.drive.summary.full", "容量已滿：%s");
        translations.put("gui.sakuramemorial.slot.battery.title", "能源放電槽");
        translations.put("gui.sakuramemorial.slot.battery.desc", "放入可放電的 AE/FE 能源物品直接為機器供電。");
        translations.put("gui.sakuramemorial.slot.catalyst.title", "催化劑槽");
        translations.put("gui.sakuramemorial.slot.catalyst.desc", "放置配方所需的不消耗催化劑或母種物品。");
        translations.put("gui.sakuramemorial.slot.fishing_rod.title", "釣魚竿槽");
        translations.put("gui.sakuramemorial.slot.fishing_rod.desc", "放入釣魚竿（海之眷顧、餌釣等附魔生效且不消耗耐久）。");
        translations.put("gui.sakuramemorial.wonderland.me_full", "! ME 儲存已滿");
        translations.put("gui.sakuramemorial.wonderland.pattern_status.illegal", "非法或重複樣板——移除前不會生效。");
        translations.put("gui.sakuramemorial.wonderland.clear_illegal_unit", "彈出非法樣板");
        translations.put("gui.sakuramemorial.wonderland.clear_illegal_unit.tip", "點擊將本單元中 %s 張非法／重複樣板退回背包。");
        translations.put("gui.sakuramemorial.wonderland.clear_illegal_unit.none", "本單元目前沒有非法樣板。");
        translations.put("message.sakuramemorial.wonderland.cleared_illegal_unit", "已從該樣板單元退回 %s 張非法樣板。");
        translations.put("gui.sakuramemorial.planisphere.cancel_all_confirm", "再次點擊以確認取消全部進行中的合成任務！");
        translations.put("gui.sakuramemorial.planisphere.tip.pause", "暫停該合成任務");
        translations.put("gui.sakuramemorial.planisphere.tip.resume", "繼續該合成任務");
        translations.put("gui.sakuramemorial.planisphere.tip.cancel_job", "取消該合成任務");
        translations.put("gui.sakuramemorial.planisphere.tip.click_inspect", "點擊檢視此任務物料明細");
        translations.put("gui.sakuramemorial.planisphere.tip.suspended", "❚❚ 已暫停");
        translations.put("gui.sakuramemorial.planisphere.tip.crafting", "⚙ 合成中：%s");
        translations.put("gui.sakuramemorial.planisphere.tip.scheduled", "⏳ 排程中：%s");
        translations.put("gui.sakuramemorial.planisphere.tip.stored", "✔ 已儲存：%s");
        translations.put("gui.sakuramemorial.planisphere.confirm.qty_label", "×數量:");
        translations.put("gui.sakuramemorial.planisphere.confirm.jei_missing", "未安裝 JEI");
        translations.put("gui.sakuramemorial.planisphere.confirm.jei_tip", "將目標物品加入 JEI 書籤");
        translations.put("gui.sakuramemorial.planisphere.confirm.start_disabled_no_target", "請先選擇要合成的物品");
        translations.put("gui.sakuramemorial.planisphere.confirm.start_disabled_missing", "缺少必要材料，無法開始合成");
        translations.put("gui.sakuramemorial.planisphere.confirm.tip.click_select", "點擊規劃此物品的合成方案");
        translations.put("gui.sakuramemorial.planisphere.confirm.tip.missing", "! 缺少：%s");
        translations.put("gui.sakuramemorial.planisphere.confirm.tip.to_craft", "⚙ 待合成：%s");
        translations.put("gui.sakuramemorial.planisphere.confirm.tip.stored", "✔ 已有：%s");
        translations.put("gui.sakuramemorial.planisphere.confirm.tip.cycle_loops", "%s × %s 次循環");
        translations.put("gui.sakuramemorial.planisphere.confirm.tip.cycle_seed_steps", "種子：%s · %s 步");
        translations.put("jei.sakuramemorial.multiblocks.name.mnemosyne", "幻憶秘閣");
        translations.put("jei.sakuramemorial.multiblocks.lbl.tier", "階級");
        translations.put("jei.sakuramemorial.multiblocks.lbl.st_item", "物品");
        translations.put("jei.sakuramemorial.multiblocks.lbl.st_fluid", "流體");
        translations.put("jei.sakuramemorial.multiblocks.lbl.st_chem", "化學");
        translations.put("jei.sakuramemorial.multiblocks.lbl.st_special", "特殊");
        translations.put("jei.sakuramemorial.multiblocks.lbl.st_unstack", "不可堆疊");
        translations.put("jei.sakuramemorial.multiblocks.lbl.st_bulk", "大宗");
        translations.put("jei.sakuramemorial.multiblocks.lbl.st_overflow", "溢位");
        translations.put("jei.sakuramemorial.multiblocks.lbl.st_omniverse", "萬象");
        translations.put("jei.sakuramemorial.multiblocks.lbl.request", "請求");
        translations.put("jei.sakuramemorial.multiblocks.lbl.quantum", "量子");
        translations.put("jei.sakuramemorial.multiblocks.lbl.channel", "頻道");
        translations.put("jei.sakuramemorial.multiblocks.lbl.cabin", "艙室");
        translations.put("jei.sakuramemorial.multiblocks.lbl.anchor", "錨點");
        translations.put("jei.sakuramemorial.multiblocks.lbl.apothic", "神化");
        translations.put("jei.sakuramemorial.multiblocks.tip.apothic_missing", "需要安裝神化附魔模組（Apothic Enchanting）");

        // 永凍聖殿（終局多方塊結構，排在星界聚能塔之後）
        translations.put("gui.sakuramemorial.multiblock.expected.vfx_air", "空氣（預留特效空間，必須清空）");
        translations.put("gui.sakuramemorial.multiblock.vfx.on", "特效渲染: 開啟");
        translations.put("gui.sakuramemorial.multiblock.vfx.off", "特效渲染: 關閉");
        translations.put("gui.sakuramemorial.multiblock.vfx.short_on", "特效:開");
        translations.put("gui.sakuramemorial.multiblock.vfx.short_off", "特效:關");
        translations.put("gui.sakuramemorial.multiblock.vfx.tip", "僅切換視覺特效顯示；成型時始終強制校驗預留空間必須為空氣。");
        translations.put("block.sakuramemorial.permafrost_pantheon_casing", "永凍聖殿外殼");
        translations.put("block.sakuramemorial.permafrost_pantheon_blank_unit", "永凍聖殿空白單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_iridescent_glass", "永凍聖殿虹彩琉璃");
        translations.put("block.sakuramemorial.permafrost_pantheon_core", "永凍聖殿核心");
        translations.put("block.sakuramemorial.permafrost_pantheon_item_input_unit", "永凍聖殿物品輸入單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_item_output_unit", "永凍聖殿物品輸出單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_fluid_input_unit", "永凍聖殿流體輸入單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_fluid_output_unit", "永凍聖殿流體輸出單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_pattern_unit", "永凍聖殿樣板單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_module_unit", "永凍聖殿模塊單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_catalyst_unit", "永凍聖殿催化劑單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_upload_unit", "永凍聖殿上傳單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_link_unit", "永凍聖殿鏈結單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_anchor_unit", "永凍聖殿錨點單元");
        translations.put("tooltip.sakuramemorial.astral_convergence_spire_core.role", "主要功能：發電機與蓄電池");
        translations.put("tooltip.sakuramemorial.permafrost_pantheon_core.role", "主要功能：綜合型處理樣板工作站");
        translations.put("tooltip.sakuramemorial.somnium_planisphere_core.role", "主要功能：大型合成 CPU");
        translations.put("tooltip.sakuramemorial.sakura_wonderland_core.role", "主要功能：大型分子裝配室");
        translations.put("block.sakuramemorial.permafrost_pantheon_speed_unit_sakura", "永凍聖殿繁櫻速度單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_speed_unit_glacial", "永凍聖殿霜華速度單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_speed_unit_astral", "永凍聖殿星宇速度單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_speed_unit_memorial", "永凍聖殿幻憶速度單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_speed_unit_miracle", "永凍聖殿奇蹟速度單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_speed_unit_fathomless", "永凍聖殿溟瀚速度單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_speed_unit_genesis", "永凍聖殿創世速度單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_parallel_unit_sakura", "永凍聖殿繁櫻並行單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_parallel_unit_glacial", "永凍聖殿霜華並行單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_parallel_unit_astral", "永凍聖殿星宇並行單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_parallel_unit_memorial", "永凍聖殿幻憶並行單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_parallel_unit_miracle", "永凍聖殿奇蹟並行單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_parallel_unit_fathomless", "永凍聖殿溟瀚並行單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_parallel_unit_genesis", "永凍聖殿創世並行單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_thread_unit_sakura", "永凍聖殿繁櫻線程單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_thread_unit_glacial", "永凍聖殿霜華線程單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_thread_unit_astral", "永凍聖殿星宇線程單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_thread_unit_memorial", "永凍聖殿幻憶線程單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_thread_unit_miracle", "永凍聖殿奇蹟線程單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_thread_unit_fathomless", "永凍聖殿溟瀚線程單元");
        translations.put("block.sakuramemorial.permafrost_pantheon_thread_unit_genesis", "永凍聖殿創世線程單元");
        translations.put("config.jade.plugin_sakuramemorial.permafrost_pantheon_info", "永凍聖殿資訊");
        translations.put("jei.sakuramemorial.permafrost_pantheon", "永凍聖殿");
        translations.put("jei.sakuramemorial.multiblocks", "多方塊材料清單");
        translations.put("jei.sakuramemorial.multiblocks.name.spire", "星界聚能塔");
        translations.put("jei.sakuramemorial.multiblocks.name.pantheon", "永凍聖殿");
        translations.put("jei.sakuramemorial.multiblocks.name.planisphere", "織夢星盤");
        translations.put("jei.sakuramemorial.multiblocks.name.wonderland", "繁櫻幻夢仙境");
        translations.put("jei.sakuramemorial.multiblocks.btn.reset", "最低");
        translations.put("jei.sakuramemorial.multiblocks.tip.reset", "重置為最低可成型配置");
        translations.put("jei.sakuramemorial.multiblocks.tier.none", "無");
        translations.put("jei.sakuramemorial.multiblocks.tier.sakura", "繁櫻");
        translations.put("jei.sakuramemorial.multiblocks.tier.glacial", "霜華");
        translations.put("jei.sakuramemorial.multiblocks.tier.astral", "星宇");
        translations.put("jei.sakuramemorial.multiblocks.tier.memorial", "幻憶");
        translations.put("jei.sakuramemorial.multiblocks.tier.miracle", "奇蹟");
        translations.put("jei.sakuramemorial.multiblocks.tier.fathomless", "溟瀚");
        translations.put("jei.sakuramemorial.multiblocks.tier.genesis", "創世");
        translations.put("jei.sakuramemorial.multiblocks.lbl.coolant", "冷卻液");
        translations.put("jei.sakuramemorial.multiblocks.lbl.solid", "固體燃料");
        translations.put("jei.sakuramemorial.multiblocks.lbl.fluid", "流體燃料");
        translations.put("jei.sakuramemorial.multiblocks.lbl.chem", "化學燃料");
        translations.put("jei.sakuramemorial.multiblocks.lbl.download", "下載");
        translations.put("jei.sakuramemorial.multiblocks.lbl.upload", "上傳");
        translations.put("jei.sakuramemorial.multiblocks.lbl.speed", "速度");
        translations.put("jei.sakuramemorial.multiblocks.lbl.parallel", "並行");
        translations.put("jei.sakuramemorial.multiblocks.lbl.thread", "線程");
        translations.put("jei.sakuramemorial.multiblocks.lbl.storage", "算力");
        translations.put("jei.sakuramemorial.multiblocks.lbl.pattern", "樣板");
        translations.put("jei.sakuramemorial.multiblocks.lbl.module", "模塊");
        translations.put("jei.sakuramemorial.multiblocks.lbl.catalyst", "催化");
        translations.put("jei.sakuramemorial.multiblocks.lbl.item_in", "物入");
        translations.put("jei.sakuramemorial.multiblocks.lbl.item_out", "物出");
        translations.put("jei.sakuramemorial.multiblocks.lbl.fluid_in", "液入");
        translations.put("jei.sakuramemorial.multiblocks.lbl.fluid_out", "液出");
        translations.put("jei.sakuramemorial.multiblocks.lbl.bays", "槽位");
        translations.put("jei.sakuramemorial.multiblocks.on", "開");
        translations.put("jei.sakuramemorial.multiblocks.off", "關");
        translations.put("jei.sakuramemorial.multiblocks.tip.tier", "左鍵切換下一階 · 右鍵切換上一階");
        translations.put("jei.sakuramemorial.multiblocks.tip.toggle", "點擊切換是否安裝此選配單元");
        translations.put("jei.sakuramemorial.multiblocks.tip.count", "左鍵 +1 · 右鍵 -1 · Shift ×10");
        translations.put("jei.sakuramemorial.multiblocks.tip.spire_ae_cnt", "AE 能量單元數量（創世級鎖定為 1）。左鍵 +1 / 右鍵 -1 / Shift ×10");
        translations.put("jei.sakuramemorial.multiblocks.tip.spire_fe_cnt", "FE 能量單元數量（創世級鎖定為 1）。左鍵 +1 / 右鍵 -1 / Shift ×10");
        translations.put("jei.sakuramemorial.multiblocks.tip.bays", "已佔用的功能槽位總數（其餘自動填空白單元）");
        translations.put("jei.sakuramemorial.multiblocks.tip.book_output", "以多方塊命名的清單成書，供 JEI 假合成與 AE2 樣板下單");
        translations.put("jei.sakuramemorial.multiblocks.book_label", "清單書");
        translations.put("jei.sakuramemorial.multiblocks.book.size", "尺寸: %s");
        translations.put("jei.sakuramemorial.multiblocks.book.materials_header", "材料清單 (%s/%s)");
        translations.put("jei.sakuramemorial.multiblocks.footer", "左鍵:+1 / 右鍵:-1 · Shift:×10");
        translations.put("jei.sakuramemorial.multiblocks.btn.preview3d", "3D");
        translations.put("jei.sakuramemorial.multiblocks.btn.materials", "材料");
        translations.put("jei.sakuramemorial.multiblocks.btn.reset_view", "重設");
        translations.put("jei.sakuramemorial.multiblocks.tip.preview3d", "切換互動式 3D 多方塊投影");
        translations.put("jei.sakuramemorial.multiblocks.tip.materials", "返回材料清單與功能單元配置");
        translations.put("jei.sakuramemorial.multiblocks.tip.reset_view", "重設視角、縮放、平移與分層切片");
        translations.put("jei.sakuramemorial.multiblocks.preview.auto_on", "↻ 旋轉");
        translations.put("jei.sakuramemorial.multiblocks.preview.auto_off", "⏸ 暫停");
        translations.put("jei.sakuramemorial.multiblocks.preview.tip_auto", "開關自動旋轉預覽");
        translations.put("jei.sakuramemorial.multiblocks.preview.mode_all", "全部");
        translations.put("jei.sakuramemorial.multiblocks.preview.mode_cut", "剖面 ≤Y");
        translations.put("jei.sakuramemorial.multiblocks.preview.mode_single", "單層 =Y");
        translations.put("jei.sakuramemorial.multiblocks.preview.tip_slice_mode", "切換分層模式：完整 / 剖面 (≤Y) / 單層 (=Y)");
        translations.put("jei.sakuramemorial.multiblocks.preview.tip_layer_step", "調整顯示層高（Shift: ±5 · 視口內 Shift+滾輪）");
        translations.put("jei.sakuramemorial.multiblocks.preview.tip_layer_reset", "點擊恢復顯示全部層");
        translations.put("jei.sakuramemorial.multiblocks.preview.tip_zoom", "縮放預覽（也可在視口內滾動滾輪）");
        translations.put("jei.sakuramemorial.multiblocks.preview.hint", "左鍵拖曳: 旋轉 · 右鍵拖曳: 平移 · 滾輪: 縮放 · Shift+滾輪: 分層");
        translations.put("jei.sakuramemorial.multiblocks.preview.blocks", "%s 方塊");
        translations.put("gui.sakuramemorial.pantheon.tier.none", "基礎");
        translations.put("gui.sakuramemorial.pantheon.tier.sakura", "繁櫻階");
        translations.put("gui.sakuramemorial.pantheon.tier.glacial", "霜華階");
        translations.put("gui.sakuramemorial.pantheon.tier.astral", "星宇階");
        translations.put("gui.sakuramemorial.pantheon.tier.memorial", "幻憶階");
        translations.put("gui.sakuramemorial.pantheon.tier.miracle", "奇蹟階");
        translations.put("gui.sakuramemorial.pantheon.tier.fathomless", "溟瀚階");
        translations.put("gui.sakuramemorial.pantheon.tier.genesis", "創世級");
        translations.put("gui.sakuramemorial.pantheon.status.formed", "結構狀態: 已成型");
        translations.put("gui.sakuramemorial.pantheon.status.unformed", "結構狀態: 未成型");
        translations.put("gui.sakuramemorial.pantheon.unformed_hint", "請依藍圖完整搭建永凍聖殿（43×35×47）以啟用。");
        translations.put("gui.sakuramemorial.pantheon.stat.speed", "速度: %s (%s)");
        translations.put("gui.sakuramemorial.pantheon.stat.parallel", "並行: %s (%s)");
        translations.put("gui.sakuramemorial.pantheon.stat.thread", "線程: %s (%s)");
        translations.put("gui.sakuramemorial.pantheon.stat.units", "樣板單元: %s（%s格）| 模塊單元: %s");
        translations.put("gui.sakuramemorial.pantheon.energy.network_header", "ME 網路總電量");
        translations.put("gui.sakuramemorial.pantheon.energy.reserve_label", "至少保留: %s AE");
        translations.put("gui.sakuramemorial.pantheon.energy.no_network", "未連接有效 ME 網路");
        translations.put("gui.sakuramemorial.pantheon.energy.bar_tip", "ME 網路電量: %s / %s AE");
        translations.put("gui.sakuramemorial.pantheon.energy.reserve_tip", "保留底線: %s AE（僅使用超出部分）");
        translations.put("gui.sakuramemorial.pantheon.tasks.header", "當前製作中的配方 (%s / %s 線程)");
        translations.put("gui.sakuramemorial.pantheon.tasks.idle", "待機中 — 等待 ME 樣板下單或輸入單元手動投入原料。");
        translations.put("gui.sakuramemorial.pantheon.tasks.blocked_ae", "阻塞：ME 網路儲存空間不足");
        translations.put("gui.sakuramemorial.pantheon.tasks.blocked_io", "阻塞：輸出單元空間不足");
        translations.put("gui.sakuramemorial.pantheon.tasks.waiting_power", "等待供電中");
        translations.put("gui.sakuramemorial.pantheon.terminal_slots", "樣板單元: %s（共 %s 格）");
        translations.put("gui.sakuramemorial.pantheon.expected.shrine_wall", "樣板單元、模塊單元、催化劑單元或空白單元");
        translations.put("gui.sakuramemorial.pantheon.pattern_status.invalid", "非法／不支援的聖殿處理樣板");
        translations.put("gui.sakuramemorial.pantheon.pattern_status.missing_module", "模塊單元中缺少所需模塊");
        translations.put("gui.sakuramemorial.pantheon.pattern_status.missing_catalyst", "催化劑單元中缺少所需催化劑");
        translations.put("gui.sakuramemorial.pantheon.expected.fluid_input", "流體輸入單元、空白單元或外殼");
        translations.put("gui.sakuramemorial.pantheon.expected.item_input", "物品輸入單元、空白單元或外殼");
        translations.put("gui.sakuramemorial.pantheon.expected.item_output", "物品輸出單元、空白單元或外殼");
        translations.put("gui.sakuramemorial.pantheon.expected.fluid_output", "流體輸出單元、空白單元或外殼");
        translations.put("gui.sakuramemorial.pantheon.expected.anchor_slot", "錨點單元、空白單元或外殼");
        translations.put("gui.sakuramemorial.pantheon.expected.perf_slot", "速度／並行／線程／上傳／鏈結／錨點單元（各至多1個）或空白單元");
        translations.put("gui.sakuramemorial.pantheon.expected.addon_perf_slot", "閃電坍縮矩陣／倍增單元（各至多1個，左右可互換）、空白單元或外殼");
        translations.put("gui.sakuramemorial.pantheon.expected.quantum_access", "空氣、地板門或任意方塊（量子艙室上方入口）");
        translations.put("gui.sakuramemorial.pantheon.error.block_mismatch", "位置 %s 方塊不符：應為 %s");
        translations.put("gui.sakuramemorial.pantheon.error.duplicate_io", "在 %s 偵測到重複的輸入/輸出單元（%s）——每種 I/O 單元至多放置 1 個！");
        translations.put("gui.sakuramemorial.pantheon.error.duplicate_perf", "在 %s 偵測到重複的功能單元（%s）——每類僅允許放置 1 個最高級單元！");
        translations.put("gui.sakuramemorial.pantheon.jade.tiers", "速度 %s(%s) | 並行 %s(%s) | 線程 %s(%s)");
        translations.put("gui.sakuramemorial.pantheon.jade.network_energy", "ME 電量: %s / %s AE（保留: %s）");
        translations.put("gui.sakuramemorial.pantheon.jade.module_units", "模塊單元: %s (%s/%s)");
        translations.put("gui.sakuramemorial.pantheon.jade.catalyst_units", "催化劑單元: %s (%s/%s)");
        translations.put("gui.sakuramemorial.multiblock.jade.formed", "結構：已成型");
        translations.put("gui.sakuramemorial.multiblock.jade.unformed", "結構：未成型");
        translations.put("gui.sakuramemorial.multiblock.jade.pattern_units", "樣板單元: %s (%s/%s)");
        translations.put("gui.sakuramemorial.multiblock.jade.this_unit", "當前單元: %s/%s");
        translations.put("gui.sakuramemorial.multiblock.jade.me_energy", "ME 電量：%s / %s AE（%s）");
        translations.put("gui.sakuramemorial.multiblock.jade.me_energy_infinite", "ME 電量：∞ / ∞ AE");
        translations.put("gui.sakuramemorial.planisphere.jade.pool", "算力池：%s");
        translations.put("gui.sakuramemorial.planisphere.jade.threads", "線程：%s");
        translations.put("gui.sakuramemorial.mnemosyne.jade.channels", "頻道容量：%s");
        translations.put("gui.sakuramemorial.pantheon.jei.speed_by_tier", "耗時：250t → 0t（由速度單元決定）");
        translations.put("gui.sakuramemorial.pantheon.jei.tier_time_tip", "基礎 250t | 繁櫻 200t | 霜華 160t | 星宇 100t | 幻憶 50t | 奇蹟 5t | 溟瀚 1t | 創世 0t(×4)");
        translations.put("gui.sakuramemorial.pantheon.jei.req.fathomless_short", "滿配溟瀚+");
        translations.put("gui.sakuramemorial.pantheon.jei.req.genesis_short", "滿配創世級");
        translations.put("gui.sakuramemorial.pantheon.jei.req.fathomless_title", "需滿配永凍聖殿（溟瀚或創世級）");
        translations.put("gui.sakuramemorial.pantheon.jei.req.genesis_title", "需創世級滿配永凍聖殿");
        translations.put("gui.sakuramemorial.pantheon.jei.req.rule_no_blank", "• 不可包含任何空白單元佔位");
        translations.put("gui.sakuramemorial.pantheon.jei.req.rule_full_sides", "• 兩側 288 槽位須全數塞滿樣板／模塊／催化劑單元");
        translations.put("gui.sakuramemorial.pantheon.jei.req.rule_no_io", "• 不可包含物品／流體 I/O 單元（前排請用外殼）");
        translations.put("gui.sakuramemorial.pantheon.jei.req.no_multiplier", "• 特例產物：不觸發創世速度 ×4 倍率");
        translations.put("gui.sakuramemorial.pantheon.jei.min_tier_short", "等級要求：%s");
        translations.put("gui.sakuramemorial.pantheon.jei.min_tier_title", "需要聖殿等級：%s+");
        translations.put("gui.sakuramemorial.pantheon.jei.min_tier_desc", "• 速度、並行、線程單元均需達到至少 %s。");
        translations.put("gui.sakuramemorial.pantheon.jei.basic_title", "需要聖殿等級：基礎");
        translations.put("gui.sakuramemorial.pantheon.jei.basic_desc", "• 任意已成型的永凍聖殿均可合成。");

        // 織夢星盤（終局動態分裂合成 CPU 多方塊結構，緊接永凍聖殿之後）
        translations.put("block.sakuramemorial.somnium_planisphere_casing", "織夢星盤外殼");
        translations.put("block.sakuramemorial.somnium_planisphere_core", "織夢星盤核心");
        translations.put("block.sakuramemorial.somnium_planisphere_blank_unit", "織夢星盤空白單元");
        translations.put("block.sakuramemorial.somnium_planisphere_storage_unit_sakura", "織夢星盤繁櫻算力單元");
        translations.put("block.sakuramemorial.somnium_planisphere_storage_unit_glacial", "織夢星盤霜華算力單元");
        translations.put("block.sakuramemorial.somnium_planisphere_storage_unit_astral", "織夢星盤星宇算力單元");
        translations.put("block.sakuramemorial.somnium_planisphere_storage_unit_memorial", "織夢星盤幻憶算力單元");
        translations.put("block.sakuramemorial.somnium_planisphere_storage_unit_miracle", "織夢星盤奇蹟算力單元");
        translations.put("block.sakuramemorial.somnium_planisphere_storage_unit_fathomless", "織夢星盤溟瀚算力單元");
        translations.put("block.sakuramemorial.somnium_planisphere_storage_unit_genesis", "織夢星盤創世算力單元");
        translations.put("block.sakuramemorial.somnium_planisphere_parallel_unit_sakura", "織夢星盤繁櫻並行單元");
        translations.put("block.sakuramemorial.somnium_planisphere_parallel_unit_glacial", "織夢星盤霜華並行單元");
        translations.put("block.sakuramemorial.somnium_planisphere_parallel_unit_astral", "織夢星盤星宇並行單元");
        translations.put("block.sakuramemorial.somnium_planisphere_parallel_unit_memorial", "織夢星盤幻憶並行單元");
        translations.put("block.sakuramemorial.somnium_planisphere_parallel_unit_miracle", "織夢星盤奇蹟並行單元");
        translations.put("block.sakuramemorial.somnium_planisphere_parallel_unit_fathomless", "織夢星盤溟瀚並行單元");
        translations.put("block.sakuramemorial.somnium_planisphere_parallel_unit_genesis", "織夢星盤創世並行單元");
        translations.put("block.sakuramemorial.somnium_planisphere_thread_unit", "織夢星盤線程單元");
        translations.put("block.sakuramemorial.somnium_planisphere_link_unit", "織夢星盤鏈結單元");
        translations.put("block.sakuramemorial.somnium_planisphere_anchor_unit", "織夢星盤錨點單元");
        translations.put("block.sakuramemorial.somnium_planisphere_ignore_component_unit", "織夢星盤無視組件單元");
        translations.put("gui.sakuramemorial.planisphere.ignore_unit.clear", "清空");
        translations.put("gui.sakuramemorial.planisphere.ignore_unit.slot_empty_hint", "手持物品點擊、Shift+點擊背包物品，或從 JEI 拖入");
        translations.put("gui.sakuramemorial.planisphere.ignore_unit.slot_clear_hint", "右鍵或空手點擊可清除此槽位");
        translations.put("gui.sakuramemorial.planisphere.ignore_unit.exclude_modules_hint", "無法加入本模組的任何模塊");
        translations.put("config.jade.plugin_sakuramemorial.somnium_planisphere_info", "織夢星盤資訊");
        translations.put("gui.sakuramemorial.planisphere.tier.none", "基礎");
        translations.put("gui.sakuramemorial.planisphere.tier.sakura", "繁櫻階");
        translations.put("gui.sakuramemorial.planisphere.tier.glacial", "霜華階");
        translations.put("gui.sakuramemorial.planisphere.tier.astral", "星宇階");
        translations.put("gui.sakuramemorial.planisphere.tier.memorial", "幻憶階");
        translations.put("gui.sakuramemorial.planisphere.tier.miracle", "奇蹟階");
        translations.put("gui.sakuramemorial.planisphere.tier.fathomless", "溟瀚階");
        translations.put("gui.sakuramemorial.planisphere.tier.genesis", "創世級");
        translations.put("gui.sakuramemorial.planisphere.status.formed", "結構狀態: 已成型");
        translations.put("gui.sakuramemorial.planisphere.status.unformed", "結構狀態: 未成型");
        translations.put("gui.sakuramemorial.planisphere.unformed_hint", "請依藍圖完整搭建織夢星盤（45×27×45）以啟用。");
        translations.put("gui.sakuramemorial.planisphere.stat.parallel", "並行處理: %s (%s)");
        translations.put("gui.sakuramemorial.planisphere.stat.threads", "活躍線程: %s / %s");
        translations.put("gui.sakuramemorial.planisphere.stat.power", "當前耗電: %s AE/t");
        translations.put("gui.sakuramemorial.planisphere.stat.storage_units", "算力單元: %s（%s）");
        translations.put("gui.sakuramemorial.planisphere.storage.header", "共享算力池（動態分裂子 CPU）");
        translations.put("gui.sakuramemorial.planisphere.storage.available", "可用算力: %s / %s");
        translations.put("gui.sakuramemorial.planisphere.storage.infinite", "∞ 無限算力池（溟瀚階 — 永不扣減）");
        translations.put("gui.sakuramemorial.planisphere.storage.genesis", "∞+ 超越算力池（創世級 — 永不扣減）");
        translations.put("gui.sakuramemorial.planisphere.storage.none", "0 B（請於內環槽位安裝算力單元）");
        translations.put("gui.sakuramemorial.planisphere.mode.label", "接單模式: %s");
        translations.put("gui.sakuramemorial.planisphere.mode.any", "全部允許");
        translations.put("gui.sakuramemorial.planisphere.mode.player", "僅限玩家");
        translations.put("gui.sakuramemorial.planisphere.mode.machine", "僅限機器");
        translations.put("gui.sakuramemorial.planisphere.cancel_all", "取消全部任務");
        translations.put("gui.sakuramemorial.planisphere.subcpus.header", "運行中的分裂子 CPU (%s)");
        translations.put("gui.sakuramemorial.planisphere.subcpus.idle", "待機中 — 等待 AE2 合成下單（待機功耗 100 AE/t）。");
        translations.put("gui.sakuramemorial.planisphere.draining", "正在將物品歸還至 ME 網路...");
        translations.put("gui.sakuramemorial.planisphere.expected.unit_slot", "織夢星盤功能單元或空白單元");
        translations.put("gui.sakuramemorial.planisphere.expected.anchor_slot", "錨點單元、空白單元或外殼");
        translations.put("gui.sakuramemorial.planisphere.expected.quantum_access", "空氣、地板門或任意方塊（量子艙室上方入口）");
        translations.put("gui.sakuramemorial.planisphere.error.block_mismatch", "位置 %s 方塊不符：應為 %s");
        translations.put("gui.sakuramemorial.planisphere.error.fathomless_exclusive", "算力單元排布不合法：溟瀚階算力單元嚴格互斥，整座多方塊僅允許存在這 1 個算力單元（當前共偵測到 %s 個）！");
        translations.put("gui.sakuramemorial.planisphere.error.genesis_exclusive", "算力單元排布不合法：創世級算力單元嚴格互斥，整座多方塊僅允許存在這 1 個算力單元（當前共偵測到 %s 個）！");
        translations.put("gui.sakuramemorial.planisphere.error.storage_overflow", "算力單元總容量超上限（%s）：當前累計 %s 超過了下一階單顆上限 %s！");
        translations.put("gui.sakuramemorial.planisphere.jade.stats", "算力 %s | 並行 %s | 線程 %s");
        translations.put("gui.sakuramemorial.planisphere.storage.infinite_long", "%s B（溟瀚階 — 永不扣減）");
        translations.put("gui.sakuramemorial.planisphere.rail.title", "CPU 列表（%s 分裂）");
        translations.put("gui.sakuramemorial.planisphere.rail.main", "星盤主核心");
        translations.put("gui.sakuramemorial.planisphere.rail.empty", "暫無分裂任務");
        translations.put("gui.sakuramemorial.planisphere.open_order", "星盤下單");
        translations.put("gui.sakuramemorial.planisphere.hook.order", "★ 星盤");
        translations.put("gui.sakuramemorial.planisphere.hook.order_tip", "開啟織夢星盤 330×260 專屬下單介面（支援循環合成）");
        translations.put("gui.sakuramemorial.planisphere.hook.status", "★ 星盤");
        translations.put("gui.sakuramemorial.planisphere.hook.status_tip", "開啟織夢星盤 427×226 專屬任務狀態介面");
        translations.put("gui.sakuramemorial.planisphere.confirm.title", "織夢星盤 — 合成下單確認");
        translations.put("gui.sakuramemorial.planisphere.confirm.search_hint", "搜尋可合成產物...");
        translations.put("gui.sakuramemorial.planisphere.confirm.pick_item", "選擇產物");
        translations.put("gui.sakuramemorial.planisphere.confirm.view_plan", "檢視計畫");
        translations.put("gui.sakuramemorial.planisphere.confirm.picker_hint", "選擇要透過星盤合成的 ME 產物：");
        translations.put("gui.sakuramemorial.planisphere.confirm.no_craftables", "目前 ME 網路找不到可用樣板。");
        translations.put("gui.sakuramemorial.planisphere.confirm.report_hdr", "材料與步驟清單 (%s)");
        translations.put("gui.sakuramemorial.planisphere.confirm.no_plan", "尚未產生合成計畫。");
        translations.put("gui.sakuramemorial.planisphere.confirm.cycles_title", "循環路徑 (%s)");
        translations.put("gui.sakuramemorial.planisphere.confirm.no_cycles", "未使用循環合成（標準無環 DAG 計畫）。");
        translations.put("gui.sakuramemorial.planisphere.confirm.cycles_disabled", "已關閉循環合成。");
        translations.put("gui.sakuramemorial.planisphere.confirm.cpu_line", "並行: %s | 算力: %s");
        translations.put("gui.sakuramemorial.planisphere.confirm.bytes_line", "所需算力: %s");
        translations.put("gui.sakuramemorial.planisphere.confirm.back", "返回");
        translations.put("gui.sakuramemorial.planisphere.confirm.replan", "重算");
        translations.put("gui.sakuramemorial.planisphere.confirm.cycle_on", "循環: 開");
        translations.put("gui.sakuramemorial.planisphere.confirm.cycle_off", "循環: 關");
        translations.put("gui.sakuramemorial.planisphere.confirm.start", "開始");
        translations.put("gui.sakuramemorial.planisphere.confirm.err_missing", "缺少材料或種子");
        translations.put("gui.sakuramemorial.planisphere.confirm.err_offline", "ME 網路離線");
        translations.put("message.sakuramemorial.planisphere.none_online", "目前 ME 網路未偵測到已成型且在線的織夢星盤。");

        // 繁櫻幻夢仙境（終局分子裝配樣板矩陣多方塊結構，緊接織夢星盤之後）
        translations.put("block.sakuramemorial.sakura_wonderland_border_block", "繁櫻幻夢仙境邊境方塊");
        translations.put("block.sakuramemorial.sakura_wonderland_border_barrier", "繁櫻幻夢仙境邊境屏障");
        translations.put("block.sakuramemorial.sakura_wonderland_core", "繁櫻幻夢仙境核心");
        translations.put("block.sakuramemorial.sakura_wonderland_blank_unit", "繁櫻幻夢仙境空白單元");
        translations.put("block.sakuramemorial.sakura_wonderland_pattern_unit", "繁櫻幻夢仙境樣板單元");
        translations.put("block.sakuramemorial.sakura_wonderland_upload_unit", "繁櫻幻夢仙境上傳單元");
        translations.put("block.sakuramemorial.sakura_wonderland_link_unit", "繁櫻幻夢仙境鏈結單元");
        translations.put("block.sakuramemorial.sakura_wonderland_anchor_unit", "繁櫻幻夢仙境錨點單元");
        translations.put("block.sakuramemorial.sakura_wonderland_speed_unit_sakura", "繁櫻幻夢仙境繁櫻速度單元");
        translations.put("block.sakuramemorial.sakura_wonderland_speed_unit_glacial", "繁櫻幻夢仙境霜華速度單元");
        translations.put("block.sakuramemorial.sakura_wonderland_speed_unit_astral", "繁櫻幻夢仙境星宇速度單元");
        translations.put("block.sakuramemorial.sakura_wonderland_speed_unit_memorial", "繁櫻幻夢仙境幻憶速度單元");
        translations.put("block.sakuramemorial.sakura_wonderland_speed_unit_miracle", "繁櫻幻夢仙境奇蹟速度單元");
        translations.put("block.sakuramemorial.sakura_wonderland_speed_unit_fathomless", "繁櫻幻夢仙境溟瀚速度單元");
        translations.put("block.sakuramemorial.sakura_wonderland_speed_unit_genesis", "繁櫻幻夢仙境創世速度單元");
        translations.put("block.sakuramemorial.sakura_wonderland_parallel_unit_sakura", "繁櫻幻夢仙境繁櫻並行單元");
        translations.put("block.sakuramemorial.sakura_wonderland_parallel_unit_glacial", "繁櫻幻夢仙境霜華並行單元");
        translations.put("block.sakuramemorial.sakura_wonderland_parallel_unit_astral", "繁櫻幻夢仙境星宇並行單元");
        translations.put("block.sakuramemorial.sakura_wonderland_parallel_unit_memorial", "繁櫻幻夢仙境幻憶並行單元");
        translations.put("block.sakuramemorial.sakura_wonderland_parallel_unit_miracle", "繁櫻幻夢仙境奇蹟並行單元");
        translations.put("block.sakuramemorial.sakura_wonderland_parallel_unit_fathomless", "繁櫻幻夢仙境溟瀚並行單元");
        translations.put("block.sakuramemorial.sakura_wonderland_parallel_unit_genesis", "繁櫻幻夢仙境創世並行單元");
        translations.put("block.sakuramemorial.sakura_wonderland_thread_unit_sakura", "繁櫻幻夢仙境繁櫻線程單元");
        translations.put("block.sakuramemorial.sakura_wonderland_thread_unit_glacial", "繁櫻幻夢仙境霜華線程單元");
        translations.put("block.sakuramemorial.sakura_wonderland_thread_unit_astral", "繁櫻幻夢仙境星宇線程單元");
        translations.put("block.sakuramemorial.sakura_wonderland_thread_unit_memorial", "繁櫻幻夢仙境幻憶線程單元");
        translations.put("block.sakuramemorial.sakura_wonderland_thread_unit_miracle", "繁櫻幻夢仙境奇蹟線程單元");
        translations.put("block.sakuramemorial.sakura_wonderland_thread_unit_fathomless", "繁櫻幻夢仙境溟瀚線程單元");
        translations.put("block.sakuramemorial.sakura_wonderland_thread_unit_genesis", "繁櫻幻夢仙境創世線程單元");
        translations.put("config.jade.plugin_sakuramemorial.sakura_wonderland_info", "繁櫻幻夢仙境資訊");
        translations.put("gui.sakuramemorial.wonderland.tier.none", "基礎");
        translations.put("gui.sakuramemorial.wonderland.tier.sakura", "繁櫻階");
        translations.put("gui.sakuramemorial.wonderland.tier.glacial", "霜華階");
        translations.put("gui.sakuramemorial.wonderland.tier.astral", "星宇階");
        translations.put("gui.sakuramemorial.wonderland.tier.memorial", "幻憶階");
        translations.put("gui.sakuramemorial.wonderland.tier.miracle", "奇蹟階");
        translations.put("gui.sakuramemorial.wonderland.tier.fathomless", "溟瀚階");
        translations.put("gui.sakuramemorial.wonderland.tier.genesis", "創世級");
        translations.put("gui.sakuramemorial.wonderland.vfx.on", "特效: 開");
        translations.put("gui.sakuramemorial.wonderland.vfx.off", "特效: 關");
        translations.put("gui.sakuramemorial.wonderland.reserve_short", "保留: %s");
        translations.put("gui.sakuramemorial.wonderland.status.formed", "結構狀態: 已成型");
        translations.put("gui.sakuramemorial.wonderland.status.unformed", "結構狀態: 未成型");
        translations.put("gui.sakuramemorial.wonderland.unformed_hint", "請依藍圖完整搭建繁櫻幻夢仙境（31×29×31）以啟用。");
        translations.put("gui.sakuramemorial.wonderland.stat.speed", "速度: %s (%s)");
        translations.put("gui.sakuramemorial.wonderland.stat.parallel", "並行: %s");
        translations.put("gui.sakuramemorial.wonderland.stat.thread", "線程: %s/%s");
        translations.put("gui.sakuramemorial.wonderland.stat.patterns", "合法樣板: %s / %s（%s 單元）");
        translations.put("gui.sakuramemorial.wonderland.upload.on", "自動上傳: 開啟");
        translations.put("gui.sakuramemorial.wonderland.upload.off", "自動上傳: 未安裝");
        translations.put("gui.sakuramemorial.wonderland.catalysis.on", "泣雪催化: 開啟");
        translations.put("gui.sakuramemorial.wonderland.catalysis.off", "泣雪催化: 關閉");
        translations.put("gui.sakuramemorial.wonderland.catalysis.disabled", "泣雪催化: 已停用");
        translations.put("gui.sakuramemorial.wonderland.catalysis.disabled_tip", "伺服器設定已禁止使用泣雪結晶催化。");
        translations.put("gui.sakuramemorial.wonderland.catalysis.tip_1", "泣雪結晶催化（每次合成消耗 100 泣雪結晶）");
        translations.put("gui.sakuramemorial.wonderland.catalysis.tip_2", "目前 ME 網路庫存: %s 泣雪結晶");
        translations.put("gui.sakuramemorial.wonderland.catalysis.tip_3", "T0–T5 視作下一階（不足 100 自動回退）；T6 不消耗；T5 催化至 1t 仍走常規模擬。");
        translations.put("gui.sakuramemorial.wonderland.clear_illegal", "清除非法樣板 (%s)");
        translations.put("gui.sakuramemorial.wonderland.clear_illegal.tip_1", "一鍵取出全部非法／失效樣板至玩家背包");
        translations.put("gui.sakuramemorial.wonderland.clear_illegal.tip_2", "背包滿時掉落於腳下，並即時刷新 ME 網路樣板快取。");
        translations.put("gui.sakuramemorial.wonderland.byproduct", "繁櫻幻憶副產物：%s/%s（+%s） | 累計產出：%s");
        translations.put("gui.sakuramemorial.wonderland.byproduct.total", "累計產出：%s");
        translations.put("gui.sakuramemorial.wonderland.deposit_short", "存入");
        translations.put("gui.sakuramemorial.wonderland.deposit.tip_1", "快捷存入分子裝配樣板");
        translations.put("gui.sakuramemorial.wonderland.deposit.tip_2", "點擊或 Shift 點擊放入樣板，自動去重並分配至空樣板單元。");
        translations.put("gui.sakuramemorial.wonderland.tasks.header", "運行中的裝配線程 (%s)");
        translations.put("gui.sakuramemorial.wonderland.tasks.idle", "待機中 — 等待 ME 分子裝配下單（待機功耗 100 AE/t）。");
        translations.put("gui.sakuramemorial.wonderland.terminal_slots", "%s 個樣板單元（共 %s 格）");
        translations.put("gui.sakuramemorial.wonderland.expected.func_slot", "繁櫻幻夢仙境速度／並行／線程／上傳／連結／錨點單元（各至多1個）、空白單元或邊界方塊");
        translations.put("gui.sakuramemorial.wonderland.error.duplicate_func", "在 %s 偵測到重複的功能單元（%s）——每類僅允許放置 1 個！");
        translations.put("gui.sakuramemorial.wonderland.expected.speed_slot", "繁櫻幻夢仙境速度單元（T1–T6）或空白單元");
        translations.put("gui.sakuramemorial.wonderland.expected.parallel_slot", "繁櫻幻夢仙境並行單元（T1–T6）或空白單元");
        translations.put("gui.sakuramemorial.wonderland.expected.thread_slot", "繁櫻幻夢仙境線程單元（T1–T6）或空白單元");
        translations.put("gui.sakuramemorial.wonderland.expected.upload_slot", "繁櫻幻夢仙境上傳單元或空白單元");
        translations.put("gui.sakuramemorial.wonderland.expected.pattern_slot", "繁櫻幻夢仙境樣板單元或空白單元");
        translations.put("gui.sakuramemorial.wonderland.expected.anchor_slot", "錨點單元、空白單元或黃綠色染色玻璃");
        translations.put("gui.sakuramemorial.wonderland.expected.quantum_access", "空氣、地板門或任意方塊（量子艙室前方入口）");
        translations.put("gui.sakuramemorial.wonderland.error.block_mismatch", "位置 %s 方塊不符：應為 %s");
        translations.put("gui.sakuramemorial.wonderland.jade.stats", "速度 %s | 並行 %s | 線程 %s");
        translations.put("gui.sakuramemorial.wonderland.jade.byproduct", "繁櫻幻憶副產物：%s/%s（+%s）");
        translations.put("gui.sakuramemorial.wonderland.jade.patterns", "樣板 %s/%s | 副產物 %s/%s");
        translations.put("gui.sakuramemorial.wonderland.jade.illegal", "已隔離非法樣板: %s");
        translations.put("message.sakuramemorial.wonderland.duplicate_pattern", "樣板已存在：仙境內已有輸入與輸出完全一致的樣板，已拒絕重複放入！");
        translations.put("message.sakuramemorial.wonderland.invalid_pattern", "不支援或失效的樣板：僅接受合法的分子裝配樣板。");
        translations.put("message.sakuramemorial.wonderland.pattern_units_full", "所有已安裝的繁櫻幻夢仙境樣板單元均已滿！");
        translations.put("message.sakuramemorial.wonderland.not_formed", "繁櫻幻夢仙境尚未成型。");
        translations.put("message.sakuramemorial.wonderland.pattern_deposited", "已成功將樣板存入繁櫻幻夢仙境樣板單元。");
        translations.put("message.sakuramemorial.wonderland.no_illegal_patterns", "所有已存樣板均合法，無需清理。");
        translations.put("message.sakuramemorial.wonderland.cleared_illegal_patterns", "已從繁櫻幻夢仙境清除 %s 張非法樣板。");

        translations.forEach(this::add);
        addDualModuleTranslations(false, true);
        addMnemosyneTranslations(false, true);
        addLocalizedUiTranslations(false, true);
        addConfigTranslations(false, true);
        addAdvancementTranslations(false, true);
    }

    private void addAdvancementTranslations(boolean zhCn, boolean zhTw) {
        addAdv("root", zhCn, zhTw,
                "AE2: Sakura Memorial",
                "When the first cherry blossom drifts into the sea of stars, sealed memories and dreams begin to whisper.",
                "繁樱幻忆",
                "当第一片樱花落入星海，被封存的往昔与梦境便开始低语。",
                "繁櫻幻憶",
                "當第一片櫻花落入星海，被封存的往昔與夢境便開始低語。");

        // Branch 1: Worldgen Structures
        addAdv("visit_sakura_memorial_hall", zhCn, zhTw,
                "Sakura Memorial Hall",
                "Beneath falling petals stands a quiet hall, holding the earliest echoes of a forgotten era.",
                "樱花纪念馆",
                "漫天花雨之下，一座静谧殿堂封存着旧时代最初的回响。",
                "櫻花紀念館",
                "漫天花雨之下，一座靜謐殿堂封存著舊時代最初的迴響。");
        addAdv("visit_polar_observatory", zhCn, zhTw,
                "Polar Observatory",
                "Where snow never melts, ancient lenses still gaze upward toward a silent sky.",
                "极地观察站",
                "在永不消融的雪原尽头，古老的镜片仍在仰望寂静的苍穹。",
                "極地觀察站",
                "在永不消融的雪原盡頭，古老的鏡片仍在仰望寂靜的蒼穹。");
        addAdv("visit_lost_astral_ship", zhCn, zhTw,
                "Lost Astral Ship",
                "A vessel fallen from the starlight sea, resting amidst ash and eternal embers.",
                "失落星界飞船",
                "一艘自星海坠落的方舟，长眠于灰烬与不熄余火之间。",
                "失落星界飛船",
                "一艘自星海墜落的方舟，長眠於灰燼與不熄餘火之間。");
        addAdv("visit_tree_of_miracles", zhCn, zhTw,
                "Tree of Miracles",
                "Beyond the void's edge, a luminous bough blooms where starlight and miracles converge.",
                "奇迹之树",
                "在虚空彼岸，一株流光巨木于星辉与奇迹交汇之处悄然盛放。",
                "奇蹟之樹",
                "在虛空彼岸，一株流光巨木於星輝與奇蹟交匯之處悄然盛放。");
        addAdv("all_structures", zhCn, zhTw,
                "Across Three Realms",
                "Every realm keeps a shard of memory; your footsteps have finally woven them into one.",
                "三界行迹",
                "三界各藏一缕残忆，而你的足迹终于将它们连成完整的星图。",
                "三界行跡",
                "三界各藏一縷殘憶，而你的足跡終於將它們連成完整的星圖。");

        // Branch 2: Core Materials & Singleblock Industry
        addAdv("sakura_ingot", zhCn, zhTw,
                "Blossoming Alloy",
                "Soft as a petal, steadfast as steel—the first ember of Sakura craftsmanship.",
                "初染繁樱",
                "柔若落英，坚如精钢——繁樱工艺由此点燃第一缕微光。",
                "初染繁櫻",
                "柔若落英，堅如精鋼——繁櫻工藝由此點燃第一縷微光。");
        addAdv("sakura_machine_core", zhCn, zhTw,
                "Sakura Core",
                "A gentle heartbeat awakens inside a crystalline frame, ready to shape matter and light.",
                "繁樱核心",
                "晶莹框架之中苏醒了一颗温柔的心跳，静候塑形万物与流光。",
                "繁櫻核心",
                "晶瑩框架之中甦醒了一顆溫柔的心跳，靜候塑形萬物與流光。");
        addAdv("sakura_generator", zhCn, zhTw,
                "Blossom Power",
                "Even in stillness, blossoms hum with quiet energy, turning embers and frost into endless current.",
                "樱能初启",
                "即便静默无声，繁樱亦流转着不息微能，将余烬与寒霜化作源源奔流。",
                "櫻能初啟",
                "即便靜默無聲，繁櫻亦流轉著不息微能，將餘燼與寒霜化作源源奔流。");
        addAdv("sakura_forger", zhCn, zhTw,
                "Modular Workshop",
                "One anvil of dreams, a hundred forms of craft—every blueprint begins here.",
                "万用模块工坊",
                "一方梦境之砧，映照百种技艺——万千造物的蓝图皆由此启程。",
                "萬用模塊工坊",
                "一方夢境之砧，映照百種技藝——萬千造物的藍圖皆由此啟程。");
        addAdv("filled_module", zhCn, zhTw,
                "Dual-Module Architecture",
                "A single engraved memory teaches steel how to remember every craft.",
                "双模块协奏",
                "一枚铭刻记忆的模块，便足以令钢铁记起世间百艺的韵律。",
                "雙模塊協奏",
                "一枚銘刻記憶的模塊，便足以令鋼鐵記起世間百藝的韻律。");
        addAdv("automation_cards", zhCn, zhTw,
                "One-Click Automation",
                "Thought travels faster than hands; with a flick of light, an entire factory falls into harmony.",
                "一键自动化工厂",
                "思绪总比双手更快；指尖微光轻拂，整座工坊便随之井然合奏。",
                "一鍵自動化工廠",
                "思緒總比雙手更快；指尖微光輕拂，整座工坊便隨之井然合奏。");
        addAdv("glacial_and_astral", zhCn, zhTw,
                "Frost & Starlight",
                "Glacial stillness meets astral brilliance—two distant realms now rest in the palm of your hand.",
                "霜华与星宇",
                "霜华的澄澈与星宇的辉光相逢，两片遥远疆域如今尽收掌心。",
                "霜華與星宇",
                "霜華的澄澈與星宇的輝光相逢，兩片遙遠疆域如今盡收掌心。");
        addAdv("sakura_memorial_alloy", zhCn, zhTw,
                "Galvanized Fusion",
                "Charged essence melds into luminous metal, bearing the weight of memories yet to come.",
                "凝能合铸",
                "流光凝能熔铸为一，化作承载未来万千记忆的璀璨合金。",
                "凝能合鑄",
                "流光凝能熔鑄為一，化作承載未來萬千記憶的璀璨合金。");
        addAdv("sakura_memorial_processor", zhCn, zhTw,
                "Memorial Logic",
                "Frost-etched circuits awaken with lucid thought, bridging crystal, starlight, and data.",
                "幻忆运算核心",
                "霜纹回路于静谧中苏醒，将水晶、星光与数据的脉络紧密相连。",
                "幻憶運算核心",
                "霜紋迴路於靜謐中甦醒，將水晶、星光與數據的脈絡緊密相連。");

        // Branch 3: 7-Tier Energy Cells & Upgrade Cards
        addAdv("energy_cell_sakura", zhCn, zhTw,
                "Sakura Reservoir",
                "A blossom-tinted vessel that cradles silent lightning without losing a single spark.",
                "樱能蓄势",
                "一枚染着樱色的容器，悄然怀抱雷霆，不令一丝星火消散。",
                "櫻能蓄勢",
                "一枚染著櫻色的容器，悄然懷抱雷霆，不令一絲星火消散。");
        addAdv("upgrade_cards_sakura", zhCn, zhTw,
                "Sevenfold Overclock",
                "The first step upon a seven-tiered stairway where time itself bends to sakura light.",
                "七阶增幅起点",
                "踏上七重辉光阶梯的第一步，时间亦开始为樱色微光折腰。",
                "七階增幅起點",
                "踏上七重輝光階梯的第一步，時間亦開始為櫻色微光折腰。");
        addAdv("energy_cell_memorial", zhCn, zhTw,
                "Hundred-Giga Vault",
                "An ocean of slumbering energy, calm as a mirror beneath a petal-strewn sky.",
                "百亿蓄能",
                "一片沉睡的澎湃能海，在落樱天幕下却静谧如镜。",
                "百億蓄能",
                "一片沉睡的澎湃能海，在落櫻天幕下卻靜謐如鏡。");
        addAdv("genesis_tier_mastery", zhCn, zhTw,
                "Zero-Tick Genesis",
                "When creation finishes before a heartbeat passes, limits fade into a distant memory.",
                "创世零刻",
                "当造物在一次心跳之前便已尘埃落定，一切极限终成遥远旧梦。",
                "創世零刻",
                "當造物在一次心跳之前便已塵埃落定，一切極限終成遙遠舊夢。");

        // Branch 4: Endgame Gear & Arsenal
        addAdv("memorial_staff", zhCn, zhTw,
                "Lossless Relocation",
                "Even things meant to remain untouched yield gently to the memory of where they belong.",
                "无损迁徙",
                "纵是世间最顽固不移之物，亦愿在幻忆轻触下安然迁徙。",
                "無損遷徙",
                "縱是世間最頑固不移之物，亦願在幻憶輕觸下安然遷徙。");
        addAdv("cryo_saber", zhCn, zhTw,
                "Song of the Frost Blade",
                "A silver arc splits the winter air, and a little frost spirit answers the call of the blade.",
                "霜华剑鸣",
                "银弧划破凛冬长空，而那位小小的冰精灵，亦随之回应剑锋的呼唤。",
                "霜華劍鳴",
                "銀弧劃破凜冬長空，而那位小小的冰精靈，亦隨之回應劍鋒的呼喚。");
        addAdv("aurora_bow", zhCn, zhTw,
                "Aurora Barrage",
                "Draw back a string of woven starlight and let a rain of aurora paint the horizon.",
                "棱光箭雨",
                "拉开由星辉织就的弓弦，令漫天棱光化作温柔而凌厉的箭雨。",
                "稜光箭雨",
                "拉開由星輝織就的弓弦，令漫天稜光化作溫柔而凌厲的箭雨。");
        addAdv("cosmilite_omni_tool", zhCn, zhTw,
                "Omnitool of the Cosmos",
                "Mountains part, mechanisms bow, and distance folds—all within a single cosmic instrument.",
                "寰宇万象",
                "山岩为之辟易，机巧为之俯首，距离亦随步折叠——万象尽归于一器。",
                "寰宇萬象",
                "山岩為之辟易，機巧為之俯首，距離亦隨步折疊——萬象盡歸於一器。");
        addAdv("memorial_riuri_armor", zhCn, zhTw,
                "Blessing of Dream Glass",
                "Clear as dream-glass, drifting with petals—even fate's final blow turns aside before the past.",
                "琉璃庇佑",
                "澄澈如梦中琉璃，随步飘落繁樱——纵是致命终局，亦将在往昔幻影前悄然退散。",
                "琉璃庇祐",
                "澄澈如夢中琉璃，隨步飄落繁櫻——縱是致命終局，亦將在往昔幻影前悄然退散。");

        // Branch 5: High-Tier Machines, Megastructures & Genesis Finale
        addAdv("memorial_machine_core", zhCn, zhTw,
                "Heart of Memorial",
                "A deeper resonance awakens, heralding machines born for worlds beyond the ordinary.",
                "幻忆之核",
                "更深邃的共鸣自核心泛起，宣告超越常理的高阶造物时代来临。",
                "幻憶之核",
                "更深邃的共鳴自核心泛起，宣告超越常理的高階造物時代來臨。");
        addAdv("memorial_me_network", zhCn, zhTw,
                "Sakura ME Backbone",
                "Through petal-lined conduits, memories flow effortlessly across the pulse of your network.",
                "樱色 ME 中枢",
                "樱色脉络悄然延展，让万千记忆在网络的律动中自在流淌。",
                "櫻色 ME 中樞",
                "櫻色脈絡悄然延展，讓萬千記憶在網路的律動中自在流淌。");
        addAdv("flagship_machines", zhCn, zhTw,
                "Weaving Dreams & Reality",
                "Where fluids, starlight, and grand arrays intertwine, imagination takes tangible form.",
                "织梦与构筑",
                "当流体、星辉与宏大阵列交织成网，一切幻想终将化作触手可及的现实。",
                "織夢與構築",
                "當流體、星輝與宏大陣列交織成網，一切幻想終將化作觸手可及的現實。");
        addAdv("miracle_matter", zhCn, zhTw,
                "Condensed Miracle",
                "A shimmer that should not exist—yet it rests quietly in your hands, waiting to reshape the sky.",
                "奇迹凝结",
                "一抹本不该存于世间的微光，如今却安然栖息掌心，静候重塑苍穹。",
                "奇蹟凝結",
                "一抹本不該存於世間的微光，如今卻安然棲息掌心，靜候重塑蒼穹。");
        addAdv("miracle_processor", zhCn, zhTw,
                "Miracle Circuitry",
                "Light itself learns to calculate, weaving the mind of future megastructures.",
                "奇迹运算",
                "连流光也学会了思索，为即将矗立于世的巨构编织星辰般的思绪。",
                "奇蹟運算",
                "連流光也學會了思索，為即將矗立於世的巨構編織星辰般的思緒。");
        addAdv("dreamwand", zhCn, zhTw,
                "Wand of the Architect",
                "Trace a silhouette against the clouds, and watch a dream rise stone by stone.",
                "大建筑师之杖",
                "向云端勾勒出一道虚影轮廓，静看梦中宏殿自大地拔地而起。",
                "大建築師之杖",
                "向雲端勾勒出一道虛影輪廓，靜看夢中宏殿自大地拔地而起。");
        addAdv("astral_convergence_spire", zhCn, zhTw,
                "Astral Convergence Spire",
                "A slender spire pierces the heavens, gathering the pulse of stars into a single blazing heart.",
                "星界聚能塔",
                "高耸尖塔直指苍穹，将漫天星辰的脉动尽数汇聚于炽烈核心。",
                "星界聚能塔",
                "高聳尖塔直指蒼穹，將漫天星辰的脈動盡數匯聚於熾烈核心。");
        addAdv("stellar_permafrost", zhCn, zhTw,
                "Absolute Zero Coolant",
                "Starlight frozen at the edge of absolute stillness, cooling even the fiercest astral furnace.",
                "永冻星霜",
                "凝固于绝对寂静边缘的星辉，连最炽烈的星界熔炉亦为之澄明沉静。",
                "永凍星霜",
                "凝固於絕對寂靜邊緣的星輝，連最熾烈的星界熔爐亦為之澄明沉靜。");
        addAdv("permafrost_pantheon", zhCn, zhTw,
                "Permafrost Pantheon",
                "Beneath vaults of eternal frost, all arts of creation gather in timeless silence.",
                "永冻圣殿",
                "在永恒冰晶穹顶之下，世间万般造物之艺于静谧中齐聚一堂。",
                "永凍聖殿",
                "在永恆冰晶穹頂之下，世間萬般造物之藝於靜謐中齊聚一堂。");
        addAdv("somnium_planisphere", zhCn, zhTw,
                "Somnium Planisphere",
                "Golden rings turn in midair, dividing a thousand thoughts into effortless, endless cycles.",
                "织梦星盘",
                "悬空星环徐徐流转，将千百道思绪化作生生不息的优雅循环。",
                "織夢星盤",
                "懸空星環徐徐流轉，將千百道思緒化作生生不息的優雅循環。");
        addAdv("sakura_wonderland", zhCn, zhTw,
                "Sakura Wonderland",
                "Within a fairy-tale garden of endless petals, ten thousand blueprints bloom in unison.",
                "繁樱幻梦仙境",
                "在落樱纷飞的童话花廊间，上万道蓝图如春花般齐声绽放。",
                "繁櫻幻夢仙境",
                "在落櫻紛飛的童話花廊間，上萬道藍圖如春花般齊聲綻放。");
        addAdv("infinite_cell", zhCn, zhTw,
                "Boundless Reservoir",
                "A tiny disk that holds an inexhaustible spring—take as much as you dream, and it never runs dry.",
                "无尽藏品",
                "方寸磁盘之中藏着永不枯竭的泉源——任你挥洒想象，亦永无尽头。",
                "無盡藏品",
                "方寸磁盤之中藏著永不枯竭的泉源——任你揮灑想像，亦永無盡頭。");
        addAdv("fathomless_sigil", zhCn, zhTw,
                "Sigil of the Fathomless",
                "A crest drawn from the abyss beyond the stars, where quantity ceases to have meaning.",
                "溟瀚铭印",
                "自星海彼端深渊凝成的纹章，踏入此境，数量便不再拥有边界。",
                "溟瀚銘印",
                "自星海彼端深淵凝成的紋章，踏入此境，數量便不再擁有邊界。");
        addAdv("mnemosyne_athenaeum", zhCn, zhTw,
                "Mnemosyne Athenaeum",
                "Under an octagonal dome of stained light, every memory of the world finds its quiet shelf.",
                "幻忆秘阁",
                "在八角花窗洒落的柔光穹顶下，世间每一段记忆皆觅得安栖的书架。",
                "幻憶秘閣",
                "在八角花窗灑落的柔光穹頂下，世間每一段記憶皆覓得安棲的書架。");
        addAdv("mnemosyne_omniverse", zhCn, zhTw,
                "Omniverse Archives",
                "Shelves without end, chapters without limit—the grand library now holds the cosmos itself.",
                "万象书库",
                "书架无涯，篇章无尽——这座大图书馆如今已将万象星河尽数典藏。",
                "萬象書庫",
                "書架無涯，篇章無盡——這座大圖書館如今已將萬象星河盡數典藏。");
        addAdv("grand_architect", zhCn, zhTw,
                "Grand Architect of Dreams",
                "Five monuments of sakura, frost, and starlight now crown the world as your living legacy.",
                "五界巨构大师",
                "五座由繁樱、寒霜与星辉铸就的宏伟丰碑，如今共同加冕于你的世界。",
                "五界巨構大師",
                "五座由繁櫻、寒霜與星輝鑄就的宏偉豐碑，如今共同加冕於你的世界。");
        addAdv("genesis_codex", zhCn, zhTw,
                "The Genesis Codex",
                "Its pages shimmer with unspoken laws—to turn a leaf is to rewrite what is possible.",
                "创世原典",
                "书页间流转着未言明的法则——每翻开一页，皆是在重写世间可能。",
                "創世原典",
                "書頁間流轉著未言明的法則——每翻開一頁，皆是在重寫世間可能。");
        addAdv("creative_cell", zhCn, zhTw,
                "Eternal Sakura Memorial",
                "At the end of every journey, every petal, every star, and every memory remains forever in bloom.",
                "永恒繁樱幻忆",
                "在所有旅途的终点，每一片落樱、每一缕星光与每一段回忆，皆归于永恒盛放。",
                "永恆繁櫻幻憶",
                "在所有旅途的終點，每一片落櫻、每一縷星光與每一段回憶，皆歸於永恆盛放。");
    }

    private void addAdv(
            String key,
            boolean zhCn,
            boolean zhTw,
            String enTitle,
            String enDesc,
            String cnTitle,
            String cnDesc,
            String twTitle,
            String twDesc
    ) {
        String title = zhTw ? twTitle : (zhCn ? cnTitle : enTitle);
        String desc = zhTw ? twDesc : (zhCn ? cnDesc : enDesc);
        add("advancement." + SakuraMemorial.MOD_ID + "." + key + ".title", title);
        add("advancement." + SakuraMemorial.MOD_ID + "." + key + ".description", desc);
    }

    private void addMnemosyneTranslations(boolean zhCn, boolean zhTw) {
        boolean zh = zhCn || zhTw;
        // Clean multiblock GUI titles (without "Core" / "核心")
        add("gui.sakuramemorial.astral_spire.title", zh ? "星界聚能塔" : "Astral Convergence Spire");
        add("gui.sakuramemorial.pantheon.title", zhTw ? "永凍聖殿" : (zhCn ? "永冻圣殿" : "Permafrost Pantheon"));
        add("gui.sakuramemorial.planisphere.title", zhTw ? "織夢星盤" : (zhCn ? "织梦星盘" : "Somnium Planisphere"));
        add("gui.sakuramemorial.wonderland.title", zhTw ? "繁櫻幻夢仙境" : (zhCn ? "繁樱幻梦仙境" : "Sakura Wonderland"));
        add("gui.sakuramemorial.mnemosyne.title", zhTw ? "幻憶秘閣" : (zhCn ? "幻忆秘阁" : "Mnemosyne Athenaeum"));

        if (zhTw) {
            add("block.sakuramemorial.mnemosyne_athenaeum_core", "幻憶秘閣核心");
            add("block.sakuramemorial.mnemosyne_athenaeum_casing", "幻憶秘閣外殼");
            add("block.sakuramemorial.mnemosyne_athenaeum_bookshelf", "幻憶秘閣繁櫻書架");
            add("block.sakuramemorial.mnemosyne_athenaeum_stained_glass", "幻憶秘閣花窗");
            add("block.sakuramemorial.mnemosyne_athenaeum_chandelier", "幻憶秘閣水晶吊燈");
            add("block.sakuramemorial.mnemosyne_node", "幻憶節點");
            add("item.sakuramemorial.wireless_mnemosyne_terminal", "幻憶秘閣無線終端");
            add("item.sakuramemorial.sakura_memorial_cable", "繁櫻幻憶線纜");
            add("block.sakuramemorial.mnemosyne_athenaeum_blank_unit", "幻憶秘閣空白單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_lectern", "幻憶秘閣閱覽台");
            add("block.sakuramemorial.mnemosyne_athenaeum_wireless_unit", "幻憶秘閣無線接入單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_io_port", "幻憶秘閣專屬 IO 端口");
            add("block.sakuramemorial.mnemosyne_athenaeum_anchor_unit", "幻憶秘閣錨點單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_apothic_unit", "幻憶秘閣神化附魔單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_channel_unit", "幻憶秘閣頻道單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_cabin_unit", "幻憶秘閣艙室單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_request_unit", "幻憶秘閣請求單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_quantum_crafter_unit", "幻憶秘閣量子合成單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_storage_unstackable", "幻憶秘閣不可堆疊存儲單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_storage_bulk", "幻憶秘閣大宗存儲單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_storage_overflow", "幻憶秘閣溢位存儲單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_storage_omniverse", "幻憶秘閣萬象存儲單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_fluids", "幻憶秘閣基礎流體無限單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_terrain", "幻憶秘閣基礎地貌無限單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_stone", "幻憶秘閣基礎石材無限單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_frost", "幻憶秘閣基礎冰雪無限單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_dye", "幻憶秘閣基礎染料無限單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_sakura", "幻憶秘閣櫻色無限單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_ae2", "幻憶秘閣基礎AE2材料無限單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_essence", "幻憶秘閣環境精華無限單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_monument", "幻憶秘閣聖構源質無限單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_chemicals", "幻憶秘閣基礎化學品無限單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_custom", "幻憶秘閣自訂無限單元");
            add("block.sakuramemorial.mnemosyne_athenaeum_storage_everything", "幻憶秘閣萬物存儲單元");
        } else if (zhCn) {
            add("block.sakuramemorial.mnemosyne_athenaeum_core", "幻忆秘阁核心");
            add("block.sakuramemorial.mnemosyne_athenaeum_casing", "幻忆秘阁外壳");
            add("block.sakuramemorial.mnemosyne_athenaeum_bookshelf", "幻忆秘阁繁樱书架");
            add("block.sakuramemorial.mnemosyne_athenaeum_stained_glass", "幻忆秘阁花窗");
            add("block.sakuramemorial.mnemosyne_athenaeum_chandelier", "幻忆秘阁水晶吊灯");
            add("block.sakuramemorial.mnemosyne_node", "幻忆节点");
            add("item.sakuramemorial.wireless_mnemosyne_terminal", "幻忆秘阁无线终端");
            add("item.sakuramemorial.sakura_memorial_cable", "繁樱幻忆线缆");
            add("block.sakuramemorial.mnemosyne_athenaeum_blank_unit", "幻忆秘阁空白单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_lectern", "幻忆秘阁阅览台");
            add("block.sakuramemorial.mnemosyne_athenaeum_wireless_unit", "幻忆秘阁无线接入单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_io_port", "幻忆秘阁专属 IO 端口");
            add("block.sakuramemorial.mnemosyne_athenaeum_anchor_unit", "幻忆秘阁锚点单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_apothic_unit", "幻忆秘阁神化附魔单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_channel_unit", "幻忆秘阁频道单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_cabin_unit", "幻忆秘阁舱室单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_request_unit", "幻忆秘阁请求单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_quantum_crafter_unit", "幻忆秘阁量子合成单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_storage_unstackable", "幻忆秘阁不可堆叠存储单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_storage_bulk", "幻忆秘阁大宗存储单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_storage_overflow", "幻忆秘阁溢位存储单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_storage_omniverse", "幻忆秘阁万象存储单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_fluids", "幻忆秘阁基础流体无限单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_terrain", "幻忆秘阁基础地貌无限单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_stone", "幻忆秘阁基础石材无限单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_frost", "幻忆秘阁基础冰雪无限单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_dye", "幻忆秘阁基础染料无限单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_sakura", "幻忆秘阁樱色无限单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_ae2", "幻忆秘阁基础AE2材料无限单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_essence", "幻忆秘阁环境精华无限单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_monument", "幻忆秘阁圣构源质无限单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_chemicals", "幻忆秘阁基础化学品无限单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_custom", "幻忆秘阁自定义无限单元");
            add("block.sakuramemorial.mnemosyne_athenaeum_storage_everything", "幻忆秘阁万物存储单元");
        } else {
            add("block.sakuramemorial.mnemosyne_athenaeum_core", "Mnemosyne Athenaeum Core");
            add("block.sakuramemorial.mnemosyne_athenaeum_casing", "Mnemosyne Athenaeum Casing");
            add("block.sakuramemorial.mnemosyne_athenaeum_bookshelf", "Mnemosyne Athenaeum Sakura Bookshelf");
            add("block.sakuramemorial.mnemosyne_athenaeum_stained_glass", "Mnemosyne Athenaeum Stained Glass");
            add("block.sakuramemorial.mnemosyne_athenaeum_chandelier", "Mnemosyne Athenaeum Crystal Chandelier");
            add("block.sakuramemorial.mnemosyne_node", "Mnemosyne Node");
            add("item.sakuramemorial.wireless_mnemosyne_terminal", "Mnemosyne Athenaeum Wireless Terminal");
            add("item.sakuramemorial.sakura_memorial_cable", "Sakura Memorial Cable");
            add("block.sakuramemorial.mnemosyne_athenaeum_blank_unit", "Mnemosyne Athenaeum Blank Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_lectern", "Mnemosyne Athenaeum Lectern");
            add("block.sakuramemorial.mnemosyne_athenaeum_wireless_unit", "Mnemosyne Athenaeum Wireless Access Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_io_port", "Mnemosyne Athenaeum IO Port");
            add("block.sakuramemorial.mnemosyne_athenaeum_anchor_unit", "Mnemosyne Athenaeum Anchor Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_apothic_unit", "Mnemosyne Athenaeum Apothic Enchanting Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_channel_unit", "Mnemosyne Athenaeum Channel Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_cabin_unit", "Mnemosyne Athenaeum Cabin Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_request_unit", "Mnemosyne Athenaeum Request Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_quantum_crafter_unit", "Mnemosyne Athenaeum Quantum Crafting Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_storage_unstackable", "Mnemosyne Athenaeum Unstackable Storage Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_storage_bulk", "Mnemosyne Athenaeum Bulk Storage Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_storage_overflow", "Mnemosyne Athenaeum Overflow Storage Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_storage_omniverse", "Mnemosyne Athenaeum Omniverse Storage Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_fluids", "Mnemosyne Athenaeum Basic Fluids Infinite Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_terrain", "Mnemosyne Athenaeum Basic Terrain Infinite Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_stone", "Mnemosyne Athenaeum Basic Stone Infinite Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_frost", "Mnemosyne Athenaeum Basic Frost Infinite Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_dye", "Mnemosyne Athenaeum Basic Dye Infinite Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_sakura", "Mnemosyne Athenaeum Sakura Infinite Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_ae2", "Mnemosyne Athenaeum Basic AE2 Materials Infinite Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_essence", "Mnemosyne Athenaeum Environmental Essence Infinite Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_monument", "Mnemosyne Athenaeum Monument Infinite Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_chemicals", "Mnemosyne Athenaeum Basic Chemicals Infinite Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_infinite_custom", "Mnemosyne Athenaeum Custom Infinite Unit");
            add("block.sakuramemorial.mnemosyne_athenaeum_storage_everything", "Mnemosyne Athenaeum Everything Storage Unit");
        }

        // 4×7 Tiered storage unit names (uniformly prefixed with multiblock name!)
        String[] tierZhTw = {"繁櫻", "霜華", "星宇", "幻憶", "奇蹟", "溟瀚", "創世"};
        String[] tierZhCn = {"繁樱", "霜华", "星宇", "幻忆", "奇迹", "溟瀚", "创世"};
        String[] tierEn = {"Sakura", "Glacial", "Astral", "Memorial", "Miracle", "Fathomless", "Genesis"};
        String[] mediaZhTw = {"物品", "流體", "化學", "特殊"};
        String[] mediaZhCn = {"物品", "流体", "化学", "特殊"};
        String[] mediaEn = {"Item", "Fluid", "Chemical", "Special"};
        var mediaVals = com.sakurarina.sakuramemorial.multiblock.MnemosyneStorageMedia.values();
        var tierVals = com.sakurarina.sakuramemorial.multiblock.MnemosyneStorageTier.values();
        for (int mi = 0; mi < mediaVals.length; mi++) {
            for (int ti = 0; ti < tierVals.length; ti++) {
                String key = "block.sakuramemorial.mnemosyne_athenaeum_storage_"
                        + mediaVals[mi].getId() + "_" + tierVals[ti].getId();
                if (zhTw) {
                    add(key, "幻憶秘閣" + tierZhTw[ti] + mediaZhTw[mi] + "存儲單元");
                } else if (zhCn) {
                    add(key, "幻忆秘阁" + tierZhCn[ti] + mediaZhCn[mi] + "存储单元");
                } else {
                    add(key, "Mnemosyne Athenaeum " + tierEn[ti] + " " + mediaEn[mi] + " Storage Unit");
                }
            }
        }

        add("gui.sakuramemorial.apply", zhTw ? "套用" : (zhCn ? "应用" : "Apply"));
        add("config.jade.plugin_sakuramemorial.mnemosyne_info",
                zhTw ? "幻憶秘閣資訊" : (zhCn ? "幻忆秘阁信息" : "Mnemosyne Athenaeum Info"));
        add("gui.sakuramemorial.mnemosyne.status.online", zhTw ? "狀態：秘閣在線（超級主控）" : (zhCn ? "状态：秘阁在线（超级主控）" : "Status: Online (Super Controller)"));
        add("gui.sakuramemorial.mnemosyne.status.no_power", zhTw ? "狀態：已成型，等待供電" : (zhCn ? "状态：已成型，等待供电" : "Status: Formed, awaiting power"));
        add("gui.sakuramemorial.mnemosyne.status.unformed", zhTw ? "狀態：尚未成型" : (zhCn ? "状态：尚未成型" : "Status: Unformed"));
        add("gui.sakuramemorial.mnemosyne.apothic_state", zhTw ? "神化附魔單元：%s" : (zhCn ? "神化附魔单元：%s" : "Apothic Unit: %s"));
        add("gui.sakuramemorial.mnemosyne.anchor_state", zhTw ? "錨點單元：%s" : (zhCn ? "锚点单元：%s" : "Anchor Unit: %s"));
        add("gui.sakuramemorial.mnemosyne.energy_stored", zhTw ? "ME 總電量：%s AE" : (zhCn ? "ME 总电量：%s AE" : "ME Energy: %s AE"));
        add("gui.sakuramemorial.mnemosyne.energy_reserve", zhTw ? "預留閾值：%s AE | 耗電：%s AE/t" : (zhCn ? "预留阈值：%s AE | 耗电：%s AE/t" : "Reserve: %s AE | Draw: %s AE/t"));
        add("gui.sakuramemorial.mnemosyne.stat_storage", zhTw ? "存儲單元：%s / %s" : (zhCn ? "存储单元：%s / %s" : "Storage Units: %s / %s"));
        add("gui.sakuramemorial.mnemosyne.stat_channels", zhTw ? "頻道單元：%s / %s（總池 %s）" : (zhCn ? "频道单元：%s / %s（总池 %s）" : "Channels: %s / %s (Pool %s)"));
        add("gui.sakuramemorial.mnemosyne.stat_cabins", zhTw ? "艙室奇點啟用：%s / %s" : (zhCn ? "舱室奇点启用：%s / %s" : "Active Cabins: %s / %s"));
        add("gui.sakuramemorial.mnemosyne.stat_automation", zhTw ? "請求 %s/%s | 量子合成 %s/%s" : (zhCn ? "请求 %s/%s | 量子合成 %s/%s" : "Req %s/%s | Quantum %s/%s"));
        add("gui.sakuramemorial.mnemosyne.bind_hint", zhTw ? "持無線幻憶終端右鍵核心可跨維度直綁" : (zhCn ? "持无线幻忆终端右键核心可跨维度直绑" : "Right-click Core with Wireless Terminal to bind"));
        add("gui.sakuramemorial.mnemosyne.freq_id", zhTw ? "頻道頻率 ID" : (zhCn ? "频道频率 ID" : "Frequency ID"));
        add("gui.sakuramemorial.mnemosyne.label", zhTw ? "自訂名稱" : (zhCn ? "自定义名称" : "Custom Name"));
        add("gui.sakuramemorial.mnemosyne.node_pool", zhTw ? "池：%s/%s | 本機：%s" : (zhCn ? "池：%s/%s | 本机：%s" : "Pool: %s/%s | Local: %s"));
        add("gui.sakuramemorial.mnemosyne.io_rate", zh ? "每 tick 速率" : "Rate / tick");
        add("gui.sakuramemorial.mnemosyne.io_rate_label", zhTw ? "遷移速度 (1 ~ 1e10000):" : (zhCn ? "迁移速度 (1 ~ 1e10000):" : "Transfer Rate (1 ~ 1e10000):"));
        add("gui.sakuramemorial.mnemosyne.io_throttled", zhTw ? "餘電不足，已動態降速至 %s/t" : (zhCn ? "余电不足，已动态降速至 %s/t" : "Throttled by Reserve to %s/t"));
        add("gui.sakuramemorial.mnemosyne.io_ok", zhTw ? "當前有效速度：%s/t" : (zhCn ? "当前有效速度：%s/t" : "Effective Rate: %s/t"));
        add("gui.sakuramemorial.mnemosyne.whitelist", zhTw ? "模式：白名單" : (zhCn ? "模式：白名单" : "Mode: Whitelist"));
        add("gui.sakuramemorial.mnemosyne.blacklist", zhTw ? "模式：黑名單" : (zhCn ? "模式：黑名单" : "Mode: Blacklist"));
        add("gui.sakuramemorial.mnemosyne.bulk_normal", zhTw ? "檢視：普通" : (zhCn ? "视图：普通" : "View: Normal"));
        add("gui.sakuramemorial.mnemosyne.bulk_compressed", zhTw ? "檢視：壓縮" : (zhCn ? "视图：压缩" : "View: Compressed"));
        add("gui.sakuramemorial.mnemosyne.overflow_ratio", zhTw ? "轉化比例" : (zhCn ? "转化比例" : "Convert Ratio"));
        add("gui.sakuramemorial.mnemosyne.cabin_status", zhTw ? "量子狀態：%s" : (zhCn ? "量子状态：%s" : "Quantum: %s"));
        add("gui.sakuramemorial.mnemosyne.types_stored", zhTw ? "已存種類：%s" : (zhCn ? "已存种类：%s" : "Types Stored: %s"));
        add("gui.sakuramemorial.mnemosyne.request_hint", zhTw ? "點選格子設定目標維持物品" : (zhCn ? "点击格子设定目标维持物品" : "Click slots to set stock targets"));
        add("gui.sakuramemorial.mnemosyne.quantum_hint", zhTw ? "放入已編碼樣板進行被動合成" : (zhCn ? "放入已编码样板进行被动合成" : "Insert patterns for passive crafting"));
        add("gui.sakuramemorial.mnemosyne.search", zhTw ? "搜尋 / 輸入" : (zhCn ? "搜索 / 输入" : "Search / Input"));
        add("gui.sakuramemorial.mnemosyne.ench_mode", zh ? "附魔模式：%s" : "Enchant Mode: %s");
        add("gui.sakuramemorial.mnemosyne.tab.craft", zhTw ? "合成終端" : (zhCn ? "合成终端" : "Crafting Terminal"));
        add("gui.sakuramemorial.mnemosyne.tab.pattern_enc", zhTw ? "樣板編碼" : (zhCn ? "样板编码" : "Pattern Encoding"));
        add("gui.sakuramemorial.mnemosyne.tab.pattern_access", zhTw ? "樣板管理" : (zhCn ? "样板管理" : "Pattern Access"));
        add("gui.sakuramemorial.mnemosyne.tab.cell_wb", zh ? "元件工作台" : "Cell Workbench");
        add("gui.sakuramemorial.mnemosyne.tab.request", zhTw ? "請求管理" : (zhCn ? "请求管理" : "Request Manager"));
        add("gui.sakuramemorial.mnemosyne.tab.quantum", zh ? "量子合成管理" : "Quantum Crafter");
        add("gui.sakuramemorial.mnemosyne.tab.stonecutter", zhTw ? "切石機" : (zhCn ? "切石机" : "Stonecutter"));
        add("gui.sakuramemorial.mnemosyne.tab.smithing", zhTw ? "鍛造台" : (zhCn ? "锻造台" : "Smithing Table"));
        add("gui.sakuramemorial.mnemosyne.tab.anvil", zhTw ? "鐵砧" : (zhCn ? "铁砧" : "Anvil"));
        add("gui.sakuramemorial.mnemosyne.tab.grindstone", zhTw ? "砂輪" : (zhCn ? "砂轮" : "Grindstone"));
        add("gui.sakuramemorial.mnemosyne.tab.loom", zhTw ? "織布機" : (zhCn ? "织布机" : "Loom"));
        add("gui.sakuramemorial.mnemosyne.tab.cartography", zhTw ? "製圖台" : (zhCn ? "制图台" : "Cartography Table"));
        add("gui.sakuramemorial.mnemosyne.tab.enchant", zhTw ? "附魔檯" : (zhCn ? "附魔台" : "Enchanting Table"));
        add("tooltip.sakuramemorial.mnemosyne.missing_block", zh ? "缺漏或不符：%s (%s, %s, %s)" : "Missing/mismatch: %s at (%s, %s, %s)");
        add("tooltip.sakuramemorial.mnemosyne.invalid_layout", zhTw ? "秘閣槽位數量驗證失敗" : (zhCn ? "秘阁槽位数量验证失败" : "Invalid Athenaeum slot layout"));
        add("tooltip.sakuramemorial.mnemosyne.slot.storage", zhTw ? "通用存儲單元或空白單元" : (zhCn ? "通用存储单元或空白单元" : "Storage Unit or Blank Unit"));
        add("tooltip.sakuramemorial.mnemosyne.slot.apothic", zhTw ? "神化附魔單元、空白單元或海燈籠" : (zhCn ? "神化附魔单元、空白单元或海晶灯" : "Apothic Enchanting Unit, Blank Unit, or Sea Lantern"));
        add("tooltip.sakuramemorial.mnemosyne.slot.central_hall", zhTw ? "幻憶閱覽台／無線接入／IO 端口／錨點／空白單元" : (zhCn ? "幻忆阅览台／无线接入／IO 端口／锚点／空白单元" : "Lectern / Wireless / IO Port / Anchor / Blank Unit"));
        add("tooltip.sakuramemorial.mnemosyne.missing_central_unit", zhTw ? "一樓中庭缺少必備單元：%s" : (zhCn ? "一楼中庭缺少必备单元：%s" : "Missing required 1F central hall unit: %s"));
        add("tooltip.sakuramemorial.mnemosyne.duplicate_central_unit", zhTw ? "一樓中庭存在重複單元：%s" : (zhCn ? "一楼中庭存在重复单元：%s" : "Duplicate 1F central hall unit: %s"));
        add("tooltip.sakuramemorial.mnemosyne_node.freq", zhTw ? "綁定頻率：%s" : (zhCn ? "绑定频率：%s" : "Frequency: %s"));
        add("tooltip.sakuramemorial.mnemosyne_node.label", zhTw ? "標籤：%s" : (zhCn ? "标签：%s" : "Label: %s"));
        add("tooltip.sakuramemorial.mnemosyne_node.wireless_linked", zhTw ? "已綁定無線接入單元：[%s, %s, %s] (%s)" : (zhCn ? "已绑定无线接入单元：[%s, %s, %s] (%s)" : "Linked Wireless Unit: [%s, %s, %s] (%s)"));
        add("tooltip.sakuramemorial.mnemosyne_node.wireless_unlinked", zhTw ? "未綁定（請放入幻憶秘閣無線接入單元綁定）" : (zhCn ? "未绑定（请放入幻忆秘阁无线接入单元绑定）" : "Unlinked (place in an Athenaeum Wireless Access Unit to link)"));
        add("gui.sakuramemorial.mnemosyne.node_unlinked", zhTw ? "未綁定無線接入單元" : (zhCn ? "未绑定无线接入单元" : "No Wireless Unit Linked"));
        add("gui.sakuramemorial.mnemosyne.status.offline", zhTw ? "狀態：離線" : (zhCn ? "状态：离线" : "OFFLINE"));
        add("gui.sakuramemorial.mnemosyne.link_power_info", zhTw ? "32 頻道 / 64 AE/t" : (zhCn ? "32 频道 / 64 AE/t" : "32 Channels / 64 AE/t"));
        add("gui.sakuramemorial.mnemosyne.cabin_power_info", zhTw ? "閒置 0 AE/t · 運作 1,000 AE/t" : (zhCn ? "闲置 0 AE/t · 运作 1,000 AE/t" : "0 AE/t empty · 1,000 AE/t active"));
        add("gui.sakuramemorial.mnemosyne.link_state.unformed", zhTw ? "未成型" : (zhCn ? "未成型" : "UNFORMED"));
        add("gui.sakuramemorial.mnemosyne.link_state.no_singularity", zhTw ? "缺少奇點" : (zhCn ? "缺少奇点" : "NO SINGULARITY"));
        add("gui.sakuramemorial.mnemosyne.link_state.invalid_singularity", zhTw ? "無效奇點" : (zhCn ? "无效奇点" : "INVALID SINGULARITY"));
        add("gui.sakuramemorial.mnemosyne.link_state.waiting", zhTw ? "等待配對" : (zhCn ? "等待配对" : "WAITING"));
        add("gui.sakuramemorial.mnemosyne.link_state.linked", zhTw ? "已連線" : (zhCn ? "已连接" : "LINKED"));
        add("gui.sakuramemorial.mnemosyne.link_state.conflict", zhTw ? "頻率衝突" : (zhCn ? "频率冲突" : "CONFLICT"));
        add("gui.sakuramemorial.mnemosyne.btn_ok", zh ? "确定" : "OK");
        add("gui.sakuramemorial.mnemosyne.btn_set", zhTw ? "設定" : (zhCn ? "设定" : "Set"));
        add("gui.sakuramemorial.mnemosyne.btn_clr", zh ? "清空" : "Clr");
        add("gui.sakuramemorial.mnemosyne.btn_partition", zhTw ? "依內容分區" : (zhCn ? "按内容分区" : "Partition"));
        add("gui.sakuramemorial.mnemosyne.btn_clear", zh ? "清空" : "Clear");
        add("gui.sakuramemorial.mnemosyne.btn_save", zhTw ? "儲存" : (zhCn ? "保存" : "Save"));
        add("gui.sakuramemorial.mnemosyne.lbl_in", zhTw ? "輸入" : (zhCn ? "输入" : "IN"));
        add("gui.sakuramemorial.mnemosyne.lbl_out", zhTw ? "輸出" : (zhCn ? "输出" : "OUT"));
        add("gui.sakuramemorial.mnemosyne.slot_keep", zhTw ? "槽位 #%s 保留：" : (zhCn ? "槽位 #%s 保留：" : "Slot #%s Keep:"));
        add("gui.sakuramemorial.mnemosyne.everything_title", zhTw ? "創造萬物存儲單元" : (zhCn ? "创造万物存储单元" : "Creative Everything Storage Unit"));
        add("gui.sakuramemorial.mnemosyne.everything_desc1", zhTw ? "無限供應物品、流體、化學品與自訂介質" : (zhCn ? "无限供应物品、流体、化学品与自定义介质" : "Infinite supply of Items, Fluids, Chemicals & Custom Keys"));
        add("gui.sakuramemorial.mnemosyne.everything_desc2", zhTw ? "同時作為無限虛空銷毀槽 · 0 AE/t" : (zhCn ? "同时作为无限虚空销毁槽 · 0 AE/t" : "Acts as an infinite void sink · 0 AE/t"));
        add("gui.sakuramemorial.mnemosyne.omniverse_title", zhTw ? "全宇宙 BigInteger 存儲（全介質）" : (zhCn ? "全宇宙 BigInteger 存储（全介质）" : "Omniverse BigInteger Storage (All Media)"));
        add("gui.sakuramemorial.mnemosyne.omniverse_desc", zhTw ? "無限種類 · 無限容量 · 0 AE/t" : (zhCn ? "无限种类 · 无限容量 · 0 AE/t" : "Unlimited Types · Unlimited Capacity · 0 AE/t"));
        add("gui.sakuramemorial.mnemosyne.bulk_desc", zhTw ? "自動壓縮／解壓縮 粒 ↔ 錠 ↔ 塊" : (zhCn ? "自动压缩／解压缩 粒 ↔ 锭 ↔ 块" : "Auto compresses/decompresses nugget ↔ ingot ↔ block"));
        add("gui.sakuramemorial.mnemosyne.request_threshold", zhTw ? "維持閾值（槽 #%s）：" : (zhCn ? "维持阈值（槽 #%s）：" : "Threshold (Slot #%s):"));
        add("gui.sakuramemorial.mnemosyne.request_batch", zhTw ? "單次批量：" : (zhCn ? "单次批量：" : "Batch Size:"));
        add("gui.sakuramemorial.mnemosyne.toggle_on", zhTw ? "開啟" : (zhCn ? "开启" : "ON"));
        add("gui.sakuramemorial.mnemosyne.toggle_off", zhTw ? "關閉" : (zhCn ? "关闭" : "OFF"));
        add("gui.sakuramemorial.mnemosyne.request_slot_status", zhTw ? "槽位 #%s 狀態：%s" : (zhCn ? "槽位 #%s 状态：%s" : "Slot #%s Status: %s"));
        add("gui.sakuramemorial.mnemosyne.req_status.idle", zhTw ? "閒置" : (zhCn ? "闲置" : "IDLE"));
        add("gui.sakuramemorial.mnemosyne.req_status.plan", zhTw ? "規劃中" : (zhCn ? "规划中" : "PLAN"));
        add("gui.sakuramemorial.mnemosyne.req_status.crafting", zh ? "合成中" : "CRAFTING");
        add("gui.sakuramemorial.mnemosyne.req_status.missing", zh ? "缺料" : "MISSING");
        add("gui.sakuramemorial.mnemosyne.req_status.export", zhTw ? "輸出中" : (zhCn ? "输出中" : "EXPORT"));
        add("gui.sakuramemorial.mnemosyne.tip.keep_threshold", zhTw ? "保留閾值：%s" : (zhCn ? "保留阈值：%s" : "Keep Threshold: %s"));
        add("gui.sakuramemorial.mnemosyne.tip.req_params", zhTw ? "維持閾值：%s · 單次批量：%s" : (zhCn ? "维持阈值：%s · 单次批量：%s" : "Threshold: %s · Batch: %s"));
        add("gui.sakuramemorial.mnemosyne.tip.enabled_status", zhTw ? "已啟用 · %s" : (zhCn ? "已启用 · %s" : "Enabled · %s"));
        add("gui.sakuramemorial.mnemosyne.tip.disabled_status", zhTw ? "已停用 · %s" : (zhCn ? "已停用 · %s" : "Disabled · %s"));
        add("gui.sakuramemorial.mnemosyne.tip.keep_stock", zhTw ? "庫存上限：%s" : (zhCn ? "库存上限：%s" : "Keep Stock: %s"));
        add("gui.sakuramemorial.mnemosyne.continuous", zhTw ? "持續合成" : (zhCn ? "持续合成" : "Continuous"));

        // Permafrost Pantheon overall tier & Full-Fathomless / Full-Genesis indicators
        add("gui.sakuramemorial.pantheon.jade.tier_overall", zhTw ? "聖殿等級：%s" : (zhCn ? "圣殿等级：%s" : "Pantheon Tier: %s"));
        add("gui.sakuramemorial.pantheon.jade.tier_full_fathomless", zhTw ? "聖殿等級：%s（滿配溟瀚）" : (zhCn ? "圣殿等级：%s（满配溟瀚）" : "Pantheon Tier: %s (Full-Fathomless)"));
        add("gui.sakuramemorial.pantheon.jade.tier_full_genesis", zhTw ? "聖殿等級：%s（滿配創世）" : (zhCn ? "圣殿等级：%s（满配创世）" : "Pantheon Tier: %s (Full-Genesis)"));
        add("gui.sakuramemorial.pantheon.gui.tier_overall", zhTw ? "等級：%s" : (zhCn ? "等级：%s" : "Tier: %s"));
        add("gui.sakuramemorial.pantheon.gui.tier_full_fathomless", zhTw ? "等級：%s · 滿配溟瀚" : (zhCn ? "等级：%s · 满配溟瀚" : "Tier: %s · Full-Fathomless"));
        add("gui.sakuramemorial.pantheon.gui.tier_full_genesis", zhTw ? "等級：%s · 滿配創世" : (zhCn ? "等级：%s · 满配创世" : "Tier: %s · Full-Genesis"));

        // Sakura Wonderland whitelisted pattern transfer
        add("gui.sakuramemorial.wonderland.transfer.title", zhTw ? "白名單樣板轉移 (modid)" : (zhCn ? "白名单样板转移 (modid)" : "Whitelist Pattern Transfer (modid)"));
        add("gui.sakuramemorial.wonderland.transfer.btn", zhTw ? "拉取合法分子樣板" : (zhCn ? "拉取合法分子样板" : "Transfer Valid Patterns"));
        add("gui.sakuramemorial.wonderland.transfer.tip_1", zhTw ? "白名單樣板轉移" : (zhCn ? "白名单样板转移" : "Whitelist Pattern Transfer"));
        add("gui.sakuramemorial.wonderland.transfer.tip_2", zhTw ? "僅從白名單模組的樣板供應器拉取合法分子裝配樣板（逗號分隔 modid）" : (zhCn ? "仅从白名单模组的样板供应器拉取合法分子装配样板（逗号分隔 modid）" : "Pulls valid molecular patterns only from whitelisted mod IDs (comma-separated)"));
        add("message.sakuramemorial.wonderland.transfer.offline", zhTw ? "轉移失敗：繁櫻幻境尚未連接線上 ME 網路。" : (zhCn ? "转移失败：繁樱幻境尚未连接在线 ME 网络。" : "Transfer failed: Sakura Wonderland is not online on an ME network."));
        add("message.sakuramemorial.wonderland.transfer.empty_whitelist", zhTw ? "白名單為空，已取消樣板轉移。" : (zhCn ? "白名单为空，已取消样板转移。" : "Mod whitelist is empty; transfer cancelled."));
        add("message.sakuramemorial.wonderland.transfer.result", zhTw ? "樣板轉移完成：已移入 %s 張分子樣板（略過重複 %s 張）。" : (zhCn ? "样板转移完成：已移入 %s 张分子样板（跳过重复 %s 张）。" : "Pattern transfer complete: moved %s patterns (%s duplicates skipped)."));
        add("message.sakuramemorial.wonderland.transfer.result_full", zhTw ? "樣板單元已滿：已移入 %s 張分子樣板（略過重複 %s 張）。" : (zhCn ? "样板单元已满：已移入 %s 张分子样板（跳过重复 %s 张）。" : "Pattern units full: moved %s patterns (%s duplicates skipped)."));
        add("message.sakuramemorial.wonderland.transfer.none", zhTw ? "白名單範圍內未找到可轉移的新分子樣板（略過重複 %s 張）。" : (zhCn ? "白名单范围内未找到可转移的新分子样板（跳过重复 %s 张）。" : "No transferable new molecular patterns found in whitelisted mods (%s duplicates skipped)."));
        add("message.sakuramemorial.wonderland.transfer.already_running", zhTw ? "樣板轉移正在進行中，請稍候完成。" : (zhCn ? "样板转移正在进行中，请稍候完成。" : "A pattern transfer is already in progress."));
        add("gui.sakuramemorial.wonderland.transfer.progress", zhTw ? "正在轉移樣板: %s/%s (%s%%)" : (zhCn ? "正在转移样板: %s/%s (%s%%)" : "Transferring Patterns: %s/%s (%s%%)"));
        add("gui.sakuramemorial.wonderland.transfer.rate_label", zhTw ? "速度/tick (1-1024):" : (zhCn ? "速度/tick (1-1024):" : "Rate/t (1-1024):"));

        // Mnemosyne Terminal Pantheon Module/Catalyst Manager tab & localized list tooltips
        add("gui.sakuramemorial.mnemosyne.tab.settings", zhTw ? "升級與設定" : (zhCn ? "升级与设置" : "Upgrades & Settings"));
        add("gui.sakuramemorial.mnemosyne.tab.pantheon_mgr", zhTw ? "聖殿模組／催化劑管理" : (zhCn ? "圣殿模块／催化剂管理" : "Pantheon Modules & Catalysts"));
        add("gui.sakuramemorial.mnemosyne.pantheon_filter.all", zh ? "全部" : "All");
        add("gui.sakuramemorial.mnemosyne.pantheon_filter.module", zhTw ? "僅模組" : (zhCn ? "仅模块" : "Modules"));
        add("gui.sakuramemorial.mnemosyne.pantheon_filter.catalyst", zhTw ? "僅催化劑" : (zhCn ? "仅催化剂" : "Catalysts"));
        add("gui.sakuramemorial.mnemosyne.pantheon_filter.tip", zhTw ? "點擊切換：全部 ／ 僅模組單元 ／ 僅催化劑單元" : (zhCn ? "点击切换：全部 ／ 仅模块单元 ／ 仅催化剂单元" : "Click to cycle: All / Module Units / Catalyst Units"));
        add("gui.sakuramemorial.mnemosyne.show_mode.visible", zhTw ? "顯示可見單元" : (zhCn ? "显示可见单元" : "Show Visible Units"));
        add("gui.sakuramemorial.mnemosyne.show_mode.not_full", zhTw ? "僅顯示未滿單元" : (zhCn ? "仅显示未满单元" : "Show Non-Full Units"));
        add("gui.sakuramemorial.mnemosyne.show_mode.all", zhTw ? "顯示全部單元" : (zhCn ? "显示全部单元" : "Show All Units"));
        add("gui.sakuramemorial.mnemosyne.highlight_in_world", zhTw ? "在世界中標記位置：%s" : (zhCn ? "在世界中标记位置：%s" : "Highlight in World: %s"));
        add("gui.sakuramemorial.mnemosyne.highlighted_pos", zhTw ? "已標記位置 [%s]" : (zhCn ? "已标记位置 [%s]" : "Highlighted [%s]"));
        add("gui.sakuramemorial.mnemosyne.empty_pattern_slot", zhTw ? "空白樣板槽 #%s（點擊放入）" : (zhCn ? "空白样板槽 #%s（点击放入）" : "Empty Pattern Slot #%s (Click to insert)"));
        add("gui.sakuramemorial.mnemosyne.empty_pantheon_slot", zhTw ? "空槽 #%s（點擊放入模組／催化劑）" : (zhCn ? "空槽 #%s（点击放入模块／催化剂）" : "Empty Slot #%s (Click to insert module/catalyst)"));
        add("tooltip.sakuramemorial.mnemosyne_terminal.unbound", zhTw ? "尚未綁定" : (zhCn ? "尚未绑定" : "Unbound"));
        add("tooltip.sakuramemorial.mnemosyne_terminal.bound_core", zhTw ? "直綁核心：%s (%s, %s, %s)" : (zhCn ? "直绑核心：%s (%s, %s, %s)" : "Bound Core: %s (%s, %s, %s)"));
        add("tooltip.sakuramemorial.mnemosyne_terminal.bound_wap", zhTw ? "綁定接入點：%s (%s, %s, %s)" : (zhCn ? "绑定接入点：%s (%s, %s, %s)" : "Bound WAP: %s (%s, %s, %s)"));
        add("tooltip.sakuramemorial.dreamwand.mode.mnemosyne_athenaeum", zhTw ? "幻憶秘閣" : (zhCn ? "幻忆秘阁" : "Mnemosyne Athenaeum"));
        add("message.sakuramemorial.mnemosyne_terminal.bound_core", zhTw ? "已綁定幻憶秘閣核心 (%s, %s, %s)，支援跨維度無限存取！" : (zhCn ? "已绑定幻忆秘阁核心 (%s, %s, %s)，支持跨维度无限访问！" : "Bound to Mnemosyne Athenaeum Core (%s, %s, %s)!"));
        add("message.sakuramemorial.mnemosyne_terminal.unbound", zhTw ? "幻憶秘閣無線終端尚未綁定。" : (zhCn ? "幻忆秘阁无线终端尚未绑定。" : "Mnemosyne Athenaeum Wireless Terminal is unbound."));
        add("message.sakuramemorial.mnemosyne_terminal.unloaded", zhTw ? "目標區塊未載入。" : (zhCn ? "目标区块未加载。" : "Target chunk is not loaded."));
        add("key.ae2.wireless_mnemosyne_terminal", zhTw ? "開啟幻憶秘閣無線終端" : (zhCn ? "打开幻忆秘阁无线终端" : "Open Mnemosyne Athenaeum Wireless Terminal"));
        add("gui.sakuramemorial.mnemosyne_lectern.short_title", zhTw ? "幻憶秘閣閱覽台" : (zhCn ? "幻忆秘阁阅览台" : "Athenaeum Lectern"));
        add("gui.sakuramemorial.mnemosyne_wireless.short_title", zhTw ? "幻憶秘閣無線終端" : (zhCn ? "幻忆秘阁无线终端" : "Wireless Terminal"));
        add("tooltip.sakuramemorial.mnemosyne.storage_saved", zhTw ? "已保存庫存：%s 種（總計 %s）" : (zhCn ? "已保存库存：%s 种（总计 %s）" : "Saved Storage: %s types (%s total)"));
        add("message.sakuramemorial.mnemosyne.need_singularity", zhTw ? "此槽位僅接受量子糾纏奇點。" : (zhCn ? "此槽位仅接受量子纠缠奇点。" : "Only Quantum Entangled Singularities can be placed here."));
        add("message.sakuramemorial.mnemosyne.need_pattern", zhTw ? "此槽位僅接受已編碼的處理／合成樣板。" : (zhCn ? "此槽位仅接受已编码的处理／合成样板。" : "Only valid encoded patterns can be placed here."));
        add("message.sakuramemorial.mnemosyne.bulk_not_empty", zhTw ? "大宗存儲單元非空時無法更換鎖定目標，請先清空內容。" : (zhCn ? "大宗存储单元非空时无法更换锁定目标，请先清空内容。" : "Cannot change Bulk target while storage is non-empty."));
        add("gui.sakuramemorial.mnemosyne.threshold", zhTw ? "門檻" : (zhCn ? "阈值" : "Threshold"));
        add("gui.sakuramemorial.mnemosyne.batch", zhTw ? "批次" : (zhCn ? "批量" : "Batch"));
        add("gui.sakuramemorial.mnemosyne.keep_stock", zhTw ? "保留" : (zhCn ? "保留" : "Keep Stock"));
        add("gui.sakuramemorial.mnemosyne.input_reserve", zhTw ? "材料保留量" : (zhCn ? "材料保留量" : "Ingredient Reserve"));
        add("gui.sakuramemorial.mnemosyne.active", zhTw ? "啟用" : (zhCn ? "启用" : "Active"));
        add("gui.sakuramemorial.mnemosyne.paused", zhTw ? "暫停" : (zhCn ? "暂停" : "Paused"));
        add("gui.sakuramemorial.mnemosyne.quantum_output_stock", zhTw ? "產物庫存上限 (0 = 持續合成) · 槽位 #%s" : (zhCn ? "产物库存上限 (0 = 持续合成) · 槽位 #%s" : "Output Stock Limit (0 = Continuous) · Slot #%s"));
        add("gui.sakuramemorial.mnemosyne.quantum_input_reserve", zhTw ? "材料保留量（點選下方原料設定最低保留數量）" : (zhCn ? "材料保留量（点选下方原料设定最低保留数量）" : "Keep Ingredients (Click an ingredient to set min reserve)"));
        add("gui.sakuramemorial.mnemosyne.quantum_no_pattern", zhTw ? "請點選已放入樣板的槽位以設定材料保留量" : (zhCn ? "请点选已放入样板的槽位以设定材料保留量" : "Select a slot containing a pattern to set ingredient reserves"));
        add("gui.sakuramemorial.mnemosyne.quantum_input_reserve_tip", zhTw ? "最低保留數量：%s" : (zhCn ? "最低保留数量：%s" : "Min Ingredient Reserve: %s"));
        add("gui.sakuramemorial.mnemosyne.quantum_reserves_count", zhTw ? "已設定材料保留：%s 項" : (zhCn ? "已设定材料保留：%s 项" : "Ingredient Reserves Set: %s"));
        add("gui.sakuramemorial.mnemosyne.mod_not_installed_merequester", zhTw ? "未安裝 ME Requester 模組，請求管理功能無法使用" : (zhCn ? "未安装 ME Requester 模组，请求管理功能无法使用" : "ME Requester mod is not installed"));
        add("gui.sakuramemorial.mnemosyne.mod_not_installed_advanced_ae", zhTw ? "未安裝 AdvancedAE 模組，量子合成管理功能無法使用" : (zhCn ? "未安装 AdvancedAE 模组，量子合成管理功能无法使用" : "AdvancedAE mod is not installed"));
        add("gui.sakuramemorial.mnemosyne.terminal_width.title", zhTw ? "終端欄寬：%s 欄" : (zhCn ? "终端栏宽：%s 栏" : "Terminal Width: %s cols"));
        add("gui.sakuramemorial.mnemosyne.terminal_width.hint", zhTw ? "左鍵切換寬度 (9 / 12 / 15 / 18)｜右鍵反向切換" : (zhCn ? "左键切换宽度 (9 / 12 / 15 / 18)｜右键反向切换" : "L-Click: next width (9/12/15/18) | R-Click: previous"));
        add("message.sakuramemorial.mnemosyne_terminal.out_of_range", zhTw ? "超出無線接入點範圍。" : (zhCn ? "超出无线接入点范围。" : "Out of Wireless Access Point range."));

        // 47 Infinite Storage Cells (infinite_cell_* + custom_infinite_cell)
        addInfiniteCellTranslations(zhCn, zhTw);

        // Pattern amount modal, universal shorthand validation, Infinite Cell & Infinite Unit tooltips
        add("gui.sakuramemorial.pattern.set_amount",
                zhTw ? "設定樣板材料數量" : (zhCn ? "设置样板材料数量" : "Set Pattern Amount"));
        add("gui.sakuramemorial.pattern.slot_input",
                zhTw ? "輸入槽位 #%s" : (zhCn ? "输入槽位 #%s" : "Input Slot #%s"));
        add("gui.sakuramemorial.pattern.slot_output",
                zhTw ? "輸出槽位 #%s" : (zhCn ? "输出槽位 #%s" : "Output Slot #%s"));
        add("gui.sakuramemorial.pattern.slot_hint_processing",
                zhTw ? "中鍵：輸入數量｜Shift/Ctrl+滾輪：調整｜右鍵：清除"
                        : (zhCn ? "中键：输入数量｜Shift/Ctrl+滚轮：调整｜右键：清除"
                        : "Middle-Click: set amount | Shift/Ctrl+Scroll: ±amt | R-Click: clear"));
        add("gui.sakuramemorial.pattern.slot_hint_normal",
                zhTw ? "滾輪：調整數量｜右鍵：清除"
                        : (zhCn ? "滚轮：调整数量｜右键：清除"
                        : "Scroll: adjust amount | R-Click: clear"));
        add("gui.sakuramemorial.pattern.scale_mul",
                zhTw ? "整體倍增 ×%s（所有輸入與輸出）"
                        : (zhCn ? "整体倍增 ×%s（所有输入与输出）"
                        : "Multiply all inputs & outputs by ×%s"));
        add("gui.sakuramemorial.pattern.scale_div_exact",
                zhTw ? "整體收縮 ÷%s（維持精確比例）"
                        : (zhCn ? "整体收缩 ÷%s（维持精确比例）"
                        : "Divide all inputs & outputs by ÷%s (exact ratio)"));
        add("gui.sakuramemorial.pattern.scale_div_inexact",
                zhTw ? "無法被 %s 整除（Ctrl+左鍵：強制取整數商，下限 1）"
                        : (zhCn ? "无法被 %s 整除（Ctrl+左键：强制取整数商，下限 1）"
                        : "Not evenly divisible by %s (Ctrl+Click: force integer quotient, min 1)"));
        add("gui.sakuramemorial.number.invalid",
                zhTw ? "數值或表達式無效" : (zhCn ? "数值或表达式无效" : "Invalid number or expression"));
        add("gui.sakuramemorial.mnemosyne.infinite_header",
                zhTw ? "∞ 無限供應（共 %s 種資源）· 0 AE/t"
                        : (zhCn ? "∞ 无限供应（共 %s 种资源）· 0 AE/t"
                        : "∞ Infinite Supply (%s resources) · 0 AE/t"));
        add("tooltip.sakuramemorial.infinite_cell.desc",
                zhTw ? "∞ 零耗電無限供應並無限回收（可於終端與自動合成中視作無限來源）"
                        : (zhCn ? "∞ 零耗电无限供应并无限回收（可在终端与自动合成中视作无限来源）"
                        : "∞ Zero-power infinite supply & void sink (treated as unlimited in terminals & autocrafting)"));
        add("tooltip.sakuramemorial.infinite_cell.provides_single",
                zhTw ? "無限供應：%s" : (zhCn ? "无限供应：%s" : "Provides: %s"));
        add("tooltip.sakuramemorial.infinite_cell.provides_multi",
                zhTw ? "無限供應共 %s 種資源" : (zhCn ? "无限供应共 %s 种资源" : "Provides %s resources infinitely"));
        add("tooltip.sakuramemorial.infinite_cell.custom_empty",
                zhTw ? "尚未配置自訂資源（空白範本）" : (zhCn ? "尚未配置自定义资源（空白模板）" : "No custom resources configured (blank template)"));
        add("tooltip.sakuramemorial.infinite_cell.custom_kjs_hint",
                zhTw ? "自訂無限資源範本（可混裝物品、流體、化學品與 AE 鍵）"
                        : (zhCn ? "自定义无限资源模板（可混装物品、流体、化学品与 AE 键）"
                        : "Custom infinite cell template (can hold mixed items, fluids, chemicals & AE Keys)"));
        add("tooltip.sakuramemorial.mnemosyne.infinite_unit_desc",
                zhTw ? "安裝於幻憶秘閣存儲槽位，0 AE/t 無限供應以下 %s 種資源："
                        : (zhCn ? "安装于幻忆秘阁存储槽位，0 AE/t 无限供应以下 %s 种资源："
                        : "Install in Mnemosyne Storage Wall for 0 AE/t infinite supply of %s resources:"));
        add("tooltip.sakuramemorial.mnemosyne.infinite_custom_empty",
                zhTw ? "尚未設定自訂無限資源"
                        : (zhCn ? "尚未设定自定义无限资源"
                        : "No custom infinite resources configured yet"));
        add("tooltip.sakuramemorial.mnemosyne.infinite_more",
                zhTw ? "  … 還有 %s 種（按住 Shift 檢視全部）"
                        : (zhCn ? "  … 还有 %s 种（按住 Shift 查看全部）"
                        : "  … and %s more (hold Shift to view all)"));
    }

    private void addInfiniteCellTranslations(boolean zhCn, boolean zhTw) {
        addInfCell("infinite_cell_water", zhCn, zhTw, "Infinite Water Cell", "无限水磁盘", "無限水磁盤");
        addInfCell("infinite_cell_lava", zhCn, zhTw, "Infinite Lava Cell", "无限熔岩磁盘", "無限熔岩磁盤");
        addInfCell("infinite_cell_milk", zhCn, zhTw, "Infinite Milk Cell", "无限牛奶磁盘", "無限牛奶磁盤");
        addInfCell("infinite_cell_powder_snow", zhCn, zhTw, "Infinite Powder Snow Cell", "无限细雪磁盘", "無限細雪磁盤");

        addInfCell("infinite_cell_gravel", zhCn, zhTw, "Infinite Gravel Cell", "无限沙砾磁盘", "無限礫石磁盤");
        addInfCell("infinite_cell_dirt", zhCn, zhTw, "Infinite Dirt Cell", "无限泥土磁盘", "無限泥土磁盤");
        addInfCell("infinite_cell_sand", zhCn, zhTw, "Infinite Sand Cell", "无限沙子磁盘", "無限沙子磁盤");
        addInfCell("infinite_cell_clay_ball", zhCn, zhTw, "Infinite Clay Ball Cell", "无限黏土球磁盘", "無限黏土球磁盤");
        addInfCell("infinite_cell_mud", zhCn, zhTw, "Infinite Mud Cell", "无限泥巴磁盘", "無限泥巴磁盤");

        addInfCell("infinite_cell_cobblestone", zhCn, zhTw, "Infinite Cobblestone Cell", "无限圆石磁盘", "無限鵝卵石磁盤");
        addInfCell("infinite_cell_cobbled_deepslate", zhCn, zhTw, "Infinite Cobbled Deepslate Cell", "无限深板岩圆石磁盘", "無限深板岩碎石磁盤");
        addInfCell("infinite_cell_andesite", zhCn, zhTw, "Infinite Andesite Cell", "无限安山岩磁盘", "無限安山岩磁盤");
        addInfCell("infinite_cell_diorite", zhCn, zhTw, "Infinite Diorite Cell", "无限闪长岩磁盘", "無限閃長岩磁盤");
        addInfCell("infinite_cell_granite", zhCn, zhTw, "Infinite Granite Cell", "无限花岗岩磁盘", "無限花崗岩磁盤");
        addInfCell("infinite_cell_tuff", zhCn, zhTw, "Infinite Tuff Cell", "无限凝灰岩磁盘", "無限凝灰岩磁盤");
        addInfCell("infinite_cell_calcite", zhCn, zhTw, "Infinite Calcite Cell", "无限方解石磁盘", "無限方解石磁盤");
        addInfCell("infinite_cell_netherrack", zhCn, zhTw, "Infinite Netherrack Cell", "无限下界岩磁盘", "無限地獄石磁盤");
        addInfCell("infinite_cell_blackstone", zhCn, zhTw, "Infinite Blackstone Cell", "无限黑石磁盘", "無限黑石磁盤");
        addInfCell("infinite_cell_obsidian", zhCn, zhTw, "Infinite Obsidian Cell", "无限黑曜石磁盘", "無限黑曜石磁盤");
        addInfCell("infinite_cell_end_stone", zhCn, zhTw, "Infinite End Stone Cell", "无限末地石磁盘", "無限終界石磁盤");

        addInfCell("infinite_cell_ice", zhCn, zhTw, "Infinite Ice Cell", "无限冰磁盘", "無限冰磁盤");
        addInfCell("infinite_cell_snowball", zhCn, zhTw, "Infinite Snowball Cell", "无限雪球磁盘", "無限雪球磁盤");
        addInfCell("infinite_cell_glacial_aether", zhCn, zhTw, "Infinite Glacial Aether Cell", "无限霜华灵液磁盘", "無限霜華靈液磁盤");
        addInfCell("infinite_cell_liquid_memory", zhCn, zhTw, "Infinite Liquid Memory Cell", "无限幻忆灵泉磁盘", "無限幻憶靈泉磁盤");

        addInfCell("infinite_cell_dyes", zhCn, zhTw, "Infinite Dyes Cell", "无限染料磁盘", "無限染料磁盤");
        addInfCell("infinite_cell_concrete", zhCn, zhTw, "Infinite Concretes Cell", "无限混凝土磁盘", "無限混凝土磁盤");

        addInfCell("infinite_cell_cherry_log", zhCn, zhTw, "Infinite Cherry Log Cell", "无限樱花原木磁盘", "無限櫻花原木磁盤");
        addInfCell("infinite_cell_cherry_leaves", zhCn, zhTw, "Infinite Cherry Leaves Cell", "无限樱花树叶磁盘", "無限櫻花樹葉磁盤");
        addInfCell("infinite_cell_cherry_sapling", zhCn, zhTw, "Infinite Cherry Sapling Cell", "无限樱花树苗磁盘", "無限櫻花樹苗磁盤");
        addInfCell("infinite_cell_pink_petals", zhCn, zhTw, "Infinite Pink Petals Cell", "无限粉红色花簇磁盘", "無限粉紅色花瓣磁盤");

        addInfCell("infinite_cell_sky_stone_dust", zhCn, zhTw, "Infinite Sky Stone Dust Cell", "无限陨石粉磁盘", "無限隕石粉磁盤");
        addInfCell("infinite_cell_matter_ball", zhCn, zhTw, "Infinite Matter Ball Cell", "无限物质球磁盘", "無限物質球磁盤");
        addInfCell("infinite_cell_singularity", zhCn, zhTw, "Infinite Singularity Cell", "无限奇点磁盘", "無限奇點磁盤");
        addInfCell("infinite_cell_blank_pattern", zhCn, zhTw, "Infinite Blank Pattern Cell", "无限空白样板磁盘", "無限空白樣板磁盤");

        addInfCell("infinite_cell_astral_dust", zhCn, zhTw, "Infinite Astral Dust Cell", "无限星宇粉磁盘", "無限星宇粉磁盤");
        addInfCell("infinite_cell_weeping_rime", zhCn, zhTw, "Infinite Weeping Rime Cell", "无限泣霜结晶磁盘", "無限泣霜結晶磁盤");
        addInfCell("infinite_cell_ethereal_haze", zhCn, zhTw, "Infinite Ethereal Haze Cell", "无限缥缈薄霭磁盘", "無限縹緲薄靄磁盤");
        addInfCell("infinite_cell_vitality_prima", zhCn, zhTw, "Infinite Vitality Prima Cell", "无限生机原质磁盘", "無限生機原質磁盤");
        addInfCell("infinite_cell_radiant_gleam", zhCn, zhTw, "Infinite Radiant Gleam Cell", "无限圣辉流光磁盘", "無限聖輝流光磁盤");
        addInfCell("infinite_cell_blight_ichor", zhCn, zhTw, "Infinite Blight Ichor Cell", "无限腐蚀瘴髓磁盘", "無限腐蝕瘴髓磁盤");
        addInfCell("infinite_cell_abyssal_dread", zhCn, zhTw, "Infinite Abyssal Dread Cell", "无限冥渊梦魇磁盘", "無限冥淵夢魘磁盤");
        addInfCell("infinite_cell_chrono_echo", zhCn, zhTw, "Infinite Chrono Echo Cell", "无限岁月残响磁盘", "無限歲月殘響磁盤");

        addInfCell("infinite_cell_sakura_memorial", zhCn, zhTw, "Infinite Sakura Memorial Cell", "无限繁樱幻忆磁盘", "無限繁櫻幻憶磁盤");
        addInfCell("infinite_cell_voltaic_surge", zhCn, zhTw, "Infinite Voltaic Surge Cell", "无限天霆电弧磁盘", "無限天霆電弧磁盤");
        addInfCell("infinite_cell_cosmic_reverie", zhCn, zhTw, "Infinite Cosmic Reverie Cell", "无限星河残梦磁盘", "無限星河殘夢磁盤");
        addInfCell("infinite_cell_mortal_devotion", zhCn, zhTw, "Infinite Mortal Devotion Cell", "无限众生愿力磁盘", "無限眾生願力磁盤");

        addInfCell("infinite_cell_oxygen", zhCn, zhTw, "Infinite Oxygen Cell", "无限氧气磁盘", "無限氧氣磁盤");
        addInfCell("infinite_cell_hydrogen", zhCn, zhTw, "Infinite Hydrogen Cell", "无限氢气磁盘", "無限氫氣磁盤");
        addInfCell("infinite_cell_chlorine", zhCn, zhTw, "Infinite Chlorine Cell", "无限氯气磁盘", "無限氯氣磁盤");
        addInfCell("infinite_cell_steam", zhCn, zhTw, "Infinite Steam Cell", "无限水蒸气磁盘", "無限水蒸氣磁盤");
        addInfCell("infinite_cell_brine", zhCn, zhTw, "Infinite Brine Cell", "无限盐水磁盘", "無限鹽水磁盤");
        addInfCell("infinite_cell_sodium", zhCn, zhTw, "Infinite Sodium Cell", "无限钠磁盘", "無限鈉磁盤");

        addInfCell("custom_infinite_cell", zhCn, zhTw, "Custom Infinite Cell", "自定义无限磁盘", "自訂無限磁盤");
    }

    private void addInfCell(String id, boolean zhCn, boolean zhTw, String en, String cn, String tw) {
        add("item.sakuramemorial." + id, zhTw ? tw : (zhCn ? cn : en));
    }

    private void addConfigTranslations(boolean zhCn, boolean zhTw) {
        // NeoForge Config Screen root & file sections
        addCfgTitle("sakuramemorial.configuration.title", zhCn, zhTw,
                "AE2: Sakura Memorial Config",
                "AE2: 繁樱幻忆 配置",
                "AE2: 繁櫻幻憶 設定");
        addCfgTitle("sakuramemorial.configuration.section.sakuramemorial.common.toml", zhCn, zhTw,
                "Common & Worldgen Config",
                "通用与世界生成配置",
                "通用與世界生成設定");
        addCfgTitle("sakuramemorial.configuration.section.sakuramemorial.common.toml.title", zhCn, zhTw,
                "AE2: Sakura Memorial — Common Config",
                "AE2: 繁樱幻忆 — 通用配置",
                "AE2: 繁櫻幻憶 — 通用設定");
        addCfgTitle("sakuramemorial.configuration.section.sakuramemorial.server.toml", zhCn, zhTw,
                "Server & World Config",
                "服务端与世界配置",
                "伺服器與世界設定");
        addCfgTitle("sakuramemorial.configuration.section.sakuramemorial.server.toml.title", zhCn, zhTw,
                "AE2: Sakura Memorial — Server Config",
                "AE2: 繁樱幻忆 — 服务端配置",
                "AE2: 繁櫻幻憶 — 伺服器設定");
        addCfgTitle("sakuramemorial.configuration.section.sakuramemorial.client.toml", zhCn, zhTw,
                "Client Visuals & HUD Config",
                "客户端渲染与 HUD 配置",
                "客戶端渲染與 HUD 設定");
        addCfgTitle("sakuramemorial.configuration.section.sakuramemorial.client.toml.title", zhCn, zhTw,
                "AE2: Sakura Memorial — Client Config",
                "AE2: 繁樱幻忆 — 客户端配置",
                "AE2: 繁櫻幻憶 — 客戶端設定");

        // ==================== CommonConfig ====================
        addCfg("sakuramemorial.configuration.structures", zhCn, zhTw,
                "Structures", "Pre-world structure generation controls. Enabled mod structures generate even if the world's vanilla 'Generate Structures' option is turned off.",
                "结构生成", "进入世界前生效的模组结构生成控制。开启时无视原版世界“生成结构”开关。",
                "結構生成", "進入世界前生效的模組結構生成控制。開啟時無視原版世界「生成結構」開關。");
        addCfg("sakuramemorial.configuration.structures.enableModStructures", zhCn, zhTw,
                "Enable Mod Structures", "Master toggle for all Sakura Memorial structure generation (ignores vanilla generate_features=false).",
                "启用模组结构生成", "所有繁樱幻忆结构的总开关（无视原版世界关闭“生成结构”的设置）。",
                "啟用模組結構生成", "所有繁櫻幻憶結構的總開關（無視原版世界關閉「生成結構」的設定）。");
        addCfg("sakuramemorial.configuration.structures.allowModStructuresInSuperflat", zhCn, zhTw,
                "Allow in Superflat Worlds", "Allow Sakura Memorial structures in Superflat worlds whose biome matches the structure's biome tag.",
                "允许超平坦世界生成", "允许在生物群系符合条件的超平坦世界中生成繁樱幻忆结构。",
                "允許超平坦世界生成", "允許在生態域符合條件的超平坦世界中生成繁櫻幻憶結構。");
        addCfg("sakuramemorial.configuration.structures.enableAliceWonderlandStructures", zhCn, zhTw,
                "Enable Wonderland Structures", "Group toggle for all 9 structures inside the Alice in Wonderland dimension.",
                "启用仙境维度结构", "爱丽丝梦游仙境维度内全部 9 座结构的分组开关。",
                "啟用仙境維度結構", "愛麗絲夢遊仙境維度內全部 9 座結構的分組開關。");
        addCfg("sakuramemorial.configuration.structures.enableSakuraMemorialHall", zhCn, zhTw,
                "Sakura Memorial Hall", "Allow Sakura Memorial Hall to generate in Cherry Grove biomes.",
                "繁樱幻忆殿", "允许繁樱幻忆殿在樱花树林中生成。",
                "繁櫻幻憶殿", "允許繁櫻幻憶殿在櫻花樹林中生成。");
        addCfg("sakuramemorial.configuration.structures.enablePolarObservatory", zhCn, zhTw,
                "Polar Observatory", "Allow Polar Observatory to generate in snowy biomes.",
                "极地观测站", "允许极地观测站在雪原与冰刺等寒冷群系中生成。",
                "極地觀測站", "允許極地觀測站在雪原與冰刺等寒冷生態域中生成。");
        addCfg("sakuramemorial.configuration.structures.enableLostAstralShip", zhCn, zhTw,
                "Lost Astral Ship", "Allow Lost Astral Ship to generate in the Nether.",
                "失落星舟", "允许失落星舟在下界中生成。",
                "失落星舟", "允許失落星舟在地獄中生成。");
        addCfg("sakuramemorial.configuration.structures.enableTreeOfMiracles", zhCn, zhTw,
                "Tree of Miracles", "Allow Tree of Miracles to generate on outer End islands.",
                "奇迹之树", "允许奇迹之树在末地外岛中生成。",
                "奇蹟之樹", "允許奇蹟之樹在終界外島中生成。");
        addCfg("sakuramemorial.configuration.structures.enableWhiteRabbitHouse", zhCn, zhTw,
                "White Rabbit's Cottage", "Allow White Rabbit's Cottage to generate in Wonderland.",
                "白兔先生的小屋", "允许白兔先生的小屋在仙境中生成。",
                "白兔先生的小屋", "允許白兔先生的小屋在仙境中生成。");
        addCfg("sakuramemorial.configuration.structures.enableMadTeaPartyPavilion", zhCn, zhTw,
                "Mad Hatter's Tea-Party Pavilion", "Allow Mad Hatter's Tea-Party Pavilion to generate in Wonderland.",
                "疯帽匠的永恒午茶亭", "允许疯帽匠的永恒午茶亭在仙境中生成。",
                "瘋帽匠的永恆午茶亭", "允許瘋帽匠的永恆午茶亭在仙境中生成。");
        addCfg("sakuramemorial.configuration.structures.enableCaterpillarMushroomSanctuary", zhCn, zhTw,
                "Caterpillar's Blue Mushroom Sanctuary", "Allow Caterpillar's Blue Mushroom Sanctuary to generate in Wonderland.",
                "智虫的巨型蓝蕈圣台", "允许智虫的巨型蓝蕈圣台在仙境中生成。",
                "智蟲的巨型藍蕈聖台", "允許智蟲的巨型藍蕈聖台在仙境中生成。");
        addCfg("sakuramemorial.configuration.structures.enableQueenCroquetPalace", zhCn, zhTw,
                "Queen of Hearts' Royal Castle", "Allow Queen of Hearts' Royal Castle to generate in Wonderland.",
                "红心皇后皇家城堡", "允许红心皇后皇家城堡在仙境中生成。",
                "紅心皇后皇家城堡", "允許紅心皇后皇家城堡在仙境中生成。");
        addCfg("sakuramemorial.configuration.structures.enableJabberwockTumtumLair", zhCn, zhTw,
                "Jabberwock's Tumtum Lair", "Allow Jabberwock's Tumtum Lair to generate in Wonderland.",
                "炸脖龙的奇想木巢穴", "允许炸脖龙的奇想木巢穴在仙境中生成。",
                "炸脖龍的奇想木巢穴", "允許炸脖龍的奇想木巢穴在仙境中生成。");
        addCfg("sakuramemorial.configuration.structures.enableLookingGlassChessBoard", zhCn, zhTw,
                "Looking-Glass Promotion Chessboard", "Allow Looking-Glass Promotion Chessboard to generate in Wonderland.",
                "镜中升变棋盘", "允许镜中升变棋盘在仙境中生成。",
                "鏡中升變棋盤", "允許鏡中升變棋盤在仙境中生成。");
        addCfg("sakuramemorial.configuration.structures.enableHumptyHighWall", zhCn, zhTw,
                "Humpty Dumpty's High Wall", "Allow Humpty Dumpty's High Wall to generate in Wonderland.",
                "矮胖子的高墙", "允许矮胖子的高墙在仙境中生成。",
                "矮胖子的高牆", "允許矮胖子的高牆在仙境中生成。");
        addCfg("sakuramemorial.configuration.structures.enablePoolOfTears", zhCn, zhTw,
                "Pool of Tears", "Allow Pool of Tears to generate in Wonderland.",
                "眼泪之池", "允许眼泪之池在仙境中生成。",
                "眼淚之池", "允許眼淚之池在仙境中生成。");
        addCfg("sakuramemorial.configuration.structures.enableLobsterQuadrilleCove", zhCn, zhTw,
                "Lobster Quadrille Cove", "Allow Lobster Quadrille Cove to generate in Wonderland.",
                "龙虾方块舞礁岸", "允许龙虾方块舞礁岸在仙境中生成。",
                "龍蝦方塊舞礁岸", "允許龍蝦方塊舞礁岸在仙境中生成。");

        // ==================== ClientConfig ====================
        addCfg("sakuramemorial.configuration.rendering", zhCn, zhTw,
                "Rendering", "Client rendering distance and name styling options.",
                "渲染", "客户端渲染距离与动态命名样式选项。",
                "渲染", "客戶端渲染距離與動態命名樣式選項。");
        addCfg("sakuramemorial.configuration.rendering.multiblockVfxViewDistance", zhCn, zhTw,
                "Multiblock VFX View Distance", "Maximum render distance (in blocks) for multiblock core VFX renderers.",
                "多方块特效视距", "多方块核心特效渲染器的最大可视距离（格）。",
                "多方塊特效視距", "多方塊核心特效渲染器的最大可視距離（格）。");
        addCfg("sakuramemorial.configuration.rendering.enableDynamicGradientNames", zhCn, zhTw,
                "Dynamic Gradient Item Names", "Enable animated gradient item names; when disabled, static base colors are used.",
                "动态渐变物品名称", "启用物品名称的动态渐变动画；关闭时改用静态基准色。",
                "動態漸變物品名稱", "啟用物品名稱的動態漸變動畫；關閉時改用靜態基準色。");

        addCfg("sakuramemorial.configuration.particles", zhCn, zhTw,
                "Particles", "Client particle density controls.",
                "粒子效果", "客户端粒子密度控制。",
                "粒子效果", "客戶端粒子密度控制。");
        addCfg("sakuramemorial.configuration.particles.particleDensityMultiplier", zhCn, zhTw,
                "Particle Density Multiplier", "Global multiplier for client-side mod particles (0.0 disables, 2.0 doubles).",
                "粒子密度倍率", "全模组客户端自主生成粒子的全局倍率（0.0 为关闭，2.0 为双倍）。",
                "粒子密度倍率", "全模組客戶端自主生成粒子的全域倍率（0.0 為關閉，2.0 為雙倍）。");

        addCfg("sakuramemorial.configuration.audio", zhCn, zhTw,
                "Audio & SFX", "Per-category client volume multipliers for Sakura Memorial music and custom SFX.",
                "音效与音乐", "繁樱幻忆各分类自定义音效与音乐的客户端全局音量比例。",
                "音效與音樂", "繁櫻幻憶各分類自訂音效與音樂的客戶端全域音量比例。");
        addCfg("sakuramemorial.configuration.audio.bossMusicVolume", zhCn, zhTw,
                "Boss Music Volume", "Global volume multiplier for Queen of Hearts boss battle music (0.0 mutes, 1.0 default).",
                "BOSS 战音乐音量", "红心皇后 BOSS 战多阶段音乐的全局音量比例（0.0 为静音，1.0 为默认）。",
                "BOSS 戰音樂音量", "紅心皇后 BOSS 戰多階段音樂的全域音量比例（0.0 為靜音，1.0 為預設）。");
        addCfg("sakuramemorial.configuration.audio.wonderlandSfxVolume", zhCn, zhTw,
                "Wonderland & Boss SFX Volume", "Global volume multiplier for Wonderland dimension, mechanics, and Queen boss SFX.",
                "仙境与皇后技能音效音量", "仙境维度进出、机制事件与红心皇后技能音效的全局音量比例。",
                "仙境與皇后技能音效音量", "仙境維度進出、機制事件與紅心皇后技能音效的全域音量比例。");
        addCfg("sakuramemorial.configuration.audio.weaponSfxVolume", zhCn, zhTw,
                "Weapon SFX Volume", "Global volume multiplier for all mod weapon SFX (Cryo Saber, Aurora Bow, Vorpal Sword).",
                "武器音效音量", "所有模组武器（霜华光剑、极光弓、佛帕尔神剑等）音效的全局音量比例。",
                "武器音效音量", "所有模組武器（霜華光劍、極光弓、佛帕爾神劍等）音效的全域音量比例。");
        addCfg("sakuramemorial.configuration.audio.toolSfxVolume", zhCn, zhTw,
                "Tool & Staff SFX Volume", "Global volume multiplier for all mod tool and staff SFX (Omni-Tool, Dreamwand, Memorial Staff).",
                "工具与法杖音效音量", "所有模组工具与法杖（星穹万用工具、梦境法杖、忆念之杖等）音效的全局音量比例。",
                "工具與法杖音效音量", "所有模組工具與法杖（星穹萬用工具、夢境法杖、憶念之杖等）音效的全域音量比例。");
        addCfg("sakuramemorial.configuration.audio.armorSfxVolume", zhCn, zhTw,
                "Armor & Totem SFX Volume", "Global volume multiplier for all mod armor shield and Memorial Totem SFX.",
                "盔甲与图腾音效音量", "所有模组盔甲挡伤与往昔幻影图腾触发音效的全局音量比例。",
                "盔甲與圖騰音效音量", "所有模組盔甲擋傷與往昔幻影圖騰觸發音效的全域音量比例。");
        addCfg("sakuramemorial.configuration.audio.icySfxVolume", zhCn, zhTw,
                "Icy Companion SFX Volume", "Global volume multiplier for Icy attack and Cryo-Soul Totem SFX.",
                "冰儿音效音量", "冰儿冰弹攻击与冰魂图腾触发音效的全局音量比例。",
                "冰兒音效音量", "冰兒冰彈攻擊與冰魂圖騰觸發音效的全域音量比例。");
        addCfg("sakuramemorial.configuration.audio.curioSfxVolume", zhCn, zhTw,
                "Curio & Decor SFX Volume", "Global volume multiplier for curio, charm, and interactive decorative block SFX.",
                "饰品与交互方块音效音量", "所有饰品护符、怀表与玫瑰茶具／奖杯等交互音效的全局音量比例。",
                "飾品與互動方塊音效音量", "所有飾品護符、懷錶與玫瑰茶具／獎盃等互動音效的全域音量比例。");

        addCfg("sakuramemorial.configuration.hud_and_preview", zhCn, zhTw,
                "HUD & Preview", "HUD layout offsets and ghost preview / barrier rendering limits.",
                "HUD 与预览", "HUD 位置偏移及投影预览／幻境边界渲染上限。",
                "HUD 與預覽", "HUD 位置偏移及投影預覽／幻境邊界渲染上限。");
        addCfg("sakuramemorial.configuration.hud_and_preview.omniToolHudOffsetX", zhCn, zhTw,
                "Omni-Tool HUD Offset X", "Horizontal pixel offset of the Cosmilite Omni-Tool HUD relative to crosshair.",
                "寰宇全能工具 HUD 水平偏移", "寰宇全能工具 HUD 相对准心的水平像素偏移。",
                "寰宇全能工具 HUD 水平偏移", "寰宇全能工具 HUD 相對準心的水平像素偏移。");
        addCfg("sakuramemorial.configuration.hud_and_preview.omniToolHudOffsetY", zhCn, zhTw,
                "Omni-Tool HUD Offset Y", "Vertical pixel offset of the Cosmilite Omni-Tool HUD relative to crosshair.",
                "寰宇全能工具 HUD 垂直偏移", "寰宇全能工具 HUD 相对准心的垂直像素偏移。",
                "寰宇全能工具 HUD 垂直偏移", "寰宇全能工具 HUD 相對準心的垂直像素偏移。");
        addCfg("sakuramemorial.configuration.hud_and_preview.dreamwandPreviewRenderDistance", zhCn, zhTw,
                "Dreamwand Preview Distance", "Maximum render distance (in blocks) for Dreamwand structure ghost previews.",
                "幻梦法杖预览距离", "幻梦法杖多方块投影预览的最大渲染距离（格）。",
                "幻夢法杖預覽距離", "幻夢法杖多方塊投影預覽的最大渲染距離（格）。");
        addCfg("sakuramemorial.configuration.hud_and_preview.dreamwandGhostAlpha", zhCn, zhTw,
                "Dreamwand Ghost Alpha", "Opacity of Dreamwand structure preview ghost blocks (0.1 ~ 1.0).",
                "幻梦法杖投影透明度", "幻梦法杖多方块预览投影方块的不透明度（0.1 ~ 1.0）。",
                "幻夢法杖投影透明度", "幻夢法杖多方塊預覽投影方塊的不透明度（0.1 ~ 1.0）。");
        addCfg("sakuramemorial.configuration.hud_and_preview.wonderlandBarrierScanRadius", zhCn, zhTw,
                "Wonderland Barrier Scan Radius", "Scan radius (in blocks) around the player for Sakura Wonderland barrier visuals.",
                "仙境结界扫描半径", "玩家周围扫描繁樱幻梦仙境结界方块的最大半径（格）。",
                "仙境結界掃描半徑", "玩家周圍掃描繁櫻幻夢仙境結界方塊的最大半徑（格）。");
        addCfg("sakuramemorial.configuration.hud_and_preview.wonderlandBarrierMaxRendered", zhCn, zhTw,
                "Wonderland Barrier Max Rendered", "Maximum number of Sakura Wonderland barrier blocks rendered per frame.",
                "仙境结界单帧渲染上限", "每帧最多渲染的繁樱幻梦仙境结界方块数量。",
                "仙境結界單幀渲染上限", "每幀最多渲染的繁櫻幻夢仙境結界方塊數量。");
        addCfg("sakuramemorial.configuration.hud_and_preview.wonderlandBarrierMaxParticlesPerTick", zhCn, zhTw,
                "Wonderland Barrier Max Particles/Tick", "Maximum sakura barrier particles spawned per tick around the player.",
                "仙境结界每刻粒子上限", "每 tick 最多生成的繁樱幻梦仙境结界粒子数量。",
                "仙境結界每刻粒子上限", "每 tick 最多生成的繁櫻幻夢仙境結界粒子數量。");

        // ==================== ServerConfig: [machines] ====================
        addCfg("sakuramemorial.configuration.machines", zhCn, zhTw,
                "Machines", "Single-block machine & generator tuning options.",
                "单方块机器", "单方块机器与发电机调优选项。",
                "單方塊機器", "單方塊機器與發電機調優選項。");
        addCfg("sakuramemorial.configuration.machines.generatorPassiveAePerTick", zhCn, zhTw,
                "Generator Passive AE/t", "Passive AE/t generated by the Sakura Memorial Generator without fuel.",
                "发电机基础被动发电 (AE/t)", "繁樱幻忆发电机无燃料时的基础被动发电速率（AE/t）。",
                "發電機基礎被動發電 (AE/t)", "繁櫻幻憶發電機無燃料時的基礎被動發電速率（AE/t）。");
        addCfg("sakuramemorial.configuration.machines.machineAutoIoIntervalTicks", zhCn, zhTw,
                "Machine Auto I/O Interval", "Tick interval between automatic machine side item/fluid/chemical pushes & pulls.",
                "机器自动 I/O 间隔 (tick)", "单方块机器自动推送／拉取物品、流体与化学品的 tick 间隔。",
                "機器自動 I/O 間隔 (tick)", "單方塊機器自動推送／拉取物品、流體與化學品的 tick 間隔。");
        addCfg("sakuramemorial.configuration.machines.genesisOutputMultiplier", zhCn, zhTw,
                "Genesis Output Multiplier", "Output multiplier when crafting at Genesis Speed tier (exempt items remain 1x).",
                "创世级产出倍率", "创世级速度下的产出倍率（特例产物维持 1 倍）。",
                "創世級產出倍率", "創世級速度下的產出倍率（特例產物維持 1 倍）。");
        addCfg("sakuramemorial.configuration.machines.starbreakerMinEnergyPerBlock", zhCn, zhTw,
                "Starbreaker Min AE/Block", "Minimum AE energy consumed per mined block in the Starbreaker.",
                "碎星机单格最低耗电 (AE)", "繁樱碎星机每挖掘 1 个方块的最低 AE 耗电。",
                "碎星機單格最低耗電 (AE)", "繁櫻碎星機每挖掘 1 個方塊的最低 AE 耗電。");
        addCfg("sakuramemorial.configuration.machines.starbreakerEnableAnnihilationPlane", zhCn, zhTw,
                "Starbreaker: Annihilation Plane", "Allow ME Annihilation Plane + AE Output Card mode in Sakura Starbreaker.",
                "碎星仪：破坏面板模式", "允许繁樱碎星仪安装破坏面板与 AE 输出卡采集本模组 AE 键与高空粉尘。",
                "碎星儀：破壞面板模式", "允許繁櫻碎星儀安裝破壞面板與 AE 輸出卡採集本模組 AE 鍵與高空粉塵。");
        addCfg("sakuramemorial.configuration.machines.starbreakerEnableAe2LtCompat", zhCn, zhTw,
                "Starbreaker: AE2LT Compat", "Allow Firmament Dust, Floating Matter, and Lightning Collector in Sakura Starbreaker.",
                "碎星仪：AE2 闪电科技联动", "允许碎星仪联动苍穹粉、漂浮物质与闪电收集器。",
                "碎星儀：AE2 閃電科技聯動", "允許碎星儀聯動蒼穹粉、漂浮物質與閃電收集器。");
        addCfg("sakuramemorial.configuration.machines.starbreakerEnableAe2GvtCompat", zhCn, zhTw,
                "Starbreaker: AE2GVT Compat", "Allow Graviton Collector (Black Hole / White Hole) in Sakura Starbreaker.",
                "碎星仪：AE2 引力科技联动", "允许碎星仪联动引力子收集器（黑洞／白洞）。",
                "碎星儀：AE2 引力科技聯動", "允許碎星儀聯動引力子收集器（黑洞／白洞）。");
        addCfg("sakuramemorial.configuration.machines.starbreakerEnableOmnisequenceCompat", zhCn, zhTw,
                "Starbreaker: Omnisequence Compat", "Allow Star Sea Calculation Mainframe (Star Signal Flow) in Sakura Starbreaker.",
                "碎星仪：万象构序联动", "允许碎星仪联动星海解算主楼收集星讯流。",
                "碎星儀：萬象構序聯動", "允許碎星儀聯動星海解算主樓收集星訊流。");
        addCfg("sakuramemorial.configuration.machines.starbreakerEnableDataEnergisticsCompat", zhCn, zhTw,
                "Starbreaker: Data Energistics Compat", "Allow Data Extractor, Data Sanctum, and bonus Binary output from Digitalized Meteorite / Residual Data Ore in Sakura Starbreaker.",
                "碎星仪：数据能源联动", "允许碎星仪联动数据提取仪、维度解离总站，以及挖掘数位化陨石与残存数据矿石时额外产出二进制。",
                "碎星儀：數據能源聯動", "允許碎星儀聯動數據提取儀、維度解離總站，以及挖掘數位化隕石與殘存數據礦石時額外產出二進制。");
        addCfg("sakuramemorial.configuration.machines.junk_protection", zhCn, zhTw,
                "Junk Consumption Protection", "Protect valuable items from being destroyed by junk-consuming recipes (Sakura Collapsor & Sakura Starbreaker).",
                "垃圾消耗保护", "防止工具、盔甲、容器、元件与珍贵物品被繁樱坍缩仪或碎星仪当成垃圾误吞。",
                "垃圾消耗保護", "防止工具、盔甲、容器、元件與珍貴物品被繁櫻坍縮儀或碎星儀當成垃圾誤吞。");
        addCfg("sakuramemorial.configuration.machines.junk_protection.enabled", zhCn, zhTw,
                "Enable Junk Protection", "Master switch for junk consumption protection.",
                "启用垃圾保护", "垃圾防误吞保护的总开关。",
                "啟用垃圾保護", "垃圾防誤吞保護的總開關。");
        addCfg("sakuramemorial.configuration.machines.junk_protection.excludeToolsAndArmor", zhCn, zhTw,
                "Protect Tools & Armor", "Prevent tools, armor, weapons, equipables, Curios, and damageable gear from being consumed as junk.",
                "保护工具与盔甲", "禁止消耗工具、盔甲、武器、饰品与可损耗装备。",
                "保護工具與盔甲", "禁止消耗工具、盔甲、武器、飾品與可損耗裝備。");
        addCfg("sakuramemorial.configuration.machines.junk_protection.excludeContainers", zhCn, zhTw,
                "Protect Containers", "Prevent shulker boxes, bundles, backpacks, and items carrying container contents from being consumed as junk.",
                "保护容器与背包", "禁止消耗潜影盒、收纳袋及携带内部物品栏的容器。",
                "保護容器與背包", "禁止消耗界伏盒、收納袋及攜帶內部物品欄的容器。");
        addCfg("sakuramemorial.configuration.machines.junk_protection.excludeStorageAndModules", zhCn, zhTw,
                "Protect Storage Cells & Modules", "Prevent AE2 storage cells, encoded patterns, network tools, Sakura modules, and multiblock cores/units from being consumed as junk.",
                "保护存储元件与模块", "禁止消耗 AE2 存储元件、已编码样板、网络工具、本模组模块及多方块核心／单元。",
                "保護儲存元件與模塊", "禁止消耗 AE2 儲存元件、已編碼樣板、網路工具、本模組模塊及多方塊核心／單元。");
        addCfg("sakuramemorial.configuration.machines.junk_protection.excludeEnchantedOrNamed", zhCn, zhTw,
                "Protect Enchanted / Named Items", "Prevent enchanted items, enchanted books, and custom-named items from being consumed as junk.",
                "保护附魔与命名物品", "禁止消耗已附魔物品、附魔书及自定义命名物品。",
                "保護附魔與命名物品", "禁止消耗已附魔物品、附魔書及自訂命名物品。");
        addCfg("sakuramemorial.configuration.machines.junk_protection.excludeEnergyItems", zhCn, zhTw,
                "Protect Energy Items", "Prevent rechargeable FE or AE energy-storing items from being consumed as junk.",
                "保护充能物品", "禁止消耗可充能的 FE 或 AE 能量物品。",
                "保護充能物品", "禁止消耗可充能的 FE 或 AE 能量物品。");
        addCfg("sakuramemorial.configuration.machines.junk_protection.excludeRareItems", zhCn, zhTw,
                "Protect Rare / Epic Items", "Prevent RARE and EPIC rarity items from being consumed as junk.",
                "保护珍贵稀有物品", "禁止消耗稀有（RARE）或史诗（EPIC）品质的珍贵物品。",
                "保護珍貴稀有物品", "禁止消耗稀有（RARE）或史詩（EPIC）品質的珍貴物品。");
        addCfg("sakuramemorial.configuration.machines.junk_protection.extraBlacklist", zhCn, zhTw,
                "Extra Blacklist", "Additional item IDs or '#tag' entries never consumed as junk.",
                "额外禁止清单", "额外禁止被当成垃圾消耗的物品 ID 或 '#标签'。",
                "額外禁止清單", "額外禁止被當成垃圾消耗的物品 ID 或 '#標籤'。");
        addCfg("sakuramemorial.configuration.machines.junk_protection.extraWhitelist", zhCn, zhTw,
                "Extra Whitelist", "Item IDs or '#tag' entries allowed to be consumed as junk even if matched by protection rules.",
                "额外豁免清单", "即使命中保护规则仍允许当成垃圾消耗的物品 ID 或 '#标签'。",
                "額外豁免清單", "即使命中保護規則仍允許當成垃圾消耗的物品 ID 或 '#標籤'。");

        // ==================== ServerConfig: [multiblocks] ====================
        addCfg("sakuramemorial.configuration.multiblocks", zhCn, zhTw,
                "Multiblocks", "Shared multiblock behavior and per-multiblock settings.",
                "多方块结构", "多方块结构通用行为与各多方块专属配置。",
                "多方塊結構", "多方塊結構通用行為與各多方塊專屬設定。");
        addCfg("sakuramemorial.configuration.multiblocks.enableMultiblockSpawnGuard", zhCn, zhTw,
                "Enable Multiblock Spawn Guard", "Prevent hostile mobs from spawning inside formed Sakura Memorial multiblocks.",
                "启用多方块防刷怪", "禁止敌对生物在已成型的繁樱幻忆多方块内部自然生成。",
                "啟用多方塊防刷怪", "禁止敵對生物在已成型的繁櫻幻憶多方塊內部自然生成。");
        addCfg("sakuramemorial.configuration.multiblocks.multiblockRevalidateIntervalTicks", zhCn, zhTw,
                "Structure Revalidate Interval", "Tick interval for periodic structure integrity checks on formed multiblocks.",
                "结构复检间隔 (tick)", "已成型多方块定期复检结构完整性的 tick 间隔。",
                "結構複檢間隔 (tick)", "已成型多方塊定期複檢結構完整性的 tick 間隔。");
        addCfg("sakuramemorial.configuration.multiblocks.dreamwandMaxBlocksPerTick", zhCn, zhTw,
                "Dreamwand Max Blocks/Tick", "Maximum number of blocks the Dreamwand auto-builder places per tick.",
                "幻梦法杖每刻建造上限", "幻梦法杖自动建造每 tick 最多放置的方块数。",
                "幻夢法杖每刻建造上限", "幻夢法杖自動建造每 tick 最多放置的方塊數。");

        // [multiblocks.astral_spire]
        addCfg("sakuramemorial.configuration.multiblocks.astral_spire", zhCn, zhTw,
                "Astral Convergence Spire", "Fuel whitelist and coolant table for the Astral Convergence Spire.",
                "星界聚能塔", "星界聚能塔的燃料白名单与冷却液配置。",
                "星界聚能塔", "星界聚能塔的燃料白名單與冷卻液設定。");
        addCfg("sakuramemorial.configuration.multiblocks.astral_spire.inheritBasicGeneratorFuels", zhCn, zhTw,
                "Inherit Basic Generator Fuels", "Also accept vanilla furnace fuels and Sakura Generator fluid/chemical fuels.",
                "继承基础发电机燃料", "同时兼容原版熔炉燃料及繁樱单方块发电机的流体／化学品燃料。",
                "繼承基礎發電機燃料", "同時相容原版熔爐燃料及繁櫻單方塊發電機的流體／化學品燃料。");
        addCfg("sakuramemorial.configuration.multiblocks.astral_spire.solidFuels", zhCn, zhTw,
                "Solid Fuel Whitelist", "Entries in format 'item_or_#tag|totalAE|burnTicks'.",
                "固体燃料白名单", "格式：'物品ID或#标签|总AE|燃烧tick'。",
                "固體燃料白名單", "格式：'物品ID或#標籤|總AE|燃燒tick'。");
        addCfg("sakuramemorial.configuration.multiblocks.astral_spire.fluidFuels", zhCn, zhTw,
                "Fluid Fuel Whitelist", "Entries in format 'fluid_id|aePerMb|mbPerTick'.",
                "流体燃料白名单", "格式：'流体ID|每mB发电AE|每tick消耗mB'。",
                "流體燃料白名單", "格式：'流體ID|每mB發電AE|每tick消耗mB'。");
        addCfg("sakuramemorial.configuration.multiblocks.astral_spire.chemicalFuels", zhCn, zhTw,
                "Chemical Fuel Whitelist", "Entries in format 'chemical_id|aePerMb|mbPerTick' (requires Mekanism).",
                "化学品燃料白名单", "格式：'化学品ID|每mB发电AE|每tick消耗mB'（需 Mekanism）。",
                "化學品燃料白名單", "格式：'化學品ID|每mB發電AE|每tick消耗mB'（需 Mekanism）。");
        addCfg("sakuramemorial.configuration.multiblocks.astral_spire.coolants", zhCn, zhTw,
                "Fluid Coolant Definitions", "Entries in format 'fluid_id|tier|intervalTicks|mbPerInterval|multiplier' (optional '|kind:id|byproductMb').",
                "流体冷却液定义列表", "格式：'流体ID|阶级|周期tick|每周期mB|倍率'（可选附带 '|类型:ID|副产物mB'）。",
                "流體冷卻液定義列表", "格式：'流體ID|階級|週期tick|每週期mB|倍率'（可選附帶 '|類型:ID|副產物mB'）。");
        addCfg("sakuramemorial.configuration.multiblocks.astral_spire.chemicalCoolants", zhCn, zhTw,
                "Chemical Coolant Definitions", "Mekanism chemical coolants in format 'chemical_id|tier|intervalTicks|mbPerInterval|multiplier' (optional '|kind:id|byproductMb').",
                "化学品冷却剂定义列表", "通用机械化学品冷却剂，格式：'化学品ID|阶级|周期tick|每周期mB|倍率'（可选附带 '|类型:ID|副产物mB'）。",
                "化學品冷卻劑定義列表", "通用機械化學品冷卻劑，格式：'化學品ID|階級|週期tick|每週期mB|倍率'（可選附帶 '|類型:ID|副產物mB'）。");
        addCfg("sakuramemorial.configuration.multiblocks.astral_spire.solidCoolants", zhCn, zhTw,
                "Solid Coolant Definitions", "Solid coolants in format 'item_id|tier|intervalTicks|countPerInterval|multiplier' (optional '|kind:id|byproductMb').",
                "固体冷却剂定义列表", "固体冷却剂，格式：'物品ID|阶级|周期tick|每周期数量|倍率'（可选附带 '|类型:ID|副产物mB'）。",
                "固體冷卻劑定義列表", "固體冷卻劑，格式：'物品ID|階級|週期tick|每週期數量|倍率'（可選附帶 '|類型:ID|副產物mB'）。");
        addCfg("sakuramemorial.configuration.multiblocks.astral_spire.coolantByproductBlockWhenFull", zhCn, zhTw,
                "Block Coolant When Byproduct Full", "If true, coolants with byproducts pause when the byproduct output tank is full (unless exported via Upload Unit). If false, excess byproduct is discarded.",
                "副产物满槽时暂停冷却", "开启后，带副产物的冷却剂在副产物输出槽满且无法回传 ME 时会停止工作；关闭则溢出丢弃且冷却继续。",
                "副產物滿槽時暫停冷卻", "開啟後，帶副產物的冷卻劑在副產物輸出槽滿且無法回傳 ME 時會停止工作；關閉則溢出丟棄且冷卻繼續。");
        addCfg("sakuramemorial.configuration.multiblocks.astral_spire.byproductAeThreshold", zhCn, zhTw,
                "Byproduct AE Threshold", "Cumulative AE generated required to produce one Voltaic Surge byproduct cycle.",
                "副产物发电阈值 (AE)", "星界聚能塔每累计发电多少 AE 触发一次天霆电弧副产物。",
                "副產物發電閾值 (AE)", "星界聚能塔每累計發電多少 AE 觸發一次天霆電弧副產物。");
        addCfg("sakuramemorial.configuration.multiblocks.astral_spire.byproductVoltaicAmount", zhCn, zhTw,
                "Byproduct Voltaic Surge Amount", "Voltaic Surge produced per byproduct cycle (0 disables byproducts).",
                "副产物天霆电弧数量", "每次副产物触发生成的天霆电弧数量（0 为关闭副产物）。",
                "副產物天霆電弧數量", "每次副產物觸發生成的天霆電弧數量（0 為關閉副產物）。");

        // [multiblocks.wonderland]
        addCfg("sakuramemorial.configuration.multiblocks.wonderland", zhCn, zhTw,
                "Sakura Wonderland", "Weeping Rime catalysis and Sakura Memorial byproduct settings.",
                "繁樱幻梦仙境", "泣雪结晶催化消耗与繁樱幻忆副产物配置。",
                "繁櫻幻夢仙境", "泣雪結晶催化消耗與繁櫻幻憶副產物設定。");
        addCfg("sakuramemorial.configuration.multiblocks.wonderland.catalysisRimeCost", zhCn, zhTw,
                "Catalysis Weeping Rime Cost", "Weeping Rime consumed per catalysis interval (0 disables catalysis).",
                "催化泣雪结晶消耗量", "每次催化周期消耗的泣雪结晶数量（0 为禁止使用催化）。",
                "催化泣雪結晶消耗量", "每次催化週期消耗的泣雪結晶數量（0 為禁止使用催化）。");
        addCfg("sakuramemorial.configuration.multiblocks.wonderland.catalysisConsumeInterval", zhCn, zhTw,
                "Catalysis Consume Interval", "Number of completed crafts between Weeping Rime catalysis consumptions.",
                "催化消耗间隔（次）", "每完成多少次合成触发一次泣雪结晶催化消耗。",
                "催化消耗間隔（次）", "每完成多少次合成觸發一次泣雪結晶催化消耗。");
        addCfg("sakuramemorial.configuration.multiblocks.wonderland.byproductCraftInterval", zhCn, zhTw,
                "Byproduct Craft Interval", "Number of completed crafts required to produce Sakura Memorial byproducts.",
                "副产物触发间隔（次）", "每完成多少次合成产出一次繁樱幻忆副产物。",
                "副產物觸發間隔（次）", "每完成多少次合成產出一次繁櫻幻憶副產物。");
        addCfg("sakuramemorial.configuration.multiblocks.wonderland.byproductSakuraAmount", zhCn, zhTw,
                "Byproduct Sakura Memorial Amount", "Sakura Memorial produced per byproduct trigger (0 disables byproducts).",
                "副产物繁樱幻忆数量", "每次副产物触发生成的繁樱幻忆数量（0 为关闭副产物）。",
                "副產物繁櫻幻憶數量", "每次副產物觸發生成的繁櫻幻憶數量（0 為關閉副產物）。");

        // [multiblocks.somnium]
        addCfg("sakuramemorial.configuration.multiblocks.somnium", zhCn, zhTw,
                "Somnium Planisphere", "Crafting CPU push budget, cycle planner timeout, and Cosmic Reverie byproduct settings.",
                "织梦星盘", "合成 CPU 单刻推送预算、循环规划器超时与星河残梦副产物配置。",
                "織夢星盤", "合成 CPU 單刻推送預算、循環規劃器逾時與星河殘夢副產物設定。");
        addCfg("sakuramemorial.configuration.multiblocks.somnium.tickPushBudgetMs", zhCn, zhTw,
                "Tick Push Budget (ms)", "Maximum milliseconds per server tick spent pushing crafting steps.",
                "单刻推送预算 (ms)", "每 tick 推送合成任务允许占用的最大毫秒数。",
                "單刻推送預算 (ms)", "每 tick 推送合成任務允許佔用的最大毫秒數。");
        addCfg("sakuramemorial.configuration.multiblocks.somnium.cyclePlannerTimeoutMs", zhCn, zhTw,
                "Cycle Planner Timeout (ms)", "Timeout in milliseconds for cyclic crafting plan resolution.",
                "循环规划超时 (ms)", "循环合成方案规划器的最大运算毫秒数。",
                "循環規劃逾時 (ms)", "循環合成方案規劃器的最大運算毫秒數。");
        addCfg("sakuramemorial.configuration.multiblocks.somnium.byproductDispatchInterval", zhCn, zhTw,
                "Byproduct Dispatch Interval", "Number of dispatched pattern ingredient sets required to produce one Cosmic Reverie byproduct cycle.",
                "副产物发配间隔（组）", "织梦星盘每发配多少组样板材料触发一次星河残梦副产物。",
                "副產物發配間隔（組）", "織夢星盤每發配多少組樣板材料觸發一次星河殘夢副產物。");
        addCfg("sakuramemorial.configuration.multiblocks.somnium.byproductCosmicAmount", zhCn, zhTw,
                "Byproduct Cosmic Reverie Amount", "Cosmic Reverie produced per byproduct cycle (0 disables byproducts).",
                "副产物星河残梦数量", "每次副产物触发生成的星河残梦数量（0 为关闭副产物）。",
                "副產物星河殘夢數量", "每次副產物觸發生成的星河殘夢數量（0 為關閉副產物）。");

        // [multiblocks.pantheon]
        addCfg("sakuramemorial.configuration.multiblocks.pantheon", zhCn, zhTw,
                "Permafrost Pantheon", "Mortal Devotion byproduct settings.",
                "永冻圣殿", "众生愿力副产物配置。",
                "永凍聖殿", "眾生願力副產物設定。");
        addCfg("sakuramemorial.configuration.multiblocks.pantheon.byproductCraftInterval", zhCn, zhTw,
                "Byproduct Craft Interval", "Number of completed recipe crafts required to produce one Mortal Devotion byproduct cycle.",
                "副产物加工间隔（次）", "永冻圣殿每完成多少次加工触发一次众生愿力副产物。",
                "副產物加工間隔（次）", "永凍聖殿每完成多少次加工觸發一次眾生願力副產物。");
        addCfg("sakuramemorial.configuration.multiblocks.pantheon.byproductDevotionAmount", zhCn, zhTw,
                "Byproduct Mortal Devotion Amount", "Mortal Devotion produced per byproduct cycle (0 disables byproducts).",
                "副产物众生愿力数量", "每次副产物触发生成的众生愿力数量（0 为关闭副产物）。",
                "副產物眾生願力數量", "每次副產物觸發生成的眾生願力數量（0 為關閉副產物）。");

        // [multiblocks.mnemosyne]
        addCfg("sakuramemorial.configuration.multiblocks.mnemosyne", zhCn, zhTw,
                "Mnemosyne Athenaeum", "Super controller channel pool settings.",
                "幻忆秘阁", "超级主控频道池配置。",
                "幻憶秘閣", "超級主控頻道池設定。");
        addCfg("sakuramemorial.configuration.multiblocks.mnemosyne.channelsPerUnit", zhCn, zhTw,
                "Channels Per Channel Unit", "ME channels contributed to the Athenaeum pool by each installed Channel Unit.",
                "单频道单元提供频道数", "每个频道单元为幻忆秘阁总池提供的 ME 频道数量。",
                "單頻道單元提供頻道數", "每個頻道單元為幻憶秘閣總池提供的 ME 頻道數量。");

        // ==================== ServerConfig: [equipment] ====================
        addCfg("sakuramemorial.configuration.equipment", zhCn, zhTw,
                "Equipment & Tools", "Wireless AE charging, chain-mining limits, and gear cooldowns.",
                "装备与工具", "无线 AE 充能、连锁上限与装备冷却配置。",
                "裝備與工具", "無線 AE 充能、連鎖上限與裝備冷卻設定。");
        addCfg("sakuramemorial.configuration.equipment.wirelessRefillIntervalTicks", zhCn, zhTw,
                "Wireless Refill Interval (ticks)", "Tick interval between wireless ME energy refill pulses for bound equipment.",
                "无线充能间隔 (tick)", "已绑定装备从 ME 网络无线补电的 tick 间隔。",
                "無線充能間隔 (tick)", "已綁定裝備從 ME 網路無線補電的 tick 間隔。");
        addCfg("sakuramemorial.configuration.equipment.wirelessRefillPercentPerPulse", zhCn, zhTw,
                "Wireless Refill Percent/Pulse", "Percentage of max AE capacity restored per wireless refill pulse.",
                "单次无线充能百分比", "每次无线补电脉冲恢复的最大电量百分比。",
                "單次無線充能百分比", "每次無線補電脈衝恢復的最大電量百分比。");
        addCfg("sakuramemorial.configuration.equipment.toolMaxChainLimit", zhCn, zhTw,
                "Tool Max Chain Limit", "Upper limit for chain-mining / chain-binding block count on tools.",
                "工具最大连锁上限", "寰宇全能工具、幻忆手杖与繁樱幻忆卡可配置的最大连锁方块数。",
                "工具最大連鎖上限", "寰宇全能工具、幻憶手杖與繁櫻幻憶卡可設定的最大連鎖方塊數。");

        addCfg("sakuramemorial.configuration.equipment.cryo_saber", zhCn, zhTw,
                "Cryo-Saber", "Cryo-Saber ability cooldown settings.",
                "霜华光剑", "霜华光剑技能冷却配置。",
                "霜華光劍", "霜華光劍技能冷卻設定。");
        addCfg("sakuramemorial.configuration.equipment.cryo_saber.burstCooldownTicks", zhCn, zhTw,
                "Cryo Burst Cooldown (ticks)", "Cooldown in ticks for Cryo-Saber Cryo Burst.",
                "寒霜爆发冷却 (tick)", "霜华光剑寒霜爆发的冷却时间（tick）。",
                "寒霜爆發冷卻 (tick)", "霜華光劍寒霜爆發的冷卻時間（tick）。");
        addCfg("sakuramemorial.configuration.equipment.cryo_saber.iaijutsuCooldownTicks", zhCn, zhTw,
                "Iaido Cooldown (ticks)", "Cooldown in ticks for Cryo-Saber Iaido dash slash.",
                "居合斩冷却 (tick)", "霜华光剑居合斩的冷却时间（tick）。",
                "居合斬冷卻 (tick)", "霜華光劍居合斬的冷卻時間（tick）。");

        addCfg("sakuramemorial.configuration.equipment.aurora_bow", zhCn, zhTw,
                "Aurora Bow", "Aurora Bow special arrow mode cooldowns.",
                "棱光晶弓", "棱光晶弓特殊箭矢模式冷却配置。",
                "稜光晶弓", "稜光晶弓特殊箭矢模式冷卻設定。");
        addCfg("sakuramemorial.configuration.equipment.aurora_bow.crystalArrowCooldownTicks", zhCn, zhTw,
                "Crystal Arrow Cooldown (ticks)", "Cooldown in ticks for Crystal Arrow shots.",
                "晶簇箭冷却 (tick)", "晶簇箭模式的冷却时间（tick）。",
                "晶簇箭冷卻 (tick)", "晶簇箭模式的冷卻時間（tick）。");
        addCfg("sakuramemorial.configuration.equipment.aurora_bow.explosiveArrowCooldownTicks", zhCn, zhTw,
                "Explosive Arrow Cooldown (ticks)", "Cooldown in ticks for Explosive Arrow shots.",
                "爆裂箭冷却 (tick)", "爆裂箭模式的冷却时间（tick）。",
                "爆裂箭冷卻 (tick)", "爆裂箭模式的冷卻時間（tick）。");
        addCfg("sakuramemorial.configuration.equipment.aurora_bow.reboundArrowCooldownTicks", zhCn, zhTw,
                "Rebound Arrow Cooldown (ticks)", "Cooldown in ticks for Rebound Arrow shots.",
                "弹射箭冷却 (tick)", "弹射箭模式的冷却时间（tick）。",
                "彈射箭冷卻 (tick)", "彈射箭模式的冷卻時間（tick）。");
        addCfg("sakuramemorial.configuration.equipment.aurora_bow.skyArrowCooldownTicks", zhCn, zhTw,
                "Sky Arrow Cooldown (ticks)", "Cooldown in ticks for Sky Arrow rain shots.",
                "天穹箭雨冷却 (tick)", "天穹箭雨模式的冷却时间（tick）。",
                "天穹箭雨冷卻 (tick)", "天穹箭雨模式的冷卻時間（tick）。");

        addCfg("sakuramemorial.configuration.equipment.memorial_riuri", zhCn, zhTw,
                "Memorial Riuri Armor", "Armor death-ward totem cooldown and AE damage absorption rates.",
                "幻忆琉璃套", "幻忆琉璃护甲免死图腾冷却与 AE 伤害吸收配置。",
                "幻憶琉璃套", "幻憶琉璃護甲免死圖騰冷卻與 AE 傷害吸收設定。");
        addCfg("sakuramemorial.configuration.equipment.memorial_riuri.totemCooldownTicks", zhCn, zhTw,
                "Totem Cooldown (ticks)", "Cooldown in ticks for Memorial Riuri armor fatal-damage ward.",
                "免死图腾冷却 (tick)", "幻忆琉璃护甲触发免死庇护后的冷却时间（tick）。",
                "免死圖騰冷卻 (tick)", "幻憶琉璃護甲觸發免死庇護後的冷卻時間（tick）。");
        addCfg("sakuramemorial.configuration.equipment.memorial_riuri.directDamageAePerPoint", zhCn, zhTw,
                "Direct Damage AE/Point", "AE consumed per point of direct damage absorbed (0 = free absorption).",
                "直接伤害耗电 (AE/点)", "每吸收 1 点直接伤害消耗的 AE（0 为不耗电）。",
                "直接傷害耗電 (AE/點)", "每吸收 1 點直接傷害消耗的 AE（0 為不耗電）。");
        addCfg("sakuramemorial.configuration.equipment.memorial_riuri.magicDamageAePerPoint", zhCn, zhTw,
                "Magic Damage AE/Point", "AE consumed per point of magic/bypass damage absorbed (0 = free absorption).",
                "魔法伤害耗电 (AE/点)", "每吸收 1 点魔法／穿甲伤害消耗的 AE（0 为不耗电）。",
                "魔法傷害耗電 (AE/點)", "每吸收 1 點魔法／穿甲傷害消耗的 AE（0 為不耗電）。");

        addCfg("sakuramemorial.configuration.equipment.memorial_staff", zhCn, zhTw,
                "Memorial Staff", "Special harvest whitelist for the Memorial Staff.",
                "幻忆手杖", "幻忆手杖特殊无损采集白名单配置。",
                "幻憶手杖", "幻憶手杖特殊無損採集白名單設定。");
        addCfg("sakuramemorial.configuration.equipment.memorial_staff.specialHarvestWhitelist", zhCn, zhTw,
                "Special Harvest Whitelist", "Extra block IDs or #block_tags allowed for silk-touch-free harvest (protected structure blocks remain forbidden).",
                "特殊采集白名单", "允许无损采掘的额外方块 ID 或 #方块标签（遗迹保护方块始终禁止）。",
                "特殊採集白名單", "允許無損採掘的額外方塊 ID 或 #方塊標籤（遺跡保護方塊始終禁止）。");

        // ==================== ServerConfig: [world_and_ae2] ====================
        addCfg("sakuramemorial.configuration.world_and_ae2", zhCn, zhTw,
                "World & AE2", "Annihilation Plane special essence yields and Budding Sakura Crystal rates.",
                "世界与 AE2 交互", "破坏面板特殊精华产出与繁樱母岩生长速率配置。",
                "世界與 AE2 互動", "破壞面板特殊精華產出與繁櫻母岩生長速率設定。");

        addCfg("sakuramemorial.configuration.world_and_ae2.annihilation_plane", zhCn, zhTw,
                "Annihilation Plane Essence", "Harvest interval and base yields for Sakura Memorial essence collection.",
                "破坏面板精华采集", "破坏面板采集繁樱幻忆各类特殊精华的间隔与基础产量。",
                "破壞面板精華採集", "破壞面板採集繁櫻幻憶各類特殊精華的間隔與基礎產量。");
        addCfg("sakuramemorial.configuration.world_and_ae2.annihilation_plane.enableNonAirHarvest", zhCn, zhTw,
                "Enable Non-Air Block/Fluid Harvest", "Allow in-world ME Annihilation Planes to convert non-air blocks and fluids into Sakura AE Keys. When disabled, Annihilation Planes break blocks normally and these keys can only be harvested via Sakura Starbreaker.",
                "启用非空气方块／流体采集", "允许世界中的 ME 破坏面板直接将非空气方块与流体转化为本模组 AE 键。关闭后破坏面板恢复正常挖掘／抽取行为，此类精华改为仅通过繁樱碎星仪采集。",
                "啟用非空氣方塊／流體採集", "允許世界中的 ME 破壞面板直接將非空氣方塊與流體轉化為本模組 AE 鍵。關閉後破壞面板恢復正常挖掘／抽取行為，此類精華改為僅透過繁櫻碎星儀採集。");
        addCfg("sakuramemorial.configuration.world_and_ae2.annihilation_plane.airHarvestIntervalTicks", zhCn, zhTw,
                "Air Harvest Interval (ticks)", "Tick interval between air/environment essence harvests by Annihilation Planes.",
                "环境采集间隔 (tick)", "破坏面板从空气／环境采集精华的 tick 间隔。",
                "環境採集間隔 (tick)", "破壞面板從空氣／環境採集精華的 tick 間隔。");
        addCfg("sakuramemorial.configuration.world_and_ae2.annihilation_plane.etherealHazeAirYield", zhCn, zhTw,
                "Ethereal Haze (Air) Yield", "Base Ethereal Haze harvested per cycle in high-altitude air.",
                "缥缈薄霭产量", "高空空气中每周期采集的缥缈薄霭基础产量。",
                "縹緲薄靄產量", "高空空氣中每週期採集的縹緲薄靄基礎產量。");
        addCfg("sakuramemorial.configuration.world_and_ae2.annihilation_plane.abyssalDreadDeepDarkYield", zhCn, zhTw,
                "Abyssal Dread (Deep Dark) Yield", "Base Abyssal Dread harvested per cycle in the Deep Dark.",
                "冥渊梦魇（深暗之域）产量", "深暗之域中每周期采集的冥渊梦魇基础产量。",
                "冥淵夢魘（深暗之域）產量", "深暗之域中每週期採集的冥淵夢魘基礎產量。");
        addCfg("sakuramemorial.configuration.world_and_ae2.annihilation_plane.abyssalDreadSoulSandValleyYield", zhCn, zhTw,
                "Abyssal Dread (Soul Sand Valley) Yield", "Base Abyssal Dread harvested per cycle in Soul Sand Valley.",
                "冥渊梦魇（灵魂沙峡谷）产量", "灵魂沙峡谷中每周期采集的冥渊梦魇基础产量。",
                "冥淵夢魘（靈魂砂谷）產量", "靈魂砂谷中每週期採集的冥淵夢魘基礎產量。");
        addCfg("sakuramemorial.configuration.world_and_ae2.annihilation_plane.blightIchorAirYield", zhCn, zhTw,
                "Blight Ichor (Air) Yield", "Base Blight Ichor harvested per cycle in hostile/blighted air.",
                "腐蚀瘴髓产量", "腐败环境中每周期采集的腐蚀瘴髓基础产量。",
                "腐蝕瘴髓產量", "腐敗環境中每週期採集的腐蝕瘴髓基礎產量。");
        addCfg("sakuramemorial.configuration.world_and_ae2.annihilation_plane.weepingRimePerCoolantMultiplier", zhCn, zhTw,
                "Weeping Rime per Coolant Multiplier", "Base Weeping Rime yield per 1.0x Spire coolant multiplier when harvesting coolants or cold blocks in cold biomes.",
                "泣霜结晶冷却倍率产出系数", "在寒冷群系采集冷却液或冰霜方块时，每 1.0x 星界聚能塔冷却倍率对应的泣霜结晶基础产量。",
                "泣霜結晶冷卻倍率產出係數", "在寒冷生態域採集冷卻液或冰霜方塊時，每 1.0x 星界聚能塔冷卻倍率對應的泣霜結晶基礎產量。");
        addCfg("sakuramemorial.configuration.world_and_ae2.annihilation_plane.weepingRimeWaterYield", zhCn, zhTw,
                "Weeping Rime (Water) Yield", "Weeping Rime yielded from breaking Water.",
                "泣霜结晶（水）产量", "破坏水时获得的泣霜结晶产量。",
                "泣霜結晶（水）產量", "破壞水時獲得的泣霜結晶產量。");
        addCfg("sakuramemorial.configuration.world_and_ae2.annihilation_plane.weepingRimeGlacialAetherYield", zhCn, zhTw,
                "Weeping Rime (Glacial Aether) Yield", "Weeping Rime yielded from breaking Glacial Aether.",
                "泣霜结晶（霜华灵液）产量", "破坏霜华灵液时获得的泣霜结晶产量。",
                "泣霜結晶（霜華靈液）產量", "破壞霜華靈液時獲得的泣霜結晶產量。");
        addCfg("sakuramemorial.configuration.world_and_ae2.annihilation_plane.weepingRimeStellarPermafrostYield", zhCn, zhTw,
                "Weeping Rime (Stellar Permafrost) Yield", "Weeping Rime yielded from breaking Stellar Permafrost.",
                "泣霜结晶（永冻星霜）产量", "破坏永冻星霜时获得的泣霜结晶产量。",
                "泣霜結晶（永凍星霜）產量", "破壞永凍星霜時獲得的泣霜結晶產量。");
        addCfg("sakuramemorial.configuration.world_and_ae2.annihilation_plane.weepingRimeSnowBlockYield", zhCn, zhTw,
                "Weeping Rime (Snow Block) Yield", "Weeping Rime yielded from breaking Snow Blocks.",
                "泣霜结晶（雪块）产量", "破坏雪块时获得的泣霜结晶产量。",
                "泣霜結晶（雪塊）產量", "破壞雪塊時獲得的泣霜結晶產量。");
        addCfg("sakuramemorial.configuration.world_and_ae2.annihilation_plane.weepingRimeIceYield", zhCn, zhTw,
                "Weeping Rime (Ice) Yield", "Weeping Rime yielded from breaking Ice.",
                "泣霜结晶（冰）产量", "破坏冰时获得的泣霜结晶产量。",
                "泣霜結晶（冰）產量", "破壞冰時獲得的泣霜結晶產量。");
        addCfg("sakuramemorial.configuration.world_and_ae2.annihilation_plane.weepingRimePackedIceYield", zhCn, zhTw,
                "Weeping Rime (Packed Ice) Yield", "Weeping Rime yielded from breaking Packed Ice.",
                "泣霜结晶（浮冰）产量", "破坏浮冰时获得的泣霜结晶产量。",
                "泣霜結晶（冰磚）產量", "破壞冰磚時獲得的泣霜結晶產量。");
        addCfg("sakuramemorial.configuration.world_and_ae2.annihilation_plane.weepingRimeBlueIceYield", zhCn, zhTw,
                "Weeping Rime (Blue Ice) Yield", "Weeping Rime yielded from breaking Blue Ice.",
                "泣霜结晶（蓝冰）产量", "破坏蓝冰时获得的泣霜结晶产量。",
                "泣霜結晶（藍冰）產量", "破壞藍冰時獲得的泣霜結晶產量。");
        addCfg("sakuramemorial.configuration.world_and_ae2.annihilation_plane.weepingRimeGlacialPrismBlockYield", zhCn, zhTw,
                "Weeping Rime (Glacial Prism Block) Yield", "Weeping Rime yielded from breaking Glacial Prism Blocks.",
                "泣霜结晶（霜华灵髓块）产量", "破坏霜华灵髓块时获得的泣霜结晶产量。",
                "泣霜結晶（霜華靈髓塊）產量", "破壞霜華靈髓塊時獲得的泣霜結晶產量。");
        addCfg("sakuramemorial.configuration.world_and_ae2.annihilation_plane.vitalityPrimaFlowerYield", zhCn, zhTw,
                "Vitality Prima (Flower) Yield", "Vitality Prima yielded from breaking Flowers.",
                "生机原质（花朵）产量", "破坏花朵时获得的生机原质产量。",
                "生機原質（花朵）產量", "破壞花朵時獲得的生機原質產量。");
        addCfg("sakuramemorial.configuration.world_and_ae2.annihilation_plane.vitalityPrimaSaplingYield", zhCn, zhTw,
                "Vitality Prima (Sapling) Yield", "Vitality Prima yielded from breaking Saplings.",
                "生机原质（树苗）产量", "破坏树苗时获得的生机原质产量。",
                "生機原質（樹苗）產量", "破壞樹苗時獲得的生機原質產量。");
        addCfg("sakuramemorial.configuration.world_and_ae2.annihilation_plane.vitalityPrimaLeavesYield", zhCn, zhTw,
                "Vitality Prima (Leaves) Yield", "Vitality Prima yielded from breaking Leaves.",
                "生机原质（树叶）产量", "破坏树叶时获得的生机原质产量。",
                "生機原質（樹葉）產量", "破壞樹葉時獲得的生機原質產量。");
        addCfg("sakuramemorial.configuration.world_and_ae2.annihilation_plane.chronoEchoPerXpSourceBlock", zhCn, zhTw,
                "Chrono Echo (XP Source) Yield", "Chrono Echo yielded per XP-dropping source block broken.",
                "岁月残响（经验方块）产量", "破坏掉落经验的方块时获得的岁月残响产量。",
                "歲月殘響（經驗方塊）產量", "破壞掉落經驗的方塊時獲得的歲月殘響產量。");
        addCfg("sakuramemorial.configuration.world_and_ae2.annihilation_plane.radiantGleamBasePerLight", zhCn, zhTw,
                "Radiant Gleam Base/Light", "Base Radiant Gleam multiplied by the broken block's light emission.",
                "圣辉流光基础倍率", "破坏发光方块时按光照等级乘算的圣辉流光基数。",
                "聖輝流光基礎倍率", "破壞發光方塊時按光照等級乘算的聖輝流光基數。");

        addCfg("sakuramemorial.configuration.world_and_ae2.budding_crystal", zhCn, zhTw,
                "Budding Sakura Crystal", "Random tick growth and degradation probabilities.",
                "繁樱水晶母岩", "繁樱水晶母岩的随机刻生长与退化概率。",
                "繁櫻水晶母岩", "繁櫻水晶母岩的隨機刻生長與退化機率。");
        addCfg("sakuramemorial.configuration.world_and_ae2.budding_crystal.growthChance", zhCn, zhTw,
                "Budding Growth Chance", "Probability per random tick for Budding Sakura Crystal to grow a bud.",
                "母岩生长概率", "繁樱水晶母岩每次随机刻生长晶芽的概率。",
                "母岩生長機率", "繁櫻水晶母岩每次隨機刻生長晶芽的機率。");
        addCfg("sakuramemorial.configuration.world_and_ae2.budding_crystal.decayChance", zhCn, zhTw,
                "Budding Decay Chance", "Probability on growth for non-flawless Budding Sakura Crystal to degrade.",
                "母岩退化概率", "非无瑕繁樱水晶母岩在生长时降级退化的概率。",
                "母岩退化機率", "非無瑕繁櫻水晶母岩在生長時降級退化的機率。");

        addCfg("sakuramemorial.configuration.world_and_ae2.infinite_cells", zhCn, zhTw,
                "Infinite Resource Cells", "Strict class allowlist/denylist overrides for AE2 infinite resource cell detection.",
                "无限资源元件", "AE2 无限资源元件识别的严格类名白名单／黑名单覆写。",
                "無限資源元件", "AE2 無限資源元件識別的嚴格類名白名單／黑名單覆寫。");
        addCfg("sakuramemorial.configuration.world_and_ae2.infinite_cells.extraInfiniteResourceStorageClasses", zhCn, zhTw,
                "Extra Infinite Cell Classes", "Additional MEStorage class names or prefixes to treat as true infinite resource cells.",
                "额外无限元件类名", "额外视为真正无限资源元件的 MEStorage 完整类名或前缀。",
                "額外無限元件類名", "額外視為真正無限資源元件的 MEStorage 完整類名或前綴。");
        addCfg("sakuramemorial.configuration.world_and_ae2.infinite_cells.excludeInfiniteResourceStorageClasses", zhCn, zhTw,
                "Excluded Infinite Cell Classes", "MEStorage class names or prefixes to never promote to ∞, overriding built-in rules.",
                "排除的无限元件类名", "永不提升为 ∞ 的 MEStorage 类名或前缀（优先级高于内置规则）。",
                "排除的無限元件類名", "永不提升為 ∞ 的 MEStorage 類名或前綴（優先順序高於內建規則）。");
    }

    private void addCfgTitle(String key, boolean zhCn, boolean zhTw, String en, String cn, String tw) {
        add(key, zhTw ? tw : (zhCn ? cn : en));
    }

    private void addCfg(
            String key,
            boolean zhCn,
            boolean zhTw,
            String enName, String enTip,
            String cnName, String cnTip,
            String twName, String twTip
    ) {
        add(key, zhTw ? twName : (zhCn ? cnName : enName));
        add(key + ".tooltip", zhTw ? twTip : (zhCn ? cnTip : enTip));
    }

    private void addDualModuleTranslations(boolean zhCn, boolean zhTw) {
        // Component-Ignore Unit GUI title (shortened in English to fit header cleanly)
        addCfgTitle("gui.sakuramemorial.planisphere.ignore_unit.title", zhCn, zhTw,
                "Component-Ignore Unit", "织梦星盘无视组件单元", "織夢星盤無視組件單元");
        addCfgTitle("recipe_group.sakuramemorial.ae2cs.crystal_growth_chamber", zhCn, zhTw,
                "Crystal Growth Chamber", "晶体催生仓", "晶體催生倉");

        // Mnemosyne Terminal Addon Pattern Converter UI & messages
        addCfgTitle("gui.sakuramemorial.lectern.conv.adv_ae", zhCn, zhTw,
                "Convert to Adv. Processing Pattern (AdvancedAE — Click: Directions, Shift: Quick)",
                "转换为高级处理样板 (AdvancedAE — 点击设置方向，Shift 快速转换)",
                "轉換為高級處理樣板 (AdvancedAE — 點擊設定方向，Shift 快速轉換)");
        addCfgTitle("gui.sakuramemorial.lectern.conv.ae2cs", zhCn, zhTw,
                "Convert to Resonating Pattern (AE2CS)",
                "转换为谐振样板 (AE2CS)",
                "轉換為諧振樣板 (AE2CS)");
        addCfgTitle("gui.sakuramemorial.lectern.conv.ae2lt", zhCn, zhTw,
                "Convert to Overload Pattern (AE2LT — Click: Ignore-NBT, Shift: Quick)",
                "转换为过载样板 (AE2LT — 点击设置无视 NBT，Shift 快速转换)",
                "轉換為過載樣板 (AE2LT — 點擊設定無視 NBT，Shift 快速轉換)");
        addCfgTitle("gui.sakuramemorial.lectern.conv.useless", zhCn, zhTw,
                "Convert to Omniversal Pattern (Useless Mod — Shift+Right-Click Furnace/Mold Hub to bind)",
                "转换为万象样板 (无用之物 — 手持 Shift+右键万象炉／模具仓绑定)",
                "轉換為萬象樣板 (無用之物 — 手持 Shift+右鍵萬象爐／模具倉綁定)");
        addCfgTitle("gui.sakuramemorial.lectern.conv.popup.adv_ae_title", zhCn, zhTw,
                "AdvancedAE Input Directions", "AdvancedAE 输入方向设置", "AdvancedAE 輸入方向設定");
        addCfgTitle("gui.sakuramemorial.lectern.conv.popup.adv_ae_hint", zhCn, zhTw,
                "Click input to cycle side (D/U/N/S/W/E), Right-click to clear",
                "左键点击输入循环切换方向 (D/U/N/S/W/E)，右键清除",
                "左鍵點擊輸入循環切換方向 (D/U/N/S/W/E)，右鍵清除");
        addCfgTitle("gui.sakuramemorial.lectern.conv.popup.ae2lt_title", zhCn, zhTw,
                "AE2LT Overload Match Mode", "AE2LT 过载匹配模式设置", "AE2LT 過載匹配模式設定");
        addCfgTitle("gui.sakuramemorial.lectern.conv.popup.ae2lt_hint", zhCn, zhTw,
                "Click slots to toggle Ignore-NBT (ID)",
                "点击槽位切换无视 NBT (ID 匹配)",
                "點擊槽位切換無視 NBT (ID 匹配)");
        addCfgTitle("gui.sakuramemorial.lectern.conv.popup.outputs", zhCn, zhTw,
                "Outputs", "输出", "輸出");
        addCfgTitle("gui.sakuramemorial.lectern.conv.popup.confirm", zhCn, zhTw,
                "Convert", "确认转换", "確認轉換");
        addCfgTitle("gui.sakuramemorial.lectern.conv.popup.cancel", zhCn, zhTw,
                "Cancel", "取消", "取消");
        addCfgTitle("gui.sakuramemorial.lectern.conv.tip.direction", zhCn, zhTw,
                "Input Direction: %s", "输入方向：%s", "輸入方向：%s");
        addCfgTitle("gui.sakuramemorial.lectern.conv.tip.match_mode", zhCn, zhTw,
                "Match Mode: %s", "匹配模式：%s", "匹配模式：%s");
        addCfgTitle("gui.sakuramemorial.lectern.conv.dir.none", zhCn, zhTw,
                "Default (Unspecified)", "默认（不指定方向）", "預設（不指定方向）");
        addCfgTitle("gui.sakuramemorial.lectern.conv.dir.down", zhCn, zhTw,
                "Down (Bottom)", "下 (Down)", "下 (Down)");
        addCfgTitle("gui.sakuramemorial.lectern.conv.dir.up", zhCn, zhTw,
                "Up (Top)", "上 (Up)", "上 (Up)");
        addCfgTitle("gui.sakuramemorial.lectern.conv.dir.north", zhCn, zhTw,
                "North", "北 (North)", "北 (North)");
        addCfgTitle("gui.sakuramemorial.lectern.conv.dir.south", zhCn, zhTw,
                "South", "南 (South)", "南 (South)");
        addCfgTitle("gui.sakuramemorial.lectern.conv.dir.west", zhCn, zhTw,
                "West", "西 (West)", "西 (West)");
        addCfgTitle("gui.sakuramemorial.lectern.conv.dir.east", zhCn, zhTw,
                "East", "东 (East)", "東 (East)");
        addCfgTitle("gui.sakuramemorial.lectern.conv.mode.strict", zhCn, zhTw,
                "Strict Match (NBT / Components)", "严格匹配（完整 NBT／组件）", "嚴格匹配（完整 NBT／組件）");
        addCfgTitle("gui.sakuramemorial.lectern.conv.mode.id_only", zhCn, zhTw,
                "Ignore NBT (ID Only)", "无视 NBT（仅匹配物品 ID）", "無視 NBT（僅匹配物品 ID）");

        // Cosmilite Omni-Tool extra toggles & right-click modes
        addCfgTitle("gui.sakuramemorial.cosmilite_omni_tool.extra_section_label", zhCn, zhTw,
                "Extra Abilities:", "额外能力：", "額外能力：");
        addCfgTitle("gui.sakuramemorial.cosmilite_omni_tool.angel_core", zhCn, zhTw,
                "Angel Core", "天使核心", "天使核心");
        addCfgTitle("gui.sakuramemorial.cosmilite_omni_tool.cancel_flight_inertia", zhCn, zhTw,
                "No Flight Inertia", "取消飞行惯性", "取消飛行慣性");
        addCfgTitle("gui.sakuramemorial.cosmilite_omni_tool.phase_mode", zhCn, zhTw,
                "Free Phase", "自由穿墙", "自由穿牆");
        addCfgTitle("gui.sakuramemorial.cosmilite_omni_tool.lock_flight", zhCn, zhTw,
                "Lock Flight", "锁定飞行", "鎖定飛行");
        addCfgTitle("gui.sakuramemorial.cosmilite_omni_tool.right_click.builder", zhCn, zhTw,
                "Right-Click: Builder Wand", "右键模式：建筑手杖延伸", "右鍵模式：建築手杖延伸");
        addCfgTitle("gui.sakuramemorial.cosmilite_omni_tool.right_click.blink", zhCn, zhTw,
                "Right-Click: Blink Teleport", "右键模式：闪烁传送", "右鍵模式：閃爍傳送");

        addCfgTitle("message.sakuramemorial.pattern_conv.need_pattern", zhCn, zhTw,
                "Please encode or insert a standard pattern first",
                "请先编码或放入一张标准样板",
                "請先編碼或放入一張標準樣板");
        addCfgTitle("message.sakuramemorial.pattern_conv.unknown_target", zhCn, zhTw,
                "Unknown pattern conversion target",
                "未知的样板转换目标",
                "未知的樣板轉換目標");
        addCfgTitle("message.sakuramemorial.pattern_conv.mod_missing", zhCn, zhTw,
                "%s is not installed",
                "未安装 %s",
                "未安裝 %s");
        addCfgTitle("message.sakuramemorial.pattern_conv.adv_ae.processing_only", zhCn, zhTw,
                "Advanced Processing Pattern only supports standard processing patterns",
                "高级处理样板仅支持转换普通处理样板",
                "高級處理樣板僅支援轉換普通處理樣板");
        addCfgTitle("message.sakuramemorial.pattern_conv.adv_ae.ok", zhCn, zhTw,
                "Converted to Advanced Processing Pattern",
                "已转换为高级处理样板",
                "已轉換為高級處理樣板");
        addCfgTitle("message.sakuramemorial.pattern_conv.ae2cs.ok", zhCn, zhTw,
                "Converted to Resonating Pattern (Right-click a block to mark face)",
                "已转换为谐振样板（手持右键方块可标记交互面）",
                "已轉換為諧振樣板（手持右鍵方塊可標記互動面）");
        addCfgTitle("message.sakuramemorial.pattern_conv.ae2cs.fail", zhCn, zhTw,
                "AE2CS Resonating Pattern conversion failed (processing patterns only)",
                "AE2CS 谐振样板转换失败（仅支持处理样板）",
                "AE2CS 諧振樣板轉換失敗（僅支援處理樣板）");
        addCfgTitle("message.sakuramemorial.pattern_conv.ae2lt.parse_fail", zhCn, zhTw,
                "AE2LT could not parse this pattern (must be a valid processing pattern)",
                "AE2LT 无法解析此样板（需为有效的处理样板）",
                "AE2LT 無法解析此樣板（需為有效的處理樣板）");
        addCfgTitle("message.sakuramemorial.pattern_conv.ae2lt.ok", zhCn, zhTw,
                "Converted to Overload Pattern",
                "已转换为过载样板",
                "已轉換為過載樣板");
        addCfgTitle("message.sakuramemorial.pattern_conv.useless.wireless_only", zhCn, zhTw,
                "Omniversal Pattern conversion requires a Wireless Mnemosyne Terminal bound to a Furnace / Mold Hub",
                "万象样板转换需要已绑定万象炉／模具仓的无线秘阁终端",
                "萬象樣板轉換需要已綁定萬象爐／模具倉的無線秘閣終端");
        addCfgTitle("message.sakuramemorial.pattern_conv.useless.not_bound", zhCn, zhTw,
                "Shift+Right-Click an Omniversal Alloy Furnace or Mold Hub first to bind",
                "请先手持终端 Shift+右键万象合金炉或模具仓进行绑定",
                "請先手持終端 Shift+右鍵萬象合金爐或模具倉進行綁定");
        addCfgTitle("message.sakuramemorial.pattern_conv.useless.invalid_dim", zhCn, zhTw,
                "Bound dimension is invalid",
                "绑定维度无效",
                "綁定維度無效");
        addCfgTitle("message.sakuramemorial.pattern_conv.useless.unloaded", zhCn, zhTw,
                "Bound Omniversal Furnace / Mold Hub chunk is not loaded",
                "绑定的万象炉／模具仓所在区块未加载",
                "綁定的萬象爐／模具倉所在區塊未載入");
        addCfgTitle("message.sakuramemorial.pattern_conv.useless.missing_target", zhCn, zhTw,
                "Bound Omniversal Furnace / Mold Hub not found at target position",
                "绑定位置找不到万象炉或模具仓",
                "綁定位置找不到萬象爐或模具倉");
        addCfgTitle("message.sakuramemorial.pattern_conv.decode_fail", zhCn, zhTw,
                "Failed to decode source pattern",
                "无法解码来源样板",
                "無法解碼來源樣板");
        addCfgTitle("message.sakuramemorial.pattern_conv.useless.no_match", zhCn, zhTw,
                "Molds at bound target do not match this pattern recipe",
                "绑定目标的模具无法匹配此样板配方",
                "綁定目標的模具無法匹配此樣板配方");
        addCfgTitle("message.sakuramemorial.pattern_conv.useless.ok", zhCn, zhTw,
                "Converted to Omniversal Pattern",
                "已转换为万象样板",
                "已轉換為萬象樣板");
        addCfgTitle("message.sakuramemorial.pattern_conv.failed", zhCn, zhTw,
                "%s conversion failed: %s",
                "%s 转换失败: %s",
                "%s 轉換失敗: %s");
        addCfgTitle("message.sakuramemorial.pattern_conv.empty_result", zhCn, zhTw,
                "%s conversion produced an empty result",
                "%s 转换结果为空",
                "%s 轉換結果為空");
        addCfgTitle("message.sakuramemorial.pattern_conv.useless_bound", zhCn, zhTw,
                "Bound Omniversal conversion target [%s]",
                "已绑定万象样板转换目标 [%s]",
                "已綁定萬象樣板轉換目標 [%s]");
        addCfgTitle("tooltip.sakuramemorial.pattern_conv.useless_bound", zhCn, zhTw,
                "Omniversal Target: [%s]",
                "万象转换绑定：[%s]",
                "萬象轉換綁定：[%s]");

        if (zhTw) {
            add("item.sakuramemorial.filled.format", "模塊：%s");
            add("item.sakuramemorial.filled.unset", "未設定");
            add("tooltip.sakuramemorial.filled.unset_hint", "尚未設定配方組。創造模式 Shift + 右鍵選擇配方組（未設定時無法於機器運作）。");
            add("tooltip.sakuramemorial.module.creative_edit_hint", "創造模式：Shift + 右鍵配置配方組");
            add("tooltip.sakuramemorial.module.source_mod", "來源模組：%s");
            add("tooltip.sakuramemorial.module.recipe_group", "配方組：%s");
            add("gui.sakuramemorial.module_config.title", "配置模塊配方組");
            add("gui.sakuramemorial.module_config.search_hint", "搜尋或輸入自訂 recipe_group (modid:path)...");
            add("gui.sakuramemorial.module_config.confirm", "確認");
            add("gui.sakuramemorial.module_config.cancel", "取消");
            add("gui.sakuramemorial.module_config.selected", "目標配方組: %s");
            add("gui.sakuramemorial.module_config.invalid", "請選擇清單項目或輸入有效的 modid:path");

            // 本模組原創與子等級特例覆蓋鍵
            add("recipe_group.sakuramemorial.sakuramemorial.nugget_mold", "粒模具");
            add("recipe_group.sakuramemorial.sakuramemorial.ingot_mold", "錠模具");
            add("recipe_group.sakuramemorial.sakuramemorial.gem_mold", "寶石模具");
            add("recipe_group.sakuramemorial.sakuramemorial.block_mold", "方塊模具");
            add("recipe_group.sakuramemorial.sakuramemorial.rod_mold", "棒模具");
            add("recipe_group.sakuramemorial.sakuramemorial.plate_mold", "板模具");
            add("recipe_group.sakuramemorial.sakuramemorial.gear_mold", "齒輪模具");
            add("recipe_group.sakuramemorial.sakuramemorial.wire_mold", "線模具");
            add("recipe_group.sakuramemorial.sakuramemorial.ball_mold", "球模具");
            add("recipe_group.sakuramemorial.sakuramemorial.coin_mold", "硬幣模具");
            add("recipe_group.sakuramemorial.sakuramemorial.unpacking_mold", "拆解模具");
            add("recipe_group.sakuramemorial.sakuramemorial.packing_mold_2x2", "2x2 壓縮模具");
            add("recipe_group.sakuramemorial.sakuramemorial.packing_mold_3x3", "3x3 壓縮模具");
            add("recipe_group.sakuramemorial.sakuramemorial.melting", "熔融");
            add("recipe_group.sakuramemorial.sakuramemorial.solidification", "凝固");
            add("recipe_group.sakuramemorial.sakuramemorial.crystal", "水晶培育");
            add("recipe_group.sakuramemorial.sakuramemorial.crystal_dust", "水晶粉培育");
            add("recipe_group.sakuramemorial.sakuramemorial.crystal_cluster", "水晶簇培育");
            add("recipe_group.sakuramemorial.sakuramemorial.large_crystal_bud", "大型晶芽培育");
            add("recipe_group.sakuramemorial.sakuramemorial.medium_crystal_bud", "中型晶芽培育");
            add("recipe_group.sakuramemorial.sakuramemorial.small_crystal_bud", "小型晶芽培育");
            add("recipe_group.sakuramemorial.sakuramemorial.planting", "植物培育");
            add("recipe_group.sakuramemorial.sakuramemorial.decomposition", "分解");
            add("recipe_group.sakuramemorial.enderio.alloying_1x", "一元合金");
            add("recipe_group.sakuramemorial.enderio.alloying_2x", "二元合金");
            add("recipe_group.sakuramemorial.enderio.alloying_3x", "三元合金");
            add("recipe_group.sakuramemorial.sakuramemorial.dyeing", "染色");
            add("recipe_group.sakuramemorial.sakuramemorial.enlightening", "輝光注入");
            add("recipe_group.sakuramemorial.minecraft.smelting", "熔爐燒煉");
            add("recipe_group.sakuramemorial.minecraft.blasting", "高爐燒煉");
            add("recipe_group.sakuramemorial.minecraft.smoking", "煙燻");
            add("recipe_group.sakuramemorial.minecraft.campfire_cooking", "營火烹飪");
            add("recipe_group.sakuramemorial.ae2.matter_ball", "物質球");
            add("recipe_group.sakuramemorial.ae2.singularity", "奇點");
            add("recipe_group.sakuramemorial.ae2.crushing", "AE2 壓印粉碎");
            add("recipe_group.sakuramemorial.ae2.processor", "處理器組裝");
            add("recipe_group.sakuramemorial.ae2.charger", "充能器");
            add("recipe_group.sakuramemorial.ae2lt.lightning", "閃電轉化");
            add("recipe_group.sakuramemorial.ae2lt.natural_lightning", "自然閃電轉化");
            add("recipe_group.sakuramemorial.ae2lt.lightning_simulation", "閃電模擬室");
            add("recipe_group.sakuramemorial.ae2_gvt.world_transform", "引力世界交互");
            add("recipe_group.sakuramemorial.ae2_gvt.gravity_factory", "引力加工工廠");
            add("recipe_group.sakuramemorial.ae2ts.world_transform", "時間世界交互");
            add("recipe_group.sakuramemorial.data_energistics.world_transform", "數據世界交互");
            add("recipe_group.sakuramemorial.data_energistics.data_integrated_charger", "數據充能台");
            add("recipe_group.sakuramemorial.create.splashing", "鼓風洗滌");
            add("recipe_group.sakuramemorial.create.haunting", "鼓風纏魂");
            add("recipe_group.sakuramemorial.create.compacting", "動力塑形");
            add("recipe_group.sakuramemorial.create.compacting_heated", "加熱塑形");
            add("recipe_group.sakuramemorial.create.compacting_superheated", "超級加熱塑形");
            add("recipe_group.sakuramemorial.create.mixing", "動力攪拌");
            add("recipe_group.sakuramemorial.create.mixing_heated", "加熱攪拌");
            add("recipe_group.sakuramemorial.create.mixing_superheated", "超級加熱攪拌");
            add("recipe_group.sakuramemorial.create.item_application", "物品使用");
            add("recipe_group.sakuramemorial.draconicevolution.fusion_basic", "基礎聚合");
            add("recipe_group.sakuramemorial.draconicevolution.fusion_wyvern", "飛龍聚合");
            add("recipe_group.sakuramemorial.draconicevolution.fusion_draconic", "神龍聚合");
            add("recipe_group.sakuramemorial.draconicevolution.fusion_chaotic", "混沌聚合");
            add("recipe_group.sakuramemorial.mekanism.vaporization", "蒸發");
            add("recipe_group.sakuramemorial.mekanism.condensation", "冷凝");
            add("recipe_group.sakuramemorial.mekanism.heavy_water", "重水轉化");
            add("recipe_group.sakuramemorial.mekanism.chemical_conversion", "化學轉化");
            add("recipe_group.sakuramemorial.mekanism.boiler", "熱電鍋爐");
            add("recipe_group.sakuramemorial.mekanism_extras.advanced_electric_pump", "進階電動幫浦");
            add("recipe_group.sakuramemorial.mekanism_extras.naquadah_reactor", "矽岩反應爐");
            add("recipe_group.sakuramemorial.mekanism.combining", "融合機");
            add("recipe_group.sakuramemorial.mekanism.enriching", "富集倉");
            add("recipe_group.sakuramemorial.mekmm.pressing", "壓製機");
            add("recipe_group.sakuramemorial.productivebees.bee_breeding", "蜜蜂繁殖室");
            add("recipe_group.sakuramemorial.productivebees.incubation", "蜜蜂孵化器");
            add("recipe_group.sakuramemorial.productivebees.bee_conversion", "蜜蜂轉化");
            add("recipe_group.sakuramemorial.productivebees.item_conversion", "蜜蜂物品轉化");
            add("recipe_group.sakuramemorial.productivebees.block_conversion", "蜜蜂方塊轉化");
            add("recipe_group.sakuramemorial.productivebees.bottler", "蜜蜂裝瓶機");
            add("recipe_group.sakuramemorial.productivebees.gene_extraction", "基因純化分離");
            add("recipe_group.sakuramemorial.ad_astra.alloying", "星際合金鍛造");
            add("recipe_group.sakuramemorial.ad_astra.compressing", "星際壓縮機");
            add("recipe_group.sakuramemorial.ad_astra.cryo_freezing", "低溫冷凍室");
            add("recipe_group.sakuramemorial.ad_astra.refining", "燃料精煉機");
            add("recipe_group.sakuramemorial.ad_astra.oxygen_loading", "氧氣裝載機");
            add("recipe_group.sakuramemorial.ad_astra.nasa_workbench", "NASA 工作台");
        } else if (zhCn) {
            add("item.sakuramemorial.filled.format", "模块：%s");
            add("item.sakuramemorial.filled.unset", "未设置");
            add("tooltip.sakuramemorial.filled.unset_hint", "尚未设置配方组。创造模式 Shift + 右键选择配方组（未设置时无法在机器中运作）。");
            add("tooltip.sakuramemorial.module.creative_edit_hint", "创造模式：Shift + 右键配置配方组");
            add("tooltip.sakuramemorial.module.source_mod", "来源模组：%s");
            add("tooltip.sakuramemorial.module.recipe_group", "配方组：%s");
            add("gui.sakuramemorial.module_config.title", "配置模块配方组");
            add("gui.sakuramemorial.module_config.search_hint", "搜索或输入自定义 recipe_group (modid:path)...");
            add("gui.sakuramemorial.module_config.confirm", "确认");
            add("gui.sakuramemorial.module_config.cancel", "取消");
            add("gui.sakuramemorial.module_config.selected", "目标配方组: %s");
            add("gui.sakuramemorial.module_config.invalid", "请选择列表项或输入有效的 modid:path");

            add("recipe_group.sakuramemorial.sakuramemorial.nugget_mold", "粒模具");
            add("recipe_group.sakuramemorial.sakuramemorial.ingot_mold", "锭模具");
            add("recipe_group.sakuramemorial.sakuramemorial.gem_mold", "宝石模具");
            add("recipe_group.sakuramemorial.sakuramemorial.block_mold", "方块模具");
            add("recipe_group.sakuramemorial.sakuramemorial.rod_mold", "棒模具");
            add("recipe_group.sakuramemorial.sakuramemorial.plate_mold", "板模具");
            add("recipe_group.sakuramemorial.sakuramemorial.gear_mold", "齿轮模具");
            add("recipe_group.sakuramemorial.sakuramemorial.wire_mold", "线模具");
            add("recipe_group.sakuramemorial.sakuramemorial.ball_mold", "球模具");
            add("recipe_group.sakuramemorial.sakuramemorial.coin_mold", "硬币模具");
            add("recipe_group.sakuramemorial.sakuramemorial.unpacking_mold", "拆解模具");
            add("recipe_group.sakuramemorial.sakuramemorial.packing_mold_2x2", "2x2 压缩模具");
            add("recipe_group.sakuramemorial.sakuramemorial.packing_mold_3x3", "3x3 压缩模具");
            add("recipe_group.sakuramemorial.sakuramemorial.melting", "熔融");
            add("recipe_group.sakuramemorial.sakuramemorial.solidification", "凝固");
            add("recipe_group.sakuramemorial.sakuramemorial.crystal", "水晶培育");
            add("recipe_group.sakuramemorial.sakuramemorial.crystal_dust", "水晶粉培育");
            add("recipe_group.sakuramemorial.sakuramemorial.crystal_cluster", "水晶簇培育");
            add("recipe_group.sakuramemorial.sakuramemorial.large_crystal_bud", "大型晶芽培育");
            add("recipe_group.sakuramemorial.sakuramemorial.medium_crystal_bud", "中型晶芽培育");
            add("recipe_group.sakuramemorial.sakuramemorial.small_crystal_bud", "小型晶芽培育");
            add("recipe_group.sakuramemorial.sakuramemorial.planting", "植物培育");
            add("recipe_group.sakuramemorial.sakuramemorial.decomposition", "分解");
            add("recipe_group.sakuramemorial.enderio.alloying_1x", "一元合金");
            add("recipe_group.sakuramemorial.enderio.alloying_2x", "二元合金");
            add("recipe_group.sakuramemorial.enderio.alloying_3x", "三元合金");
            add("recipe_group.sakuramemorial.sakuramemorial.dyeing", "染色");
            add("recipe_group.sakuramemorial.sakuramemorial.enlightening", "辉光注入");
            add("recipe_group.sakuramemorial.minecraft.smelting", "熔炉烧炼");
            add("recipe_group.sakuramemorial.minecraft.blasting", "高炉烧炼");
            add("recipe_group.sakuramemorial.minecraft.smoking", "烟熏");
            add("recipe_group.sakuramemorial.minecraft.campfire_cooking", "营火烹饪");
            add("recipe_group.sakuramemorial.ae2.matter_ball", "物质球");
            add("recipe_group.sakuramemorial.ae2.singularity", "奇点");
            add("recipe_group.sakuramemorial.ae2.crushing", "AE2 压印粉碎");
            add("recipe_group.sakuramemorial.ae2.processor", "处理器组装");
            add("recipe_group.sakuramemorial.ae2.charger", "充能器");
            add("recipe_group.sakuramemorial.ae2lt.lightning", "闪电转化");
            add("recipe_group.sakuramemorial.ae2lt.natural_lightning", "自然闪电转化");
            add("recipe_group.sakuramemorial.ae2lt.lightning_simulation", "闪电模拟室");
            add("recipe_group.sakuramemorial.ae2_gvt.world_transform", "引力世界交互");
            add("recipe_group.sakuramemorial.ae2_gvt.gravity_factory", "引力加工工厂");
            add("recipe_group.sakuramemorial.ae2ts.world_transform", "时间世界交互");
            add("recipe_group.sakuramemorial.data_energistics.world_transform", "数据世界交互");
            add("recipe_group.sakuramemorial.data_energistics.data_integrated_charger", "数据充能台");
            add("recipe_group.sakuramemorial.create.splashing", "鼓风洗涤");
            add("recipe_group.sakuramemorial.create.haunting", "鼓风缠魂");
            add("recipe_group.sakuramemorial.create.compacting", "动力塑形");
            add("recipe_group.sakuramemorial.create.compacting_heated", "加热塑形");
            add("recipe_group.sakuramemorial.create.compacting_superheated", "超级加热塑形");
            add("recipe_group.sakuramemorial.create.mixing", "动力搅拌");
            add("recipe_group.sakuramemorial.create.mixing_heated", "加热搅拌");
            add("recipe_group.sakuramemorial.create.mixing_superheated", "超级加热搅拌");
            add("recipe_group.sakuramemorial.create.item_application", "物品使用");
            add("recipe_group.sakuramemorial.draconicevolution.fusion_basic", "基础聚合");
            add("recipe_group.sakuramemorial.draconicevolution.fusion_wyvern", "飞龙聚合");
            add("recipe_group.sakuramemorial.draconicevolution.fusion_draconic", "神龙聚合");
            add("recipe_group.sakuramemorial.draconicevolution.fusion_chaotic", "混沌聚合");
            add("recipe_group.sakuramemorial.mekanism.vaporization", "蒸发");
            add("recipe_group.sakuramemorial.mekanism.condensation", "冷凝");
            add("recipe_group.sakuramemorial.mekanism.heavy_water", "重水转化");
            add("recipe_group.sakuramemorial.mekanism.chemical_conversion", "化学转化");
            add("recipe_group.sakuramemorial.mekanism.boiler", "热电锅炉");
            add("recipe_group.sakuramemorial.mekanism_extras.advanced_electric_pump", "进阶电动泵");
            add("recipe_group.sakuramemorial.mekanism_extras.naquadah_reactor", "硅岩反应堆");
            add("recipe_group.sakuramemorial.mekanism.combining", "融合机");
            add("recipe_group.sakuramemorial.mekanism.enriching", "富集仓");
            add("recipe_group.sakuramemorial.mekmm.pressing", "压制机");
            add("recipe_group.sakuramemorial.productivebees.bee_breeding", "蜜蜂繁殖室");
            add("recipe_group.sakuramemorial.productivebees.incubation", "蜜蜂孵化器");
            add("recipe_group.sakuramemorial.productivebees.bee_conversion", "蜜蜂转化");
            add("recipe_group.sakuramemorial.productivebees.item_conversion", "蜜蜂物品转化");
            add("recipe_group.sakuramemorial.productivebees.block_conversion", "蜜蜂方块转化");
            add("recipe_group.sakuramemorial.productivebees.bottler", "蜜蜂装瓶机");
            add("recipe_group.sakuramemorial.productivebees.gene_extraction", "基因纯化分离");
            add("recipe_group.sakuramemorial.ad_astra.alloying", "星际合金锻造");
            add("recipe_group.sakuramemorial.ad_astra.compressing", "星际压缩机");
            add("recipe_group.sakuramemorial.ad_astra.cryo_freezing", "低温冷冻室");
            add("recipe_group.sakuramemorial.ad_astra.refining", "燃料精炼机");
            add("recipe_group.sakuramemorial.ad_astra.oxygen_loading", "氧气装载机");
            add("recipe_group.sakuramemorial.ad_astra.nasa_workbench", "NASA 工作台");
        } else {
            add("item.sakuramemorial.filled.format", "Module: %s");
            add("item.sakuramemorial.filled.unset", "Unset");
            add("tooltip.sakuramemorial.filled.unset_hint", "Unconfigured. Creative: Shift + Right-Click to select a recipe group (rejected by machines until configured).");
            add("tooltip.sakuramemorial.module.creative_edit_hint", "Creative: Shift + Right-Click to configure recipe group");
            add("tooltip.sakuramemorial.module.source_mod", "Source Mod: %s");
            add("tooltip.sakuramemorial.module.recipe_group", "Recipe Group: %s");
            add("gui.sakuramemorial.module_config.title", "Configure Module Recipe Group");
            add("gui.sakuramemorial.module_config.search_hint", "Search or enter custom recipe_group (modid:path)...");
            add("gui.sakuramemorial.module_config.confirm", "Confirm");
            add("gui.sakuramemorial.module_config.cancel", "Cancel");
            add("gui.sakuramemorial.module_config.selected", "Target Recipe Group: %s");
            add("gui.sakuramemorial.module_config.invalid", "Select an entry or enter a valid modid:path");

            add("recipe_group.sakuramemorial.sakuramemorial.nugget_mold", "Nugget Mold");
            add("recipe_group.sakuramemorial.sakuramemorial.ingot_mold", "Ingot Mold");
            add("recipe_group.sakuramemorial.sakuramemorial.gem_mold", "Gem Mold");
            add("recipe_group.sakuramemorial.sakuramemorial.block_mold", "Block Mold");
            add("recipe_group.sakuramemorial.sakuramemorial.rod_mold", "Rod Mold");
            add("recipe_group.sakuramemorial.sakuramemorial.plate_mold", "Plate Mold");
            add("recipe_group.sakuramemorial.sakuramemorial.gear_mold", "Gear Mold");
            add("recipe_group.sakuramemorial.sakuramemorial.wire_mold", "Wire Mold");
            add("recipe_group.sakuramemorial.sakuramemorial.ball_mold", "Ball Mold");
            add("recipe_group.sakuramemorial.sakuramemorial.coin_mold", "Coin Mold");
            add("recipe_group.sakuramemorial.sakuramemorial.unpacking_mold", "Unpacking Mold");
            add("recipe_group.sakuramemorial.sakuramemorial.packing_mold_2x2", "Packing 2x2 Mold");
            add("recipe_group.sakuramemorial.sakuramemorial.packing_mold_3x3", "Packing 3x3 Mold");
            add("recipe_group.sakuramemorial.sakuramemorial.melting", "Melting");
            add("recipe_group.sakuramemorial.sakuramemorial.solidification", "Solidification");
            add("recipe_group.sakuramemorial.sakuramemorial.crystal", "Crystal Growth");
            add("recipe_group.sakuramemorial.sakuramemorial.crystal_dust", "Crystal Dust Growth");
            add("recipe_group.sakuramemorial.sakuramemorial.crystal_cluster", "Crystal Cluster Growth");
            add("recipe_group.sakuramemorial.sakuramemorial.large_crystal_bud", "Large Crystal Bud");
            add("recipe_group.sakuramemorial.sakuramemorial.medium_crystal_bud", "Medium Crystal Bud");
            add("recipe_group.sakuramemorial.sakuramemorial.small_crystal_bud", "Small Crystal Bud");
            add("recipe_group.sakuramemorial.sakuramemorial.planting", "Planting");
            add("recipe_group.sakuramemorial.sakuramemorial.decomposition", "Decomposition");
            add("recipe_group.sakuramemorial.enderio.alloying_1x", "1x Alloying");
            add("recipe_group.sakuramemorial.enderio.alloying_2x", "2x Alloying");
            add("recipe_group.sakuramemorial.enderio.alloying_3x", "3x Alloying");
            add("recipe_group.sakuramemorial.sakuramemorial.dyeing", "Dyeing");
            add("recipe_group.sakuramemorial.sakuramemorial.enlightening", "Enlightening");
            add("recipe_group.sakuramemorial.minecraft.smelting", "Smelting");
            add("recipe_group.sakuramemorial.minecraft.blasting", "Blasting");
            add("recipe_group.sakuramemorial.minecraft.smoking", "Smoking");
            add("recipe_group.sakuramemorial.minecraft.campfire_cooking", "Campfire Cooking");
            add("recipe_group.sakuramemorial.ae2.matter_ball", "Matter Ball");
            add("recipe_group.sakuramemorial.ae2.singularity", "Singularity");
            add("recipe_group.sakuramemorial.ae2.crushing", "AE2 Crushing");
            add("recipe_group.sakuramemorial.ae2.processor", "Processor Assembly");
            add("recipe_group.sakuramemorial.ae2.charger", "Charger");
            add("recipe_group.sakuramemorial.ae2lt.lightning", "Lightning Transform");
            add("recipe_group.sakuramemorial.ae2lt.natural_lightning", "Natural Lightning Transform");
            add("recipe_group.sakuramemorial.ae2lt.lightning_simulation", "Lightning Simulation Room");
            add("recipe_group.sakuramemorial.ae2_gvt.world_transform", "Gravity World Transform");
            add("recipe_group.sakuramemorial.ae2_gvt.gravity_factory", "Gravity Processing Factory");
            add("recipe_group.sakuramemorial.ae2ts.world_transform", "Time World Transform");
            add("recipe_group.sakuramemorial.data_energistics.world_transform", "Data World Transform");
            add("recipe_group.sakuramemorial.data_energistics.data_integrated_charger", "Data Integrated Charger");
            add("recipe_group.sakuramemorial.create.splashing", "Bulk Washing");
            add("recipe_group.sakuramemorial.create.haunting", "Bulk Haunting");
            add("recipe_group.sakuramemorial.create.compacting", "Compacting");
            add("recipe_group.sakuramemorial.create.compacting_heated", "Heated Compacting");
            add("recipe_group.sakuramemorial.create.compacting_superheated", "Superheated Compacting");
            add("recipe_group.sakuramemorial.create.mixing", "Mixing");
            add("recipe_group.sakuramemorial.create.mixing_heated", "Heated Mixing");
            add("recipe_group.sakuramemorial.create.mixing_superheated", "Superheated Mixing");
            add("recipe_group.sakuramemorial.create.item_application", "Item Application");
            add("recipe_group.sakuramemorial.draconicevolution.fusion_basic", "Basic Fusion");
            add("recipe_group.sakuramemorial.draconicevolution.fusion_wyvern", "Wyvern Fusion");
            add("recipe_group.sakuramemorial.draconicevolution.fusion_draconic", "Draconic Fusion");
            add("recipe_group.sakuramemorial.draconicevolution.fusion_chaotic", "Chaotic Fusion");
            add("recipe_group.sakuramemorial.mekanism.vaporization", "Vaporization");
            add("recipe_group.sakuramemorial.mekanism.condensation", "Condensation");
            add("recipe_group.sakuramemorial.mekanism.heavy_water", "Heavy Water");
            add("recipe_group.sakuramemorial.mekanism.chemical_conversion", "Chemical Conversion");
            add("recipe_group.sakuramemorial.mekanism.boiler", "Thermoelectric Boiler");
            add("recipe_group.sakuramemorial.mekanism_extras.advanced_electric_pump", "Advanced Electric Pump");
            add("recipe_group.sakuramemorial.mekanism_extras.naquadah_reactor", "Naquadah Reactor");
            add("recipe_group.sakuramemorial.mekanism.combining", "Combining");
            add("recipe_group.sakuramemorial.mekanism.enriching", "Enriching");
            add("recipe_group.sakuramemorial.mekmm.pressing", "Pressing");
            add("recipe_group.sakuramemorial.productivebees.bee_breeding", "Bee Breeding Chamber");
            add("recipe_group.sakuramemorial.productivebees.incubation", "Bee Incubator");
            add("recipe_group.sakuramemorial.productivebees.bee_conversion", "Bee Conversion");
            add("recipe_group.sakuramemorial.productivebees.item_conversion", "Bee Item Conversion");
            add("recipe_group.sakuramemorial.productivebees.block_conversion", "Bee Block Conversion");
            add("recipe_group.sakuramemorial.productivebees.bottler", "Bee Bottler");
            add("recipe_group.sakuramemorial.productivebees.gene_extraction", "Gene Separation (100% Purity)");
            add("recipe_group.sakuramemorial.ad_astra.alloying", "Ad Astra Alloying");
            add("recipe_group.sakuramemorial.ad_astra.compressing", "Ad Astra Compressor");
            add("recipe_group.sakuramemorial.ad_astra.cryo_freezing", "Cryo Freezer");
            add("recipe_group.sakuramemorial.ad_astra.refining", "Fuel Refinery");
            add("recipe_group.sakuramemorial.ad_astra.oxygen_loading", "Oxygen Loader");
            add("recipe_group.sakuramemorial.ad_astra.nasa_workbench", "NASA Workbench");
        }
    }

    private String toItemDisplayName(String path) {
        if ("blank_module".equals(path)) {
            return "Blank Module";
        }
        if ("filled_module".equals(path)) {
            return "Filled Module";
        }
        if ("powder_snow_bucket".equals(path)) {
            return "Liquid Powder Snow Bucket";
        }
        return toDisplayName(path);
    }

    private String toDisplayName(String path) {
        if ("frost_sakura_core".equals(path)) {
            return "Frost-Sakura Core";
        }
        String[] tieredPrefixes = {
                "astral_convergence_spire_ae_cell_",
                "astral_convergence_spire_fe_cell_",
                "permafrost_pantheon_speed_unit_",
                "permafrost_pantheon_parallel_unit_",
                "permafrost_pantheon_thread_unit_",
                "somnium_planisphere_storage_unit_",
                "somnium_planisphere_parallel_unit_",
                "sakura_wonderland_speed_unit_",
                "sakura_wonderland_parallel_unit_",
                "sakura_wonderland_thread_unit_"
        };
        for (String prefix : tieredPrefixes) {
            if (path.startsWith(prefix)) {
                String tier = path.substring(prefix.length());
                String withoutTrailingUnderscore = prefix.substring(0, prefix.length() - 1);
                if (prefix.startsWith("astral_convergence_spire_")) {
                    boolean isAe = prefix.contains("_ae_");
                    return "Astral Convergence Spire "
                            + Character.toUpperCase(tier.charAt(0)) + tier.substring(1).toLowerCase()
                            + (isAe ? " AE Energy Cell" : " FE Energy Cell");
                }
                int unitIdx = withoutTrailingUnderscore.lastIndexOf("_unit");
                String beforeUnit = withoutTrailingUnderscore.substring(0, unitIdx);
                int funcIdx = beforeUnit.lastIndexOf('_');
                String machine = beforeUnit.substring(0, funcIdx);
                String func = beforeUnit.substring(funcIdx + 1);
                return toDisplayName(machine) + " "
                        + Character.toUpperCase(tier.charAt(0)) + tier.substring(1).toLowerCase() + " "
                        + toDisplayName(func) + " Unit";
            }
        }
        String[] words = path.split("_");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (!sb.isEmpty()) {
                sb.append(" ");
            }
            if (word.equalsIgnoreCase("ae")) {
                sb.append("AE");
            } else if (word.equalsIgnoreCase("fe")) {
                sb.append("FE");
            } else if (word.equalsIgnoreCase("1e") || word.equalsIgnoreCase("2e")
                    || word.equalsIgnoreCase("4e") || word.equalsIgnoreCase("8e")) {
                sb.append(word.toUpperCase());
            } else if (word.equalsIgnoreCase("eco")) {
                sb.append("ECO");
            } else if (word.equalsIgnoreCase("ecop")) {
                sb.append("ECOP");
            } else if (word.equalsIgnoreCase("sps")) {
                sb.append("SPS");
            } else if (word.equalsIgnoreCase("enderio")) {
                sb.append("EnderIO");
            } else {
                sb.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1).toLowerCase());
            }
        }
        return sb.toString();
    }

    private void addTri(String key, boolean zhCn, boolean zhTw, String en, String tw, String cn) {
        add(key, zhTw ? tw : (zhCn ? cn : en));
    }

    private void addLocalizedUiTranslations(boolean zhCn, boolean zhTw) {
        // Common states & directions
        addTri("gui.sakuramemorial.state.on", zhCn, zhTw, "ON", "開啟", "开启");
        addTri("gui.sakuramemorial.multiblock.custom_model.on", zhCn, zhTw,
                "Exterior: Custom 3D Model",
                "外型顯示：自訂 3D 模型",
                "外型显示：自定义 3D 模型");
        addTri("gui.sakuramemorial.multiblock.custom_model.off", zhCn, zhTw,
                "Exterior: Original Blocks",
                "外型顯示：原始方塊",
                "外型显示：原始方块");
        addTri("gui.sakuramemorial.multiblock.custom_model.hint", zhCn, zhTw,
                "Click to switch between custom 3D exterior and original blocks (independent of VFX)",
                "點擊切換此巨構的自訂 3D 外型與原始方塊顯示（與中心特效獨立）",
                "点击切换此巨构的自定义 3D 外型与原始方块显示（与中心特效独立）");
        addTri("gui.sakuramemorial.state.off", zhCn, zhTw, "OFF", "關閉", "关闭");
        addTri("gui.sakuramemorial.ok", zhCn, zhTw, "OK", "確定", "确定");
        addTri("gui.sakuramemorial.side.short.top", zhCn, zhTw, "T", "上", "上");
        addTri("gui.sakuramemorial.side.short.bottom", zhCn, zhTw, "D", "下", "下");
        addTri("gui.sakuramemorial.side.short.front", zhCn, zhTw, "F", "前", "前");
        addTri("gui.sakuramemorial.side.short.back", zhCn, zhTw, "B", "後", "后");
        addTri("gui.sakuramemorial.side.short.left", zhCn, zhTw, "L", "左", "左");
        addTri("gui.sakuramemorial.side.short.right", zhCn, zhTw, "R", "右", "右");
        addTri("gui.sakuramemorial.dir.north", zhCn, zhTw, "North", "北", "北");
        addTri("gui.sakuramemorial.dir.south", zhCn, zhTw, "South", "南", "南");
        addTri("gui.sakuramemorial.dir.east", zhCn, zhTw, "East", "東", "东");
        addTri("gui.sakuramemorial.dir.west", zhCn, zhTw, "West", "西", "西");
        addTri("gui.sakuramemorial.dir.up", zhCn, zhTw, "Up", "上", "上");
        addTri("gui.sakuramemorial.dir.down", zhCn, zhTw, "Down", "下", "下");

        // Mnemosyne Lectern Screen & Menu
        addTri("gui.sakuramemorial.mnemosyne.pattern_mode.crafting", zhCn, zhTw, "Crafting Pattern", "合成樣板", "合成样板");
        addTri("gui.sakuramemorial.mnemosyne.pattern_mode.processing", zhCn, zhTw, "Processing Pattern", "處理樣板", "处理样板");
        addTri("gui.sakuramemorial.mnemosyne.pattern_mode.stonecutting", zhCn, zhTw, "Stonecutting Pattern", "切石樣板", "切石样板");
        addTri("gui.sakuramemorial.mnemosyne.pattern_mode.smithing", zhCn, zhTw, "Smithing Pattern", "鍛造樣板", "锻造样板");
        addTri("gui.sakuramemorial.mnemosyne.magnet.off", zhCn, zhTw, "Off", "關閉", "关闭");
        addTri("gui.sakuramemorial.mnemosyne.magnet.inventory", zhCn, zhTw, "Inventory", "背包", "背包");
        addTri("gui.sakuramemorial.mnemosyne.magnet.me_network", zhCn, zhTw, "ME Network", "ME 網路", "ME 网络");
        addTri("gui.sakuramemorial.mnemosyne.req_status.craft", zhCn, zhTw, "CRAFT", "合成中", "合成中");
        addTri("gui.sakuramemorial.mnemosyne.req_status.miss", zhCn, zhTw, "MISS", "缺料", "缺料");
        addTri("gui.sakuramemorial.mnemosyne.req_status.link", zhCn, zhTw, "LINK", "連結中", "链接中");
        addTri("gui.sakuramemorial.mnemosyne.req_status.err", zhCn, zhTw, "ERR", "錯誤", "错误");
        addTri("gui.sakuramemorial.mnemosyne.box.rename", zhCn, zhTw, "Rename", "重新命名", "重命名");
        addTri("gui.sakuramemorial.mnemosyne.box.search", zhCn, zhTw, "Search", "搜尋", "搜索");
        addTri("gui.sakuramemorial.mnemosyne.box.value_a", zhCn, zhTw, "Value A", "數值 A", "数值 A");
        addTri("gui.sakuramemorial.mnemosyne.box.value_b", zhCn, zhTw, "Value B", "數值 B", "数值 B");
        addTri("gui.sakuramemorial.mnemosyne.trash_slot", zhCn, zhTw,
                "Trash Slot (Drop to void, click to undo)",
                "垃圾槽（放入銷毀，點擊復原）",
                "垃圾槽（放入销毁，点击撤销）");
        addTri("gui.sakuramemorial.mnemosyne.clear_grid.me", zhCn, zhTw,
                "Clear Crafting Grid -> ME Network",
                "清空合成格 → ME 網路",
                "清空合成格 → ME 网络");
        addTri("gui.sakuramemorial.mnemosyne.clear_grid.inventory", zhCn, zhTw,
                "Clear Crafting Grid -> Player Inventory",
                "清空合成格 → 玩家背包",
                "清空合成格 → 玩家背包");
        addTri("gui.sakuramemorial.mnemosyne.pattern.substitutions", zhCn, zhTw,
                "Substitutions: %s", "物品替換：%s", "物品替换：%s");
        addTri("gui.sakuramemorial.mnemosyne.pattern.fluid_substitutions", zhCn, zhTw,
                "Fluid Substitutions: %s", "流體替換：%s", "流体替换：%s");
        addTri("gui.sakuramemorial.mnemosyne.pattern.clear_grid", zhCn, zhTw,
                "Clear Pattern Grid", "清空樣板格", "清空样板格");
        addTri("gui.sakuramemorial.mnemosyne.pattern.cycle_output", zhCn, zhTw,
                "Cycle Primary Output", "切換主產物", "切换主产物");
        addTri("gui.sakuramemorial.mnemosyne.pattern.input_slot", zhCn, zhTw,
                "Pattern Input #%s (Click/JEI)", "樣板輸入槽 #%s（點擊／JEI 拖入）", "样板输入槽 #%s（点击／JEI 拖入）");
        addTri("gui.sakuramemorial.mnemosyne.pattern.output_slot", zhCn, zhTw,
                "Pattern Output #%s (Click/JEI)", "樣板輸出槽 #%s（點擊／JEI 拖入）", "样板输出槽 #%s（点击／JEI 拖入）");
        addTri("gui.sakuramemorial.mnemosyne.pattern.blank_in_me", zhCn, zhTw,
                "Blank Patterns in ME: %s", "ME 網路中空白樣板：%s", "ME 网络中空白样板：%s");
        addTri("gui.sakuramemorial.mnemosyne.pattern.blank_auto_pull", zhCn, zhTw,
                "Auto-pulled from ME on encode (or place manually)",
                "編碼時自動從 ME 抽取（亦可手動放入）",
                "编码时自动从 ME 抽取（也可手动放入）");
        addTri("gui.sakuramemorial.mnemosyne.pattern.encode_tip", zhCn, zhTw,
                "Encode Pattern (Shift-Click: direct to inventory)",
                "編碼樣板（Shift+點擊：直接放入背包）",
                "编码样板（Shift+点击：直接放入背包）");
        addTri("gui.sakuramemorial.mnemosyne.pattern.encode_upload_wonderland", zhCn, zhTw,
                "Encode & Upload -> Sakura Wonderland",
                "編碼並上傳 → 繁櫻幻夢仙境",
                "编码并上传 → 繁樱幻梦仙境");
        addTri("gui.sakuramemorial.mnemosyne.pattern.encode_upload_pantheon", zhCn, zhTw,
                "Encode & Upload -> Permafrost Pantheon",
                "編碼並上傳 → 永凍聖殿",
                "编码并上传 → 永冻圣殿");
        addTri("gui.sakuramemorial.mnemosyne.pattern.encode_upload_quantum", zhCn, zhTw,
                "Encode & Upload -> Mnemosyne Quantum Crafter",
                "編碼並上傳 → 幻憶秘閣量子合成單元",
                "编码并上传 → 幻忆秘阁量子合成单元");
        addTri("gui.sakuramemorial.mnemosyne.network_offline", zhCn, zhTw,
                "Network Offline", "網路離線", "网络离线");
        addTri("gui.sakuramemorial.mnemosyne.cell.partition_contents", zhCn, zhTw,
                "Partition from Cell Contents", "依元件內容自動分區", "依元件内容自动分区");
        addTri("gui.sakuramemorial.mnemosyne.cell.clear_filters", zhCn, zhTw,
                "Clear All 63 Config Filters", "清空全部 63 個過濾槽", "清空全部 63 个过滤槽");
        addTri("gui.sakuramemorial.mnemosyne.cell.fuzzy_mode", zhCn, zhTw,
                "Fuzzy Mode: %s", "模糊比對：%s", "模糊匹配：%s");
        addTri("gui.sakuramemorial.mnemosyne.cell.copy_mode_keep", zhCn, zhTw,
                "Copy Mode: Keep Filters on Cell Swap",
                "複製模式：更換元件時保留過濾",
                "复制模式：更换元件时保留过滤");
        addTri("gui.sakuramemorial.mnemosyne.cell.copy_mode_clear", zhCn, zhTw,
                "Copy Mode: Clear Filters on Cell Swap",
                "複製模式：更換元件時清空過濾",
                "复制模式：更换元件时清空过滤");
        addTri("gui.sakuramemorial.mnemosyne.cell.upgrade_slot", zhCn, zhTw,
                "Cell Upgrade Slot #%s (Insert a Storage Cell)",
                "元件升級槽 #%s（請先放入存儲元件）",
                "元件升级槽 #%s（请先放入存储元件）");
        addTri("gui.sakuramemorial.mnemosyne.cell.right_click_clear", zhCn, zhTw,
                "Right-click to clear", "右鍵清空", "右键清空");
        addTri("gui.sakuramemorial.mnemosyne.cell.filter_slot", zhCn, zhTw,
                "Cell Filter #%s (Click/JEI)", "元件過濾槽 #%s（點擊／JEI 拖入）", "元件过滤槽 #%s（点击／JEI 拖入）");
        addTri("gui.sakuramemorial.mnemosyne.mgr.quantum_crafters", zhCn, zhTw,
                "Quantum Crafters", "量子合成器", "量子合成器");
        addTri("gui.sakuramemorial.mnemosyne.mgr.auto_requesters", zhCn, zhTw,
                "Auto-Requesters", "自動請求器", "自动请求器");
        addTri("gui.sakuramemorial.mnemosyne.mgr.no_quantum_crafters", zhCn, zhTw,
                "No Quantum Crafters on ME grid", "ME 網路中無量子合成器", "ME 网络中无量子合成器");
        addTri("gui.sakuramemorial.mnemosyne.mgr.no_requesters", zhCn, zhTw,
                "No Requesters on ME grid", "ME 網路中無自動請求器", "ME 网络中无自动请求器");
        addTri("gui.sakuramemorial.mnemosyne.mgr.ext_prefix", zhCn, zhTw,
                "[Ext] %s", "[外部] %s", "[外部] %s");
        addTri("gui.sakuramemorial.mnemosyne.mgr.highlight_pos", zhCn, zhTw,
                "Highlight: %s", "標記位置：%s", "标记位置：%s");
        addTri("gui.sakuramemorial.mnemosyne.mgr.empty_slot", zhCn, zhTw,
                "Empty Slot #%s", "空槽位 #%s", "空槽位 #%s");
        addTri("gui.sakuramemorial.mnemosyne.mgr.quantum_slot_info", zhCn, zhTw,
                "Enabled: %s | KeepOut: %s | KeepIn: %s",
                "啟用：%s | 保留產物：%s | 保留原料：%s",
                "启用：%s | 保留产物：%s | 保留原料：%s");
        addTri("gui.sakuramemorial.mnemosyne.mgr.quantum_slot_hint", zhCn, zhTw,
                "L-Click: Set/Take Pattern | R-Click: Edit",
                "左鍵：放入／取出樣板 | 右鍵：編輯",
                "左键：放入／取出样板 | 右键：编辑");
        addTri("gui.sakuramemorial.mnemosyne.mgr.req_slot_info", zhCn, zhTw,
                "Status: %s | Thresh: %s | Batch: %s",
                "狀態：%s | 門檻：%s | 批次：%s",
                "状态：%s | 阈值：%s | 批量：%s");
        addTri("gui.sakuramemorial.mnemosyne.mgr.req_slot_hint", zhCn, zhTw,
                "L-Click: Set Target | R-Click: Edit",
                "左鍵：設定目標 | 右鍵：編輯",
                "左键：设定目标 | 右键：编辑");
        addTri("gui.sakuramemorial.mnemosyne.mgr.short_out", zhCn, zhTw, "Out", "產物", "产物");
        addTri("gui.sakuramemorial.mnemosyne.mgr.short_thr", zhCn, zhTw, "Thr", "門檻", "阈值");
        addTri("gui.sakuramemorial.mnemosyne.mgr.short_bat", zhCn, zhTw, "Bat", "批次", "批量");
        addTri("gui.sakuramemorial.mnemosyne.mgr.keep_ingredient", zhCn, zhTw,
                "Keep Ingredient: %s", "保留原料：%s", "保留原料：%s");
        addTri("gui.sakuramemorial.mnemosyne.mgr.enabled_click_disable", zhCn, zhTw,
                "Enabled (Click to disable)", "已啟用（點擊停用）", "已启用（点击停用）");
        addTri("gui.sakuramemorial.mnemosyne.mgr.disabled_click_enable", zhCn, zhTw,
                "Disabled (Click to enable)", "已停用（點擊啟用）", "已停用（点击启用）");
        addTri("gui.sakuramemorial.mnemosyne.mgr.apply_values", zhCn, zhTw,
                "Apply Values", "套用數值", "应用数值");
        addTri("gui.sakuramemorial.mnemosyne.level_short", zhCn, zhTw, "Lv.%s", "等級 %s", "等级 %s");
        addTri("gui.sakuramemorial.mnemosyne.map_locked", zhCn, zhTw, "LOCK", "已鎖定", "已锁定");
        addTri("gui.sakuramemorial.mnemosyne.ench.mode_self", zhCn, zhTw,
                "Mode: Self-Select (Click for 3-Tier)",
                "模式：自選附魔（點擊切換三階隨機）",
                "模式：自选附魔（点击切换三阶随机）");
        addTri("gui.sakuramemorial.mnemosyne.ench.mode_tier", zhCn, zhTw,
                "Mode: 3-Tier (Click for Self-Select)",
                "模式：三階隨機（點擊切換自選附魔）",
                "模式：三阶随机（点击切换自选附魔）");
        addTri("gui.sakuramemorial.mnemosyne.ench.apothic_preset", zhCn, zhTw,
                "Apothic Preset P%s (L-Click: Load | R-Click: Save)",
                "神化預設 P%s（左鍵：載入 | 右鍵：儲存）",
                "神化预设 P%s（左键：加载 | 右键：保存）");
        addTri("gui.sakuramemorial.mnemosyne.ench.tier_tip", zhCn, zhTw,
                "Tier %s — Lv.%s (%s Lapis)",
                "第 %s 階 — 等級 %s（%s 青金石）",
                "第 %s 阶 — 等级 %s（%s 青金石）");
        addTri("gui.sakuramemorial.mnemosyne.ench.clue", zhCn, zhTw, "Clue: %s", "預覽：%s", "预览：%s");
        addTri("gui.sakuramemorial.mnemosyne.ench.stat_eterna", zhCn, zhTw, "E:%s", "永:%s", "永:%s");
        addTri("gui.sakuramemorial.mnemosyne.ench.stat_quanta", zhCn, zhTw, "Q:%s", "量:%s", "量:%s");
        addTri("gui.sakuramemorial.mnemosyne.ench.stat_arcana", zhCn, zhTw, "A:%s", "秘:%s", "秘:%s");
        addTri("gui.sakuramemorial.mnemosyne.ench.stat_rectification", zhCn, zhTw, "R:%s", "校:%s", "校:%s");
        addTri("gui.sakuramemorial.mnemosyne.ench.apply_tip", zhCn, zhTw,
                "Apply (%s XP Lv + %s Lapis)",
                "套用附魔（消耗 %s 級經驗 + %s 青金石）",
                "应用附魔（消耗 %s 级经验 + %s 青金石）");
        addTri("gui.sakuramemorial.mnemosyne.settings.upgrades", zhCn, zhTw,
                "Upgrades (%s)", "升級卡 (%s)", "升级卡 (%s)");
        addTri("gui.sakuramemorial.mnemosyne.settings.view_cells", zhCn, zhTw,
                "View Cells (%s)", "視圖元件 (%s)", "视图元件 (%s)");
        addTri("gui.sakuramemorial.mnemosyne.settings.singularity_title", zhCn, zhTw,
                "Quantum Entangled Singularity", "量子糾纏奇點", "量子纠缠奇点");
        addTri("gui.sakuramemorial.mnemosyne.settings.singularity_desc", zhCn, zhTw,
                "Cross-dimension link with Quantum Bridge Card",
                "搭配量子橋接卡實現跨維度連線",
                "搭配量子桥接卡实现跨维度连接");
        addTri("gui.sakuramemorial.mnemosyne.settings.auto_restock", zhCn, zhTw,
                "Auto-Restock: %s", "自動補貨：%s", "自动补货：%s");
        addTri("gui.sakuramemorial.mnemosyne.settings.auto_stow", zhCn, zhTw,
                "Auto-Stow (Pickups -> ME): %s", "自動收納（拾取 → ME）：%s", "自动收纳（拾取 → ME）：%s");
        addTri("gui.sakuramemorial.mnemosyne.settings.me_pickblock", zhCn, zhTw,
                "ME PickBlock (Middle-Click): %s", "ME 中鍵取物：%s", "ME 中键取物：%s");
        addTri("gui.sakuramemorial.mnemosyne.settings.magnet_card", zhCn, zhTw,
                "Magnet Card: %s", "磁鐵卡：%s", "磁铁卡：%s");
        addTri("gui.sakuramemorial.mnemosyne.settings.magnet_not_installed", zhCn, zhTw,
                "Magnet Card: Not Installed", "磁鐵卡：未安裝", "磁铁卡：未安装");
        addTri("gui.sakuramemorial.mnemosyne.generic_amount", zhCn, zhTw, "Amount: %s", "數量：%s", "数量：%s");
        addTri("message.sakuramemorial.mnemosyne.apothic_preset_saved", zhCn, zhTw,
                "Saved Apothic Preset P%s", "已儲存神化預設 P%s", "已保存神化预设 P%s");
        addTri("gui.sakuramemorial.mnemosyne.default_pattern_provider", zhCn, zhTw,
                "Pattern Provider", "樣板供應器", "样板供应器");
        addTri("gui.sakuramemorial.mnemosyne.unit_request_name", zhCn, zhTw,
                "Athenaeum Request #%s", "幻憶秘閣請求單元 #%s", "幻忆秘阁请求单元 #%s");
        addTri("gui.sakuramemorial.mnemosyne.ext_prefix_me_req", zhCn, zhTw,
                "[ME Req] %s", "[ME 請求器] %s", "[ME 请求器] %s");
        addTri("gui.sakuramemorial.mnemosyne.unit_quantum_name", zhCn, zhTw,
                "Athenaeum Quantum #%s", "幻憶秘閣量子合成 #%s", "幻忆秘阁量子合成 #%s");
        addTri("gui.sakuramemorial.mnemosyne.ext_prefix_advae", zhCn, zhTw,
                "[AdvAE] %s", "[高級AE] %s", "[高级AE] %s");
        addTri("gui.sakuramemorial.mnemosyne.io_port.disk_to_me", zhCn, zhTw,
                "DISK  →  ME", "磁碟  →  ME", "磁盘  →  ME");
        addTri("gui.sakuramemorial.mnemosyne.io_port.me_to_disk", zhCn, zhTw,
                "ME  →  DISK", "ME  →  磁碟", "ME  →  磁盘");
        addTri("gui.sakuramemorial.mnemosyne.priority_short", zhCn, zhTw,
                "P: %s", "優先：%s", "优先：%s");

        // Wireless Terminal Tooltip
        addTri("tooltip.sakuramemorial.wt.restock_on", zhCn, zhTw, "Restock: ON", "自動補貨：開啟", "自动补货：开启");
        addTri("tooltip.sakuramemorial.wt.auto_stow_on", zhCn, zhTw, "Auto-Stow: ON", "自動收納：開啟", "自动收纳：开启");
        addTri("tooltip.sakuramemorial.wt.pickblock_on", zhCn, zhTw, "ME PickBlock: ON", "ME 中鍵取物：開啟", "ME 中键取物：开启");
        addTri("tooltip.sakuramemorial.wt.magnet", zhCn, zhTw, "Magnet: %s", "磁鐵模式：%s", "磁铁模式：%s");

        // Astral Convergence Spire Screens
        addTri("gui.sakuramemorial.spire.download.header_cols", zhCn, zhTw,
                "≤ Target / Interval / Batch", "≤ 目標 ／ 間隔 ／ 批次", "≤ 目标 ／ 间隔 ／ 批量");
        addTri("gui.sakuramemorial.spire.download.col_interval", zhCn, zhTw, "Int", "間隔", "间隔");
        addTri("gui.sakuramemorial.spire.download.auto_tier", zhCn, zhTw, "Auto (T%s)", "自動 (T%s)", "自动 (T%s)");
        addTri("gui.sakuramemorial.spire.download.auto_suffix", zhCn, zhTw, " (Auto)", "（自動）", "（自动）");
        addTri("gui.sakuramemorial.spire.download.cycle_coolant", zhCn, zhTw,
                "Left/Right-Click to cycle coolant", "左／右鍵切換冷卻液", "左／右键切换冷却液");
        addTri("gui.sakuramemorial.spire.bar.ae_infinite", zhCn, zhTw,
                "AE: ∞+ / ∞+ (Unlimited)", "AE：∞+ / ∞+（無限）", "AE：∞+ / ∞+（无限）");
        addTri("gui.sakuramemorial.spire.bar.fe_infinite", zhCn, zhTw,
                "FE: ∞+ / ∞+ (Unlimited)", "FE：∞+ / ∞+（無限）", "FE：∞+ / ∞+（无限）");
        addTri("gui.sakuramemorial.spire.badge.upload", zhCn, zhTw, "UP", "上傳", "上传");
        addTri("gui.sakuramemorial.spire.badge.download", zhCn, zhTw, "DL", "下載", "下载");
        addTri("gui.sakuramemorial.spire.gen_genesis", zhCn, zhTw,
                "⚡ ∞+ (Genesis)", "⚡ ∞+（創世）", "⚡ ∞+（创世）");

        // Somnium Craft Confirm Screen
        addTri("gui.sakuramemorial.somnium.box.amount", zhCn, zhTw, "Amount", "數量", "数量");
        addTri("gui.sakuramemorial.somnium.box.search", zhCn, zhTw, "Search", "搜尋", "搜索");
        addTri("gui.sakuramemorial.somnium.btn.jei", zhCn, zhTw, "★ JEI", "★ JEI", "★ JEI");
        addTri("gui.sakuramemorial.somnium.seed", zhCn, zhTw, "Seed: %s", "起始：%s", "起始：%s");
        addTri("gui.sakuramemorial.somnium.steps", zhCn, zhTw, "%s steps", "%s 步", "%s 步");

        // Jade / JEI / External Compat
        addTri("gui.sakuramemorial.jade.push_dir", zhCn, zhTw, "Dir: %s", "推送方向：%s", "推送方向：%s");
        addTri("gui.sakuramemorial.generator.jei.cost_coolant", zhCn, zhTw,
                "%s mB / batch", "%s mB ／ 次", "%s mB ／ 次");
        addTri("gui.sakuramemorial.compat.default_quantum_crafter", zhCn, zhTw,
                "Quantum Crafter", "量子合成器", "量子合成器");
        addTri("gui.sakuramemorial.compat.default_me_requester", zhCn, zhTw,
                "ME Requester", "ME 請求器", "ME 请求器");
        addTri("gui.sakuramemorial.jei.infinite.badge_all", zhCn, zhTw, "ALL", "萬物", "万物");
        addTri("gui.sakuramemorial.jei.annihilation.tag.y_max", zhCn, zhTw, "↑ Y=max", "↑ 頂層", "↑ 顶层");
        addTri("gui.sakuramemorial.jei.annihilation.tag.silk", zhCn, zhTw, "Silk", "絲綢", "精准");
        addTri("gui.sakuramemorial.jei.annihilation.tag.xp", zhCn, zhTw, "XP", "經驗", "经验");
        addTri("gui.sakuramemorial.jei.annihilation.tag.data", zhCn, zhTw, "DATA", "數據", "数据");
        addTri("gui.sakuramemorial.jei.annihilation.tag.echo", zhCn, zhTw, "ECHO", "回響", "回响");
        addTri("gui.sakuramemorial.jei.annihilation.tag.star", zhCn, zhTw, "STAR", "星輝", "星辉");
        addTri("gui.sakuramemorial.jei.annihilation.tag.bio", zhCn, zhTw, "BIO", "血氣", "血气");
        addTri("gui.sakuramemorial.jei.annihilation.tag.time", zhCn, zhTw, "TIME", "時間", "时间");
        addTri("gui.sakuramemorial.jei.annihilation.tag.note", zhCn, zhTw, "NOTE", "提示", "提示");

        // JEI Multiblock Book & Axis
        addTri("jei.sakuramemorial.multiblock.book.author", zhCn, zhTw,
                "AE2: Sakura Memorial", "AE2：繁櫻幻憶", "AE2：繁樱幻忆");
        addTri("jei.sakuramemorial.multiblock.book.summary.spire", zhCn, zhTw,
                "AE: %s ×%s\nFE: %s ×%s\nCoolant: %s\nSolid/Fluid/Chem: %s/%s/%s\nDL/UL: %s/%s",
                "AE：%s ×%s\nFE：%s ×%s\n冷卻：%s\n固／液／化：%s/%s/%s\n下載／上傳：%s/%s",
                "AE：%s ×%s\nFE：%s ×%s\n冷却：%s\n固／液／化：%s/%s/%s\n下载／上传：%s/%s");
        addTri("jei.sakuramemorial.multiblocks.lbl.mnemosyne_storage", zhCn, zhTw,
                "Storage", "儲存", "存储");
        addTri("gui.sakuramemorial.spire.jei.cost_solid_coolant", zhCn, zhTw,
                "%s / %ss", "%s 個／%s 秒", "%s 个／%s 秒");
        addTri("jei.sakuramemorial.multiblock.book.summary.pantheon", zhCn, zhTw,
                "Speed: %s\nParallel: %s\nThread: %s\nI/O: I%s O%s FI%s FO%s\nPattern/Mod/Cat: %s/%s/%s",
                "速度：%s\n並行：%s\n線程：%s\nI/O：I%s O%s FI%s FO%s\n樣板／模塊／催化：%s/%s/%s",
                "速度：%s\n并行：%s\n线程：%s\nI/O：I%s O%s FI%s FO%s\n样板／模块／催化：%s/%s/%s");
        addTri("jei.sakuramemorial.multiblock.book.summary.somnium", zhCn, zhTw,
                "Storage: %s ×%s\nParallel: %s\nThread: %s",
                "存儲：%s ×%s\n並行：%s\n線程：%s",
                "存储：%s ×%s\n并行：%s\n线程：%s");
        addTri("jei.sakuramemorial.multiblock.book.summary.wonderland", zhCn, zhTw,
                "Speed: %s\nParallel: %s\nThread: %s\nUpload: %s\nPattern: %s",
                "速度：%s\n並行：%s\n線程：%s\n上傳：%s\n樣板：%s",
                "速度：%s\n并行：%s\n线程：%s\n上传：%s\n样板：%s");
        addTri("jei.sakuramemorial.multiblock.book.summary.mnemosyne", zhCn, zhTw,
                "Storage: %s%s ×%s\nReq/Quantum: %s/%s\nChannel/Cabin: %s/%s\nAnchor/Apothic: %s/%s",
                "存儲：%s%s ×%s\n請求／量子：%s/%s\n頻道／艙室：%s/%s\n錨點／神化：%s/%s",
                "存储：%s%s ×%s\n请求／量子：%s/%s\n频道／舱室：%s/%s\n锚点／神化：%s/%s");
        addTri("jei.sakuramemorial.multiblock.axis.east", zhCn, zhTw, "E", "東", "东");
        addTri("jei.sakuramemorial.multiblock.axis.up", zhCn, zhTw, "U", "上", "上");
        addTri("jei.sakuramemorial.multiblock.axis.north", zhCn, zhTw, "N", "北", "北");

        // Environment Sampling Cards (Biome / Dimension / Height — en_us item names auto-generated from ALL_ITEMS)
        addTri("tooltip.sakuramemorial.env_card.status_unsampled", zhCn, zhTw,
                "Status: Unsampled", "狀態：未讀取", "状态：未读取");
        addTri("tooltip.sakuramemorial.env_card.status_biome", zhCn, zhTw,
                "Sampled Biome: %s", "已讀取群系：%s", "已读取群系：%s");
        addTri("tooltip.sakuramemorial.env_card.status_dimension", zhCn, zhTw,
                "Sampled Dimension: %s", "已讀取維度：%s", "已读取维度：%s");
        addTri("tooltip.sakuramemorial.env_card.status_height", zhCn, zhTw,
                "Sampled Height: %s", "已讀取高度：%s", "已读取高度：%s");
        addTri("tooltip.sakuramemorial.env_card.top_layer", zhCn, zhTw,
                "[Top Build Layer]", "[建築極頂層]", "[建筑极顶层]");
        addTri("tooltip.sakuramemorial.env_card.usage", zhCn, zhTw,
                "Right-Click: Sample here | Sneak + Right-Click: Clear",
                "手持右鍵：讀取當前位置 ｜ 潛行右鍵：清除記錄",
                "手持右键：读取当前位置 ｜ 潜行右键：清除记录");
        addTri("tooltip.sakuramemorial.env_card.starbreaker_hint", zhCn, zhTw,
                "Place in Sakura Starbreaker input grid (unconsumed) to satisfy environment conditions",
                "放入繁櫻碎星儀輸入區（不消耗）即可視為滿足對應環境條件",
                "放入繁樱碎星仪输入区（不消耗）即可视为满足对应环境条件");
        addTri("tooltip.sakuramemorial.env_card.msg.cleared", zhCn, zhTw,
                "Cleared sampled environment data",
                "已清除環境讀取記錄",
                "已清除环境读取记录");
        addTri("tooltip.sakuramemorial.env_card.msg.empty", zhCn, zhTw,
                "Card has no sampled data",
                "卡片尚未讀取任何環境資料",
                "卡片尚未读取任何环境数据");
        addTri("tooltip.sakuramemorial.env_card.msg.sampled_biome", zhCn, zhTw,
                "Sampled Biome: %s", "已讀取群系：%s", "已读取群系：%s");
        addTri("tooltip.sakuramemorial.env_card.msg.sampled_dimension", zhCn, zhTw,
                "Sampled Dimension: %s", "已讀取維度：%s", "已读取维度：%s");
        addTri("tooltip.sakuramemorial.env_card.msg.sampled_height", zhCn, zhTw,
                "Sampled Height: %s", "已讀取高度：%s", "已读取高度：%s");
        addTri("tooltip.sakuramemorial.env_card.dim.overworld", zhCn, zhTw,
                "Overworld", "主世界", "主世界");
        addTri("tooltip.sakuramemorial.env_card.dim.the_nether", zhCn, zhTw,
                "The Nether", "地獄", "下界");
        addTri("tooltip.sakuramemorial.env_card.dim.the_end", zhCn, zhTw,
                "The End", "終界", "末地");
        addTri("jei.sakuramemorial.info.environment_cards", zhCn, zhTw,
                "Hold and Right-Click anywhere to sample the current Biome, Dimension, or Y-level (Sneak + Right-Click to clear). Place sampled cards inside the Sakura Starbreaker's 4×4 input grid (unconsumed) to satisfy ME Annihilation Plane and Star Sea Calculation Mainframe environmental conditions remotely.",
                "手持右鍵即可讀取目前位置的群系、維度或 Y 軸高度（潛行右鍵清除記錄）。將已讀取的卡片放入繁櫻碎星儀的 4×4 輸入區（不消耗），即可就地視為滿足 ME 破壞面板與星海解算主樓的對應環境條件！",
                "手持右键即可读取当前位置的群系、维度或 Y 轴高度（潜行右键清除记录）。将已读取的卡片放入繁樱碎星仪的 4×4 输入区（不消耗），即可就地视为满足 ME 破坏面板与星海解算主楼的对应环境条件！");
        addTri("gui.sakuramemorial.jei.annihilation.env_card_hint", zhCn, zhTw,
                "Sakura Starbreaker: place sampled Biome / Height / Dimension Cards in input grid to satisfy remotely",
                "繁櫻碎星儀：可於輸入區放入已讀取的群系卡／高度卡／維度卡替代環境條件",
                "繁樱碎星仪：可于输入区放入已读取的群系卡／高度卡／维度卡替代环境条件");

        // Fathomless Coin tooltips & right-click messages
        addTri("tooltip.sakuramemorial.fathomless_coin.emporium_1", zhCn, zhTw,
                "• Fathomless Emporium: Socket Fathomless Sigil in",
                "• 溟瀚秘商：於繁櫻百匯儀功能槽放入溟瀚銘印，",
                "• 溟瀚秘商：于繁樱百汇仪功能槽放入溟瀚铭印，");
        addTri("tooltip.sakuramemorial.fathomless_coin.emporium_2", zhCn, zhTw,
                "  Sakura Emporium to trade coins for rare treasures.",
                "  即可消耗硬幣兌換生怪蛋與稀缺寶物。",
                "  即可消耗硬币兑换刷怪蛋与稀缺宝物。");
        addTri("tooltip.sakuramemorial.fathomless_coin.instant_1", zhCn, zhTw,
                "• Instant Craft: Right-click a machine to spend 1 coin",
                "• 瞬時加工：手持右鍵小機器消耗 1 枚硬幣立刻完成 1 輪",
                "• 瞬时加工：手持右键小机器消耗 1 枚硬币立刻完成 1 轮");
        addTri("tooltip.sakuramemorial.fathomless_coin.instant_2", zhCn, zhTw,
                "  and finish 1 batch (uses Parallel Cards; needs AE).",
                "  加工（套用並行卡倍率，AE 電量不足時不消耗）。",
                "  加工（套用并行卡倍率，AE 电量不足时不消耗）。");
        addTri("message.sakuramemorial.fathomless_coin.unsupported", zhCn, zhTw,
                "This machine cannot be completed with a Fathomless Coin.",
                "此機器無法使用溟瀚硬幣加速完成（未消耗硬幣）。",
                "此机器无法使用溟瀚硬币加速完成（未消耗硬币）。");
        addTri("message.sakuramemorial.fathomless_coin.idle", zhCn, zhTw,
                "No runnable recipe or output space available (coin not consumed).",
                "目前沒有可執行的配方、缺少模塊／條件或輸出空間不足（未消耗硬幣）。",
                "目前没有可执行的配方、缺少模块／条件或输出空间不足（未消耗硬币）。");
        addTri("message.sakuramemorial.fathomless_coin.no_energy", zhCn, zhTw,
                "Insufficient AE energy to complete this parallel batch (coin not consumed).",
                "AE 電量不足以支付本輪並行加工耗電（未消耗硬幣）。",
                "AE 电量不足以支付本轮并行加工耗电（未消耗硬币）。");
        addTri("message.sakuramemorial.fathomless_coin.success", zhCn, zhTw,
                "Fathomless Coin spent! Completed %s batch(es) immediately.",
                "已消耗 1 枚溟瀚硬幣，立刻完成 %s 批次加工！",
                "已消耗 1 枚溟瀚硬币，立刻完成 %s 批次加工！");
        addTri("gui.sakuramemorial.jei.annihilation.voltaic_surge.desc1", zhCn, zhTw,
                "Astral Convergence Spire byproduct: every %s AE generated yields %s Voltaic Surge.",
                "星界聚能塔發電副產物：每累計發電 %s AE 產出 %s 天霆電弧。",
                "星界聚能塔发电副产物：每累计发电 %s AE 产出 %s 天霆电弧。");
        addTri("gui.sakuramemorial.jei.annihilation.cosmic_reverie.desc1", zhCn, zhTw,
                "Somnium Planisphere byproduct: every %s pattern dispatches yields %s Cosmic Reverie.",
                "織夢星盤合成副產物：每發配 %s 組樣板材料產出 %s 星河殘夢。",
                "织梦星盘合成副产物：每发配 %s 组样板材料产出 %s 星河残梦。");
        addTri("gui.sakuramemorial.jei.annihilation.mortal_devotion.desc1", zhCn, zhTw,
                "Permafrost Pantheon byproduct: every %s completed crafts yields %s Mortal Devotion.",
                "永凍聖殿加工副產物：每完成 %s 次加工產出 %s 眾生願力。",
                "永冻圣殿加工副产物：每完成 %s 次加工产出 %s 众生愿力。");
        addTri("block.sakuramemorial.permafrost_pantheon_lightning_collapse_matrix_unit", zhCn, zhTw,
                "Permafrost Pantheon Lightning Collapse Matrix Unit",
                "永凍聖殿閃電坍縮矩陣單元",
                "永冻圣殿闪电坍缩矩阵单元");
        addTri("block.sakuramemorial.permafrost_pantheon_multiplication_unit", zhCn, zhTw,
                "Permafrost Pantheon Multiplication Unit",
                "永凍聖殿倍增單元",
                "永冻圣殿倍增单元");
        addTri("gui.sakuramemorial.spire.jade.byproduct", zhCn, zhTw,
                "Voltaic Surge Byproduct: %s/%s AE (+%s)",
                "天霆電弧副產物：%s/%s AE（+%s）",
                "天霆电弧副产物：%s/%s AE（+%s）");
        addTri("gui.sakuramemorial.planisphere.jade.byproduct", zhCn, zhTw,
                "Cosmic Reverie Byproduct: %s/%s (+%s)",
                "星河殘夢副產物：%s/%s（+%s）",
                "星河残梦副产物：%s/%s（+%s）");
        addTri("gui.sakuramemorial.pantheon.jade.byproduct", zhCn, zhTw,
                "Mortal Devotion Byproduct: %s/%s (+%s)",
                "眾生願力副產物：%s/%s（+%s）",
                "众生愿力副产物：%s/%s（+%s）");
        addTri("gui.sakuramemorial.pantheon.jade.addon_matrix", zhCn, zhTw,
                "Lightning Collapse Matrix: Active (8 HV → 1 EHV)",
                "閃電坍縮矩陣單元：已啟用（8 HV → 1 EHV）",
                "闪电坍缩矩阵单元：已启用（8 HV → 1 EHV）");
        addTri("gui.sakuramemorial.pantheon.jade.addon_mult", zhCn, zhTw,
                "Multiplication Unit: Active (Data Energistics 2×)",
                "倍增單元：已啟用（Data Energistics 2×）",
                "倍增单元：已启用（Data Energistics 2×）");
        addTri("gui.sakuramemorial.jei.annihilation.starbreaker_only_hint", zhCn, zhTw,
                "In-world Annihilation Plane block/fluid conversion is disabled on this server; use Sakura Starbreaker (ME Annihilation Plane + AE Output Card) instead.",
                "當前伺服器已停用破壞面板直接轉化方塊／流體，請改用繁櫻碎星儀（放入 ME 破壞面板＋AE 輸出卡）採集。",
                "当前服务器已停用破坏面板直接转化方块／流体，请改用繁樱碎星仪（放入 ME 破坏面板＋AE 输出卡）采集。");

        // ==================== Cosmilite Omni-Tool Lightning Mode ====================
        addTri("gui.sakuramemorial.cosmilite_omni_tool.lightning.off", zhCn, zhTw,
                "Lightning: OFF",
                "引雷：關閉",
                "引雷：关闭");
        addTri("gui.sakuramemorial.cosmilite_omni_tool.lightning.normal", zhCn, zhTw,
                "Lightning: Normal",
                "引雷：普通閃電",
                "引雷：普通闪电");
        addTri("gui.sakuramemorial.cosmilite_omni_tool.lightning.natural", zhCn, zhTw,
                "Lightning: Natural",
                "引雷：自然閃電",
                "引雷：自然闪电");
        addTri("tooltip.sakuramemorial.cosmilite_omni_tool.lightning_normal", zhCn, zhTw,
                "Lightning Rod: Normal Lightning (24,000 AE)",
                "避雷針引雷：普通閃電（24,000 AE）",
                "避雷针引雷：普通闪电（24,000 AE）");
        addTri("tooltip.sakuramemorial.cosmilite_omni_tool.lightning_natural", zhCn, zhTw,
                "Lightning Rod: Natural Lightning (240,000 AE)",
                "避雷針引雷：自然閃電（240,000 AE）",
                "避雷针引雷：自然闪电（240,000 AE）");
        addTri("message.sakuramemorial.cosmilite_omni_tool.no_energy_lightning", zhCn, zhTw,
                "Not enough AE energy to summon lightning (requires %s AE).",
                "AE 電量不足，無法召喚閃電（需要 %s AE）。",
                "AE 电量不足，无法召唤闪电（需要 %s AE）。");

        // ==================== Alice in Wonderland Dimension, Biomes, Entity & Dream Ritual ====================
        addTri("dimension.sakuramemorial.alice_in_wonderland", zhCn, zhTw,
                "Alice in Wonderland",
                "愛麗絲夢遊仙境",
                "爱丽丝梦游仙境");
        addTri("biome.sakuramemorial.wonderland_rabbit_meadow", zhCn, zhTw,
                "White Rabbit Meadow",
                "白兔洞花甸",
                "白兔洞花甸");
        addTri("biome.sakuramemorial.tulgey_mushroom_wood", zhCn, zhTw,
                "Tulgey Mushroom Wood",
                "迷霧巨蕈林",
                "迷雾巨蕈林");
        addTri("biome.sakuramemorial.mad_tea_party_grove", zhCn, zhTw,
                "Mad Tea-Party Grove",
                "瘋茶會林苑",
                "疯茶会林苑");
        addTri("biome.sakuramemorial.queen_rose_labyrinth", zhCn, zhTw,
                "Queen's Rose Garden",
                "紅心玫瑰迷園",
                "红心玫瑰迷园");
        addTri("biome.sakuramemorial.chessboard_fields", zhCn, zhTw,
                "Looking-Glass Chessboard Fields",
                "鏡面棋盤原野",
                "镜面棋盘原野");

        addTri("entity.sakuramemorial.white_rabbit", zhCn, zhTw,
                "White Rabbit",
                "仙境白兔",
                "仙境白兔");
        addTri("item.sakuramemorial.white_rabbit_egg", zhCn, zhTw,
                "White Rabbit Egg",
                "仙境白兔蛋",
                "仙境白兔蛋");
        addTri("tooltip.sakuramemorial.white_rabbit_egg", zhCn, zhTw,
                "Summons the White Rabbit. Flees from players outside a formed Sakura Wonderland; stands politely inside.",
                "召喚愛麗絲夢遊仙境的白兔。在已成型的繁櫻幻夢仙境外會慌張逃跑，進入仙境內則會乖乖站好。",
                "召唤爱丽丝梦游仙境的白兔。在已成型的繁樱幻梦仙境外会慌张逃跑，进入仙境内则会乖乖站好。");
        addTri("item.sakuramemorial.looking_glass_crystal", zhCn, zhTw,
                "Looking-Glass Crystal",
                "鏡花水晶",
                "镜花水晶");

        addTri("message.sakuramemorial.wonderland.dream_need_memorial_tier", zhCn, zhTw,
                "The Sakura Wonderland must have Speed, Parallel, and Thread units all physically at Memorial tier or above to enter the dream.",
                "繁櫻幻夢仙境的速度、並行與線程單元必須全數達到實體「幻憶階」以上，才能入夢前往愛麗絲夢遊仙境。",
                "繁樱幻梦仙境的速度、并行与线程单元必须全数达到实体「幻忆阶」以上，才能入梦前往爱丽丝梦游仙境。");
        addTri("message.sakuramemorial.wonderland.dream_starting", zhCn, zhTw,
                "Drifting into Alice in Wonderland...",
                "正在隨著白兔沉入愛麗絲夢遊仙境……",
                "正在随着白兔沉入爱丽丝梦游仙境……");
        addTri("message.sakuramemorial.wonderland.dream_entered", zhCn, zhTw,
                "Welcome to Alice in Wonderland! Right-click the Looking-Glass Return Mirror or a Pink Bed to wake up.",
                "歡迎來到愛麗絲夢遊仙境！右鍵幻夢歸途鏡或粉紅色床即可醒來返回。",
                "欢迎来到爱丽丝梦游仙境！右键幻梦归途镜或粉红色床即可醒来返回。");
        addTri("message.sakuramemorial.wonderland.dream_woke", zhCn, zhTw,
                "You woke up from the dream.",
                "你從仙境夢中醒來了。",
                "你从仙境梦中醒来了。");
        addTri("message.sakuramemorial.wonderland.dimension_missing", zhCn, zhTw,
                "Alice in Wonderland dimension is not loaded.",
                "未能找到愛麗絲夢遊仙境維度。",
                "未能找到爱丽丝梦游仙境维度。");

        // ==================== Alice in Wonderland Block Translations ====================
        addTri("block.sakuramemorial.wonderland_grass_block", zhCn, zhTw, "Wonderland Grass Block", "仙境草方塊", "仙境草方块");
        addTri("block.sakuramemorial.wonderland_soil", zhCn, zhTw, "Wonderland Soil", "仙境壤土", "仙境壤土");
        addTri("block.sakuramemorial.wonderland_stone", zhCn, zhTw, "Wonderland Stone", "仙境奇岩", "仙境奇岩");
        addTri("block.sakuramemorial.wonderland_cobblestone", zhCn, zhTw, "Wonderland Cobblestone", "仙境圓石", "仙境圆石");
        addTri("block.sakuramemorial.wonderland_stone_bricks", zhCn, zhTw, "Wonderland Stone Bricks", "仙境石磚", "仙境石砖");
        addTri("block.sakuramemorial.wonderland_stone_brick_stairs", zhCn, zhTw, "Wonderland Stone Brick Stairs", "仙境石磚階梯", "仙境石砖楼梯");
        addTri("block.sakuramemorial.wonderland_stone_brick_slab", zhCn, zhTw, "Wonderland Stone Brick Slab", "仙境石磚半磚", "仙境石砖台阶");
        addTri("block.sakuramemorial.wonderland_stone_brick_wall", zhCn, zhTw, "Wonderland Stone Brick Wall", "仙境石磚牆", "仙境石砖墙");
        addTri("block.sakuramemorial.looking_glass_ore", zhCn, zhTw, "Looking-Glass Ore", "鏡花晶礦", "镜花晶矿");
        addTri("block.sakuramemorial.looking_glass_crystal_block", zhCn, zhTw, "Block of Looking-Glass Crystal", "鏡花水晶塊", "镜花水晶块");

        addTri("block.sakuramemorial.tumtum_log", zhCn, zhTw, "Tumtum Log", "奇想木原木", "奇想木原木");
        addTri("block.sakuramemorial.stripped_tumtum_log", zhCn, zhTw, "Stripped Tumtum Log", "去皮奇想木原木", "去皮奇想木原木");
        addTri("block.sakuramemorial.tumtum_wood", zhCn, zhTw, "Tumtum Wood", "奇想木", "奇想木");
        addTri("block.sakuramemorial.stripped_tumtum_wood", zhCn, zhTw, "Stripped Tumtum Wood", "去皮奇想木", "去皮奇想木");
        addTri("block.sakuramemorial.tumtum_planks", zhCn, zhTw, "Tumtum Planks", "奇想木材", "奇想木板");
        addTri("block.sakuramemorial.tumtum_stairs", zhCn, zhTw, "Tumtum Stairs", "奇想木階梯", "奇想木楼梯");
        addTri("block.sakuramemorial.tumtum_slab", zhCn, zhTw, "Tumtum Slab", "奇想木半磚", "奇想木台阶");
        addTri("block.sakuramemorial.tumtum_fence", zhCn, zhTw, "Tumtum Fence", "奇想木柵欄", "奇想木栅栏");
        addTri("block.sakuramemorial.tumtum_fence_gate", zhCn, zhTw, "Tumtum Fence Gate", "奇想木柵欄門", "奇想木栅栏门");
        addTri("block.sakuramemorial.tumtum_door", zhCn, zhTw, "Tumtum Door", "奇想木門", "奇想木门");
        addTri("block.sakuramemorial.tumtum_trapdoor", zhCn, zhTw, "Tumtum Trapdoor", "奇想木地板門", "奇想木活板门");
        addTri("block.sakuramemorial.tumtum_leaves", zhCn, zhTw, "Tumtum Leaves", "奇想木樹葉", "奇想木树叶");
        addTri("block.sakuramemorial.tea_blossom_leaves", zhCn, zhTw, "Tea-Blossom Leaves", "茶香花葉", "茶香花叶");
        addTri("block.sakuramemorial.tumtum_sapling", zhCn, zhTw, "Tumtum Sapling", "奇想木樹苗", "奇想木树苗");
        addTri("block.sakuramemorial.tea_blossom_sapling", zhCn, zhTw, "Tea-Blossom Sapling", "茶香樹苗", "茶香树苗");

        addTri("block.sakuramemorial.wonderland_blue_mushroom_block", zhCn, zhTw, "Wonderland Blue Mushroom Block", "仙境藍蕈方塊", "仙境蓝蕈方块");
        addTri("block.sakuramemorial.wonderland_pink_mushroom_block", zhCn, zhTw, "Wonderland Pink Mushroom Block", "仙境粉蕈方塊", "仙境粉蕈方块");
        addTri("block.sakuramemorial.wonderland_mushroom_stem", zhCn, zhTw, "Wonderland Mushroom Stem", "仙境蕈柄", "仙境蕈柄");
        addTri("block.sakuramemorial.wonderland_spore_lantern", zhCn, zhTw, "Wonderland Spore Lantern", "仙境螢孢燈", "仙境莹孢灯");
        addTri("block.sakuramemorial.wonderland_blue_mushroom", zhCn, zhTw, "Wonderland Blue Mushroom", "仙境藍蘑菇", "仙境蓝蘑菇");
        addTri("block.sakuramemorial.wonderland_pink_mushroom", zhCn, zhTw, "Wonderland Pink Mushroom", "仙境粉蘑菇", "仙境粉蘑菇");
        addTri("block.sakuramemorial.royal_hedge", zhCn, zhTw, "Royal Hedge", "皇室修剪樹籬", "皇室修剪树篱");
        addTri("block.sakuramemorial.wonderland_white_rose", zhCn, zhTw, "Wonderland White Rose", "仙境白玫瑰", "仙境白玫瑰");
        addTri("block.sakuramemorial.wonderland_painted_rose", zhCn, zhTw, "Half-Painted Rose", "染紅一半的白玫瑰", "染红一半的白玫瑰");
        addTri("block.sakuramemorial.wonderland_red_rose", zhCn, zhTw, "Queen's Red Rose", "仙境紅心玫瑰", "仙境红心玫瑰");

        addTri("block.sakuramemorial.ivory_chess_tile", zhCn, zhTw, "Ivory Chess Tile", "象牙棋盤磚", "象牙棋盘砖");
        addTri("block.sakuramemorial.ivory_chess_stairs", zhCn, zhTw, "Ivory Chess Stairs", "象牙棋盤階梯", "象牙棋盘楼梯");
        addTri("block.sakuramemorial.ivory_chess_slab", zhCn, zhTw, "Ivory Chess Slab", "象牙棋盤半磚", "象牙棋盘台阶");
        addTri("block.sakuramemorial.ivory_chess_wall", zhCn, zhTw, "Ivory Chess Wall", "象牙棋盤牆", "象牙棋盘墙");
        addTri("block.sakuramemorial.ivory_chess_pillar", zhCn, zhTw, "Ivory Chess Pillar", "象牙棋盤柱", "象牙棋盘柱");
        addTri("block.sakuramemorial.onyx_chess_tile", zhCn, zhTw, "Onyx Chess Tile", "黑曜棋盤磚", "黑曜棋盘砖");
        addTri("block.sakuramemorial.onyx_chess_stairs", zhCn, zhTw, "Onyx Chess Stairs", "黑曜棋盤階梯", "黑曜棋盘楼梯");
        addTri("block.sakuramemorial.onyx_chess_slab", zhCn, zhTw, "Onyx Chess Slab", "黑曜棋盤半磚", "黑曜棋盘台阶");
        addTri("block.sakuramemorial.onyx_chess_wall", zhCn, zhTw, "Onyx Chess Wall", "黑曜棋盤牆", "黑曜棋盘墙");
        addTri("block.sakuramemorial.onyx_chess_pillar", zhCn, zhTw, "Onyx Chess Pillar", "黑曜棋盤柱", "黑曜棋盘柱");

        addTri("block.sakuramemorial.card_suit_heart_block", zhCn, zhTw, "Heart Suit Emblem Block", "紅心紋章磚", "红心纹章砖");
        addTri("block.sakuramemorial.card_suit_spade_block", zhCn, zhTw, "Spade Suit Emblem Block", "黑桃紋章磚", "黑桃纹章砖");
        addTri("block.sakuramemorial.card_suit_diamond_block", zhCn, zhTw, "Diamond Suit Emblem Block", "方塊紋章磚", "方块纹章砖");
        addTri("block.sakuramemorial.card_suit_club_block", zhCn, zhTw, "Club Suit Emblem Block", "梅花紋章磚", "梅花纹章砖");
        addTri("block.sakuramemorial.heart_palace_lamp", zhCn, zhTw, "Heart Palace Lamp", "紅心宮廷燈", "红心宫廷灯");
        addTri("block.sakuramemorial.looking_glass_block", zhCn, zhTw, "Looking-Glass Block", "幻鏡琉璃", "幻镜琉璃");
        addTri("block.sakuramemorial.looking_glass_anchor", zhCn, zhTw, "Looking-Glass Return Mirror", "幻夢歸途鏡", "幻梦归途镜");

        // ==================== Alice in Wonderland Phase 2: Mobs, Consumables & Messages ====================
        addTri("entity.sakuramemorial.card_soldier", zhCn, zhTw, "Card Soldier", "撲克牌士兵", "扑克牌士兵");
        addTri("entity.sakuramemorial.cheshire_cat", zhCn, zhTw, "Cheshire Cat", "柴郡貓", "柴郡猫");
        addTri("entity.sakuramemorial.mad_hatter", zhCn, zhTw, "Mad Hatter", "瘋帽匠", "疯帽匠");
        addTri("entity.sakuramemorial.march_hare", zhCn, zhTw, "March Hare", "三月兔", "三月兔");
        addTri("entity.sakuramemorial.blue_caterpillar", zhCn, zhTw, "Blue Caterpillar", "智蟲", "智虫");

        addTri("item.sakuramemorial.wonderland_tea", zhCn, zhTw, "Six-O'Clock Wonderland Tea", "永恆六點鐘紅茶", "永恒六点钟红茶");
        addTri("tooltip.sakuramemorial.wonderland_tea", zhCn, zhTw,
                "Clears poison, wither, slowness, and weakness; grants Regeneration II & Absorption II.",
                "清除中毒、凋零、緩速與虛弱效果，並賦予回復 II 與傷害吸收 II。",
                "清除中毒、凋零、缓慢与虚弱效果，并赋予生命恢复 II 与伤害吸收 II。");
        addTri("item.sakuramemorial.eat_me_cake", zhCn, zhTw, "\"Eat Me\" Wonder-Cake", "「吃我」奇想變大蛋糕", "「吃我」奇想变大蛋糕");
        addTri("tooltip.sakuramemorial.eat_me_cake", zhCn, zhTw,
                "Grows you to 1.65x height with extra reach, step height, and Strength (or reverses shrinking).",
                "使身形放大至 1.65 倍，提升觸及距離、跨步高度與力量（縮小時則恢復原狀）。",
                "使身形放大至 1.65 倍，提升触及距离、跨步高度与力量（缩小时则恢复原状）。");
        addTri("item.sakuramemorial.drink_me_bottle", zhCn, zhTw, "\"Drink Me\" Shrinking Draught", "「喝我」縮身幻飲", "「喝我」缩身幻饮");
        addTri("tooltip.sakuramemorial.drink_me_bottle", zhCn, zhTw,
                "Shrinks you to 0.5x height with Speed II and Jump Boost II (or reverses growth).",
                "使身形縮小至 0.5 倍，並賦予速度 II 與跳躍提升 II（放大時則恢復原狀）。",
                "使身形缩小至 0.5 倍，并赋予速度 II 与跳跃提升 II（放大时则恢复原状）。");

        addTri("item.sakuramemorial.card_soldier_spawn_egg", zhCn, zhTw, "Card Soldier Spawn Egg", "撲克牌士兵生怪蛋", "扑克牌士兵刷怪蛋");
        addTri("tooltip.sakuramemorial.card_soldier_spawn_egg", zhCn, zhTw,
                "Summons a Playing-Card Soldier. Spade and Club gardeners paint white roses red.",
                "召喚撲克牌士兵。黑桃與梅花士兵會把白玫瑰漆成紅玫瑰。",
                "召唤扑克牌士兵。黑桃与梅花士兵会把白玫瑰漆成红玫瑰。");
        addTri("item.sakuramemorial.cheshire_cat_spawn_egg", zhCn, zhTw, "Cheshire Cat Spawn Egg", "柴郡貓生怪蛋", "柴郡猫刷怪蛋");
        addTri("tooltip.sakuramemorial.cheshire_cat_spawn_egg", zhCn, zhTw,
                "Summons the vanishing Cheshire Cat. Offer fish or Wonderland Tea for a blessing.",
                "召喚會隱身露出微笑的柴郡貓。贈予魚或紅茶可獲得奇想祝福。",
                "召唤会隐身露出微笑的柴郡猫。赠予鱼或红茶可获得奇想祝福。");
        addTri("item.sakuramemorial.mad_hatter_spawn_egg", zhCn, zhTw, "Mad Hatter Spawn Egg", "瘋帽匠生怪蛋", "疯帽匠刷怪蛋");
        addTri("tooltip.sakuramemorial.mad_hatter_spawn_egg", zhCn, zhTw,
                "Summons the Mad Hatter. Trade a Looking-Glass Crystal for Unbirthday tea & treats.",
                "召喚瘋帽匠。交付鏡花水晶即可換取非生日茶點。",
                "召唤疯帽匠。交付镜花水晶即可换取非生日茶点。");
        addTri("item.sakuramemorial.march_hare_spawn_egg", zhCn, zhTw, "March Hare Spawn Egg", "三月兔生怪蛋", "三月兔刷怪蛋");
        addTri("tooltip.sakuramemorial.march_hare_spawn_egg", zhCn, zhTw,
                "Summons the lively March Hare. Offer a Golden Carrot or Dandelion for gifts.",
                "召喚活潑的三月兔。贈予金胡蘿蔔或蒲公英可換取茶香樹苗與玫瑰。",
                "召唤活泼的三月兔。赠予金胡萝卜或蒲公英可换取茶香树苗与玫瑰。");
        addTri("item.sakuramemorial.blue_caterpillar_spawn_egg", zhCn, zhTw, "Blue Caterpillar Spawn Egg", "智蟲生怪蛋", "智虫刷怪蛋");
        addTri("tooltip.sakuramemorial.blue_caterpillar_spawn_egg", zhCn, zhTw,
                "Summons the Blue Caterpillar. Give a Blue or Pink Mushroom for \"Drink Me\" or \"Eat Me\".",
                "召喚智蟲。給予藍蘑菇或粉蘑菇即可換取「喝我」或「吃我」魔藥茶點。",
                "召唤智虫。给予蓝蘑菇或粉蘑菇即可换取「喝我」或「吃我」魔药茶点。");

        // Bed explosion protection & ritual hints
        addTri("message.sakuramemorial.wonderland.dream_need_pink_bed", zhCn, zhTw,
                "Bed explosion prevented! Use a Pink Bed near the core to enter Alice in Wonderland.",
                "已攔截床鋪爆炸！請在核心周圍改用「粉紅色床」來進行入夢儀式。",
                "已拦截床铺爆炸！请在核心周围改用「粉红色床」来进行入梦仪式。");
        addTri("message.sakuramemorial.wonderland.dream_too_far_from_core", zhCn, zhTw,
                "Bed explosion prevented! Place the Pink Bed within 10 blocks of the Wonderland Core.",
                "已攔截床鋪爆炸！請將粉紅色床擺放在距離仙境核心 10 格內。",
                "已拦截床铺爆炸！请将粉红色床摆放在距离仙境核心 10 格内。");
        addTri("message.sakuramemorial.wonderland.dream_need_white_rabbit", zhCn, zhTw,
                "Bed explosion prevented! Summon a White Rabbit nearby before entering the dream.",
                "已攔截床鋪爆炸！入夢前請先在核心附近召喚「仙境白兔」。",
                "已拦截床铺爆炸！入梦前请先在核心附近召唤「仙境白兔」。");

        // Size magic & Wonderland mob interactions
        addTri("message.sakuramemorial.wonderland.size_grown", zhCn, zhTw,
                "You ate the Wonder-Cake and grew taller!",
                "你吃下了奇想蛋糕，身體瞬間長高了！",
                "你吃下了奇想蛋糕，身体瞬间长高了！");
        addTri("message.sakuramemorial.wonderland.size_shrunk", zhCn, zhTw,
                "You drank the draught and shrank to half size!",
                "你喝下了縮身幻飲，身體縮小成原本的一半了！",
                "你喝下了缩身幻饮，身体缩小成原本的一半了！");
        addTri("message.sakuramemorial.wonderland.size_restored", zhCn, zhTw,
                "Your size returned to normal.",
                "你的體型已恢復正常。",
                "你的体型已恢复正常。");
        addTri("message.sakuramemorial.wonderland.card_soldier_rose_anger", zhCn, zhTw,
                "\"Off with their head! Who dares pluck the Queen's red roses?!\"",
                "「砍掉腦袋！誰敢摘下皇后的紅心玫瑰？！」",
                "「砍掉脑袋！谁敢摘下皇后的红心玫瑰？！」");
        addTri("message.sakuramemorial.wonderland.cheshire_quote_1", zhCn, zhTw,
                "\"We're all mad here. Enjoy the view from the dark~\"",
                "「我們這兒個個都是瘋子呀～收下這份夜色祝福吧。」",
                "「我们这儿个个都是疯子呀～收下这份夜色祝福吧。」");
        addTri("message.sakuramemorial.wonderland.cheshire_quote_2", zhCn, zhTw,
                "\"If you don't know where you're going, any road will take you there!\"",
                "「如果你不知道要去哪裡，那麼每一條路都能帶你去！」",
                "「如果你不知道要去哪里，那么每一条路都能带你去！」");
        addTri("message.sakuramemorial.wonderland.cheshire_quote_3", zhCn, zhTw,
                "\"Most everyone's mad here—and here's a grin to prove it.\"",
                "「這裡幾乎人人都有點瘋……就讓這個微笑伴你前行吧。」",
                "「这里几乎人人都有点疯……就让这个微笑伴你前行吧。」");
        addTri("message.sakuramemorial.wonderland.hatter_gift", zhCn, zhTw,
                "\"A very merry unbirthday to you!\" Received %s.",
                "「祝你非生日快樂！」獲得了 %s。",
                "「祝你非生日快乐！」获得了 %s。");
        addTri("message.sakuramemorial.wonderland.hatter_hint", zhCn, zhTw,
                "\"It's always 6 o'clock! Bring me a Looking-Glass Crystal for tea & treats!\"",
                "「現在永遠都是六點鐘！帶一顆鏡花水晶來，我請你喝茶吃點心！」",
                "「现在永远都是六点钟！带一颗镜花水晶来，我请你喝茶吃点心！」");
        addTri("message.sakuramemorial.wonderland.caterpillar_shorter", zhCn, zhTw,
                "\"One side will make you grow shorter...\" Received \"Drink Me\" Draught.",
                "「藍色的那一側會讓你變矮……」獲得了「喝我」縮身幻飲。",
                "「蓝色的那一侧会让你变矮……」获得了「喝我」缩身幻饮。");
        addTri("message.sakuramemorial.wonderland.caterpillar_taller", zhCn, zhTw,
                "\"...and the other side will make you grow taller.\" Received \"Eat Me\" Cake.",
                "「……而粉色的那一側會讓你長高。」獲得了「吃我」奇想變大蛋糕。",
                "「……而粉色的那一侧会让你长高。」获得了「吃我」奇想变大蛋糕。");
        addTri("message.sakuramemorial.wonderland.caterpillar_hint", zhCn, zhTw,
                "\"Who... are... YOU? Bring a Blue or Pink Wonderland Mushroom.\"",
                "「你……是……誰？帶一朵仙境藍蘑菇或粉蘑菇來吧。」",
                "「你……是……谁？带一朵仙境蓝蘑菇或粉蘑菇来吧。」");

        // Phase 3: Queen of Hearts Boss, Castle Prohibition & Trial Altar
        addTri("entity.sakuramemorial.queen_of_hearts", zhCn, zhTw,
                "Queen of Hearts",
                "紅心皇后",
                "红心皇后");
        addTri("entity.sakuramemorial.queen_card_projectile", zhCn, zhTw,
                "Razor Playing Card",
                "皇室飛牌",
                "皇室飞牌");
        addTri("bossbar.sakuramemorial.queen_of_hearts", zhCn, zhTw,
                "Queen of Hearts",
                "紅心皇后",
                "红心皇后");
        addTri("death.attack.sakuramemorial.royal_execution", zhCn, zhTw,
                "%1$s lost their head to the Queen of Hearts' Royal Guillotine",
                "%1$s 在紅心皇后的皇室斷頭台下被處決了",
                "%1$s 在红心皇后的皇室断头台下被处决了");
        addTri("death.attack.sakuramemorial.royal_execution.player", zhCn, zhTw,
                "%1$s lost their head to %2$s's Royal Guillotine",
                "%1$s 在 %2$s 的皇室斷頭台下被處決了",
                "%1$s 在 %2$s 的皇室断头台下被处决了");

        addTri("block.sakuramemorial.queen_trial_altar", zhCn, zhTw,
                "Queen's Heart Trial Altar",
                "紅心審判祭壇",
                "红心审判祭坛");
        addTri("container.sakuramemorial.queen_victory_chest", zhCn, zhTw,
                "Queen of Hearts' Royal Spoils",
                "紅心皇后的皇室戰利品",
                "红心皇后的皇室战利品");
        addTri("block.sakuramemorial.queen_of_hearts_trophy", zhCn, zhTw,
                "Queen of Hearts Crown Trophy",
                "紅心皇后王冠獎盃",
                "红心皇后王冠奖杯");
        addTri("item.sakuramemorial.queen_summon_seal", zhCn, zhTw,
                "Queen of Hearts Summon Seal",
                "紅心皇后召喚令",
                "红心皇后召唤令");
        addTri("item.sakuramemorial.heart_sovereign_core", zhCn, zhTw,
                "Heart Sovereign Core",
                "紅心皇權核心",
                "红心皇权核心");
        addTri("item.sakuramemorial.queen_of_hearts_spawn_egg", zhCn, zhTw,
                "Queen of Hearts Spawn Egg",
                "紅心皇后生怪蛋",
                "红心皇后刷怪蛋");

        addTri("tooltip.sakuramemorial.queen_summon_seal", zhCn, zhTw,
                "Right-click the Queen's Heart Trial Altar twice to repair the castle and challenge the Queen of Hearts.",
                "對紅心審判祭壇右鍵兩次以修補城堡並召喚紅心皇后。",
                "对红心审判祭坛右键两次以修补城堡并召唤红心皇后。");
        addTri("tooltip.sakuramemorial.heart_sovereign_core", zhCn, zhTw,
                "Proof of conquering the Queen of Hearts. Required (×1) to forge the Genesis Codex.",
                "戰勝紅心皇后的皇權證明。合成「創世原典」必需材料（×1）。",
                "战胜红心皇后的皇权证明。合成「创世原典」必需材料（×1）。");
        addTri("tooltip.sakuramemorial.queen_of_hearts_spawn_egg", zhCn, zhTw,
                "Summons the Queen of Hearts (2,500 HP Royal Boss).",
                "召喚紅心皇后（2,500 血量皇室首領）。",
                "召唤红心皇后（2,500 血量皇室首领）。");

        addTri("message.sakuramemorial.wonderland.altar_need_seal", zhCn, zhTw,
                "Hold a Queen of Hearts Summon Seal to start the trial.",
                "請手持「紅心皇后召喚令」右鍵祭壇以開啟審判。",
                "请手持「红心皇后召唤令」右键祭坛以开启审判。");
        addTri("message.sakuramemorial.wonderland.altar_no_creative", zhCn, zhTw,
                "The Royal Trial can only be started in Survival mode.",
                "皇室審判僅限生存模式玩家開啟。",
                "皇室审判仅限生存模式玩家开启。");
        addTri("message.sakuramemorial.wonderland.altar_no_castle", zhCn, zhTw,
                "This altar is not bound to a Queen of Hearts Castle.",
                "此祭壇未綁定至任何紅心皇后城堡。",
                "此祭坛未绑定至任何红心皇后城堡。");
        addTri("message.sakuramemorial.wonderland.altar_already_active", zhCn, zhTw,
                "The Queen of Hearts is already presiding over this castle!",
                "紅心皇后已在這座城堡內坐鎮！",
                "红心皇后已在这座城堡内坐镇！");
        addTri("message.sakuramemorial.wonderland.altar_confirm_warn", zhCn, zhTw,
                "Warning: Re-summoning the Queen of Hearts will REPAIR the entire castle (emptied chests remain empty) and lock the arena. Right-click again within 10 seconds to confirm!",
                "警告：重新召喚紅心皇后將會修補整座城堡結構（已開啟過的寶箱不會重新補貨）並鎖定戰場。請在 10 秒內再次右鍵確認！",
                "警告：重新召唤红心皇后将会修补整座城堡结构（已开启过的宝箱不会重新补货）并锁定战场。请在 10 秒内再次右键确认！");
        addTri("message.sakuramemorial.wonderland.altar_confirm_short", zhCn, zhTw,
                "Right-click again within 10s to repair castle & summon the Queen!",
                "10 秒內再次右鍵以確認修補城堡並召喚紅心皇后！",
                "10 秒内再次右键以确认修补城堡并召唤红心皇后！");
        addTri("message.sakuramemorial.wonderland.queen_summoned", zhCn, zhTw,
                "\"WHO HAS BEEN PAINTING MY ROSES?! OFF WITH THEIR HEADS!\" The Queen of Hearts descends!",
                "「是誰把我的玫瑰漆成這樣的？！通通砍掉腦袋！」紅心皇后降臨！",
                "「是谁把我的玫瑰漆成这样的？！通通砍掉脑袋！」红心皇后降临！");
        addTri("message.sakuramemorial.wonderland.queen_interact_to_start", zhCn, zhTw,
                "Right-click the Queen of Hearts to begin the Royal Trial!",
                "右鍵紅心皇后以開啟皇室審判試煉！",
                "右键红心皇后以开启皇室审判试炼！");
        addTri("message.sakuramemorial.wonderland.queen_battle_start", zhCn, zhTw,
                "\"Court is in session! Take your place, challenger!\" The Royal Trial begins!",
                "「開庭了！站好你的位置，挑戰者！」皇室審判正式開始！",
                "「开庭了！站好你的位置，挑战者！」皇室审判正式开始！");
        addTri("message.sakuramemorial.wonderland.queen_phase2_banter", zhCn, zhTw,
                "\"Sentence first—verdict afterwards! Cards, seize the challenger!\"",
                "「先宣判——後審理！撲克牌衛隊，給我拿下挑戰者！」",
                "「先宣判——后审理！扑克牌卫队，给我拿下挑战者！」");
        addTri("message.sakuramemorial.wonderland.queen_phase3_banter", zhCn, zhTw,
                "\"Enough of this nonsense! Off with their heads! ALL of their heads!\"",
                "「胡鬧夠了！砍掉腦袋！把他們的腦袋通通砍掉！」",
                "「胡闹够了！砍掉脑袋！把他们的脑袋通通砍掉！」");
        addTri("message.sakuramemorial.wonderland.queen_defeat_banter", zhCn, zhTw,
                "\"Why, you're nothing but a pack of cards...\" The crimson court falls silent.",
                "「哼，你們不過是一副紙牌罷了……」猩紅法庭歸於寂靜。",
                "「哼，你们不过是一副纸牌罢了……」猩红法庭归于寂静。");
        addTri("message.sakuramemorial.wonderland.queen_p3_shield", zhCn, zhTw,
                "Four Royal Suit Captains rush to shield the Queen (75% damage reduction)! Defeat them all!",
                "四花色親衛隊長護駕！紅心皇后獲得 75% 減傷護盾，請先擊敗四名隊長！",
                "四花色亲卫队长护驾！红心皇后获得 75% 减伤护盾，请先击败四名队长！");
        addTri("message.sakuramemorial.wonderland.queen_shield_broken", zhCn, zhTw,
                "All Royal Suit Captains have fallen! The Queen's shield is shattered!",
                "四名親衛隊長已全數擊破，紅心皇后的護盾碎裂了！",
                "四名亲卫队长已全数击破，红心皇后的护盾碎裂了！");
        addTri("message.sakuramemorial.wonderland.queen_defeated", zhCn, zhTw,
                "The Queen of Hearts has been defeated! The Castle prohibition is lifted!",
                "紅心皇后已被擊敗！城堡禁制正式解除！",
                "红心皇后已被击败！城堡禁制正式解除！");
        addTri("message.sakuramemorial.wonderland.queen_cheated", zhCn, zhTw,
                "The Queen of Hearts vanished under irregular force... No loot dropped, and the prohibition remains.",
                "紅心皇后因異常手段消散……不會掉落任何戰利品，且城堡禁制依然存在。",
                "红心皇后因异常手段消散……不会掉落任何战利品，且城堡禁制依然存在。");
        addTri("message.sakuramemorial.wonderland.queen_anti_phase", zhCn, zhTw,
                "Phase movement is suppressed inside the Queen's Court!",
                "皇室法庭禁止穿牆！你的相位移動已被封鎖 3 秒！",
                "皇室法庭禁止穿墙！你的相位移动已被封锁 3 秒！");
        addTri("message.sakuramemorial.wonderland.guillotine_warn", zhCn, zhTw,
                "Keep moving! The Royal Guillotine locks onto your neck!",
                "快移動！皇室斷頭台正在鎖定靜止不動的你！",
                "快移动！皇室断头台正在锁定静止不动的你！");
        addTri("message.sakuramemorial.wonderland.guillotine_execute", zhCn, zhTw,
                "\"OFF WITH YOUR HEAD!\"",
                "「砍掉腦袋！」",
                "「砍掉脑袋！」");
        addTri("message.sakuramemorial.wonderland.boss_no_creative", zhCn, zhTw,
                "The Queen of Hearts refuses to acknowledge Creative or Spectator strikes.",
                "紅心皇后拒絕承認來自創造或旁觀模式的攻擊。",
                "红心皇后拒绝承认来自创造或旁观模式的攻击。");

        addTri("message.sakuramemorial.wonderland.castle_kick", zhCn, zhTw,
                "Ejected from Queen's Castle! Forbidden item detected: %s (Only Minecraft, AE2 & Sakura Memorial allowed).",
                "已被驅逐出紅心皇后城堡！偵測到違禁物品：%s（僅允許原版、AE2 與繁櫻幻憶物品）。",
                "已被驱逐出红心皇后城堡！检测到违禁物品：%s（仅允许原版、AE2 与繁樱幻忆物品）。");
        addTri("message.sakuramemorial.wonderland.castle_kick_ae2lt", zhCn, zhTw,
                "Ejected from Queen's Castle! Please disable/remove AE2 Lightning Tech gear: %s.",
                "已被驅逐出紅心皇后城堡！請先在城外關閉相位鎖並脫下：%s。",
                "已被驱逐出红心皇后城堡！请先在城外关闭相位锁并脱下：%s。");
        addTri("message.sakuramemorial.wonderland.castle_locked", zhCn, zhTw,
                "A Royal Trial is already underway inside this castle!",
                "這座城堡內正在進行皇室審判，非參戰者禁止入內！",
                "这座城堡内正在进行皇室审判，非参战者禁止入内！");
        addTri("message.sakuramemorial.wonderland.castle_no_escape", zhCn, zhTw,
                "You cannot flee while the Queen of Hearts' trial is active!",
                "皇室審判進行中，不允許逃離城堡！",
                "皇室审判进行中，不允许逃离城堡！");
        addTri("message.sakuramemorial.wonderland.castle_no_modify", zhCn, zhTw,
                "The Castle's royal ward prevents breaking blocks until the Queen is defeated.",
                "在擊敗紅心皇后前，城堡禁制禁止破壞方塊。",
                "在击败红心皇后前，城堡禁制禁止破坏方块。");
        addTri("message.sakuramemorial.wonderland.castle_no_lightning", zhCn, zhTw,
                "Lightning summoning is forbidden within 5 chunks of an active Queen's Castle!",
                "紅心皇后城堡外圍 5 區塊內禁止召喚閃電！",
                "红心皇后城堡外围 5 区块内禁止召唤闪电！");
        addTri("message.sakuramemorial.wonderland.castle_no_me_extract", zhCn, zhTw,
                "Withdrawing items from ME terminals is sealed inside the Queen's Castle!",
                "城堡禁制期間禁止從 ME 終端取出任何物品！",
                "城堡禁制期间禁止从 ME 终端取出任何物品！");

        // Phase 4: Loading Screen, New Entities, Blocks, Items & All 12 Structure Names
        addTri("screen.sakuramemorial.wonderland.entering_title", zhCn, zhTw,
                "Falling Down the Rabbit Hole...",
                "正在墜入兔子洞……",
                "正在坠入兔子洞……");
        addTri("screen.sakuramemorial.wonderland.leaving_title", zhCn, zhTw,
                "Waking From the Looking-Glass Dream...",
                "正在從鏡中幻夢醒來……",
                "正在从镜中幻梦醒来……");
        addTri("screen.sakuramemorial.wonderland.quote_1", zhCn, zhTw,
                "\"Curiouser and curiouser!\"",
                "「真是越來越奇特了！」",
                "「真是越来越奇特了！」");
        addTri("screen.sakuramemorial.wonderland.quote_2", zhCn, zhTw,
                "\"We're all mad here.\"",
                "「我們這兒個個都是瘋子呀。」",
                "「我们这儿个个都是疯子呀。」");
        addTri("screen.sakuramemorial.wonderland.quote_3", zhCn, zhTw,
                "\"It's always tea-time at six o'clock!\"",
                "「現在永遠都是六點鐘的茶會時間！」",
                "「现在永远都是六点钟的茶会时间！」");
        addTri("screen.sakuramemorial.wonderland.quote_4", zhCn, zhTw,
                "\"Follow the White Rabbit & mind your head!\"",
                "「跟緊白兔先生，順便小心你的腦袋！」",
                "「跟紧白兔先生，顺便小心你的脑袋！」");

        addTri("entity.sakuramemorial.jabberwock", zhCn, zhTw, "Jabberwock", "炸脖龍", "炸脖龙");
        addTri("entity.sakuramemorial.chess_piece", zhCn, zhTw, "Living Chess Piece", "鏡中棋靈", "镜中棋灵");
        addTri("entity.sakuramemorial.tweedle_twin", zhCn, zhTw, "Tweedle Twin", "胖雙胞胎兄弟", "胖双胞胎兄弟");
        addTri("entity.sakuramemorial.humpty_dumpty", zhCn, zhTw, "Humpty Dumpty", "矮胖子", "矮胖子");
        addTri("entity.sakuramemorial.dormouse", zhCn, zhTw, "Dormouse", "茶會睡鼠", "茶会睡鼠");
        addTri("entity.sakuramemorial.croquet_hedgehog", zhCn, zhTw, "Croquet Hedgehog", "槌球刺蝟", "槌球刺猬");
        addTri("entity.sakuramemorial.dodo", zhCn, zhTw, "Dodo", "渡渡鳥", "渡渡鸟");

        addTri("block.sakuramemorial.chess_promotion_pedestal", zhCn, zhTw,
                "Chess Promotion Pedestal", "棋盤升變祭壇", "棋盘升变祭坛");

        addTri("item.sakuramemorial.jabberwock_scale", zhCn, zhTw, "Jabberwock Scale", "炸脖龍鱗片", "炸脖龙鳞片");
        addTri("item.sakuramemorial.jabberwock_eye", zhCn, zhTw, "Jabberwock Eye of Flame", "炸脖龍烈焰之眼", "炸脖龙烈焰之眼");
        addTri("item.sakuramemorial.vorpal_sword", zhCn, zhTw, "Vorpal Sword", "佛帕爾之劍", "佛帕尔之剑");
        addTri("item.sakuramemorial.white_queen_crown_charm", zhCn, zhTw, "White Queen's Crown Charm", "白皇后加冕護符", "白皇后加冕护符");
        addTri("item.sakuramemorial.flamingo_mallet", zhCn, zhTw, "Flamingo Croquet Mallet", "紅鶴球槌", "红鹤球槌");
        addTri("item.sakuramemorial.hedgehog_ball", zhCn, zhTw, "Curled Hedgehog Ball", "刺蝟球", "刺猬球");
        addTri("item.sakuramemorial.jabberwock_spawn_egg", zhCn, zhTw, "Jabberwock Spawn Egg", "炸脖龍生怪蛋", "炸脖龙刷怪蛋");
        addTri("item.sakuramemorial.chess_piece_spawn_egg", zhCn, zhTw, "Chess Piece Spawn Egg", "鏡中棋靈生怪蛋", "镜中棋灵刷怪蛋");
        addTri("item.sakuramemorial.tweedle_twin_spawn_egg", zhCn, zhTw, "Tweedle Twin Spawn Egg", "胖雙胞胎生怪蛋", "胖双胞胎刷怪蛋");
        addTri("item.sakuramemorial.humpty_dumpty_spawn_egg", zhCn, zhTw, "Humpty Dumpty Spawn Egg", "矮胖子生怪蛋", "矮胖子刷怪蛋");
        addTri("item.sakuramemorial.dormouse_spawn_egg", zhCn, zhTw, "Dormouse Spawn Egg", "睡鼠生怪蛋", "睡鼠刷怪蛋");
        addTri("item.sakuramemorial.dodo_spawn_egg", zhCn, zhTw, "Dodo Spawn Egg", "渡渡鳥生怪蛋", "渡渡鸟刷怪蛋");

        addTri("tooltip.sakuramemorial.vorpal_sword", zhCn, zhTw,
                "Deals 2.5× damage to the Jabberwock. Every 3rd strike deals Snicker-Snack bonus damage & drops skulls. Right-click to dash-slash!",
                "對炸脖龍造成 2.5 倍傷害；每第 3 擊觸發額外重擊並必掉頭顱。右鍵可突進斬擊！",
                "对炸脖龙造成 2.5 倍伤害；每第 3 击触发额外重击并必掉头颅。右键可突进斩击！");
        addTri("tooltip.sakuramemorial.white_queen_crown_charm", zhCn, zhTw,
                "Right-click (60s CD) to cleanse debuffs, heal 12 HP, and gain Absorption III + Speed II.",
                "右鍵（60 秒冷卻）淨化負面狀態、回復 12 生命，並獲得傷害吸收 III 與速度 II。",
                "右键（60 秒冷却）净化负面状态、回复 12 生命，并获得伤害吸收 III 与速度 II。");
        addTri("tooltip.sakuramemorial.flamingo_mallet", zhCn, zhTw,
                "Swing or right-click a Croquet Hedgehog to launch it harmlessly through golden wickets or enemies!",
                "揮動或右鍵槌球刺蝟即可將牠安全擊飛，穿過金拱門得分或撞擊敵人！",
                "挥动或右键槌球刺猬即可将它安全击飞，穿过金拱门得分或撞击敌人！");
        addTri("tooltip.sakuramemorial.hedgehog_ball", zhCn, zhTw,
                "Right-click a block to place a Croquet Hedgehog. Shift + empty-hand right-click to pick it back up!",
                "右鍵方塊放置槌球刺蝟；潛行空手右鍵即可抱回背包！",
                "右键方块放置槌球刺猬；潜行空手右键即可抱回背包！");
        addTri("tooltip.sakuramemorial.jabberwock_spawn_egg", zhCn, zhTw, "Summons the Jabberwock (320 HP).", "召喚炸脖龍（320 生命值）。", "召唤炸脖龙（320 生命值）。");

        addTri("message.sakuramemorial.wonderland.jabberwock_slain", zhCn, zhTw,
                "One, two! And through and through! The Jabberwock is slain!",
                "咔嚓一劍！炸脖龍已被你成功討伐！",
                "咔嚓一剑！炸脖龙已被你成功讨伐！");
        addTri("message.sakuramemorial.wonderland.tweedle_gift", zhCn, zhTw,
                "\"Contrariwise! Here's a treat for your riddle:\" Received %s.",
                "「正好相反！收下我們的謝禮吧：」獲得了 %s。",
                "「正好相反！收下我们的谢礼吧：」获得了 %s。");
        addTri("message.sakuramemorial.wonderland.tweedle_quote_dum", zhCn, zhTw,
                "\"If you think we're wax-works, you ought to pay!\"",
                "「如果你覺得我們是蠟像，那你可得付點門票錢！」",
                "「如果你觉得我们是蜡像，那你可得付点门票钱！」");
        addTri("message.sakuramemorial.wonderland.tweedle_quote_dee", zhCn, zhTw,
                "\"Nohow! Bring an Iron Nugget or Looking-Glass Crystal!\"",
                "「才不是呢！帶顆鐵粒或鏡花水晶來交換點心吧！」",
                "「才不是呢！带颗铁粒或镜花水晶来交换点心吧！」");
        addTri("message.sakuramemorial.wonderland.humpty_fall", zhCn, zhTw,
                "\"All the King's horses and all the King's men...\" Humpty tumbled off the wall!",
                "「國王的所有騎兵和士兵都……」矮胖子從高牆上摔下來啦！",
                "「国王的所有骑兵和士兵都……」矮胖子从高墙上摔下来啦！");
        addTri("message.sakuramemorial.wonderland.humpty_gift", zhCn, zhTw,
                "\"When I use a word, it means just what I choose it to mean!\" Received %s.",
                "「我說的詞我想讓它什麼意思就是什麼意思！」獲得了 %s。",
                "「我说的词我想让它什么意思就是什么意思！」获得了 %s。");
        addTri("message.sakuramemorial.wonderland.humpty_quote_1", zhCn, zhTw,
                "\"A very merry unbirthday! Don't shake my wall!\"",
                "「祝你非生日快樂！可別搖晃我的高牆！」",
                "「祝你非生日快乐！可别摇晃我的高墙！」");
        addTri("message.sakuramemorial.wonderland.humpty_quote_2", zhCn, zhTw,
                "\"Bring an Egg or Golden Carrot and I'll share a shiny crystal!\"",
                "「帶一顆雞蛋或金胡蘿蔔來，我就分你鏡花水晶！」",
                "「带一颗鸡蛋或金胡萝卜来，我就分你镜花水晶！」");
        addTri("message.sakuramemorial.wonderland.dormouse_wake", zhCn, zhTw,
                "\"Treacle... oh, thank you!\" The Dormouse grants Regeneration II & %s.",
                "「糖蜜……啊謝謝你！」睡鼠賦予了回復 II 並贈送 %s。",
                "「糖蜜……啊谢谢你！」睡鼠赋予了生命恢复 II 并赠送 %s。");
        addTri("message.sakuramemorial.wonderland.dormouse_sleep", zhCn, zhTw,
                "The Dormouse snores softly... Offer Sugar, Honey, or Tea to wake him!",
                "睡鼠正香甜地打呼嚕……拿糖、蜂蜜或紅茶試試叫醒牠吧！",
                "睡鼠正香甜地打呼噜……拿糖、蜂蜜或红茶试试叫醒它吧！");
        addTri("message.sakuramemorial.wonderland.croquet_goal", zhCn, zhTw,
                "Royal Croquet Goal! Speed II & Luck granted!",
                "皇家槌球進門得分！獲得速度 II 與幸運祝福！",
                "皇家槌球进门得分！获得速度 II 与幸运祝福！");
        addTri("message.sakuramemorial.wonderland.dodo_race_start", zhCn, zhTw,
                "\"The Caucus-Race has begun!\" Run around the Pool of Tears for 28 blocks!",
                "「核心圈賽跑開始！」繞著眼淚之池跑滿 28 格就能領獎！",
                "「核心圈赛跑开始！」绕着眼泪之池跑满 28 格就能领奖！");
        addTri("message.sakuramemorial.wonderland.dodo_race_win", zhCn, zhTw,
                "\"EVERYBODY has won, and all must have prizes!\" Received %s!",
                "「每個人都贏了，人人都該有獎品！」獲得了 %s！",
                "「每个人都赢了，人人都该有奖品！」获得了 %s！");
        addTri("message.sakuramemorial.wonderland.dodo_cooldown", zhCn, zhTw,
                "The Dodo is still handing out prizes—try again in a moment!",
                "渡渡鳥還在整理獎品，稍後再來賽跑吧！",
                "渡渡鸟还在整理奖品，稍后再来赛跑吧！");
        addTri("message.sakuramemorial.wonderland.promotion_defeat_guards", zhCn, zhTw,
                "Defeat all nearby Black Chess Guards before claiming your promotion!",
                "請先擊敗棋盤附近所有的黑色棋靈守衛！",
                "请先击败棋盘附近所有的黑色棋灵守卫！");
        addTri("message.sakuramemorial.wonderland.promotion_trial_start", zhCn, zhTw,
                "The 8th-Rank Promotion Trial begins! Defeat the Knight, Bishop & Rook!",
                "第八排升變試煉開始！擊敗騎士、主教與城堡棋靈！",
                "第八排升变试炼开始！击败骑士、主教与城堡棋灵！");
        addTri("message.sakuramemorial.wonderland.promotion_crowned", zhCn, zhTw,
                "Checkmate! You have been promoted to White Queen!",
                "將死！你已成功升變並獲得白皇后的加冕祝福！",
                "将死！你已成功升变并获得白皇后的加冕祝福！");

        // Localized names for all 12 structures (used by Explorer's Compass & /locate)
        addTri("structure.sakuramemorial.sakura_memorial_hall", zhCn, zhTw, "Sakura Memorial Hall", "繁櫻幻憶殿", "繁樱幻忆殿");
        addTri("structure.sakuramemorial.polar_observatory", zhCn, zhTw, "Polar Observatory", "極地觀測站", "极地观测站");
        addTri("structure.sakuramemorial.lost_astral_ship", zhCn, zhTw, "Lost Astral Ship", "失落星舟", "失落星舟");
        addTri("structure.sakuramemorial.tree_of_miracles", zhCn, zhTw, "Tree of Miracles", "奇蹟之樹", "奇迹之树");
        addTri("structure.sakuramemorial.white_rabbit_house", zhCn, zhTw, "White Rabbit's Cottage", "白兔先生的小屋", "白兔先生的小屋");
        addTri("structure.sakuramemorial.mad_tea_party_pavilion", zhCn, zhTw, "Mad Hatter's Tea-Party Pavilion", "瘋帽匠的永恆午茶亭", "疯帽匠的永恒午茶亭");
        addTri("structure.sakuramemorial.caterpillar_mushroom_sanctuary", zhCn, zhTw, "Caterpillar's Blue Mushroom Sanctuary", "智蟲的巨型藍蕈聖台", "智虫的巨型蓝蕈圣台");
        addTri("structure.sakuramemorial.queen_croquet_palace", zhCn, zhTw, "Queen of Hearts' Royal Castle", "紅心皇后皇家城堡", "红心皇后皇家城堡");
        addTri("structure.sakuramemorial.jabberwock_tumtum_lair", zhCn, zhTw, "Jabberwock's Tumtum Lair", "炸脖龍的奇想木巢穴", "炸脖龙的奇想木巢穴");
        addTri("structure.sakuramemorial.looking_glass_chess_board", zhCn, zhTw, "Looking-Glass Promotion Chessboard", "鏡中升變棋盤", "镜中升变棋盘");
        addTri("structure.sakuramemorial.humpty_high_wall", zhCn, zhTw, "Humpty Dumpty's High Wall", "矮胖子的高牆", "矮胖子的高墙");
        addTri("structure.sakuramemorial.pool_of_tears", zhCn, zhTw, "Pool of Tears", "眼淚之池", "眼泪之池");
        addTri("structure.sakuramemorial.lobster_quadrille_cove", zhCn, zhTw, "Lobster Quadrille Cove", "龍蝦方塊舞礁岸", "龙虾方块舞礁岸");

        // Phase 5: Keyhole Door, Pocket Watch, Music Disc, Beautiful Soup, Mock Turtle, Gryphon, White Queen & Red Queen
        addTri("block.sakuramemorial.wonderland_keyhole_door", zhCn, zhTw, "Wonderland Keyhole Door", "仙境鑰匙孔小門", "仙境钥匙孔小门");
        addTri("item.sakuramemorial.white_rabbit_pocket_watch", zhCn, zhTw, "White Rabbit's Pocket Watch", "白兔的金色懷錶", "白兔的金色怀表");
        addTri("item.sakuramemorial.wonderland_music_disc", zhCn, zhTw, "Music Disc", "音樂唱片", "音乐唱片");
        addTri("item.sakuramemorial.beautiful_soup", zhCn, zhTw, "Beautiful Soup", "絕妙濃湯", "绝妙浓汤");
        addTri("item.sakuramemorial.mock_turtle_spawn_egg", zhCn, zhTw, "Mock Turtle Spawn Egg", "假海龜生怪蛋", "假海龟刷怪蛋");
        addTri("item.sakuramemorial.gryphon_spawn_egg", zhCn, zhTw, "Gryphon Spawn Egg", "獅鷲獸生怪蛋", "狮鹫兽刷怪蛋");
        addTri("item.sakuramemorial.white_queen_spawn_egg", zhCn, zhTw, "White Queen Spawn Egg", "白皇后生怪蛋", "白皇后刷怪蛋");
        addTri("item.sakuramemorial.red_queen_spawn_egg", zhCn, zhTw, "Red Queen Spawn Egg", "紅皇后生怪蛋", "红皇后刷怪蛋");

        addTri("entity.sakuramemorial.mock_turtle", zhCn, zhTw, "Mock Turtle", "假海龜", "假海龟");
        addTri("entity.sakuramemorial.gryphon", zhCn, zhTw, "Gryphon", "獅鷲獸", "狮鹫兽");
        addTri("entity.sakuramemorial.white_queen", zhCn, zhTw, "White Queen", "白皇后", "白皇后");
        addTri("entity.sakuramemorial.red_queen", zhCn, zhTw, "Red Queen", "紅皇后", "红皇后");

        addTri("jukebox_song.sakuramemorial.golden_six_oclock_waltz", zhCn, zhTw,
                "Sakura Memorial — Golden Six-O'Clock Waltz",
                "繁櫻幻憶 — 永恆六點鐘圓舞曲",
                "繁樱幻忆 — 永恒六点钟圆舞曲");
        addTri("subtitles.sakuramemorial.music_disc.golden_six_oclock_waltz", zhCn, zhTw,
                "Golden Six-O'Clock Waltz plays",
                "永恆六點鐘圓舞曲響起",
                "永恒六点钟圆舞曲响起");

        addTri("tooltip.sakuramemorial.white_rabbit_pocket_watch", zhCn, zhTw,
                "Pocket Watch Slot / Offhand: Speed I, Haste I & 400 AE/s trickle-charge (outside active Castles).",
                "懷錶槽／副手：提供速度 I、挖掘加速 I，並於非封鎖區域每秒補充 400 AE。",
                "怀表槽／副手：提供速度 I、急迫 I，并于非封锁区域每秒补充 400 AE。");
        addTri("tooltip.sakuramemorial.white_rabbit_pocket_watch.active", zhCn, zhTw,
                "Right-click (25s CD): Late-for-Tea Dash with Speed III, Haste II & Slow Falling.",
                "右鍵（冷卻 25 秒）：懷錶急行，獲得速度 III、挖掘加速 II 與緩降。",
                "右键（冷却 25 秒）：怀表急行，获得速度 III、急迫 II 与缓降。");
        addTri("tooltip.sakuramemorial.beautiful_soup", zhCn, zhTw,
                "\"Soup of the evening, beautiful Soup!\" Grants Conduit Power, Dolphin's Grace & Resistance.",
                "「夜晚的濃湯，絕妙的濃湯！」賦予海靈能量、海豚的恩惠與抗性提升。",
                "「夜晚的浓汤，绝妙的浓汤！」赋予潮涌能量、海豚的恩惠与抗性提升。");

        addTri("message.sakuramemorial.wonderland.keyhole_too_big", zhCn, zhTw,
                "You're far too big! Drink a \"Drink Me\" potion to shrink to 0.5x and slip inside!",
                "你現在太高大啦！喝下「喝我」縮身幻飲縮小為 0.5 倍才能鑽過去！",
                "你现在太高大啦！喝下「喝我」缩身幻饮缩小为 0.5 倍才能钻过去！");
        addTri("message.sakuramemorial.wonderland.keyhole_fit", zhCn, zhTw,
                "You are tiny enough to slip straight through the keyhole door!",
                "你現在已經足夠嬌小，可以直接穿過鑰匙孔小門了！",
                "你现在已经足够娇小，可以直接穿过钥匙孔小门了！");
        addTri("message.sakuramemorial.wonderland.watch_blocked_in_castle", zhCn, zhTw,
                "\"No rushing before the trial!\" Pocket watch dash is sealed inside the Queen's Castle!",
                "「審判前禁止奔逃！」紅心皇后城堡封鎖期間無法使用懷錶急行！",
                "「审判前禁止奔逃！」红心皇后城堡封锁期间无法使用怀表急行！");
        addTri("message.sakuramemorial.wonderland.mock_turtle_soup", zhCn, zhTw,
                "\"Beautiful Soup, so rich and green!\" Received a bowl of Beautiful Soup.",
                "「絕妙的濃湯，濃郁又翠綠！」假海龜贈送了一碗絕妙濃湯。",
                "「绝妙的浓汤，浓郁又翠绿！」假海龟赠送了一碗绝妙浓汤。");
        addTri("message.sakuramemorial.wonderland.mock_turtle_quote_1", zhCn, zhTw,
                "\"We went to school in the sea... Reeling and Writhing!\"",
                "「我們以前在海裡上學……學著翻滾和扭動！」",
                "「我们以前在海里上学……学着翻滚和扭动！」");
        addTri("message.sakuramemorial.wonderland.mock_turtle_quote_2", zhCn, zhTw,
                "\"Bring Kelp, Seagrass, Cod, or Tea and I'll share my Beautiful Soup!\"",
                "「帶海帶、海草、鱈魚或紅茶來，我請你喝絕妙濃湯！」",
                "「带海带、海草、鳕鱼或红茶来，我请你喝绝妙浓汤！」");
        addTri("message.sakuramemorial.wonderland.gryphon_dance_gift", zhCn, zhTw,
                "\"Will you, won't you, join the dance!\" Received %s!",
                "「來吧，快一起加入龍蝦方塊舞吧！」獲得了 %s！",
                "「来吧，快一起加入龙虾方块舞吧！」获得了 %s！");
        addTri("message.sakuramemorial.wonderland.gryphon_quadrille", zhCn, zhTw,
                "\"Take some more joy—it's the Lobster Quadrille!\" (Bring Tropical Fish or Nautilus Shell!)",
                "「開心點，這可是龍蝦方塊舞！」（帶熱帶魚或鸚鵡螺殼來交換謝禮吧！）",
                "「开心点，这可是龙虾方块舞！」（带热带鱼或鹦鹉螺壳来交换谢礼吧！）");
        addTri("message.sakuramemorial.wonderland.white_queen_jam", zhCn, zhTw,
                "\"Jam tomorrow and jam yesterday—never jam today!\" Received %s.",
                "「明天有果醬，昨天也有果醬——唯獨今天沒有！」獲得了 %s。",
                "「明天有果酱，昨天也有果酱——唯独今天没有！」获得了 %s。");
        addTri("message.sakuramemorial.wonderland.white_queen_impossible", zhCn, zhTw,
                "\"Six impossible things before breakfast!\" Blessing granted & received %s!",
                "「早餐前相信六件不可能的事！」獲得白皇后賜福與 %s！",
                "「早餐前相信六件不可能的事！」获得白皇后赐福与 %s！");
        addTri("message.sakuramemorial.wonderland.white_queen_quote", zhCn, zhTw,
                "\"Bring 4 Looking-Glass Crystals for my blessing, or Berries/Honey for a treat!\"",
                "「帶 4 顆鏡花水晶來領取賜福，或帶甜莓／蜂蜜交換茶點吧！」",
                "「带 4 颗镜花水晶来领取赐福，或带甜莓／蜂蜜交换茶点吧！」");
        addTri("message.sakuramemorial.wonderland.red_queen_cooldown", zhCn, zhTw,
                "Catch your breath! The Red Queen will challenge you again shortly.",
                "先喘口氣吧！紅皇后稍後再邀你挑戰奔跑試煉。",
                "先喘口气吧！红皇后稍后再邀你挑战奔跑试炼。");
        addTri("message.sakuramemorial.wonderland.red_queen_trial_start", zhCn, zhTw,
                "\"Now, here, you see, it takes all the running you can do!\" Run 48 blocks in 15s!",
                "「聽著，在這裡你必須拚命奔跑！」15 秒內奔跑滿 48 格（禁止傳送）！",
                "「听着，在这里你必须拼命奔跑！」15 秒内奔跑满 48 格（禁止传送）！");
        addTri("message.sakuramemorial.wonderland.red_queen_trial_progress", zhCn, zhTw,
                "Red Queen Trial: %s / 48.0 blocks (%ss left)",
                "紅皇后試煉：%s / 48.0 格（剩餘 %s 秒）",
                "红皇后试炼：%s / 48.0 格（剩余 %s 秒）");
        addTri("message.sakuramemorial.wonderland.red_queen_trial_win", zhCn, zhTw,
                "\"Twice as fast! Splendid!\" Speed III, Haste II & received %s!",
                "「跑出兩倍速度啦！幹得好！」獲得速度 III、挖掘加速 II 與 %s！",
                "「跑出两倍速度啦！干得好！」获得速度 III、急迫 II 与 %s！");
        addTri("message.sakuramemorial.wonderland.red_queen_trial_fail", zhCn, zhTw,
                "\"You must run at least twice as fast as that!\" Trial failed.",
                "「要想到達別的地方，你至少得跑出兩倍快的速度！」試煉失敗。",
                "「要想到达别的地方，你至少得跑出两倍快的速度！」试炼失败。");

        // Phase 6: Wonderland x AE2 Devices, Tools, GUI & Messages
        addTri("block.sakuramemorial.looking_glass_pattern_provider", zhCn, zhTw,
                "Looking-Glass Pattern Provider", "鏡像樣板供應器", "镜像样板供应器");
        addTri("block.sakuramemorial.cheshire_phase_connector", zhCn, zhTw,
                "Cheshire Phase Connector", "柴郡貓相位橋接器", "柴郡猫相位桥接器");
        addTri("block.sakuramemorial.chrono_watch_accelerator", zhCn, zhTw,
                "Chrono-Watch Growth Accelerator", "白兔發條催熟星盤", "白兔发条催熟星盘");
        addTri("block.sakuramemorial.four_suit_celestial_anchor", zhCn, zhTw,
                "Four-Suit Celestial Anchor", "四花色天象錨定儀", "四花色天象锚定仪");
        addTri("item.sakuramemorial.looking_glass_binding_mirror", zhCn, zhTw,
                "Looking-Glass Binding Mirror", "鏡中幻影綁定鏡", "镜中幻影绑定镜");
        addTri("item.sakuramemorial.cheshire_phase_linker", zhCn, zhTw,
                "Cheshire Phase Linker", "柴郡貓相位調諧器", "柴郡猫相位调谐器");
        addTri("item.sakuramemorial.chrono_weather_staff", zhCn, zhTw,
                "Chrono-Weather Watch Staff", "白兔天象懷錶杖", "白兔天象怀表杖");

        addTri("tooltip.sakuramemorial.looking_glass_binding_mirror", zhCn, zhTw,
                "Shift + Right-Click any Pattern Provider to record; Right-Click a Looking-Glass Pattern Provider to mirror it.",
                "潛行右鍵任意樣板供應器記錄目標；右鍵鏡像樣板供應器進行綁定。",
                "潜行右键任意样板供应器记录目标；右键镜像样板供应器进行绑定。");
        addTri("tooltip.sakuramemorial.looking_glass_binding_mirror.target", zhCn, zhTw,
                "Recorded: %s (%s, %s, %s)", "已記錄：%s (%s, %s, %s)", "已记录：%s (%s, %s, %s)");
        addTri("tooltip.sakuramemorial.cheshire_phase_linker", zhCn, zhTw,
                "Links two Cheshire Phase Connectors in the same dimension (max %s blocks).",
                "配對同維度的兩座柴郡貓相位橋接器（最遠 %s 格）。",
                "配对同维度的两座柴郡猫相位桥接器（最远 %s 格）。");
        addTri("tooltip.sakuramemorial.cheshire_phase_linker.source", zhCn, zhTw,
                "Pending Source: (%s, %s, %s)", "待配對起點：(%s, %s, %s)", "待配对起点：(%s, %s, %s)");
        addTri("tooltip.sakuramemorial.chrono_weather_staff", zhCn, zhTw,
                "Right-click to open Celestial menu. Spends AE + one-time 4-suit blocks (inventory or linked ME).",
                "右鍵開啟天象選單；消耗 AE 與四花色方塊（背包或無線 ME 網路）切換天氣與時間。",
                "右键开启天象菜单；消耗 AE 与四花色方块（背包或无线 ME 网络）切换天气与时间。");
        addTri("tooltip.sakuramemorial.chrono_weather_staff.energy", zhCn, zhTw,
                "Energy: %s / %s AE", "能量：%s / %s AE", "能量：%s / %s AE");
        addTri("tooltip.sakuramemorial.chrono_weather_staff.linked", zhCn, zhTw,
                "Linked WAP: (%s, %s, %s)", "已綁定無線存取點：(%s, %s, %s)", "已绑定无线访问点：(%s, %s, %s)");

        addTri("gui.sakuramemorial.mirror.unbind", zhCn, zhTw, "Unbind", "解除綁定", "解除绑定");
        addTri("gui.sakuramemorial.mirror.blocking", zhCn, zhTw, "Blocking", "阻擋模式", "阻挡模式");
        addTri("gui.sakuramemorial.mirror.lock", zhCn, zhTw, "Lock Mode", "鎖定模式", "锁定模式");
        addTri("gui.sakuramemorial.mirror.unbound", zhCn, zhTw, "Unbound", "未綁定母體", "未绑定母体");
        addTri("gui.sakuramemorial.mirror.offline", zhCn, zhTw, "Offline / Diff Net", "離線或不同網路", "离线或不同网络");
        addTri("gui.sakuramemorial.mirror.active", zhCn, zhTw, "Mirrored: %s", "鏡像樣板：%s", "镜像样板：%s");
        addTri("gui.sakuramemorial.chrono.redstone", zhCn, zhTw, "Redstone", "紅石控制", "红石控制");
        addTri("gui.sakuramemorial.chrono.particles", zhCn, zhTw, "Particles", "粒子特效", "粒子特效");

        addTri("gui.sakuramemorial.celestial.time_dawn", zhCn, zhTw, "Dawn", "黎明", "黎明");
        addTri("gui.sakuramemorial.celestial.time_noon", zhCn, zhTw, "Noon", "正午", "正午");
        addTri("gui.sakuramemorial.celestial.time_dusk", zhCn, zhTw, "Dusk", "黃昏", "黄昏");
        addTri("gui.sakuramemorial.celestial.time_midnight", zhCn, zhTw, "Night", "午夜", "午夜");
        addTri("gui.sakuramemorial.celestial.weather_clear", zhCn, zhTw, "Clear", "晴朗", "晴朗");
        addTri("gui.sakuramemorial.celestial.weather_rain", zhCn, zhTw, "Rain", "降雨", "降雨");
        addTri("gui.sakuramemorial.celestial.weather_thunder", zhCn, zhTw, "Storm", "雷暴", "雷暴");
        addTri("gui.sakuramemorial.celestial.lock_time", zhCn, zhTw, "Lock Time", "鎖定時間", "锁定时间");
        addTri("gui.sakuramemorial.celestial.lock_weather", zhCn, zhTw, "Lock Weather", "鎖定天氣", "锁定天气");
        addTri("gui.sakuramemorial.celestial.hint", zhCn, zhTw,
                "Draws 4-Suit Blocks from Inventory or Linked ME",
                "優先從背包扣除四花色方塊，不足時自 ME 網路抽取",
                "优先从背包扣除四花色方块，不足时自 ME 网络抽取");

        addTri("message.sakuramemorial.wonderland.mirror_recorded", zhCn, zhTw,
                "Recorded Pattern Provider: %s (%s, %s, %s)", "已記錄母體供應器：%s (%s, %s, %s)", "已记录母体供应器：%s (%s, %s, %s)");
        addTri("message.sakuramemorial.wonderland.mirror_bound_online", zhCn, zhTw,
                "Mirror linked to (%s, %s, %s)! Synced %s patterns.", "鏡像已綁定 (%s, %s, %s)！同步了 %s 張樣板。", "镜像已绑定 (%s, %s, %s)！同步了 %s 张样板。");
        addTri("message.sakuramemorial.wonderland.mirror_bound_pending", zhCn, zhTw,
                "Mirror saved (%s, %s, %s). Ensure same ME network & loaded chunk.", "已儲存目標 (%s, %s, %s)，請確認同一 ME 網路且區塊已載入。", "已保存目标 (%s, %s, %s)，请确认同一 ME 网络且区块已加载。");
        addTri("message.sakuramemorial.wonderland.mirror_unbound", zhCn, zhTw, "Mirror unbound.", "已解除鏡像綁定。", "已解除镜像绑定。");
        addTri("message.sakuramemorial.wonderland.mirror_no_target", zhCn, zhTw,
                "Shift + Right-Click a master Pattern Provider first!", "請先潛行右鍵記錄一個母體樣板供應器！", "请先潜行右键记录一个母体样板供应器！");
        addTri("message.sakuramemorial.wonderland.mirror_cleared", zhCn, zhTw, "Binding mirror cleared.", "已清除綁定鏡記憶。", "已清除绑定镜记忆。");

        addTri("message.sakuramemorial.wonderland.cheshire_recorded", zhCn, zhTw,
                "Recorded Phase Source: (%s, %s, %s)", "已記錄相位起點：(%s, %s, %s)", "已记录相位起点：(%s, %s, %s)");
        addTri("message.sakuramemorial.wonderland.cheshire_linked", zhCn, zhTw,
                "Cheshire Phase Link established! (%s / %s blocks)", "柴郡貓相位橋接成功！（%s / %s 格）", "柴郡猫相位桥接成功！（%s / %s 格）");
        addTri("message.sakuramemorial.wonderland.cheshire_unlinked", zhCn, zhTw, "Phase link severed.", "已切斷相位橋接。", "已切断相位桥接。");
        addTri("message.sakuramemorial.wonderland.cheshire_cleared", zhCn, zhTw, "Phase linker cleared.", "已清除相位調諧器記憶。", "已清除相位调谐器记忆。");
        addTri("message.sakuramemorial.wonderland.cheshire_wrong_dim", zhCn, zhTw,
                "Cheshire Phase Connectors must be in the same dimension!", "柴郡貓相位橋接器必須位於同一個維度！", "柴郡猫相位桥接器必须位于同一个维度！");
        addTri("message.sakuramemorial.wonderland.cheshire_out_of_range", zhCn, zhTw,
                "Too far! Distance %s exceeds max %s blocks.", "距離過遠！當前 %s 格，上限 %s 格。", "距离过远！当前 %s 格，上限 %s 格。");
        addTri("message.sakuramemorial.wonderland.cheshire_source_missing", zhCn, zhTw,
                "Source connector missing or unloaded.", "起點橋接器不存在或未載入。", "起点桥接器不存在或未加载。");
        addTri("message.sakuramemorial.wonderland.cheshire_status_unlinked", zhCn, zhTw,
                "Unlinked (max range: %s blocks)", "未配對（最遠距離：%s 格）", "未配对（最远距离：%s 格）");
        addTri("message.sakuramemorial.wonderland.cheshire_status_linked", zhCn, zhTw,
                "Linked to (%s, %s, %s) — %s / %s blocks", "已橋接至 (%s, %s, %s) — %s / %s 格", "已桥接至 (%s, %s, %s) — %s / %s 格");
        addTri("message.sakuramemorial.wonderland.cheshire_status_waiting", zhCn, zhTw,
                "Waiting for partner (%s, %s, %s) — %s / %s blocks", "等待對端連線 (%s, %s, %s) — %s / %s 格", "等待对端连接 (%s, %s, %s) — %s / %s 格");

        addTri("message.sakuramemorial.wonderland.staff_linked", zhCn, zhTw,
                "Linked Chrono-Weather Staff to WAP (%s, %s, %s).", "白兔天象懷錶杖已綁定無線存取點 (%s, %s, %s)。", "白兔天象怀表杖已绑定无线访问点 (%s, %s, %s)。");
        addTri("message.sakuramemorial.wonderland.celestial_blocked_castle", zhCn, zhTw,
                "Celestial manipulation is sealed inside the Queen's Castle!", "紅心皇后城堡封鎖期間禁止篡改天象！", "红心皇后城堡封锁期间禁止篡改天象！");
        addTri("message.sakuramemorial.wonderland.celestial_no_ae", zhCn, zhTw,
                "Not enough AE! Requires %s AE.", "AE 電力不足！需要 %s AE。", "AE 电力不足！需要 %s AE。");
        addTri("message.sakuramemorial.wonderland.celestial_no_suits", zhCn, zhTw,
                "Missing 4-Suit Blocks! Requires %s.", "四花色方塊不足！需要 %s。", "四花色方块不足！需要 %s。");
        addTri("message.sakuramemorial.wonderland.celestial_applied", zhCn, zhTw,
                "Celestial shift complete: %s", "天象已切換為：%s", "天象已切换为：%s");
        addTri("message.sakuramemorial.wonderland.anchor_offline", zhCn, zhTw,
                "Celestial Anchor is offline or unpowered!", "天象錨定儀離線或電力不足！", "天象锚定仪离线或电力不足！");
        addTri("message.sakuramemorial.wonderland.anchor_locked", zhCn, zhTw,
                "Celestial Lock engaged: %s (AE/t upkeep only)", "已鎖定天象：%s（僅持續消耗 AE）", "已锁定天象：%s（仅持续消耗 AE）");
        addTri("message.sakuramemorial.wonderland.anchor_unlocked", zhCn, zhTw,
                "Celestial Lock released.", "已解除天象鎖定。", "已解除天象锁定。");

        // Config translations for Cheshire Phase Connector
        addTri("sakuramemorial.configuration.world_and_ae2.cheshire_phase", zhCn, zhTw,
                "Cheshire Phase Connector", "柴郡貓相位橋接器", "柴郡猫相位桥接器");
        addTri("sakuramemorial.configuration.world_and_ae2.cheshire_phase.cheshirePhaseMaxRange", zhCn, zhTw,
                "Max Phase Link Range (blocks)", "相位橋接最大距離（格）", "相位桥接最大距离（格）");
        addTri("sakuramemorial.configuration.world_and_ae2.queen_castle", zhCn, zhTw,
                "Queen of Hearts Castle", "紅心皇后城堡", "红心皇后城堡");
        addTri("sakuramemorial.configuration.world_and_ae2.queen_castle.allowedExternalItems", zhCn, zhTw,
                "Allowed External Items", "允許攜帶的外來物品白名單", "允许携带的外来物品白名单");

        // Phase 7: Underground Wonderland Ores
        addTri("block.sakuramemorial.sakura_ore", zhCn, zhTw,
                "Sakura Ore", "繁櫻礦", "繁樱矿石");
        addTri("block.sakuramemorial.glacial_ore", zhCn, zhTw,
                "Glacial Ore", "霜華礦", "霜华矿石");
        addTri("block.sakuramemorial.astral_ore", zhCn, zhTw,
                "Astral Ore", "星宇礦", "星宇矿石");

        // Phase 7: Wonderland Animal Meats & Culinary Dishes
        addTri("item.sakuramemorial.raw_wonderland_hare", zhCn, zhTw,
                "Raw Wonderland Hare", "生仙境野兔肉", "生仙境野兔肉");
        addTri("item.sakuramemorial.cooked_wonderland_hare", zhCn, zhTw,
                "Roasted Wonderland Hare", "烤仙境野兔肉", "烤仙境野兔肉");
        addTri("item.sakuramemorial.raw_dodo_meat", zhCn, zhTw,
                "Raw Dodo Drumstick", "生渡渡鳥腿肉", "生渡渡鸟腿肉");
        addTri("item.sakuramemorial.cooked_dodo_meat", zhCn, zhTw,
                "Roasted Dodo Drumstick", "烤渡渡鳥腿肉", "烤渡渡鸟腿肉");
        addTri("item.sakuramemorial.raw_mock_turtle_meat", zhCn, zhTw,
                "Raw Mock Turtle Cut", "生假海龜肉", "生假海龟肉");
        addTri("item.sakuramemorial.cooked_mock_turtle_meat", zhCn, zhTw,
                "Braised Mock Turtle Cut", "慢燉假海龜肉", "慢炖假海龟肉");
        addTri("item.sakuramemorial.raw_gryphon_meat", zhCn, zhTw,
                "Raw Gryphon Tenderloin", "生獅鷲里肌", "生狮鹫里脊");
        addTri("item.sakuramemorial.cooked_gryphon_meat", zhCn, zhTw,
                "Seared Gryphon Tenderloin", "炙烤獅鷲里肌", "炙烤狮鹫里脊");
        addTri("item.sakuramemorial.raw_wonderland_morsel", zhCn, zhTw,
                "Raw Wonderland Morsel", "生仙境小獸肉", "生仙境小兽肉");
        addTri("item.sakuramemorial.cooked_wonderland_morsel", zhCn, zhTw,
                "Pan-Seared Wonderland Morsel", "香煎仙境小獸肉", "香煎仙境小兽肉");
        addTri("item.sakuramemorial.raw_jabberwock_meat", zhCn, zhTw,
                "Raw Jabberwock Steak", "生炸脖龍肉排", "生炸脖龙肉排");
        addTri("item.sakuramemorial.cooked_jabberwock_meat", zhCn, zhTw,
                "Charred Jabberwock Steak", "炭烤炸脖龍肉排", "炭烤炸脖龙肉排");

        addTri("item.sakuramemorial.queen_stolen_berry_tart", zhCn, zhTw,
                "Queen's Stolen Berry Tart", "紅心皇后的失竊莓果塔", "红心皇后的失窃莓果塔");
        addTri("item.sakuramemorial.mad_tea_glazed_hare", zhCn, zhTw,
                "Mad Tea-Glazed Roast Hare", "瘋茶蜜汁烤兔腿", "疯茶蜜汁烤兔腿");
        addTri("item.sakuramemorial.caucus_herb_roast_dodo", zhCn, zhTw,
                "Caucus-Race Herb Roast Dodo", "圈圈賽香草烤渡渡鳥", "圈圈赛香草烤渡渡鸟");
        addTri("item.sakuramemorial.tulgey_mushroom_gryphon_stew", zhCn, zhTw,
                "Tulgey Mushroom Gryphon Stew", "迷霧蕈香獅鷲燉肉", "迷雾蕈香狮鹫炖肉");
        addTri("item.sakuramemorial.royal_jabberwock_banquet", zhCn, zhTw,
                "Royal Jabberwock Banquet Steak", "皇家炸脖龍盛宴排", "皇家炸脖龙盛宴排");

        // Souvenirs & Author Fumo
        addTri("block.sakuramemorial.white_rabbit_plush", zhCn, zhTw,
                "White Rabbit Pocket-Watch Plush", "白兔懷錶絨毛玩偶", "白兔怀表毛绒玩偶");
        addTri("tooltip.sakuramemorial.white_rabbit_plush", zhCn, zhTw,
                "A cuddly keepsake from the White Rabbit's secret conservatory. Right-click to hear him tick!",
                "來自白兔小屋縮小密室的紀念玩偶。右鍵會發出可愛的懷錶音效！",
                "来自白兔小屋缩小密室的纪念玩偶。右键会发出可爱的怀表音效！");
        addTri("block.sakuramemorial.royal_rose_teaset", zhCn, zhTw,
                "Royal Rose Porcelain Tea Set", "紅心皇室薔薇茶具", "红心皇室蔷薇茶具");
        addTri("tooltip.sakuramemorial.royal_rose_teaset", zhCn, zhTw,
                "A gilded keepsake from the Queen's secret vault. Right-click for a soothing sip of tea!",
                "來自紅心城堡縮小密室的珍藏茶具。右鍵能獲得療癒的茶香祝福！",
                "来自红心城堡缩小密室的珍藏茶具。右键能获得疗愈的茶香祝福！");
        addTri("block.sakuramemorial.author_fumo", zhCn, zhTw,
                "Author Fumo Plushie", "作者玩偶", "作者玩偶");
        addTri("block.sakuramemorial.author_fumo.named", zhCn, zhTw,
                "%s Fumo", "%s 玩偶", "%s 玩偶");
        addTri("block.sakuramemorial.riuri_fumo", zhCn, zhTw,
                "Riuri Fumo", "琉璃玩偶", "琉璃玩偶");
        addTri("block.sakuramemorial.shiori_fumo", zhCn, zhTw,
                "Shiori Fumo", "璃汐玩偶", "璃汐玩偶");
        addTri("block.sakuramemorial.vivian_fumo", zhCn, zhTw,
                "Vivian Fumo", "薇薇安玩偶", "薇薇安玩偶");
        addTri("block.sakuramemorial.frostella_fumo", zhCn, zhTw,
                "Frostella Fumo", "霜星玩偶", "霜星玩偶");
        addTri("block.sakuramemorial.aya_fumo", zhCn, zhTw,
                "Aya Fumo", "紋玩偶", "纹玩偶");
        addTri("block.sakuramemorial.ann_fumo", zhCn, zhTw,
                "Ann Fumo", "安玩偶", "安玩偶");
        addTri("block.sakuramemorial.freynia_fumo", zhCn, zhTw,
                "Freynia Fumo", "芙蕾妮雅玩偶", "芙蕾妮雅玩偶");
        addTri("block.sakuramemorial.shadow_mistress_fumo", zhCn, zhTw,
                "Shadow Mistress Fumo", "影娘玩偶", "影娘玩偶");
        addTri("block.sakuramemorial.yinxin_fumo", zhCn, zhTw,
                "Yinxin Fumo", "隱心玩偶", "隐心玩偶");
        addTri("block.sakuramemorial.artemis_fumo", zhCn, zhTw,
                "Artemis Fumo", "雅堤米絲玩偶", "雅堤米丝玩偶");
        addTri("block.sakuramemorial.flaming_spirit_fumo", zhCn, zhTw,
                "Flaming Spirit Fumo", "赤焰精靈玩偶", "赤焰精灵玩偶");
        addTri("block.sakuramemorial.mercenary_f_fumo", zhCn, zhTw,
                "Female Mercenary Fumo", "女傭兵玩偶", "女佣兵玩偶");
        addTri("block.sakuramemorial.gina_fumo", zhCn, zhTw,
                "Gina Fumo", "吉娜玩偶", "吉娜玩偶");
        addTri("block.sakuramemorial.zhimeng_fumo", zhCn, zhTw,
                "Zhimeng Fumo", "九方織夢玩偶", "九方织梦玩偶");
        addTri("block.sakuramemorial.edith_fumo", zhCn, zhTw,
                "Edith Fumo", "伊蒂絲玩偶", "伊蒂丝玩偶");
        addTri("block.sakuramemorial.icy_fumo", zhCn, zhTw,
                "Icy Fumo", "冰兒玩偶", "冰儿玩偶");
        addTri("item.sakuramemorial.the_community", zhCn, zhTw,
                "The Community", "同心之契", "同心之契");
        addTri("jei.sakuramemorial.info.the_community", zhCn, zhTw,
                "Forged in a Memorial-tier (or higher) Permafrost Pantheon using 1 of every Fumo plushie in Sakura Memorial. Required to craft the Genesis Codex.",
                "於「幻憶級」及以上的永凍聖殿中，放入本模組所有角色玩偶（Fumo）各 1 個合成，是終局「創世原典」的必備材料。",
                "于「幻忆级」及以上的永冻圣殿中，放入本模组所有角色玩偶（Fumo）各 1 个合成，是终局「创世原典」的必备材料。");
        addTri("item.sakuramemorial.hizakura_ingot", zhCn, zhTw,
                "Hizakura Ingot", "緋櫻錠", "绯樱锭");
        addTri("jei.sakuramemorial.info.hizakura_ingot", zhCn, zhTw,
                "Forged in a Memorial-tier (or higher) Permafrost Pantheon from 64 of 24 vanilla & AE2 ingots, crystals, dusts, and Silicon plus 1 Heart Sovereign Core. Combined with Ashes of Dream and Nexus Prism to create the Yuzakura Ingot.",
                "於「幻憶級」及以上的永凍聖殿中，放入 24 種原版與 AE2 晶體、錠、粉末與矽各 64 個及 1 個紅心皇權核心合成；與幻夢餘燼、星樞稜晶共同合鑄「幽櫻錠」。",
                "于「幻忆级」及以上的永冻圣殿中，放入 24 种原版与 AE2 晶体、锭、粉末与硅各 64 个及 1 个红心皇权核心合成；与幻梦余烬、星枢棱晶共同合铸「幽樱锭」。");
        addTri("item.sakuramemorial.dream_ashes", zhCn, zhTw,
                "Ashes of Dream", "幻夢餘燼", "幻梦余烬");
        addTri("jei.sakuramemorial.info.dream_ashes", zhCn, zhTw,
                "Forged in a Memorial-tier (or higher) Permafrost Pantheon from all 18 Sakura Memorial & Wonderland weapons, armor pieces, tools, and relics. Combined with Hizakura Ingot and Nexus Prism to create the Yuzakura Ingot.",
                "於「幻憶級」及以上的永凍聖殿中，放入本模組全部 18 件武器、防具、工具與愛麗絲仙境遺物各 1 個合成；與緋櫻錠、星樞稜晶共同合鑄「幽櫻錠」。",
                "于「幻忆级」及以上的永冻圣殿中，放入本模组全部 18 件武器、防具、工具与爱丽丝仙境遗物各 1 个合成；与绯樱锭、星枢棱晶共同合铸「幽樱锭」。");
        addTri("item.sakuramemorial.exo_prism", zhCn, zhTw,
                "Nexus Prism", "星樞稜晶", "星枢棱晶");
        addTri("jei.sakuramemorial.info.exo_prism", zhCn, zhTw,
                "Forged in a Memorial-tier (or higher) Permafrost Pantheon using all 20 single-block Sakura machines and 10 ME devices (including 64 Sakura Memorial Cables, Memorial Energy Cell, Mnemosyne Node, and all 4 Wonderland ME devices). Combined with Hizakura Ingot and Ashes of Dream to create the Yuzakura Ingot.",
                "於「幻憶級」及以上的永凍聖殿中，放入本模組全部 20 台單方塊機器與 10 種 ME 裝置（含繁櫻幻憶線纜 ×64、幻憶能量單元、幻憶節點及 4 種仙境 ME 裝置）合成；與緋櫻錠、幻夢餘燼共同合鑄「幽櫻錠」。",
                "于「幻忆级」及以上的永冻圣殿中，放入本模组全部 20 台单方块机器与 10 种 ME 装置（含繁樱幻忆线缆 ×64、幻忆能量单元、幻忆节点及 4 种仙境 ME 装置）合成；与绯樱锭、幻梦余烬共同合铸「幽樱锭」。");
        addTri("item.sakuramemorial.yuzakura_ingot", zhCn, zhTw,
                "Yuzakura Ingot", "幽櫻錠", "幽樱锭");
        addTri("jei.sakuramemorial.info.yuzakura_ingot", zhCn, zhTw,
                "Forged in a Memorial-tier (or higher) Permafrost Pantheon from 1 Hizakura Ingot, 1 Ashes of Dream, and 1 Nexus Prism. Together with The Community and Essence of Shinra, forms the crowning relics required for the Genesis Codex.",
                "於「幻憶級」及以上的永凍聖殿中，以 1 個緋櫻錠、1 個幻夢餘燼與 1 個星樞稜晶合鑄而成；與「同心之契」、「森羅之息」並列為終局「創世原典」的核心遺物材料。",
                "于「幻忆级」及以上的永冻圣殿中，以 1 个绯樱锭、1 个幻梦余烬与 1 个星枢棱晶合铸而成；与「同心之契」、「森罗之息」并列为终局「创世原典」的核心遗物材料。");
        addTri("item.sakuramemorial.myriad_feast", zhCn, zhTw,
                "Myriad Feast", "百獸饗宴", "百兽飨宴");
        addTri("jei.sakuramemorial.info.myriad_feast", zhCn, zhTw,
                "Crafted in a Memorial-tier (or higher) Permafrost Pantheon from 28 vanilla & Wonderland animal drops (×1 each). Can be eaten for Regeneration II, Absorption III, Strength II & Water Breathing, or combined with the other 7 nature relics into Essence of Shinra.",
                "於「幻憶級」及以上的永凍聖殿中，放入 28 種原版與愛麗絲仙境動物掉落物各 1 個合成。可直接食用獲得回復、吸收、力量與水下呼吸增益，或與其餘 7 項自然信物合鑄為「森羅之息」。",
                "于「幻忆级」及以上的永冻圣殿中，放入 28 种原版与爱丽丝仙境动物掉落物各 1 个合成。可直接食用获得恢复、吸收、力量与水下呼吸增益，或与其余 7 项自然信物合铸为「森罗之息」。");
        addTri("item.sakuramemorial.hyakka_crown", zhCn, zhTw,
                "Hyakka Crown", "百花之冠", "百花之冠");
        addTri("jei.sakuramemorial.info.hyakka_crown", zhCn, zhTw,
                "Crafted in a Memorial-tier (or higher) Permafrost Pantheon from all 24 vanilla & Wonderland flowers (×1 each). Combined with the other 7 nature relics into Essence of Shinra.",
                "於「幻憶級」及以上的永凍聖殿中，放入原版與愛麗絲仙境全部 24 種花朵各 1 個合成；與其餘 7 項自然信物共同合鑄為「森羅之息」。",
                "于「幻忆级」及以上的永冻圣殿中，放入原版与爱丽丝仙境全部 24 种花朵各 1 个合成；与其余 7 项自然信物共同合铸为「森罗之息」。");
        addTri("item.sakuramemorial.banboku_heart", zhCn, zhTw,
                "Banboku Heart", "萬木之芯", "万木之芯");
        addTri("jei.sakuramemorial.info.banboku_heart", zhCn, zhTw,
                "Crafted in a Memorial-tier (or higher) Permafrost Pantheon from all 30 vanilla & Wonderland saplings, mushrooms, fungi, and leaves (×1 each). Combined with the other 7 nature relics into Essence of Shinra.",
                "於「幻憶級」及以上的永凍聖殿中，放入原版與愛麗絲仙境全部 30 種樹苗、蘑菇、蕈菇與樹葉各 1 個合成；與其餘 7 項自然信物共同合鑄為「森羅之息」。",
                "于「幻忆级」及以上的永冻圣殿中，放入原版与爱丽丝仙境全部 30 种树苗、蘑菇、菌菇与树叶各 1 个合成；与其余 7 项自然信物共同合铸为「森罗之息」。");
        addTri("item.sakuramemorial.bountiful_sheaf", zhCn, zhTw,
                "Bountiful Sheaf", "豐饒穀穗", "丰饶谷穗");
        addTri("jei.sakuramemorial.info.bountiful_sheaf", zhCn, zhTw,
                "Crafted in a Memorial-tier (or higher) Permafrost Pantheon from 30 crops, aquatic plants, 5 coral fans, and their seed/planting forms (×1 each). Edible for Saturation, Haste II, Speed II & Luck II, or combined with the other 7 nature relics into Essence of Shinra.",
                "於「幻憶級」及以上的永凍聖殿中，放入全部 30 種農作物、水生植物、五種珊瑚扇與對應種子各 1 個合成。可直接食用獲得飽食、急迫、速度與幸運增益，或與其餘 7 項自然信物合鑄為「森羅之息」。",
                "于「幻忆级」及以上的永冻圣殿中，放入全部 30 种农作物、水生植物、五种珊瑚扇与对应种子各 1 个合成。可直接食用获得饱食、急迫、速度与幸运增益，或与其余 7 项自然信物合铸为「森罗之息」。");
        addTri("item.sakuramemorial.evergrowing_soil", zhCn, zhTw,
                "Evergrowing Soil", "息壤", "息壤");
        addTri("jei.sakuramemorial.info.evergrowing_soil", zhCn, zhTw,
                "Crafted in a Memorial-tier (or higher) Permafrost Pantheon from 31 natural soils, terrains, sands, ice blocks, and sculk strata (×1 each; Dirt Path & Farmland can be made in a Sakura Starbreaker with the Vanilla Tool Right-Click Module). Combined into Essence of Shinra.",
                "於「幻憶級」及以上的永凍聖殿中，放入 31 種原版與愛麗絲仙境土壤、地貌、冰雪與伏聆方塊各 1 個合成（草徑與耕地可在繁櫻碎星儀裝入原版工具右鍵模塊製作）；與其餘 7 項自然信物合鑄為「森羅之息」。",
                "于「幻忆级」及以上的永冻圣殿中，放入 31 种原版与爱丽丝仙境土壤、地貌、冰雪与幽匿方块各 1 个合成（土径与耕地可在繁樱碎星仪装入原版工具右键模块制作）；与其余 7 项自然信物合铸为「森罗之息」。");
        addTri("item.sakuramemorial.celestial_wood", zhCn, zhTw,
                "Celestial Wood", "建木", "建木");
        addTri("jei.sakuramemorial.info.celestial_wood", zhCn, zhTw,
                "Crafted in a Memorial-tier (or higher) Permafrost Pantheon from 29 logs, stems, giant mushroom blocks, shroomlight, froglights, and sculk sensors/shriekers (×1 each; Froglights can be traded 1:1 from Magma Cream with Frogspawn in a Sakura Emporium). Combined into Essence of Shinra.",
                "於「幻憶級」及以上的永凍聖殿中，放入 29 種原木、菌柄、巨型蘑菇方塊、蕈光體、三色蛙明燈與伏聆感測器／尖嘯器各 1 個合成（蛙明燈可用青蛙蛋在繁櫻百匯儀以岩漿膏 1:1 轉換）；與其餘 7 項自然信物合鑄為「森羅之息」。",
                "于「幻忆级」及以上的永冻圣殿中，放入 29 种原木、菌柄、巨型蘑菇方块、菌光体、三色蛙明灯与幽匿感测体／尖啸体各 1 个合成（蛙明灯可用青蛙卵在繁樱百汇仪以岩浆膏 1:1 转换）；与其余 7 项自然信物合铸为「森罗之息」。");
        addTri("item.sakuramemorial.calabash_vine", zhCn, zhTw,
                "Calabash Vine", "葫蘆藤", "葫芦藤");
        addTri("jei.sakuramemorial.info.calabash_vine", zhCn, zhTw,
                "Crafted in a Memorial-tier (or higher) Permafrost Pantheon from all 18 wild grasses, ferns, vines, hanging flora, dripleaves, and nether roots (×1 each; all cultivable in a Sakura Germinator). Combined into Essence of Shinra.",
                "於「幻憶級」及以上的永凍聖殿中，放入全部 18 種野草、蕨類、藤蔓、懸葉草與地獄蕈根各 1 個合成（所有植物皆可在繁櫻培育儀中培育）；與其餘 7 項自然信物合鑄為「森羅之息」。",
                "于「幻忆级」及以上的永冻圣殿中，放入全部 18 种野草、蕨类、藤蔓、垂滴叶与下界菌索各 1 个合成（所有植物皆可在繁樱培育仪中培育）；与其余 7 项自然信物合铸为「森罗之息」。");
        addTri("item.sakuramemorial.elemental_core", zhCn, zhTw,
                "Elemental Core", "元素晶核", "元素晶核");
        addTri("jei.sakuramemorial.info.elemental_core", zhCn, zhTw,
                "Crafted in a Memorial-tier (or higher) Permafrost Pantheon from 28 natural stones, cobblestone variants, geodes, nether/ocean rocks, AE2 Sky Stone, and Wonderland stones (×1 each). Combined with the other 7 nature relics into Essence of Shinra.",
                "於「幻憶級」及以上的永凍聖殿中，放入 28 種原版岩石、圓石、晶洞、地獄與海洋天然石、AE2 隕石及仙境岩石各 1 個合成；與其餘 7 項自然信物合鑄為「森羅之息」。",
                "于「幻忆级」及以上的永冻圣殿中，放入 28 种原版岩石、圆石、晶洞、下界与海洋天然石、AE2 陨石及仙境岩石各 1 个合成；与其余 7 项自然信物合铸为「森罗之息」。");
        addTri("item.sakuramemorial.shinra_essence", zhCn, zhTw,
                "Essence of Shinra", "森羅之息", "森罗之息");
        addTri("jei.sakuramemorial.info.shinra_essence", zhCn, zhTw,
                "Forged in a Memorial-tier (or higher) Permafrost Pantheon from 1 each of all 8 nature relics: Myriad Feast, Hyakka Crown, Banboku Heart, Bountiful Sheaf, Evergrowing Soil, Celestial Wood, Calabash Vine, and Elemental Core. Required as the final relic ingredient for the Genesis Codex.",
                "於「幻憶級」及以上的永凍聖殿中，以百獸饗宴、百花之冠、萬木之芯、豐饒穀穗、息壤、建木、葫蘆藤與元素晶核各 1 個合鑄而成，是終局「創世原典」的必備材料之一。",
                "于「幻忆级」及以上的永冻圣殿中，以百兽飨宴、百花之冠、万木之芯、丰饶谷穗、息壤、建木、葫芦藤与元素晶核各 1 个合铸而成，是终局「创世原典」的必备材料之一。");

        // ==================== Twin-Star Quantum Bridge & Independent Curios ====================
        addTri("block.sakuramemorial.twin_star_quantum_bridge", zhCn, zhTw,
                "Twin-Star Quantum Bridge", "雙星之虹量子橋", "双星之虹量子桥");
        addTri("tooltip.sakuramemorial.twin_star_quantum_bridge.1", zhCn, zhTw,
                "Crafted in linked pairs sharing a unique Pair ID.",
                "成對合成的量子橋，共享同一組配對編號。",
                "成对合成的量子桥，共享同一组配对编号。");
        addTri("tooltip.sakuramemorial.twin_star_quantum_bridge.2", zhCn, zhTw,
                "Links two AE2 ME networks ONLY when placed in DIFFERENT dimensions.",
                "僅在分別放置於「不同維度」時建立跨維度 AE2 網路連線。",
                "仅在分别放置于「不同维度」时建立跨维度 AE2 网络连接。");
        addTri("tooltip.sakuramemorial.twin_star_quantum_bridge.pair", zhCn, zhTw,
                "Pair ID: %s", "配對編號：%s", "配对编号：%s");
        addTri("message.sakuramemorial.twin_star_quantum_bridge.linked", zhCn, zhTw,
                "Twin-Star Quantum Bridge [%s]: Connected across dimensions!",
                "雙星之虹量子橋 [%s]：跨維度連線中！",
                "双星之虹量子桥 [%s]：跨维度连接中！");
        addTri("message.sakuramemorial.twin_star_quantum_bridge.same_dim", zhCn, zhTw,
                "Twin-Star Quantum Bridge [%s]: Partner is in the SAME dimension! Place them in different dimensions.",
                "雙星之虹量子橋 [%s]：配對橋位於相同維度！請放置於不同維度以啟動連線。",
                "双星之虹量子桥 [%s]：配对桥位于相同维度！请放置于不同维度以启动连接。");
        addTri("message.sakuramemorial.twin_star_quantum_bridge.waiting", zhCn, zhTw,
                "Twin-Star Quantum Bridge [%s]: Waiting for partner in another dimension...",
                "雙星之虹量子橋 [%s]：等待另一維度的配對端點...",
                "双星之虹量子桥 [%s]：等待另一维度的配对端点...");

        addTri("item.sakuramemorial.life_ring", zhCn, zhTw, "Life Ring", "生命指環", "生命指环");
        addTri("item.sakuramemorial.water_repelling_pearl", zhCn, zhTw, "Water-Repelling Pearl", "避水珠", "避水珠");
        addTri("item.sakuramemorial.thermal_tracker", zhCn, zhTw, "Thermal Tracker", "熱感應追蹤器", "热感应追踪器");

        addTri("curios.identifier.life_ring", zhCn, zhTw, "Life Ring", "生命指環", "生命指环");
        addTri("curios.identifier.water_repelling_pearl", zhCn, zhTw, "Water-Repelling Pearl", "避水珠", "避水珠");
        addTri("curios.identifier.thermal_tracker", zhCn, zhTw, "Thermal Tracker", "熱感應追蹤器", "热感应追踪器");

        addTri("tooltip.sakuramemorial.floria_curio.life_ring", zhCn, zhTw, "+50% Max Health across all dimensions.", "全維度提升 50% 生命上限。", "全维度提升 50% 生命上限。");
        addTri("tooltip.sakuramemorial.floria_curio.water_repelling_pearl", zhCn, zhTw, "Grants permanent Conduit Power across all dimensions.", "裝備時全維度常駐海靈祝福效果。", "装备时全维度常驻潮涌能量效果。");
        addTri("tooltip.sakuramemorial.floria_curio.thermal_tracker", zhCn, zhTw, "Reveals mobs within 5 chunks (Red=Hostile, Green=Ally, Yellow=Neutral).", "僅自身畫面透視 5 區塊內生物（紅敵對／綠友軍／黃中立）。", "仅自身画面透视 5 区块内生物（红敌对／绿友军／黄中立）。");
        addTri("jei.sakuramemorial.info.twin_star_quantum_bridge", zhCn, zhTw,
                "Crafted in pairs inside the Sakura Forger. Both blocks share a unique Pair ID and link two AE2 ME networks automatically ONLY when placed in different dimensions. Shift+Right-Click with a wrench to pick up while keeping its Pair ID.",
                "在繁櫻匠作站一次成對合成 2 個，兩者共享同一組配對編號。只需將兩個量子橋分別放置在「不同維度」並接上 ME 線纜，就會自動建立跨維度 AE2 網路連線；潛行右鍵使用扳手可保留配對編號無損拆下。",
                "在繁樱匠作站一次成对合成 2 个，两者共享同一组配对编号。只需将两个量子桥分别放置在「不同维度」并接上 ME 线缆，就会自动建立跨维度 AE2 网络连接；潜行右键使用扳手可保留配对编号无损拆下。");
        addTri("jei.sakuramemorial.info.life_ring", zhCn, zhTw,
                "Equip in the dedicated Life Ring Curio slot to increase your Maximum Health by 50% (respects your attribute cap, default 1024).",
                "配戴於專屬「生命指環」飾品欄時，可提升 50% 最大生命上限（遵循生命上限設定，預設最高 1024）。",
                "佩戴于专属「生命指环」饰品栏时，可提升 50% 最大生命上限（遵循生命上限设定，默认最高 1024）。");
        addTri("jei.sakuramemorial.info.water_repelling_pearl", zhCn, zhTw,
                "Equip in the dedicated Water-Repelling Pearl Curio slot to gain permanent Conduit Power (underwater breathing, night vision, and mining speed).",
                "配戴於專屬「避水珠」飾品欄時，常駐海靈祝福效果，水下無限呼吸、夜視並大幅加速水下挖掘。",
                "佩戴于专属「避水珠」饰品栏时，常驻潮涌能量效果，水下无限呼吸、夜视并大幅加速水下挖掘。");
        addTri("jei.sakuramemorial.info.thermal_tracker", zhCn, zhTw,
                "Equip in the dedicated Thermal Tracker Curio slot to highlight nearby creatures within 5 chunks on your screen only: Red for hostile, Green for allies, and Yellow for neutral mobs.",
                "配戴於專屬「熱感應追蹤器」飾品欄時，僅在自身畫面中透視顯示半徑 5 區塊內的所有生物輪廓：紅色為敵對、綠色為友軍、黃色為中立。",
                "佩戴于专属「热感应追踪器」饰品栏时，仅在自身画面中透视显示半径 5 区块内的所有生物轮廓：红色为敌对、绿色为友军、黄色为中立。");
        addTri("jei.sakuramemorial.info.sakura_pearl_throw", zhCn, zhTw,
                "Right-click to throw like an Ender Pearl with zero teleport damage and cherry-blossom arrival particles.",
                "手持右鍵可像終界珍珠一樣投擲傳送，不會造成任何摔落／傳送傷害，並附帶櫻花瓣落地特效。",
                "手持右键可像末影珍珠一样投掷传送，不会造成任何摔落／传送伤害，并附带樱花瓣落地特效。");
        addTri("recipe_group.sakuramemorial.sakuramemorial.vanilla_tool_right_click", zhCn, zhTw,
                "Vanilla Tool Right-Click", "原版工具右鍵", "原版工具右键");
        addTri("recipe_group.sakuramemorial.sakuramemorial.waxing", zhCn, zhTw,
                "Waxing", "上蠟", "上蜡");
        addTri("jei.sakuramemorial.vanilla_tool_right_click", zhCn, zhTw,
                "Starbreaker: Vanilla Tool Right-Click", "繁櫻碎星儀：原版工具右鍵", "繁樱碎星仪：原版工具右键");
        addTri("jei.sakuramemorial.vanilla_tool_right_click.tip_tool", zhCn, zhTw,
                "Right-click block conversion in Sakura Starbreaker (tool unconsumed)",
                "於繁櫻碎星儀模擬右鍵方塊轉換（工具不消耗）",
                "于繁樱碎星仪模拟右键方块转换（工具不消耗）");
        addTri("jei.sakuramemorial.vanilla_tool_right_click.tip_consume", zhCn, zhTw,
                "Waxing / right-click conversion in Sakura Starbreaker (consumes secondary item)",
                "於繁櫻碎星儀執行上蠟／右鍵轉換（消耗右側材料）",
                "于繁樱碎星仪执行上蜡／右键转换（消耗右侧材料）");
        addTri("tooltip.sakuramemorial.author_fumo", zhCn, zhTw,
                "A bouncy sitting Fumo! Wear it on your head or right-click to toggle spinning.",
                "軟綿綿的坐姿 Fumo！可戴在頭上，右鍵切換旋轉並彈跳！",
                "软绵绵的坐姿 Fumo！可戴在头上，右键切换旋转并弹跳！");

        // Keyhole Vault & Fixed-Time Messages
        addTri("message.sakuramemorial.wonderland.vault_locked", zhCn, zhTw,
                "This secret vault is sealed until you shrink through the keyhole and open its chest!",
                "這座縮小密室受到結界保護，請先縮小穿過鑰匙孔開啟寶箱！",
                "这座缩小密室受到结界保护，请先缩小穿过钥匙孔开启宝箱！");
        addTri("message.sakuramemorial.wonderland.vault_unlocked", zhCn, zhTw,
                "Secret vault seal lifted! You may now freely decorate this room.",
                "已開啟密室寶箱，縮小密室的結界已解除！",
                "已开启密室宝箱，缩小密室的结界已解除！");
        addTri("message.sakuramemorial.wonderland.vault_anti_phase", zhCn, zhTw,
                "Phase-shifting cannot breach a sealed keyhole vault! Shrink with Drink Me instead.",
                "無法透過穿牆進入尚未解鎖的縮小密室！請喝下「喝我」縮小從鑰匙孔進入。",
                "无法通过穿墙进入尚未解锁的缩小密室！请喝下「喝我」缩小从钥匙孔进入。");
        addTri("message.sakuramemorial.wonderland.celestial_fixed_time", zhCn, zhTw,
                "This dimension has fixed time; time controls are disabled (no cost spent).",
                "此維度時間固定，無法調整或鎖定時間（未消耗資源）。",
                "此维度时间固定，无法调整或锁定时间（未消耗资源）。");

        // Redesigned Wonderland AE2 GUI Localization Keys
        addTri("gui.sakuramemorial.wonderland.status_online", zhCn, zhTw,
                "Online", "在線", "在线");
        addTri("gui.sakuramemorial.wonderland.status_offline", zhCn, zhTw,
                "Offline", "離線", "离线");
        addTri("gui.sakuramemorial.wonderland.blocking_on", zhCn, zhTw,
                "Blocking: ON", "阻擋模式：開啟", "阻挡模式：开启");
        addTri("gui.sakuramemorial.wonderland.blocking_off", zhCn, zhTw,
                "Blocking: OFF", "阻擋模式：關閉", "阻挡模式：关闭");
        addTri("gui.sakuramemorial.wonderland.lock_off", zhCn, zhTw,
                "Lock: OFF", "鎖定模式：關閉", "锁定模式：关闭");
        addTri("gui.sakuramemorial.wonderland.lock_return", zhCn, zhTw,
                "Lock: Until Return", "鎖定：直至返回", "锁定：直至返回");
        addTri("gui.sakuramemorial.wonderland.lock_rs_high", zhCn, zhTw,
                "Lock: Redstone High", "鎖定：紅石高電位", "锁定：红石高电平");
        addTri("gui.sakuramemorial.wonderland.lock_rs_low", zhCn, zhTw,
                "Lock: Redstone Low", "鎖定：紅石低電位", "锁定：红石低电平");
        addTri("gui.sakuramemorial.wonderland.prio", zhCn, zhTw,
                "Prio: %s", "優先權：%s", "优先级：%s");
        addTri("gui.sakuramemorial.mirror.unbind.desc", zhCn, zhTw,
                "Clear link to the master pattern provider",
                "解除與主樣板供應器的鏡像綁定",
                "解除与主样板供应器的镜像绑定");
        addTri("gui.sakuramemorial.chrono.range_stat", zhCn, zhTw,
                "Area: %sx%sx%s", "範圍：%sx%sx%s", "范围：%sx%sx%s");
        addTri("gui.sakuramemorial.chrono.speed_stat", zhCn, zhTw,
                "Interval: %st | x%s | -%s%% AE",
                "間隔：%s刻 | x%s段 | -%s%% 耗電",
                "间隔：%s刻 | x%s段 | -%s%% 耗电");
        addTri("gui.sakuramemorial.chrono.interval_line", zhCn, zhTw,
                "Interval: %s ticks", "脈衝間隔：%s 刻", "脉冲间隔：%s 刻");
        addTri("gui.sakuramemorial.chrono.stages_line", zhCn, zhTw,
                "Growth: ×%s stage / pulse", "生長階段：每次 ×%s 段", "生长阶段：每次 ×%s 段");
        addTri("gui.sakuramemorial.chrono.discount_line", zhCn, zhTw,
                "AE Cost: -%s%%", "能源減免：-%s%%", "能源减免：-%s%%");
        addTri("gui.sakuramemorial.wonderland.rs_ignore", zhCn, zhTw,
                "Always Active", "無視紅石信號", "无视红石信号");
        addTri("gui.sakuramemorial.wonderland.rs_high", zhCn, zhTw,
                "Active with Signal", "紅石高電位運作", "红石高电平运作");
        addTri("gui.sakuramemorial.wonderland.rs_low", zhCn, zhTw,
                "Active without Signal", "紅石低電位運作", "红石低电平运作");
        addTri("gui.sakuramemorial.wonderland.vfx_on", zhCn, zhTw,
                "Particles: Shown", "粒子特效：顯示", "粒子特效：显示");
        addTri("gui.sakuramemorial.wonderland.vfx_off", zhCn, zhTw,
                "Particles: Hidden", "粒子特效：隱藏", "粒子特效：隐藏");
        addTri("gui.sakuramemorial.celestial.time_section", zhCn, zhTw,
                "Time Control", "時間控制", "时间控制");
        addTri("gui.sakuramemorial.celestial.weather_section", zhCn, zhTw,
                "Weather Control", "天氣控制", "天气控制");
        addTri("gui.sakuramemorial.celestial.lock_status", zhCn, zhTw,
                "Time:%s | Weather:%s", "時鎖:%s | 天鎖:%s", "时锁:%s | 天锁:%s");

        // Dedicated Alice in Wonderland Advancement Tab (poetic fairytale style matching main tree)
        addTri("advancement.sakuramemorial.alice_in_wonderland.root.title", zhCn, zhTw,
                "Alice in Wonderland", "愛麗絲夢遊仙境", "爱丽丝梦游仙境");
        addTri("advancement.sakuramemorial.alice_in_wonderland.root.description", zhCn, zhTw,
                "When cherry petals drift softly upon the pavilion floor, a gilded dream awaits beyond the clock's chime.",
                "當落櫻輕拂涼亭石階，鐘聲盡頭的童話長夢，正靜候著敢於閉眼的旅人。",
                "当落樱轻拂凉亭石阶，钟声尽头的童话长梦，正静候着敢于闭眼的旅人。");
        addTri("advancement.sakuramemorial.alice_in_wonderland.white_rabbit_egg.title", zhCn, zhTw,
                "Late for a Very Important Date", "懷錶滴答的引路人", "怀表滴答的引路人");
        addTri("advancement.sakuramemorial.alice_in_wonderland.white_rabbit_egg.description", zhCn, zhTw,
                "\"Oh dear, oh dear, I shall be too late!\" Coax the hurried White Rabbit to wait beneath the blossoms.",
                "「糟了、糟了，要來不及了！」捧起金色懷錶，邀請那位匆忙的白兔先生駐足花下。",
                "「糟了、糟了，要来不及了！」捧起金色怀表，邀请那位匆忙的白兔先生驻足花下。");
        addTri("advancement.sakuramemorial.alice_in_wonderland.enter_wonderland.title", zhCn, zhTw,
                "Down the Rabbit Hole", "墜入兔子洞的午後", "坠入兔子洞的午后");
        addTri("advancement.sakuramemorial.alice_in_wonderland.enter_wonderland.description", zhCn, zhTw,
                "Close your eyes upon pink silk beside the White Rabbit, and tumble gently where tea-parties never end.",
                "在白兔先生的守候下枕著柔粉入夢，輕輕跌進那座永恆六點鐘的奇幻庭園。",
                "在白兔先生的守候下枕着柔粉入梦，轻轻跌进那座永恒六点钟的奇幻庭园。");
        addTri("advancement.sakuramemorial.alice_in_wonderland.size_magic.title", zhCn, zhTw,
                "Curiouser and Curiouser!", "越發奇異的尺幅", "越发奇异的尺幅");
        addTri("advancement.sakuramemorial.alice_in_wonderland.size_magic.description", zhCn, zhTw,
                "One bite paints the clouds beneath your brow; one sip turns a keyhole into a grand archway.",
                "一口蛋糕令雲霞垂落眉梢，一啜幻飲教小小鑰匙孔化作通天拱門。",
                "一口蛋糕令云霞垂落眉梢，一啜幻饮教小小钥匙孔化作通天拱门。");
        addTri("advancement.sakuramemorial.alice_in_wonderland.secret_souvenirs.title", zhCn, zhTw,
                "Keyhole Keepsakes", "鎖孔彼端的微光藏品", "锁孔彼端的微光藏品");
        addTri("advancement.sakuramemorial.alice_in_wonderland.secret_souvenirs.description", zhCn, zhTw,
                "Shrink to a whisper, slip past the golden lock, and gather the keepsakes no giant could ever reach.",
                "化作輕風穿過金色鎖孔，將巨人永遠無法觸及的童話珍藏盡數擁入懷中。",
                "化作轻风穿过金色锁孔，将巨人永远无法触及的童话珍藏尽数拥入怀中。");
        addTri("advancement.sakuramemorial.alice_in_wonderland.pocket_watch.title", zhCn, zhTw,
                "Golden Pocket Watch", "停擺的六點鐘", "停摆的六点钟");
        addTri("advancement.sakuramemorial.alice_in_wonderland.pocket_watch.description", zhCn, zhTw,
                "Even if time refuses to move forward, its gilded ticking still mends your weary footsteps.",
                "縱使時光停佇於無盡午茶，那聲清脆滴答仍溫柔牽引著你的每一步。",
                "纵使时光停伫于无尽午茶，那声清脆滴答仍温柔牵引着你的每一步。");
        addTri("advancement.sakuramemorial.alice_in_wonderland.wonderland_feast.title", zhCn, zhTw,
                "Royal Tea-Party Feast", "永不散席的午茶饗宴", "永不散席的午茶盛宴");
        addTri("advancement.sakuramemorial.alice_in_wonderland.wonderland_feast.description", zhCn, zhTw,
                "Raise a porcelain cup beneath twilight boughs — every sweet crumb tastes of an unbirthday song.",
                "於暮色花陰下舉起瓷杯，每一口溫熱佳餚，都哼唱著非生日的快樂歌謠。",
                "于暮色花阴下举起瓷杯，每一口温热佳肴，都哼唱着非生日的快乐歌谣。");
        addTri("advancement.sakuramemorial.alice_in_wonderland.chess_promotion.title", zhCn, zhTw,
                "Eighth-Rank Promotion", "第八格的加冕圓舞", "第八格的加冕圆舞");
        addTri("advancement.sakuramemorial.alice_in_wonderland.chess_promotion.description", zhCn, zhTw,
                "Cross ivory and onyx without looking back, and watch a humble pawn blossom beneath a white crown.",
                "踏過象牙與黑曜石的長階，在棋盤盡頭接過屬於自己的銀白加冕。",
                "踏过象牙与黑曜石的长阶，在棋盘尽头接过属于自己的银白加冕。");
        addTri("advancement.sakuramemorial.alice_in_wonderland.wonderland_ae2.title", zhCn, zhTw,
                "Wonderland Automation", "鏡花與星盤的交響", "镜花与星盘的交响");
        addTri("advancement.sakuramemorial.alice_in_wonderland.wonderland_ae2.description", zhCn, zhTw,
                "Reflected patterns, hurried clocks, and painted skies — even fairy tales bow to elegant precision.",
                "鏡中樣板、急行懷錶與四色天象，連童話也悄悄染上了精巧的秩序。",
                "镜中样板、急行怀表与四色天象，连童话也悄悄染上了精巧的秩序。");
        addTri("advancement.sakuramemorial.alice_in_wonderland.vorpal_sword.title", zhCn, zhTw,
                "Snicker-Snack!", "林間的嗤啦清鳴", "林间的嗤啦清鸣");
        addTri("advancement.sakuramemorial.alice_in_wonderland.vorpal_sword.description", zhCn, zhTw,
                "Through the dark Tumtum woods, a silver blade hums a tale of eyes of flame and gallant return.",
                "穿越幽深的奇想木林，銀鋒輕吟著烈焰雙瞳與凱旋歸途的古詩。",
                "穿越幽深的奇想木林，银锋轻吟着烈焰双瞳与凯旋归途的古诗。");
        addTri("advancement.sakuramemorial.alice_in_wonderland.queen_of_hearts.title", zhCn, zhTw,
                "Off With Her Crown!", "紅心落幕，夢醒薔薇", "红心落幕，梦醒蔷薇");
        addTri("advancement.sakuramemorial.alice_in_wonderland.queen_of_hearts.description", zhCn, zhTw,
                "Beneath a storm of painted roses and flying cards, the proud Queen bows — and the garden falls silent at last.",
                "在飛牌與落紅交織的穹頂下，驕傲的紅心終於低頭，喧囂的庭園重歸溫柔靜謐。",
                "在飞牌与落红交织的穹顶下，骄傲的红心终于低头，喧嚣的庭园重归温柔静谧。");
    }

    private static final java.util.Set<String> ALICE_WONDERLAND_ITEM_PATHS = java.util.Set.of(
            "wonderland_tea", "eat_me_cake", "drink_me_bottle",
            "card_soldier_spawn_egg", "cheshire_cat_spawn_egg",
            "mad_hatter_spawn_egg", "march_hare_spawn_egg", "blue_caterpillar_spawn_egg",
            "queen_summon_seal", "heart_sovereign_core", "queen_of_hearts_spawn_egg",
            "jabberwock_scale", "jabberwock_eye", "vorpal_sword", "white_queen_crown_charm",
            "flamingo_mallet", "hedgehog_ball",
            "jabberwock_spawn_egg", "chess_piece_spawn_egg", "tweedle_twin_spawn_egg",
            "humpty_dumpty_spawn_egg", "dormouse_spawn_egg", "dodo_spawn_egg",
            "white_rabbit_pocket_watch", "wonderland_music_disc", "beautiful_soup",
            "mock_turtle_spawn_egg", "gryphon_spawn_egg", "white_queen_spawn_egg", "red_queen_spawn_egg",
            "looking_glass_binding_mirror", "cheshire_phase_linker", "chrono_weather_staff",
            "raw_wonderland_hare", "cooked_wonderland_hare",
            "raw_dodo_meat", "cooked_dodo_meat",
            "raw_mock_turtle_meat", "cooked_mock_turtle_meat",
            "raw_gryphon_meat", "cooked_gryphon_meat",
            "raw_wonderland_morsel", "cooked_wonderland_morsel",
            "raw_jabberwock_meat", "cooked_jabberwock_meat",
            "queen_stolen_berry_tart", "mad_tea_glazed_hare",
            "caucus_herb_roast_dodo", "tulgey_mushroom_gryphon_stew",
            "royal_jabberwock_banquet"
    );

    private static boolean isAliceWonderlandItemPath(String path) {
        return ALICE_WONDERLAND_ITEM_PATHS.contains(path);
    }

    private static final java.util.Set<String> ALICE_WONDERLAND_BLOCK_PATHS = java.util.Set.of(
            "wonderland_grass_block", "wonderland_soil", "wonderland_stone", "wonderland_cobblestone",
            "wonderland_stone_bricks", "wonderland_stone_brick_stairs", "wonderland_stone_brick_slab", "wonderland_stone_brick_wall",
            "looking_glass_ore", "sakura_ore", "glacial_ore", "astral_ore", "looking_glass_crystal_block",
            "tumtum_log", "stripped_tumtum_log", "tumtum_wood", "stripped_tumtum_wood",
            "tumtum_planks", "tumtum_stairs", "tumtum_slab", "tumtum_fence", "tumtum_fence_gate", "tumtum_door", "tumtum_trapdoor",
            "tumtum_leaves", "tea_blossom_leaves", "tumtum_sapling", "tea_blossom_sapling",
            "wonderland_blue_mushroom_block", "wonderland_pink_mushroom_block", "wonderland_mushroom_stem", "wonderland_spore_lantern",
            "wonderland_blue_mushroom", "wonderland_pink_mushroom", "royal_hedge",
            "wonderland_white_rose", "wonderland_painted_rose", "wonderland_red_rose",
            "ivory_chess_tile", "ivory_chess_stairs", "ivory_chess_slab", "ivory_chess_wall", "ivory_chess_pillar",
            "onyx_chess_tile", "onyx_chess_stairs", "onyx_chess_slab", "onyx_chess_wall", "onyx_chess_pillar",
            "card_suit_heart_block", "card_suit_spade_block", "card_suit_diamond_block", "card_suit_club_block",
            "heart_palace_lamp", "looking_glass_block", "looking_glass_anchor",
            "queen_trial_altar", "queen_of_hearts_trophy", "chess_promotion_pedestal",
            "wonderland_keyhole_door",
            "white_rabbit_plush", "royal_rose_teaset", "author_fumo",
            "riuri_fumo", "shiori_fumo", "vivian_fumo", "frostella_fumo",
            "aya_fumo", "ann_fumo", "freynia_fumo",
            "shadow_mistress_fumo", "yinxin_fumo", "artemis_fumo", "flaming_spirit_fumo",
            "mercenary_f_fumo", "gina_fumo", "zhimeng_fumo", "edith_fumo", "icy_fumo",
            "twin_star_quantum_bridge",
            "looking_glass_pattern_provider", "cheshire_phase_connector",
            "chrono_watch_accelerator", "four_suit_celestial_anchor"
    );

    private static boolean isAliceWonderlandBlockPath(String path) {
        return ALICE_WONDERLAND_BLOCK_PATHS.contains(path);
    }
}
