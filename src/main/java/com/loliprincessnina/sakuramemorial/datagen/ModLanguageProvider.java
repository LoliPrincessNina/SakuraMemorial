package com.loliprincessnina.sakuramemorial.datagen;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.block.ModBlocks;
import com.loliprincessnina.sakuramemorial.item.ModItems;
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
            if (path.equals("sakura_memorial_cell_housing")
                    || path.equals("creative_sakura_memorial_cell")
                    || path.startsWith("sakura_memorial_storage_")
                    || path.startsWith("portable_sakura_memorial_cell_")) {
                return;
            }
            add(item.get(), toItemDisplayName(path));
        });

        ModBlocks.ALL_BLOCKS.forEach(block -> {
            String path = block.getId().getPath();
            add(block.get(), toDisplayName(path));
        });

        add("gui.sakuramemorial.energy", "AE Energy: %s / %s AE");
        add("gui.sakuramemorial.grid_online", "ME Network: Online");
        add("gui.sakuramemorial.grid_offline", "ME Network: Offline");
        add("gui.sakuramemorial.fluid_input", "Input Fluid Tank");
        add("gui.sakuramemorial.fluid_output", "Output Fluid Tank");
        add("gui.sakuramemorial.chemical_input", "Input Chemical Tank");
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
        add("gui.sakuramemorial.redstone.high", "Active High");
        add("gui.sakuramemorial.redstone.low", "Active Low");
        add("gui.sakuramemorial.redstone.pulse", "Pulse Trigger");
        add("gui.sakuramemorial.whitelist.title", "Recipe Whitelist (16 Slots)");
        add("gui.sakuramemorial.whitelist.active", "Active (default matching overridden)");
        add("gui.sakuramemorial.whitelist.inactive", "Empty (using default pre-sorted matching)");
        add("gui.sakuramemorial.whitelist.empty_slot", "Empty Whitelist Slot");
        add("gui.sakuramemorial.whitelist.slot_hint", "Left-Click: Set / Right-Click: Clear / JEI Drag");
        add("gui.sakuramemorial.auto_balance.on", "Auto-Balance: ON");
        add("gui.sakuramemorial.auto_balance.off", "Auto-Balance: OFF");
        add("tooltip.sakuramemorial.common.on", "ON");
        add("tooltip.sakuramemorial.common.off", "OFF");
        add("tooltip.sakuramemorial.machine.saved_config", "Saved Configuration");
        add("tooltip.sakuramemorial.machine.whitelist_count", "Whitelist: %s/%s");
        add("tooltip.sakuramemorial.machine.hold_shift", "Hold [Shift] for details");
        add("tooltip.sakuramemorial.machine.io_summary", "IO: %s sides | Auto-In: %s | Auto-Out: %s");
        add("tooltip.sakuramemorial.machine.stored_items", "Stored Items:");
        add("tooltip.sakuramemorial.machine.stored_fluids", "Stored Fluids:");
        add("tooltip.sakuramemorial.machine.more_entries", "  ... and %s more");
        add("gui.sakuramemorial.memory_card.title", "Sakura Memory Card Configuration");
        add("gui.sakuramemorial.memory_card.section_sync", "Sync Options:");
        add("gui.sakuramemorial.memory_card.sync_io", "IO Config");
        add("gui.sakuramemorial.memory_card.sync_whitelist", "Whitelist");
        add("gui.sakuramemorial.memory_card.sync_redstone", "Redstone Mode");
        add("gui.sakuramemorial.memory_card.sync_auto_balance", "Auto-Balance");
        add("gui.sakuramemorial.memory_card.chain_toggle", "Chain Paste Mode (Right-Click)");
        add("gui.sakuramemorial.memory_card.chain_hint", "Ctrl + Right-Click always triggers BFS chain paste");
        add("gui.sakuramemorial.memory_card.chain_limit", "Chain Limit");
        add("gui.sakuramemorial.memory_card.chain_limit_label", "Max Chain Targets (%s - %s):");
        add("gui.sakuramemorial.memory_card.chain_limit_value", "Limit: %s machines");
        add("tooltip.sakuramemorial.memory_card.stored", "Stored Config: %s");
        add("tooltip.sakuramemorial.memory_card.empty", "No Configuration Stored");
        add("tooltip.sakuramemorial.memory_card.sync_items", "Sync: %s");
        add("tooltip.sakuramemorial.memory_card.chain_status", "Chain Paste: %s (Max: %s)");
        add("tooltip.sakuramemorial.memory_card.hint_gui", "Shift + Right-Click Air: Open Config GUI");
        add("tooltip.sakuramemorial.memory_card.hint_use", "Shift+RC Machine: Save | RC: Paste | Ctrl+RC: BFS Chain");
        add("message.sakuramemorial.memory_card.saved", "Saved configuration from %s");
        add("message.sakuramemorial.memory_card.no_config", "Sakura Memory Card has no saved configuration");
        add("message.sakuramemorial.memory_card.no_sync_option", "No sync options are enabled on the card");
        add("message.sakuramemorial.memory_card.applied_single", "Applied configuration to 1 machine");
        add("message.sakuramemorial.memory_card.applied_chain", "Chain paste complete: configured %s machines");
        add("gui.sakuramemorial.exact_count", "Amount: %s");
        add("gui.sakuramemorial.not_consumed", "Not Consumed");
        add("jei.sakuramemorial.collapsor.any_item", "Any Item (excluding Matter Ball, Singularity, Singularity Cube)");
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
        add("gui.sakuramemorial.output_chance", "Chance: %s");
        add("gui.sakuramemorial.slot.dreamweaver_multiplication.title", "Multiplication Card Slot");
        add("gui.sakuramemorial.slot.dreamweaver_multiplication.desc", "Accepts: Multiplication Card (Data Energistics)");
        add("gui.sakuramemorial.slot.dreamweaver_lightning.title", "Lightning Collapse Matrix Slot");
        add("gui.sakuramemorial.slot.dreamweaver_lightning.desc", "Accepts: Lightning Collapse Matrix (AE2LT)");
        add("gui.sakuramemorial.jade.drive_slots", "Cells: %s / %s");
        add("config.jade.plugin_sakuramemorial.machine_info", "Sakura Machine Info");
        add("config.jade.plugin_sakuramemorial.drive_info", "Sakura Drive Info");
        add("config.jade.plugin_sakuramemorial.energy_cell_info", "Sakura Energy Cell Info");
        add("gui.sakuramemorial.energy_cell.stored", "Stored: %s / %s AE (%s)");
        add("gui.sakuramemorial.jade.gen_rate", "Generation: %s AE/t");
        add("gui.sakuramemorial.jade.gen_parallel", "Active Fuel Batch: %sx");
        add("gui.sakuramemorial.jade.gen_burn", "Burn Remaining: %s ticks");
        add("gui.sakuramemorial.jade.gen_fluid", "Fuel Fluid: %s (%s mB)");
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
        add("gui.sakuramemorial.open_guide", "Open Guide");
        add("item.sakuramemorial.guide", "Sakura Memorial Guide");
        add("tooltip.sakuramemorial.guide", "In-game handbook for AE2: Sakura Memorial");
        add("gui.sakuramemorial.chemical_disabled", "Disabled (Mekanism not installed)");
        add("gui.sakuramemorial.requires_mekanism", "Requires Mekanism");
        add("key_type.sakuramemorial.memorial_key", "Special Materials");
        add("ae_key.sakuramemorial.sakura_memorial", "Sakura Memorial");
        add("ae_key.sakuramemorial.chrono_echo", "Chrono Echo");
        add("ae_key.sakuramemorial.ethereal_haze", "Ethereal Haze");
        add("ae_key.sakuramemorial.weeping_rime", "Weeping Rime");
        add("ae_key.sakuramemorial.abyssal_dread", "Abyssal Dread");
        add("ae_key.sakuramemorial.vitality_prima", "Vitality Prima");
        add("ae_key.sakuramemorial.blight_ichor", "Blight Ichor");
        add("ae_key.sakuramemorial.radiant_gleam", "Radiant Gleam");
        add("ae_key.sakuramemorial.genesis_quintessence", "Genesis Quintessence");
        add("tooltip.sakuramemorial.ae_key.no_usage", "No acquisition method or usage yet");
        add("tooltip.sakuramemorial.ae_key.sakura_memorial", "Used in Sakura Dreamweaver default recipes (Sakura Memorial Alloy / Block)");
        add("tooltip.sakuramemorial.ae_key.chrono_echo", "Forbidden & Arcanus Experience (1:1) — Converted in Dreamweaver; used in Hephaestus Forge");
        add("tooltip.sakuramemorial.ae_key.abyssal_dread", "Forbidden & Arcanus Souls (1 Soul = 10) — Converted in Dreamweaver; used in Hephaestus Forge");
        add("tooltip.sakuramemorial.ae_key.vitality_prima", "Forbidden & Arcanus Blood (1:1) — Converted in Dreamweaver; used in Hephaestus Forge");
        add("tooltip.sakuramemorial.ae_key.radiant_gleam", "Forbidden & Arcanus Aureal (1:1) — Converted in Dreamweaver; used in Hephaestus Forge");
        add("tooltip.sakuramemorial.ae_key.genesis_quintessence", "Ars Nouveau Source (1:1) — Extracted from Source Jars via Import Bus, or converted 1:1 from Ars Energistique SourceKey in Dreamweaver");
        add("tooltip.sakuramemorial.storage_cell.whitelist", "Exclusively stores Sakura Memorial AE Keys");
        add("tooltip.sakuramemorial.creative_cell.desc", "Creative-only: infinitely provides all Sakura Memorial AE Keys");
        add("tooltip.sakuramemorial.creative_cell.dynamic", "Automatically includes any newly added mod AE Keys");
        add("item.sakuramemorial.sakura_memorial_cell_housing", "Sakura Memorial Cell Housing");
        add("item.sakuramemorial.creative_sakura_memorial_cell", "Creative Sakura Memorial Cell");
        for (com.loliprincessnina.sakuramemorial.item.cell.SakuraStorageTier tier : com.loliprincessnina.sakuramemorial.item.cell.SakuraStorageTier.values()) {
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
        add("fluid_type.sakuramemorial.molten_sakura", "Molten Sakura");
        add("fluid.sakuramemorial.molten_sakura", "Molten Sakura");
        add("block.sakuramemorial.molten_sakura_fluid_block", "Molten Sakura");
        add("fluid_type.sakuramemorial.molten_astral", "Molten Astral");
        add("fluid.sakuramemorial.molten_astral", "Molten Astral");
        add("block.sakuramemorial.molten_astral_fluid_block", "Molten Astral");
        add("fluid_type.sakuramemorial.molten_sakura_memorial", "Molten Sakura Memorial");
        add("fluid.sakuramemorial.molten_sakura_memorial", "Molten Sakura Memorial");
        add("block.sakuramemorial.molten_sakura_memorial_fluid_block", "Molten Sakura Memorial");

        // Memorial Staff
        add("tooltip.sakuramemorial.memorial_staff.energy", "Stored Energy: %s / %s AE");
        add("tooltip.sakuramemorial.memorial_staff.desc", "Can harvest specific blocks via Right-Click or Shift + Right-Click");
        add("message.sakuramemorial.memorial_staff.no_energy", "Not enough AE energy (requires 10,000 AE)");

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
        add("gui.sakuramemorial.slot.ae_output.title", "AE Output Card Slot");
        add("gui.sakuramemorial.slot.upgrade.title", "Upgrade Slot");
        add("gui.sakuramemorial.slot.upgrade.accepts", "Supported Upgrades:");
        add("gui.sakuramemorial.slot.upgrade.entry", "• %s (Max: %s)");
        add("gui.sakuramemorial.slot.upgrade.cat.acceleration", "Acceleration Cards");
        add("gui.sakuramemorial.slot.upgrade.cat.parallel", "Parallel Cards");
        add("gui.sakuramemorial.slot.upgrade.cat.energy", "Energy Cards");
        add("gui.sakuramemorial.slot.upgrade.cat.capacity", "Capacity Cards");
        add("tooltip.sakuramemorial.upgrade.supported_machines", "Supported Machines:");
        add("tooltip.sakuramemorial.module.compatible_machines", "Compatible Machine: %s");
        add("tooltip.sakuramemorial.fusion_module.energy_overdrive", "With 1+ Paradox Infinite Energy Card in the Sakura Fabricator: energy buffer becomes %s AE");

        addDualModuleTranslations(false, false);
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
        translations.put("block.sakuramemorial.sakura_block", "繁樱块");
        translations.put("block.sakuramemorial.galvanized_sakura_block", "凝能繁樱块");
        translations.put("block.sakuramemorial.sakura_crystal_block", "繁樱水晶块");
        translations.put("block.sakuramemorial.damaged_budding_sakura_crystal", "破损的繁樱水晶母岩");
        translations.put("block.sakuramemorial.chipped_budding_sakura_crystal", "开裂的繁樱水晶母岩");
        translations.put("block.sakuramemorial.flawed_budding_sakura_crystal", "有瑕的繁樱水晶母岩");
        translations.put("block.sakuramemorial.flawless_budding_sakura_crystal", "无瑕的繁樱水晶母岩");
        translations.put("block.sakuramemorial.small_sakura_crystal_bud", "小型繁樱水晶芽");
        translations.put("block.sakuramemorial.medium_sakura_crystal_bud", "中型繁樱水晶芽");
        translations.put("block.sakuramemorial.large_sakura_crystal_bud", "大型繁樱水晶芽");
        translations.put("block.sakuramemorial.sakura_crystal_cluster", "繁樱水晶簇");
        translations.put("block.sakuramemorial.sakura_pearl_block", "繁樱珍珠块");
        translations.put("block.sakuramemorial.sakura_memorial_block", "繁樱幻忆块");
        translations.put("block.sakuramemorial.sakura_riuri", "繁樱琉璃");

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

        // 寶石
        translations.put("item.sakuramemorial.sakura_crystal", "繁樱水晶");
        translations.put("item.sakuramemorial.galvanized_sakura_crystal", "凝能繁樱水晶");
        translations.put("item.sakuramemorial.sakura_pearl", "繁樱珍珠");
        translations.put("item.sakuramemorial.galvanized_sakura_pearl", "凝能繁樱珍珠");

        // 電路
        translations.put("item.sakuramemorial.printed_enlightened_astral_circuit", "印刷辉光星宇电路");
        translations.put("item.sakuramemorial.printed_sakura_memorial_circuit", "印刷繁樱幻忆电路");
        translations.put("item.sakuramemorial.sakura_memorial_processor", "繁樱幻忆处理器");

        // 染料
        translations.put("item.sakuramemorial.sakura_dye", "繁樱染料");

        // 硬币
        translations.put("item.sakuramemorial.copper_coin", "铜硬币");
        translations.put("item.sakuramemorial.iron_coin", "铁硬币");
        translations.put("item.sakuramemorial.gold_coin", "金硬币");
        translations.put("item.sakuramemorial.diamond_coin", "钻石硬币");
        translations.put("item.sakuramemorial.netherite_coin", "下界合金硬币");
        translations.put("item.sakuramemorial.sakura_memorial_coin", "繁樱幻忆硬币");

        // 流体与流体桶
        translations.put("fluid_type.sakuramemorial.magma", "熔融岩浆");
        translations.put("fluid.sakuramemorial.magma", "熔融岩浆");
        translations.put("block.sakuramemorial.magma_fluid_block", "熔融岩浆");
        translations.put("fluid_type.sakuramemorial.slime", "熔融黏液");
        translations.put("fluid.sakuramemorial.slime", "熔融黏液");
        translations.put("block.sakuramemorial.slime_fluid_block", "熔融黏液");
        translations.put("fluid_type.sakuramemorial.molten_sakura", "熔融繁樱");
        translations.put("fluid.sakuramemorial.molten_sakura", "熔融繁樱");
        translations.put("block.sakuramemorial.molten_sakura_fluid_block", "熔融繁樱");
        translations.put("fluid_type.sakuramemorial.molten_astral", "熔融星宇");
        translations.put("fluid.sakuramemorial.molten_astral", "熔融星宇");
        translations.put("block.sakuramemorial.molten_astral_fluid_block", "熔融星宇");
        translations.put("fluid_type.sakuramemorial.molten_sakura_memorial", "熔融繁樱幻忆");
        translations.put("fluid.sakuramemorial.molten_sakura_memorial", "熔融繁樱幻忆");
        translations.put("block.sakuramemorial.molten_sakura_memorial_fluid_block", "熔融繁樱幻忆");
        translations.put("item.sakuramemorial.magma_bucket", "熔融岩浆桶");
        translations.put("item.sakuramemorial.slime_bucket", "熔融黏液桶");
        translations.put("item.sakuramemorial.molten_sakura_bucket", "熔融繁樱桶");
        translations.put("item.sakuramemorial.molten_astral_bucket", "熔融星宇桶");
        translations.put("item.sakuramemorial.molten_sakura_memorial_bucket", "熔融繁樱幻忆桶");

        // 新增基础元件与材料
        translations.put("item.sakuramemorial.sakura_card", "繁樱卡");
        translations.put("item.sakuramemorial.sakura_memorial_card", "繁樱幻忆卡");
        translations.put("block.sakuramemorial.sakura_memorial_riuri", "繁樱幻忆琉璃");
        translations.put("block.sakuramemorial.sakura_machine_core", "繁樱机器核心");
        translations.put("block.sakuramemorial.sakura_memorial_machine_core", "繁樱幻忆机器核心");

        // 机器升级卡
        translations.put("item.sakuramemorial.acceleration_card", "加速卡");
        translations.put("item.sakuramemorial.advanced_acceleration_card", "高级加速卡");
        translations.put("item.sakuramemorial.elite_acceleration_card", "精英加速卡");
        translations.put("item.sakuramemorial.ultimate_acceleration_card", "终极加速卡");
        translations.put("item.sakuramemorial.absolute_acceleration_card", "绝对加速卡");
        translations.put("item.sakuramemorial.supreme_acceleration_card", "至尊加速卡");
        translations.put("item.sakuramemorial.cosmic_acceleration_card", "寰宇支配加速卡");
        translations.put("item.sakuramemorial.infinite_acceleration_card", "悖论无限加速卡");
        translations.put("item.sakuramemorial.energy_card", "能量卡");
        translations.put("item.sakuramemorial.advanced_energy_card", "高级能量卡");
        translations.put("item.sakuramemorial.elite_energy_card", "精英能量卡");
        translations.put("item.sakuramemorial.ultimate_energy_card", "终极能量卡");
        translations.put("item.sakuramemorial.absolute_energy_card", "绝对能量卡");
        translations.put("item.sakuramemorial.supreme_energy_card", "至尊能量卡");
        translations.put("item.sakuramemorial.cosmic_energy_card", "寰宇支配能量卡");
        translations.put("item.sakuramemorial.infinite_energy_card", "悖论无限能量卡");
        translations.put("item.sakuramemorial.capacity_card", "容量卡");
        translations.put("item.sakuramemorial.advanced_capacity_card", "高级容量卡");
        translations.put("item.sakuramemorial.elite_capacity_card", "精英容量卡");
        translations.put("item.sakuramemorial.ultimate_capacity_card", "终极容量卡");
        translations.put("item.sakuramemorial.absolute_capacity_card", "绝对容量卡");
        translations.put("item.sakuramemorial.supreme_capacity_card", "至尊容量卡");
        translations.put("item.sakuramemorial.cosmic_capacity_card", "寰宇支配容量卡");
        translations.put("item.sakuramemorial.infinite_capacity_card", "悖论无限容量卡");
        translations.put("item.sakuramemorial.parallel_card", "并行卡");
        translations.put("item.sakuramemorial.advanced_parallel_card", "高级并行卡");
        translations.put("item.sakuramemorial.elite_parallel_card", "精英并行卡");
        translations.put("item.sakuramemorial.ultimate_parallel_card", "终极并行卡");
        translations.put("item.sakuramemorial.absolute_parallel_card", "绝对并行卡");
        translations.put("item.sakuramemorial.supreme_parallel_card", "至尊并行卡");
        translations.put("item.sakuramemorial.cosmic_parallel_card", "寰宇支配并行卡");
        translations.put("item.sakuramemorial.infinite_parallel_card", "悖论无限并行卡");
        translations.put("item.sakuramemorial.ae_output_card", "AE输出卡");

        // 功能模块
        translations.put("item.sakuramemorial.memorial_staff", "幻忆手杖");
        translations.put("item.sakuramemorial.sakura_placeholder", "繁樱占位符");
        translations.put("item.sakuramemorial.sakura_memory_card", "繁樱幻忆卡");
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
        translations.put("block.sakuramemorial.basic_sakura_memorial_energy_cell", "基础繁樱幻忆能源元件");
        translations.put("block.sakuramemorial.advanced_sakura_memorial_energy_cell", "高级繁樱幻忆能源元件");
        translations.put("block.sakuramemorial.elite_sakura_memorial_energy_cell", "精英繁樱幻忆能源元件");
        translations.put("block.sakuramemorial.ultimate_sakura_memorial_energy_cell", "终极繁樱幻忆能源元件");
        translations.put("block.sakuramemorial.absolute_sakura_memorial_energy_cell", "绝对繁樱幻忆能源元件");
        translations.put("block.sakuramemorial.supreme_sakura_memorial_energy_cell", "至尊繁樱幻忆能源元件");
        translations.put("block.sakuramemorial.cosmic_sakura_memorial_energy_cell", "寰宇支配繁樱幻忆能源元件");
        translations.put("block.sakuramemorial.infinite_sakura_memorial_energy_cell", "悖论无限繁樱幻忆能源元件");
        translations.put("config.jade.plugin_sakuramemorial.energy_cell_info", "繁樱能源元件信息");
        translations.put("gui.sakuramemorial.energy_cell.stored", "已存储: %s / %s AE (%s)");
        translations.put("gui.sakuramemorial.jade.gen_rate", "当前发电: %s AE/t");
        translations.put("gui.sakuramemorial.jade.gen_parallel", "并行燃烧份数: %sx");
        translations.put("gui.sakuramemorial.jade.gen_burn", "剩余燃烧时间: %s ticks");
        translations.put("gui.sakuramemorial.jade.gen_fluid", "燃料流体: %s (%s mB)");
        translations.put("gui.sakuramemorial.slot.generator_fuel.title", "固体燃料槽");
        translations.put("gui.sakuramemorial.slot.generator_fuel.desc", "可放入任意固体燃料（煤炭、木炭、烈焰棒等）");
        translations.put("gui.sakuramemorial.slot.generator_fuel.no_bucket", "拒绝桶装燃料与容器物品，请使用左侧流体槽");
        translations.put("tooltip.sakuramemorial.memorial_staff.energy", "储存能量: %s / %s AE");
        translations.put("tooltip.sakuramemorial.memorial_staff.desc", "可以通过右键或潜行右键采集特定方块");
        translations.put("message.sakuramemorial.memorial_staff.no_energy", "AE 能量不足（需要 10,000 AE）");
        translations.put("gui.sakuramemorial.slot.function.title", "功能槽");
        translations.put("gui.sakuramemorial.slot.function.accepts", "可放入的模块 / 模具：");
        translations.put("gui.sakuramemorial.slot.function.molds", "各类成型 / 打包 / 拆解模具");
        translations.put("gui.sakuramemorial.slot.function.presses", "压印模板（AE2 与繁樱幻忆）");
        translations.put("gui.sakuramemorial.slot.function.world_triggers", "装满的流体桶 / 微型 TNT");
        translations.put("gui.sakuramemorial.slot.function.more", "……以及其余 %s 种模块");
        translations.put("gui.sakuramemorial.slot.tool.title", "工具槽");
        translations.put("gui.sakuramemorial.slot.tool.desc", "可放入任意原版或模组工具（镐、斧、锹、锄、剪刀、AIOT/Paxel、通用机械工具等）");
        translations.put("gui.sakuramemorial.slot.tool.no_cost", "不消耗工具耐久，也不消耗工具自身电量（FE / J / AE）");
        translations.put("gui.sakuramemorial.slot.ae_output.title", "AE 输出卡槽");
        translations.put("gui.sakuramemorial.slot.upgrade.title", "升级卡槽");
        translations.put("gui.sakuramemorial.slot.upgrade.accepts", "支持的升级卡：");
        translations.put("gui.sakuramemorial.slot.upgrade.entry", "• %s（上限：%s 张）");
        translations.put("gui.sakuramemorial.slot.upgrade.cat.acceleration", "加速卡系列");
        translations.put("gui.sakuramemorial.slot.upgrade.cat.parallel", "并行卡系列");
        translations.put("gui.sakuramemorial.slot.upgrade.cat.energy", "能量卡系列");
        translations.put("gui.sakuramemorial.slot.upgrade.cat.capacity", "容量卡系列");
        translations.put("tooltip.sakuramemorial.upgrade.supported_machines", "可放入机器：");
        translations.put("tooltip.sakuramemorial.module.compatible_machines", "适配机器：%s");
        translations.put("tooltip.sakuramemorial.fusion_module.energy_overdrive", "繁樱构筑仪装有至少 1 张悖论无限级能量卡时：电量上限提升至 %s AE");
        translations.put("gui.sakuramemorial.chemical_input", "化学品输入槽");
        translations.put("gui.sakuramemorial.chemical_output", "化学品输出槽");
        translations.put("gui.sakuramemorial.priority", "优先级");
        translations.put("gui.sakuramemorial.export_input_ae", "将输入栏输出至 AE 网络");
        translations.put("gui.sakuramemorial.export_output_ae", "将输出栏输出至 AE 网络");
        translations.put("gui.sakuramemorial.ae_export_priority.ae_first", "导出优先：优先输出至 ME 网络");
        translations.put("gui.sakuramemorial.ae_export_priority.io_first", "导出优先：优先尊重机器侧面 IO");
        translations.put("gui.sakuramemorial.ae_export_priority.hint", "点击切换导出优先级");
        translations.put("gui.sakuramemorial.clear_tank", "清空槽位");
        translations.put("gui.sakuramemorial.clear_tank.confirm", "再次点击以确认清空");
        translations.put("gui.sakuramemorial.clear_tank.shift_hint", "Shift + 左键极速清空");
        translations.put("gui.sakuramemorial.redstone.title", "红石模式：%s");
        translations.put("gui.sakuramemorial.redstone.hint", "左键/右键循环切换");
        translations.put("gui.sakuramemorial.redstone.ignore", "忽略");
        translations.put("gui.sakuramemorial.redstone.high", "高电平工作");
        translations.put("gui.sakuramemorial.redstone.low", "低电平工作");
        translations.put("gui.sakuramemorial.redstone.pulse", "脉冲触发");
        translations.put("gui.sakuramemorial.whitelist.title", "配方白名单（16 格）");
        translations.put("gui.sakuramemorial.whitelist.active", "已启用（已屏蔽默认匹配）");
        translations.put("gui.sakuramemorial.whitelist.inactive", "未配置（使用全局预排序默认匹配）");
        translations.put("gui.sakuramemorial.whitelist.empty_slot", "空白名单槽位");
        translations.put("gui.sakuramemorial.whitelist.slot_hint", "左键设定/替换 | 右键清空 | 支持 JEI 拖放");
        translations.put("gui.sakuramemorial.auto_balance.on", "自动均分：开启");
        translations.put("gui.sakuramemorial.auto_balance.off", "自动均分：关闭");
        translations.put("tooltip.sakuramemorial.common.on", "开启");
        translations.put("tooltip.sakuramemorial.common.off", "关闭");
        translations.put("tooltip.sakuramemorial.machine.saved_config", "已保存配置");
        translations.put("tooltip.sakuramemorial.machine.whitelist_count", "白名单: %s/%s");
        translations.put("tooltip.sakuramemorial.machine.hold_shift", "按住 [Shift] 查看详情");
        translations.put("tooltip.sakuramemorial.machine.io_summary", "IO 配置: %s 面 | 自动输入: %s | 自动输出: %s");
        translations.put("tooltip.sakuramemorial.machine.stored_items", "内部物品:");
        translations.put("tooltip.sakuramemorial.machine.stored_fluids", "内部流体:");
        translations.put("tooltip.sakuramemorial.machine.more_entries", "  ……以及其他 %s 项");
        translations.put("gui.sakuramemorial.memory_card.title", "繁樱幻忆卡配置");
        translations.put("gui.sakuramemorial.memory_card.section_sync", "选择同步项目：");
        translations.put("gui.sakuramemorial.memory_card.sync_io", "IO 配置");
        translations.put("gui.sakuramemorial.memory_card.sync_whitelist", "白名单");
        translations.put("gui.sakuramemorial.memory_card.sync_redstone", "红石模式");
        translations.put("gui.sakuramemorial.memory_card.sync_auto_balance", "自动均分");
        translations.put("gui.sakuramemorial.memory_card.chain_toggle", "开启连锁粘贴（右键自动连锁）");
        translations.put("gui.sakuramemorial.memory_card.chain_hint", "Ctrl + 右键机器始终触发 BFS 连锁粘贴");
        translations.put("gui.sakuramemorial.memory_card.chain_limit", "连锁上限");
        translations.put("gui.sakuramemorial.memory_card.chain_limit_label", "单次连锁上限 (%s - %s)：");
        translations.put("gui.sakuramemorial.memory_card.chain_limit_value", "上限: %s 台");
        translations.put("tooltip.sakuramemorial.memory_card.stored", "已保存配置: %s");
        translations.put("tooltip.sakuramemorial.memory_card.empty", "尚未保存机器配置");
        translations.put("tooltip.sakuramemorial.memory_card.sync_items", "同步项: %s");
        translations.put("tooltip.sakuramemorial.memory_card.chain_status", "连锁粘贴: %s (上限: %s 台)");
        translations.put("tooltip.sakuramemorial.memory_card.hint_gui", "Shift + 右键空气：打开配置界面");
        translations.put("tooltip.sakuramemorial.memory_card.hint_use", "Shift+右键保存 | 右键粘贴 | Ctrl+右键 BFS 连锁");
        translations.put("message.sakuramemorial.memory_card.saved", "已保存 %s 的配置");
        translations.put("message.sakuramemorial.memory_card.no_config", "繁樱幻忆卡尚未保存配置");
        translations.put("message.sakuramemorial.memory_card.no_sync_option", "未勾选任何同步项目");
        translations.put("message.sakuramemorial.memory_card.applied_single", "已将配置套用至 1 台机器");
        translations.put("message.sakuramemorial.memory_card.applied_chain", "连锁粘贴完成：已配置 %s 台机器");
        translations.put("gui.sakuramemorial.exact_count", "精确数量: %s");
        translations.put("gui.sakuramemorial.not_consumed", "不消耗");
        translations.put("jei.sakuramemorial.collapsor.any_item", "任意物品（排除物质球、奇点、奇点立方）");
        translations.put("jei.sakuramemorial.collapsor.any_fluid", "任意液体");
        translations.put("gui.sakuramemorial.show_recipes", "显示配方");
        translations.put("gui.sakuramemorial.jade.module", "功能模块: %s");
        translations.put("gui.sakuramemorial.jade.none", "无");
        translations.put("gui.sakuramemorial.jade.progress", "进度: %s");
        translations.put("gui.sakuramemorial.jade.recipe_label", "当前配方：");
        translations.put("gui.sakuramemorial.jade.recipe_text", "当前配方：%s");
        translations.put("gui.sakuramemorial.jade.remaining_time", "剩余时间：%s");
        translations.put("gui.sakuramemorial.jade.overclock_1t", "⚡ 超频 · 1t");
        translations.put("gui.sakuramemorial.jade.whitelist", "白名单已启用：%s/%s");
        translations.put("gui.sakuramemorial.output_chance", "产出概率：%s");
        translations.put("gui.sakuramemorial.slot.dreamweaver_multiplication.title", "倍增卡槽");
        translations.put("gui.sakuramemorial.slot.dreamweaver_multiplication.desc", "可放入：倍增卡（数据能源学）");
        translations.put("gui.sakuramemorial.slot.dreamweaver_lightning.title", "闪电坍缩矩阵槽");
        translations.put("gui.sakuramemorial.slot.dreamweaver_lightning.desc", "可放入：闪电坍缩矩阵（AE2LT）");
        translations.put("gui.sakuramemorial.jade.drive_slots", "存储元件: %s / %s");
        translations.put("config.jade.plugin_sakuramemorial.machine_info", "繁樱机器信息");
        translations.put("config.jade.plugin_sakuramemorial.drive_info", "繁樱驱动器信息");
        translations.put("gui.sakuramemorial.energy", "AE 能量: %s / %s AE");
        translations.put("gui.sakuramemorial.grid_online", "ME 网络: 在线");
        translations.put("gui.sakuramemorial.grid_offline", "ME 网络: 离线");
        translations.put("gui.sakuramemorial.fluid_input", "流体输入槽");
        translations.put("gui.sakuramemorial.fluid_output", "流体输出槽");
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
        translations.put("tooltip.sakuramemorial.guide", "AE2: 繁樱幻忆 游戏内百科手册");
        translations.put("gui.sakuramemorial.chemical_disabled", "未启用（未安装 Mekanism）");
        translations.put("gui.sakuramemorial.requires_mekanism", "需要安装 Mekanism");
        translations.put("key_type.sakuramemorial.memorial_key", "特殊材料");
        translations.put("ae_key.sakuramemorial.sakura_memorial", "繁樱幻忆");
        translations.put("ae_key.sakuramemorial.chrono_echo", "岁月残响");
        translations.put("ae_key.sakuramemorial.ethereal_haze", "缥缈薄霭");
        translations.put("ae_key.sakuramemorial.weeping_rime", "泣霜结晶");
        translations.put("ae_key.sakuramemorial.abyssal_dread", "冥渊梦魇");
        translations.put("ae_key.sakuramemorial.vitality_prima", "生机原质");
        translations.put("ae_key.sakuramemorial.blight_ichor", "腐蚀瘴髓");
        translations.put("ae_key.sakuramemorial.radiant_gleam", "圣辉流光");
        translations.put("ae_key.sakuramemorial.genesis_quintessence", "创世灵萃");
        translations.put("tooltip.sakuramemorial.ae_key.no_usage", "暂无获取途径与用途");
        translations.put("tooltip.sakuramemorial.ae_key.sakura_memorial", "用于繁樱织梦仪默认配方（繁樱幻忆合金／块）");
        translations.put("tooltip.sakuramemorial.ae_key.chrono_echo", "赫菲斯托斯锻炉经验（1:1）— 繁樱织梦仪转化，用于赫菲斯托斯锻炉");
        translations.put("tooltip.sakuramemorial.ae_key.abyssal_dread", "赫菲斯托斯锻炉灵魂（1 灵魂 = 10）— 繁樱织梦仪转化，用于赫菲斯托斯锻炉");
        translations.put("tooltip.sakuramemorial.ae_key.vitality_prima", "赫菲斯托斯锻炉鲜血（1:1）— 繁樱织梦仪转化，用于赫菲斯托斯锻炉");
        translations.put("tooltip.sakuramemorial.ae_key.radiant_gleam", "赫菲斯托斯锻炉辉光（1:1）— 繁樱织梦仪转化，用于赫菲斯托斯锻炉");
        translations.put("tooltip.sakuramemorial.ae_key.genesis_quintessence", "新生魔艺魔源（1:1）— 可用输入总线直抽魔源罐，或于安装应用新生魔艺时在织梦仪 1:1 转化");
        translations.put("tooltip.sakuramemorial.storage_cell.whitelist", "仅限存储繁樱幻忆专属 AE 键");
        translations.put("tooltip.sakuramemorial.creative_cell.desc", "创造模式专用：无限提供本模组所有繁樱幻忆 AE 键");
        translations.put("tooltip.sakuramemorial.creative_cell.dynamic", "自动包含未来新增的本模组 AE 键");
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
        for (com.loliprincessnina.sakuramemorial.item.cell.SakuraStorageTier tier : com.loliprincessnina.sakuramemorial.item.cell.SakuraStorageTier.values()) {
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
        translations.forEach(this::add);
        addDualModuleTranslations(true, false);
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
        translations.put("block.sakuramemorial.sakura_block", "繁櫻塊");
        translations.put("block.sakuramemorial.galvanized_sakura_block", "凝能繁櫻塊");
        translations.put("block.sakuramemorial.sakura_crystal_block", "繁櫻水晶塊");
        translations.put("block.sakuramemorial.damaged_budding_sakura_crystal", "破損的繁櫻水晶母岩");
        translations.put("block.sakuramemorial.chipped_budding_sakura_crystal", "開裂的繁櫻水晶母岩");
        translations.put("block.sakuramemorial.flawed_budding_sakura_crystal", "有瑕的繁櫻水晶母岩");
        translations.put("block.sakuramemorial.flawless_budding_sakura_crystal", "無瑕的繁櫻水晶母岩");
        translations.put("block.sakuramemorial.small_sakura_crystal_bud", "小型繁櫻水晶芽");
        translations.put("block.sakuramemorial.medium_sakura_crystal_bud", "中型繁櫻水晶芽");
        translations.put("block.sakuramemorial.large_sakura_crystal_bud", "大型繁櫻水晶芽");
        translations.put("block.sakuramemorial.sakura_crystal_cluster", "繁櫻水晶簇");
        translations.put("block.sakuramemorial.sakura_pearl_block", "繁櫻珍珠塊");
        translations.put("block.sakuramemorial.sakura_memorial_block", "繁櫻幻憶塊");
        translations.put("block.sakuramemorial.sakura_riuri", "繁櫻琉璃");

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

        // 寶石
        translations.put("item.sakuramemorial.sakura_crystal", "繁櫻水晶");
        translations.put("item.sakuramemorial.galvanized_sakura_crystal", "凝能繁櫻水晶");
        translations.put("item.sakuramemorial.sakura_pearl", "繁櫻珍珠");
        translations.put("item.sakuramemorial.galvanized_sakura_pearl", "凝能繁櫻珍珠");

        // 電路
        translations.put("item.sakuramemorial.printed_enlightened_astral_circuit", "印刷輝光星宇電路");
        translations.put("item.sakuramemorial.printed_sakura_memorial_circuit", "印刷繁櫻幻憶電路");
        translations.put("item.sakuramemorial.sakura_memorial_processor", "繁櫻幻憶處理器");

        // 染料
        translations.put("item.sakuramemorial.sakura_dye", "繁櫻染料");

        // 硬幣
        translations.put("item.sakuramemorial.copper_coin", "銅硬幣");
        translations.put("item.sakuramemorial.iron_coin", "鐵硬幣");
        translations.put("item.sakuramemorial.gold_coin", "金硬幣");
        translations.put("item.sakuramemorial.diamond_coin", "鑽石硬幣");
        translations.put("item.sakuramemorial.netherite_coin", "下界合金硬幣");
        translations.put("item.sakuramemorial.sakura_memorial_coin", "繁櫻幻憶硬幣");

        // 流體與流體桶
        translations.put("fluid_type.sakuramemorial.magma", "熔融岩漿");
        translations.put("fluid.sakuramemorial.magma", "熔融岩漿");
        translations.put("block.sakuramemorial.magma_fluid_block", "熔融岩漿");
        translations.put("fluid_type.sakuramemorial.slime", "熔融黏液");
        translations.put("fluid.sakuramemorial.slime", "熔融黏液");
        translations.put("block.sakuramemorial.slime_fluid_block", "熔融黏液");
        translations.put("fluid_type.sakuramemorial.molten_sakura", "熔融繁櫻");
        translations.put("fluid.sakuramemorial.molten_sakura", "熔融繁櫻");
        translations.put("block.sakuramemorial.molten_sakura_fluid_block", "熔融繁櫻");
        translations.put("fluid_type.sakuramemorial.molten_astral", "熔融星宇");
        translations.put("fluid.sakuramemorial.molten_astral", "熔融星宇");
        translations.put("block.sakuramemorial.molten_astral_fluid_block", "熔融星宇");
        translations.put("fluid_type.sakuramemorial.molten_sakura_memorial", "熔融繁櫻幻憶");
        translations.put("fluid.sakuramemorial.molten_sakura_memorial", "熔融繁櫻幻憶");
        translations.put("block.sakuramemorial.molten_sakura_memorial_fluid_block", "熔融繁櫻幻憶");
        translations.put("item.sakuramemorial.magma_bucket", "熔融岩漿桶");
        translations.put("item.sakuramemorial.slime_bucket", "熔融黏液桶");
        translations.put("item.sakuramemorial.molten_sakura_bucket", "熔融繁櫻桶");
        translations.put("item.sakuramemorial.molten_astral_bucket", "熔融星宇桶");
        translations.put("item.sakuramemorial.molten_sakura_memorial_bucket", "熔融繁櫻幻憶桶");

        // 新增基礎元件與材料
        translations.put("item.sakuramemorial.sakura_card", "繁櫻卡");
        translations.put("item.sakuramemorial.sakura_memorial_card", "繁櫻幻憶卡");
        translations.put("block.sakuramemorial.sakura_memorial_riuri", "繁櫻幻憶琉璃");
        translations.put("block.sakuramemorial.sakura_machine_core", "繁櫻機器核心");
        translations.put("block.sakuramemorial.sakura_memorial_machine_core", "繁櫻幻憶機器核心");

        // 機器升級卡
        translations.put("item.sakuramemorial.acceleration_card", "加速卡");
        translations.put("item.sakuramemorial.advanced_acceleration_card", "高級加速卡");
        translations.put("item.sakuramemorial.elite_acceleration_card", "精英加速卡");
        translations.put("item.sakuramemorial.ultimate_acceleration_card", "終極加速卡");
        translations.put("item.sakuramemorial.absolute_acceleration_card", "絕對加速卡");
        translations.put("item.sakuramemorial.supreme_acceleration_card", "至尊加速卡");
        translations.put("item.sakuramemorial.cosmic_acceleration_card", "寰宇支配加速卡");
        translations.put("item.sakuramemorial.infinite_acceleration_card", "悖論無限加速卡");
        translations.put("item.sakuramemorial.energy_card", "能量卡");
        translations.put("item.sakuramemorial.advanced_energy_card", "高級能量卡");
        translations.put("item.sakuramemorial.elite_energy_card", "精英能量卡");
        translations.put("item.sakuramemorial.ultimate_energy_card", "終極能量卡");
        translations.put("item.sakuramemorial.absolute_energy_card", "絕對能量卡");
        translations.put("item.sakuramemorial.supreme_energy_card", "至尊能量卡");
        translations.put("item.sakuramemorial.cosmic_energy_card", "寰宇支配能量卡");
        translations.put("item.sakuramemorial.infinite_energy_card", "悖論無限能量卡");
        translations.put("item.sakuramemorial.capacity_card", "容量卡");
        translations.put("item.sakuramemorial.advanced_capacity_card", "高級容量卡");
        translations.put("item.sakuramemorial.elite_capacity_card", "精英容量卡");
        translations.put("item.sakuramemorial.ultimate_capacity_card", "終極容量卡");
        translations.put("item.sakuramemorial.absolute_capacity_card", "絕對容量卡");
        translations.put("item.sakuramemorial.supreme_capacity_card", "至尊容量卡");
        translations.put("item.sakuramemorial.cosmic_capacity_card", "寰宇支配容量卡");
        translations.put("item.sakuramemorial.infinite_capacity_card", "悖論無限容量卡");
        translations.put("item.sakuramemorial.parallel_card", "並行卡");
        translations.put("item.sakuramemorial.advanced_parallel_card", "高級並行卡");
        translations.put("item.sakuramemorial.elite_parallel_card", "精英並行卡");
        translations.put("item.sakuramemorial.ultimate_parallel_card", "終極並行卡");
        translations.put("item.sakuramemorial.absolute_parallel_card", "絕對並行卡");
        translations.put("item.sakuramemorial.supreme_parallel_card", "至尊並行卡");
        translations.put("item.sakuramemorial.cosmic_parallel_card", "寰宇支配並行卡");
        translations.put("item.sakuramemorial.infinite_parallel_card", "悖論無限並行卡");
        translations.put("item.sakuramemorial.ae_output_card", "AE輸出卡");

        // 功能模塊
        translations.put("item.sakuramemorial.memorial_staff", "幻憶手杖");
        translations.put("item.sakuramemorial.sakura_placeholder", "繁櫻占位符");
        translations.put("item.sakuramemorial.sakura_memory_card", "繁櫻幻憶卡");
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
        translations.put("block.sakuramemorial.basic_sakura_memorial_energy_cell", "基礎繁櫻幻憶能源元件");
        translations.put("block.sakuramemorial.advanced_sakura_memorial_energy_cell", "高級繁櫻幻憶能源元件");
        translations.put("block.sakuramemorial.elite_sakura_memorial_energy_cell", "精英繁櫻幻憶能源元件");
        translations.put("block.sakuramemorial.ultimate_sakura_memorial_energy_cell", "終極繁櫻幻憶能源元件");
        translations.put("block.sakuramemorial.absolute_sakura_memorial_energy_cell", "絕對繁櫻幻憶能源元件");
        translations.put("block.sakuramemorial.supreme_sakura_memorial_energy_cell", "至尊繁櫻幻憶能源元件");
        translations.put("block.sakuramemorial.cosmic_sakura_memorial_energy_cell", "寰宇支配繁櫻幻憶能源元件");
        translations.put("block.sakuramemorial.infinite_sakura_memorial_energy_cell", "悖論無限繁櫻幻憶能源元件");
        translations.put("config.jade.plugin_sakuramemorial.energy_cell_info", "繁櫻能源元件資訊");
        translations.put("gui.sakuramemorial.energy_cell.stored", "已儲存: %s / %s AE (%s)");
        translations.put("gui.sakuramemorial.jade.gen_rate", "當前發電: %s AE/t");
        translations.put("gui.sakuramemorial.jade.gen_parallel", "並行燃燒份數: %sx");
        translations.put("gui.sakuramemorial.jade.gen_burn", "剩餘燃燒時間: %s ticks");
        translations.put("gui.sakuramemorial.jade.gen_fluid", "燃料流體: %s (%s mB)");
        translations.put("gui.sakuramemorial.slot.generator_fuel.title", "固體燃料槽");
        translations.put("gui.sakuramemorial.slot.generator_fuel.desc", "可放入任意固體燃料（煤炭、木炭、烈焰棒等）");
        translations.put("gui.sakuramemorial.slot.generator_fuel.no_bucket", "拒絕桶裝燃料與容器物品，請使用左側流體槽");
        translations.put("tooltip.sakuramemorial.memorial_staff.energy", "儲存能量: %s / %s AE");
        translations.put("tooltip.sakuramemorial.memorial_staff.desc", "可以通過右鍵或潛行右鍵採集特定方塊");
        translations.put("message.sakuramemorial.memorial_staff.no_energy", "AE 能量不足（需要 10,000 AE）");
        translations.put("gui.sakuramemorial.slot.function.title", "功能槽");
        translations.put("gui.sakuramemorial.slot.function.accepts", "可放入的模塊 / 模具：");
        translations.put("gui.sakuramemorial.slot.function.molds", "各類成型 / 打包 / 拆解模具");
        translations.put("gui.sakuramemorial.slot.function.presses", "壓印模板（AE2 與繁櫻幻憶）");
        translations.put("gui.sakuramemorial.slot.function.world_triggers", "裝滿的流體桶 / 微型 TNT");
        translations.put("gui.sakuramemorial.slot.function.more", "……以及其餘 %s 種模塊");
        translations.put("gui.sakuramemorial.slot.tool.title", "工具槽");
        translations.put("gui.sakuramemorial.slot.tool.desc", "可放入任意原版或模組工具（鎬、斧、鍬、鋤、剪刀、AIOT/Paxel、Mekanism 工具等）");
        translations.put("gui.sakuramemorial.slot.tool.no_cost", "不消耗工具耐久，也不消耗工具本身電量（FE / J / AE）");
        translations.put("gui.sakuramemorial.slot.ae_output.title", "AE 輸出卡槽");
        translations.put("gui.sakuramemorial.slot.upgrade.title", "升級卡槽");
        translations.put("gui.sakuramemorial.slot.upgrade.accepts", "支援的升級卡：");
        translations.put("gui.sakuramemorial.slot.upgrade.entry", "• %s（上限：%s 張）");
        translations.put("gui.sakuramemorial.slot.upgrade.cat.acceleration", "加速卡系列");
        translations.put("gui.sakuramemorial.slot.upgrade.cat.parallel", "並行卡系列");
        translations.put("gui.sakuramemorial.slot.upgrade.cat.energy", "能量卡系列");
        translations.put("gui.sakuramemorial.slot.upgrade.cat.capacity", "容量卡系列");
        translations.put("tooltip.sakuramemorial.upgrade.supported_machines", "可放入機器：");
        translations.put("tooltip.sakuramemorial.module.compatible_machines", "適配機器：%s");
        translations.put("tooltip.sakuramemorial.fusion_module.energy_overdrive", "繁櫻構築儀裝有至少 1 張悖論無限級能量卡時：電量上限提升至 %s AE");
        translations.put("gui.sakuramemorial.chemical_input", "化學品輸入槽");
        translations.put("gui.sakuramemorial.chemical_output", "化學品輸出槽");
        translations.put("gui.sakuramemorial.priority", "優先級");
        translations.put("gui.sakuramemorial.export_input_ae", "將輸入欄輸出至 AE 網路");
        translations.put("gui.sakuramemorial.export_output_ae", "將輸出欄輸出至 AE 網路");
        translations.put("gui.sakuramemorial.ae_export_priority.ae_first", "匯出優先：優先輸出至 ME 網路");
        translations.put("gui.sakuramemorial.ae_export_priority.io_first", "匯出優先：優先尊重機器側面 IO");
        translations.put("gui.sakuramemorial.ae_export_priority.hint", "點擊切換匯出優先級");
        translations.put("gui.sakuramemorial.clear_tank", "清空槽位");
        translations.put("gui.sakuramemorial.clear_tank.confirm", "再次點擊以確認清空");
        translations.put("gui.sakuramemorial.clear_tank.shift_hint", "Shift + 左鍵極速清空");
        translations.put("gui.sakuramemorial.redstone.title", "紅石模式：%s");
        translations.put("gui.sakuramemorial.redstone.hint", "左鍵/右鍵循環切換");
        translations.put("gui.sakuramemorial.redstone.ignore", "忽略");
        translations.put("gui.sakuramemorial.redstone.high", "高電平工作");
        translations.put("gui.sakuramemorial.redstone.low", "低電平工作");
        translations.put("gui.sakuramemorial.redstone.pulse", "脈衝觸發");
        translations.put("gui.sakuramemorial.whitelist.title", "配方白名單（16 格）");
        translations.put("gui.sakuramemorial.whitelist.active", "已啟用（已屏蔽預設匹配）");
        translations.put("gui.sakuramemorial.whitelist.inactive", "未配置（使用全局預排序預設匹配）");
        translations.put("gui.sakuramemorial.whitelist.empty_slot", "空白名單槽位");
        translations.put("gui.sakuramemorial.whitelist.slot_hint", "左鍵設定/替換 | 右鍵清空 | 支援 JEI 拖曳");
        translations.put("gui.sakuramemorial.auto_balance.on", "自動均分：開啟");
        translations.put("gui.sakuramemorial.auto_balance.off", "自動均分：關閉");
        translations.put("tooltip.sakuramemorial.common.on", "開啟");
        translations.put("tooltip.sakuramemorial.common.off", "關閉");
        translations.put("tooltip.sakuramemorial.machine.saved_config", "已保存配置");
        translations.put("tooltip.sakuramemorial.machine.whitelist_count", "白名單: %s/%s");
        translations.put("tooltip.sakuramemorial.machine.hold_shift", "按住 [Shift] 查看詳情");
        translations.put("tooltip.sakuramemorial.machine.io_summary", "IO 配置: %s 面 | 自動輸入: %s | 自動輸出: %s");
        translations.put("tooltip.sakuramemorial.machine.stored_items", "內部物品:");
        translations.put("tooltip.sakuramemorial.machine.stored_fluids", "內部流體:");
        translations.put("tooltip.sakuramemorial.machine.more_entries", "  ……以及其他 %s 項");
        translations.put("gui.sakuramemorial.memory_card.title", "繁櫻幻憶卡配置");
        translations.put("gui.sakuramemorial.memory_card.section_sync", "選擇同步項目：");
        translations.put("gui.sakuramemorial.memory_card.sync_io", "IO 配置");
        translations.put("gui.sakuramemorial.memory_card.sync_whitelist", "白名單");
        translations.put("gui.sakuramemorial.memory_card.sync_redstone", "紅石模式");
        translations.put("gui.sakuramemorial.memory_card.sync_auto_balance", "自動均分");
        translations.put("gui.sakuramemorial.memory_card.chain_toggle", "開啟連鎖貼上（右鍵自動連鎖）");
        translations.put("gui.sakuramemorial.memory_card.chain_hint", "Ctrl + 右鍵機器始終觸發 BFS 連鎖貼上");
        translations.put("gui.sakuramemorial.memory_card.chain_limit", "連鎖上限");
        translations.put("gui.sakuramemorial.memory_card.chain_limit_label", "單次連鎖上限 (%s - %s)：");
        translations.put("gui.sakuramemorial.memory_card.chain_limit_value", "上限: %s 台");
        translations.put("tooltip.sakuramemorial.memory_card.stored", "已保存配置: %s");
        translations.put("tooltip.sakuramemorial.memory_card.empty", "尚未保存機器配置");
        translations.put("tooltip.sakuramemorial.memory_card.sync_items", "同步項: %s");
        translations.put("tooltip.sakuramemorial.memory_card.chain_status", "連鎖貼上: %s (上限: %s 台)");
        translations.put("tooltip.sakuramemorial.memory_card.hint_gui", "Shift + 右鍵空氣：開啟配置介面");
        translations.put("tooltip.sakuramemorial.memory_card.hint_use", "Shift+右鍵保存 | 右鍵貼上 | Ctrl+右鍵 BFS 連鎖");
        translations.put("message.sakuramemorial.memory_card.saved", "已保存 %s 的配置");
        translations.put("message.sakuramemorial.memory_card.no_config", "繁櫻幻憶卡尚未保存配置");
        translations.put("message.sakuramemorial.memory_card.no_sync_option", "未勾選任何同步項目");
        translations.put("message.sakuramemorial.memory_card.applied_single", "已將配置套用至 1 台機器");
        translations.put("message.sakuramemorial.memory_card.applied_chain", "連鎖貼上完成：已配置 %s 台機器");
        translations.put("gui.sakuramemorial.exact_count", "精確數量: %s");
        translations.put("gui.sakuramemorial.not_consumed", "不消耗");
        translations.put("jei.sakuramemorial.collapsor.any_item", "任意物品（排除物質球、奇點、奇點立方）");
        translations.put("jei.sakuramemorial.collapsor.any_fluid", "任意液體");
        translations.put("gui.sakuramemorial.show_recipes", "顯示配方");
        translations.put("gui.sakuramemorial.jade.module", "功能模塊: %s");
        translations.put("gui.sakuramemorial.jade.none", "無");
        translations.put("gui.sakuramemorial.jade.progress", "進度: %s");
        translations.put("gui.sakuramemorial.jade.recipe_label", "當前配方：");
        translations.put("gui.sakuramemorial.jade.recipe_text", "當前配方：%s");
        translations.put("gui.sakuramemorial.jade.remaining_time", "剩餘時間：%s");
        translations.put("gui.sakuramemorial.jade.overclock_1t", "⚡ 超頻 · 1t");
        translations.put("gui.sakuramemorial.jade.whitelist", "白名單已啟用：%s/%s");
        translations.put("gui.sakuramemorial.output_chance", "產出機率：%s");
        translations.put("gui.sakuramemorial.slot.dreamweaver_multiplication.title", "倍增卡槽");
        translations.put("gui.sakuramemorial.slot.dreamweaver_multiplication.desc", "可放入：倍增卡（數據能源學）");
        translations.put("gui.sakuramemorial.slot.dreamweaver_lightning.title", "閃電坍縮矩陣槽");
        translations.put("gui.sakuramemorial.slot.dreamweaver_lightning.desc", "可放入：閃電坍縮矩陣（AE2LT）");
        translations.put("gui.sakuramemorial.jade.drive_slots", "存儲元件: %s / %s");
        translations.put("config.jade.plugin_sakuramemorial.machine_info", "繁櫻機器資訊");
        translations.put("config.jade.plugin_sakuramemorial.drive_info", "繁櫻驅動器資訊");
        translations.put("gui.sakuramemorial.energy", "AE 能量: %s / %s AE");
        translations.put("gui.sakuramemorial.grid_online", "ME 網路: 在線");
        translations.put("gui.sakuramemorial.grid_offline", "ME 網路: 離線");
        translations.put("gui.sakuramemorial.fluid_input", "流體輸入槽");
        translations.put("gui.sakuramemorial.fluid_output", "流體輸出槽");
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
        translations.put("tooltip.sakuramemorial.guide", "AE2: 繁櫻幻憶 遊戲內百科手冊");
        translations.put("gui.sakuramemorial.chemical_disabled", "未啟用（未安裝 Mekanism）");
        translations.put("gui.sakuramemorial.requires_mekanism", "需要安裝 Mekanism");
        translations.put("key_type.sakuramemorial.memorial_key", "特殊材料");
        translations.put("ae_key.sakuramemorial.sakura_memorial", "繁櫻幻憶");
        translations.put("ae_key.sakuramemorial.chrono_echo", "歲月殘響");
        translations.put("ae_key.sakuramemorial.ethereal_haze", "縹緲薄靄");
        translations.put("ae_key.sakuramemorial.weeping_rime", "泣霜結晶");
        translations.put("ae_key.sakuramemorial.abyssal_dread", "冥淵夢魘");
        translations.put("ae_key.sakuramemorial.vitality_prima", "生機原質");
        translations.put("ae_key.sakuramemorial.blight_ichor", "腐蝕瘴髓");
        translations.put("ae_key.sakuramemorial.radiant_gleam", "聖輝流光");
        translations.put("ae_key.sakuramemorial.genesis_quintessence", "創世靈萃");
        translations.put("tooltip.sakuramemorial.ae_key.no_usage", "暫無獲取途徑與用途");
        translations.put("tooltip.sakuramemorial.ae_key.sakura_memorial", "用於繁櫻織夢儀預設配方（繁櫻幻憶合金／塊）");
        translations.put("tooltip.sakuramemorial.ae_key.chrono_echo", "赫菲斯托斯鍛爐經驗（1:1）— 繁櫻織夢儀轉化，用於赫菲斯托斯鍛爐");
        translations.put("tooltip.sakuramemorial.ae_key.abyssal_dread", "赫菲斯托斯鍛爐靈魂（1 靈魂 = 10）— 繁櫻織夢儀轉化，用於赫菲斯托斯鍛爐");
        translations.put("tooltip.sakuramemorial.ae_key.vitality_prima", "赫菲斯托斯鍛爐鮮血（1:1）— 繁櫻織夢儀轉化，用於赫菲斯托斯鍛爐");
        translations.put("tooltip.sakuramemorial.ae_key.radiant_gleam", "赫菲斯托斯鍛爐輝光（1:1）— 繁櫻織夢儀轉化，用於赫菲斯托斯鍛爐");
        translations.put("tooltip.sakuramemorial.ae_key.genesis_quintessence", "新生魔藝魔源（1:1）— 可用輸入匯流排直抽魔源罐，或於安裝應用新生魔藝時在織夢儀 1:1 轉化");
        translations.put("tooltip.sakuramemorial.storage_cell.whitelist", "僅限存儲繁櫻幻憶專屬 AE 鍵");
        translations.put("tooltip.sakuramemorial.creative_cell.desc", "創造模式專用：無限提供本模組所有繁櫻幻憶 AE 鍵");
        translations.put("tooltip.sakuramemorial.creative_cell.dynamic", "自動包含未來新增的本模組 AE 鍵");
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
        for (com.loliprincessnina.sakuramemorial.item.cell.SakuraStorageTier tier : com.loliprincessnina.sakuramemorial.item.cell.SakuraStorageTier.values()) {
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
        translations.forEach(this::add);
        addDualModuleTranslations(false, true);
    }

    private void addDualModuleTranslations(boolean zhCn, boolean zhTw) {
        if (zhTw) {
            add("item.sakuramemorial.filled.format", "模塊：%s");
            add("item.sakuramemorial.filled.unset", "未設定");
            add("tooltip.sakuramemorial.filled.unset_hint", "尚未設定配方組。創造模式 Shift + 右鍵選擇配方組（未設定時無法於機器運作）。");
            add("tooltip.sakuramemorial.module.creative_edit_hint", "創造模式：Shift + 右鍵配置配方組");
            add("tooltip.sakuramemorial.module.source_mod", "來源模組: %s");
            add("tooltip.sakuramemorial.module.recipe_group", "配方組: %s");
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
            add("tooltip.sakuramemorial.module.source_mod", "来源模组: %s");
            add("tooltip.sakuramemorial.module.recipe_group", "配方组: %s");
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
        return toDisplayName(path);
    }

    private String toDisplayName(String path) {
        String[] words = path.split("_");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (!sb.isEmpty()) {
                sb.append(" ");
            }
            if (word.equalsIgnoreCase("ae")) {
                sb.append("AE");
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
}
