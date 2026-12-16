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
        add("creativetab.sakuramemorial.items_tab", "AE2: Sakura Memorial");
        add("creativetab.sakuramemorial.tools_tab", "AE2: Sakura Memorial - Modules & Upgrades");

        ModItems.ALL_ITEMS.forEach(item -> {
            String path = item.getId().getPath();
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
        add("gui.sakuramemorial.exact_count", "Amount: %s");
        add("jei.sakuramemorial.collapsor.any_item", "Any Item (excluding Matter Ball, Singularity, Singularity Cube)");
        add("jei.sakuramemorial.collapsor.any_fluid", "Any Fluid");
        add("gui.sakuramemorial.show_recipes", "Show Recipes");
        add("gui.sakuramemorial.jade.module", "Module: %s");
        add("gui.sakuramemorial.jade.none", "None");
        add("gui.sakuramemorial.jade.progress", "Progress: %s");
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
        add("gui.sakuramemorial.mode.dreamweaving", "Dreamweaving");
        add("gui.sakuramemorial.ae_key_input", "AE Key Input (View Only)");
        add("gui.sakuramemorial.ae_key_output", "AE Key Output (View Only)");
        add("gui.sakuramemorial.ae_key_empty", "Empty");
        add("item.sakuramemorial.lightning_assembly_module", "Lightning Assembly Chamber Module");
        add("item.sakuramemorial.lightning_simulation_module", "Lightning Simulation Room Module");
        add("item.sakuramemorial.overload_processing_module", "Overload Processing Factory Module");
        add("item.sakuramemorial.heavy_water_module", "Heavy Water Module");
        add("item.sakuramemorial.heat_module", "Heat Module");
        add("item.sakuramemorial.superheat_module", "Superheat Module");
        add("item.sakuramemorial.create_compacting_module", "Mechanical Compacting Module");
        add("item.sakuramemorial.create_compacting_heated_module", "Heated Compacting Module");
        add("item.sakuramemorial.create_compacting_superheated_module", "Superheated Compacting Module");
        add("item.sakuramemorial.create_mixing_module", "Mechanical Mixing Module");
        add("item.sakuramemorial.create_mixing_heated_module", "Heated Mixing Module");
        add("item.sakuramemorial.create_mixing_superheated_module", "Superheated Mixing Module");
        add("item.sakuramemorial.create_milling_module", "Mechanical Milling Module");
        add("item.sakuramemorial.create_crushing_module", "Mechanical Crushing Module");
        add("item.sakuramemorial.create_splashing_module", "Bulk Washing Module");
        add("item.sakuramemorial.create_haunting_module", "Bulk Haunting Module");
        add("item.sakuramemorial.create_polishing_module", "Sandpaper Polishing Module");
        add("item.sakuramemorial.create_mechanical_crafting_module", "Mechanical Crafting Module");
        add("item.sakuramemorial.create_sequenced_assembly_module", "Sequenced Assembly Module");
        add("item.sakuramemorial.ec_basic_table_module", "Extended Basic Crafting Table Module");
        add("item.sakuramemorial.ec_advanced_table_module", "Extended Advanced Crafting Table Module");
        add("item.sakuramemorial.ec_elite_table_module", "Extended Elite Crafting Table Module");
        add("item.sakuramemorial.ec_ultimate_table_module", "Extended Ultimate Crafting Table Module");
        add("item.sakuramemorial.ec_combination_module", "Combination Crafting Module");
        add("item.sakuramemorial.ec_ender_crafting_module", "Ender Crafting Module");
        add("item.sakuramemorial.ec_flux_crafting_module", "Flux Crafting Module");
        add("item.sakuramemorial.ec_compressor_module", "Quantum Compressor Module");
        add("item.sakuramemorial.avaritia_sculk_table_module", "Sculk Crafting Table Module");
        add("item.sakuramemorial.avaritia_nether_table_module", "Nether Crafting Table Module");
        add("item.sakuramemorial.avaritia_end_table_module", "End Crafting Table Module");
        add("item.sakuramemorial.avaritia_extreme_table_module", "Extreme Crafting Table Module");
        add("item.sakuramemorial.avaritia_smithing_module", "Extreme Smithing Module");
        add("item.sakuramemorial.avaritia_compressor_module", "Neutron Compressor Module");
        add("item.sakuramemorial.fd_cooking_module", "Cooking Pot Module");
        add("item.sakuramemorial.fd_cutting_module", "Cutting Board Module");
        add("item.sakuramemorial.avaritia_cooking_module", "Extreme Cooking Pot Module");
        add("item.sakuramemorial.avaritia_stove_module", "Extreme Stove Module");
        add("gui.sakuramemorial.jade.active_recipe", "Recipe: %s");
        add("gui.sakuramemorial.jade.idle", "Idle");
        add("gui.sakuramemorial.jade.cat_processor", "Inscriber Processor");
        add("gui.sakuramemorial.open_guide", "Open Guide");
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
        add("tooltip.sakuramemorial.storage_cell.whitelist", "Exclusively stores Sakura Memorial AE Keys");
        add("item.sakuramemorial.sakura_memorial_cell_housing", "Sakura Memorial Cell Housing");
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
        add("tooltip.sakuramemorial.memorial_staff.desc", "Right-click to harvest Budding Blocks, Bedrock, or Firmament Core (10,000 AE/use)");
        add("message.sakuramemorial.memorial_staff.no_energy", "Not enough AE energy (requires 10,000 AE)");

        // Empty Slot & Item Tooltips
        add("gui.sakuramemorial.slot.function.title", "Function Slot");
        add("gui.sakuramemorial.slot.function.accepts", "Accepted Modules / Molds:");
        add("gui.sakuramemorial.slot.function.molds", "Shaping / Packing / Unpacking Molds");
        add("gui.sakuramemorial.slot.function.presses", "Inscriber Presses (AE2 & Sakura Memorial)");
        add("gui.sakuramemorial.slot.function.world_triggers", "Filled Fluid Buckets / Tiny TNT");
        add("gui.sakuramemorial.slot.function.more", "...and %s more modules");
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
        add("tooltip.sakuramemorial.fusion_module.energy_overdrive", "With 1+ Ultimate Energy Card in the Sakura Fusion Core: energy buffer becomes %s AE");
    }

    private void addSimplifiedChineseTranslations() {
        Map<String, String> translations = new HashMap<>();

        // 創造模式標籤
        translations.put("itemGroup.sakuramemorial", "AE2: 繁樱幻忆");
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
        translations.put("item.sakuramemorial.nugget_mold", "模具：粒");
        translations.put("item.sakuramemorial.ingot_mold", "模具：锭");
        translations.put("item.sakuramemorial.gem_mold", "模具：宝石");
        translations.put("item.sakuramemorial.block_mold", "模具：方块");
        translations.put("item.sakuramemorial.rod_mold", "模具：棒");
        translations.put("item.sakuramemorial.plate_mold", "模具：板");
        translations.put("item.sakuramemorial.gear_mold", "模具：齿轮");
        translations.put("item.sakuramemorial.wire_mold", "模具：电线");
        translations.put("item.sakuramemorial.ball_mold", "模具：球");
        translations.put("item.sakuramemorial.coin_mold", "模具：硬币");
        translations.put("item.sakuramemorial.unpacking_mold", "模具：拆解");
        translations.put("item.sakuramemorial.packing_mold_2x2", "模具：打包 2x2");
        translations.put("item.sakuramemorial.packing_mold_3x3", "模具：打包 3x3");
        translations.put("item.sakuramemorial.basic_fusion_module", "基础聚合模块");
        translations.put("item.sakuramemorial.wyvern_fusion_module", "飞龙聚合模块");
        translations.put("item.sakuramemorial.draconic_fusion_module", "神龙聚合模块");
        translations.put("item.sakuramemorial.chaotic_fusion_module", "混沌聚合模块");
        translations.put("item.sakuramemorial.carpet_mold", "模具：地毯");
        translations.put("item.sakuramemorial.pane_mold", "模具：玻璃板");
        translations.put("item.sakuramemorial.ladder_mold", "模具：梯子");
        translations.put("item.sakuramemorial.rail_mold", "模具：铁轨");
        translations.put("item.sakuramemorial.chain_mold", "模具：锁链");
        translations.put("item.sakuramemorial.leather_mold", "模具：皮革");
        translations.put("item.sakuramemorial.droplet_mold", "模具：液滴");
        translations.put("item.sakuramemorial.crafting_table_mold", "模具：工作台");
        translations.put("item.sakuramemorial.furnace_mold", "模具：熔炉");
        translations.put("item.sakuramemorial.anvil_mold", "模具：铁砧");
        translations.put("item.sakuramemorial.composter_mold", "模具：堆肥桶");
        translations.put("item.sakuramemorial.cauldron_mold", "模具：炼药锅");
        translations.put("item.sakuramemorial.chest_mold", "模具：箱子");
        translations.put("item.sakuramemorial.barrel_mold", "模具：木桶");
        translations.put("item.sakuramemorial.coral_mold", "模具：珊瑚");
        translations.put("item.sakuramemorial.coral_fan_mold", "模具：珊瑚扇");
        translations.put("item.sakuramemorial.minecart_mold", "模具：矿车");
        translations.put("item.sakuramemorial.boat_mold", "模具：船");
        translations.put("item.sakuramemorial.head_mold", "模具：头颅");
        translations.put("item.sakuramemorial.helmet_mold", "模具：头盔");
        translations.put("item.sakuramemorial.chestplate_mold", "模具：胸甲");
        translations.put("item.sakuramemorial.legging_mold", "模具：护腿");
        translations.put("item.sakuramemorial.boot_mold", "模具：靴子");
        translations.put("item.sakuramemorial.elytra_mold", "模具：鞘翅");
        translations.put("item.sakuramemorial.horse_armor_mold", "模具：马铠");
        translations.put("item.sakuramemorial.wolf_armor_mold", "模具：狼铠");
        translations.put("item.sakuramemorial.sword_mold", "模具：剑");
        translations.put("item.sakuramemorial.pickaxe_mold", "模具：镐");
        translations.put("item.sakuramemorial.axe_mold", "模具：斧");
        translations.put("item.sakuramemorial.shovel_mold", "模具：锹");
        translations.put("item.sakuramemorial.hoe_mold", "模具：锄");
        translations.put("item.sakuramemorial.bow_mold", "模具：弓");
        translations.put("item.sakuramemorial.crossbow_mold", "模具：弩");
        translations.put("item.sakuramemorial.fishing_rod_mold", "模具：钓鱼竿");
        translations.put("item.sakuramemorial.trident_mold", "模具：三叉戟");
        translations.put("item.sakuramemorial.hammer_mold", "模具：锤");
        translations.put("item.sakuramemorial.shear_mold", "模具：剪刀");
        translations.put("item.sakuramemorial.bucket_mold", "模具：桶");
        translations.put("item.sakuramemorial.arrow_mold", "模具：箭");
        translations.put("item.sakuramemorial.banner_pattern_mold", "模具：旗帜图案");
        translations.put("item.sakuramemorial.pottery_sherd_mold", "模具：陶片");
        translations.put("item.sakuramemorial.template_mold", "模具：模板");
        translations.put("item.sakuramemorial.key_mold", "模具：钥匙");
        translations.put("item.sakuramemorial.horn_mold", "模具：角");
        translations.put("item.sakuramemorial.disc_mold", "模具：唱片");
        translations.put("item.sakuramemorial.crystal_mold", "模具：水晶");
        translations.put("item.sakuramemorial.shard_mold", "模具：碎片");
        translations.put("item.sakuramemorial.clump_mold", "模具：团块");
        translations.put("item.sakuramemorial.cable_mold", "模具：线缆");
        translations.put("item.sakuramemorial.installer_mold", "模具：安装器");
        translations.put("item.sakuramemorial.upgrade_mold", "模具：升级");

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
        translations.put("item.sakuramemorial.enlightened_astral_nugget", "辉光星宇粒");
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
        translations.put("item.sakuramemorial.blank_mold", "空白模具");
        translations.put("item.sakuramemorial.blank_module", "空白模块");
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
        translations.put("item.sakuramemorial.energy_card", "能量卡");
        translations.put("item.sakuramemorial.advanced_energy_card", "高级能量卡");
        translations.put("item.sakuramemorial.elite_energy_card", "精英能量卡");
        translations.put("item.sakuramemorial.ultimate_energy_card", "终极能量卡");
        translations.put("item.sakuramemorial.capacity_card", "容量卡");
        translations.put("item.sakuramemorial.advanced_capacity_card", "高级容量卡");
        translations.put("item.sakuramemorial.elite_capacity_card", "精英容量卡");
        translations.put("item.sakuramemorial.ultimate_capacity_card", "终极容量卡");
        translations.put("item.sakuramemorial.parallel_card", "并行卡");
        translations.put("item.sakuramemorial.advanced_parallel_card", "高级并行卡");
        translations.put("item.sakuramemorial.elite_parallel_card", "精英并行卡");
        translations.put("item.sakuramemorial.ultimate_parallel_card", "终极并行卡");
        translations.put("item.sakuramemorial.ae_output_card", "AE输出卡");

        // 功能模块
        translations.put("item.sakuramemorial.melting_module", "熔融模块");
        translations.put("item.sakuramemorial.solidification_module", "凝固模块");
        translations.put("item.sakuramemorial.vaporization_module", "蒸发模块");
        translations.put("item.sakuramemorial.condensation_module", "冷凝模块");
        translations.put("item.sakuramemorial.sublimation_module", "升华模块");
        translations.put("item.sakuramemorial.deposition_module", "凝华模块");
        translations.put("item.sakuramemorial.furnace_module", "熔炉模块");
        translations.put("item.sakuramemorial.blast_furnace_module", "高炉模块");
        translations.put("item.sakuramemorial.smoker_module", "烟熏炉模块");
        translations.put("item.sakuramemorial.campfire_module", "营火模块");
        translations.put("item.sakuramemorial.mekanism_smelting_module", "通用机械熔炼模块");
        translations.put("item.sakuramemorial.enderio_smelting_module", "末影接口熔炼模块");
        translations.put("item.sakuramemorial.crystal_module", "水晶模块");
        translations.put("item.sakuramemorial.crystal_dust_module", "水晶粉模块");
        translations.put("item.sakuramemorial.crystal_cluster_module", "水晶簇模块");
        translations.put("item.sakuramemorial.large_crystal_bud_module", "大水晶芽模块");
        translations.put("item.sakuramemorial.medium_crystal_bud_module", "中水晶芽模块");
        translations.put("item.sakuramemorial.small_crystal_bud_module", "小水晶芽模块");
        translations.put("item.sakuramemorial.planting_module", "种植模块");
        translations.put("item.sakuramemorial.matter_ball_module", "物质球模块");
        translations.put("item.sakuramemorial.singularity_module", "奇点模块");
        translations.put("item.sakuramemorial.singularity_block_module", "奇点立方模块");
        translations.put("item.sakuramemorial.ae_crushing_module", "AE粉碎模块");
        translations.put("item.sakuramemorial.mekanism_crushing_module", "通用机械粉碎模块");
        translations.put("item.sakuramemorial.enderio_crushing_module", "末影接口粉碎模块");
        translations.put("item.sakuramemorial.actually_additions_crushing_module", "实用拓展粉碎模块");
        translations.put("item.sakuramemorial.decomposition_module", "分解模块");
        translations.put("item.sakuramemorial.processor_module", "处理器模块");
        translations.put("item.sakuramemorial.alloying_module_2x", "合金模块2x");
        translations.put("item.sakuramemorial.alloying_module_3x", "合金模块3x");
        translations.put("item.sakuramemorial.dyeing_module", "染色模块");
        translations.put("item.sakuramemorial.charger_module", "AE充能台模块");
        translations.put("item.sakuramemorial.enlightening_module", "辉光模块");
        translations.put("item.sakuramemorial.atomic_reconstructor_module", "原子再构模块");
        translations.put("item.sakuramemorial.empowerer_module", "赋能模块");
        translations.put("item.sakuramemorial.energizing_orb_module", "Powah充能台模块");
        translations.put("item.sakuramemorial.gravity_module", "引力模块");
        translations.put("item.sakuramemorial.lightning_module", "闪电模块");
        translations.put("item.sakuramemorial.natural_lightning_module", "自然闪电模块");
        translations.put("item.sakuramemorial.firmament_conversion_module", "天穹转换模块");
        translations.put("item.sakuramemorial.data_energistics_conversion_module", "数据能源转化模块");
        translations.put("item.sakuramemorial.crystal_fixer_module", "水晶修复模块");
        translations.put("item.sakuramemorial.circuit_cutter_module", "电路切片机模块");
        translations.put("item.sakuramemorial.crystal_assembler_module", "水晶装配器模块");
        translations.put("item.sakuramemorial.circuit_cutter_plus_module", "超级电路切片机模块");
        translations.put("item.sakuramemorial.crystal_assembler_plus_module", "超级水晶装配器模块");
        translations.put("item.sakuramemorial.reaction_chamber_module", "反应室模块");
        translations.put("item.sakuramemorial.eco_working_station_module", "ECO工作站模块");
        translations.put("item.sakuramemorial.eco_large_working_station_module", "ECO大工作站模块");
        translations.put("item.sakuramemorial.ecop_processor_assembler_module", "ECOP处理器组装机模块");
        translations.put("item.sakuramemorial.meteorite_dissociator_module", "陨石解离机模块");
        translations.put("item.sakuramemorial.circuit_etcher_module", "电路蚀刻机模块");
        translations.put("item.sakuramemorial.crystal_aggregator_module", "晶能聚合器模块");
        translations.put("item.sakuramemorial.crystal_infuser_module", "水晶注能机模块");
        translations.put("item.sakuramemorial.crystal_pulverizer_module", "水晶粉碎机模块");
        translations.put("item.sakuramemorial.entropy_reaction_chamber_module", "熵变反应室模块");
        translations.put("item.sakuramemorial.pulse_centrifuge_module", "脉冲离心机模块");
        translations.put("item.sakuramemorial.genesis_synthesizer_module", "创世合成仪模块");
        translations.put("item.sakuramemorial.metallurgic_infuser_module", "冶金灌注机模块");
        translations.put("item.sakuramemorial.osmium_compressor_module", "锇压缩机模块");
        translations.put("item.sakuramemorial.purification_chamber_module", "净化室模块");
        translations.put("item.sakuramemorial.chemical_injection_chamber_module", "化学压射室模块");
        translations.put("item.sakuramemorial.chemical_dissolution_chamber_module", "化学溶解室模块");
        translations.put("item.sakuramemorial.chemical_washer_module", "化学清洗机模块");
        translations.put("item.sakuramemorial.pressurized_reaction_chamber_module", "加压反应室模块");
        translations.put("item.sakuramemorial.isotopic_centrifuge_module", "同位素离心机模块");
        translations.put("item.sakuramemorial.nutritional_liquifier_module", "营养液化器模块");
        translations.put("item.sakuramemorial.pigment_extractor_module", "颜料提取机模块");
        translations.put("item.sakuramemorial.painting_machine_module", "上色机模块");
        translations.put("item.sakuramemorial.solar_neutron_activator_module", "太阳能中子活化器模块");
        translations.put("item.sakuramemorial.antiprotonic_nucleosynthesizer_module", "反质子核合成器模块");
        translations.put("item.sakuramemorial.chemical_infuser_module", "化学灌注器模块");
        translations.put("item.sakuramemorial.electrolytic_separator_module", "电解分离器模块");
        translations.put("item.sakuramemorial.pigment_mixer_module", "颜料混合机模块");
        translations.put("item.sakuramemorial.thermal_evaporation_module", "热力蒸发塔模块");
        translations.put("item.sakuramemorial.sps_module", "SPS超临界移相器模块");
        translations.put("item.sakuramemorial.canola_press_module", "油菜压榨机模块");
        translations.put("item.sakuramemorial.fermenting_barrel_module", "发酵桶模块");
        translations.put("item.sakuramemorial.precision_sawmill_module", "精密锯木机模块");
        translations.put("item.sakuramemorial.recycler_module", "回收机模块");
        translations.put("item.sakuramemorial.slice_n_splice_module", "头颅切片机模块");
        translations.put("item.sakuramemorial.soul_binder_module", "灵魂绑定机模块");
        translations.put("item.sakuramemorial.time_transform_module", "时间转换模块");
        translations.put("item.sakuramemorial.memorial_staff", "幻忆手杖");
        translations.put("block.sakuramemorial.omni_galvanizer", "万象凝能仪");
        translations.put("block.sakuramemorial.sakura_generator", "繁樱发电仪");
        translations.put("block.sakuramemorial.sakura_mixer", "繁樱混合仪");
        translations.put("block.sakuramemorial.sakura_bottling_station", "繁樱灌装站");
        translations.put("block.sakuramemorial.sakura_fusion_core", "繁樱聚合核心");
        translations.put("block.sakuramemorial.basic_sakura_memorial_energy_cell", "基础繁樱幻忆能源元件");
        translations.put("block.sakuramemorial.advanced_sakura_memorial_energy_cell", "高级繁樱幻忆能源元件");
        translations.put("block.sakuramemorial.elite_sakura_memorial_energy_cell", "精英繁樱幻忆能源元件");
        translations.put("block.sakuramemorial.ultimate_sakura_memorial_energy_cell", "终极繁樱幻忆能源元件");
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
        translations.put("tooltip.sakuramemorial.memorial_staff.desc", "右键采集各类母岩、基岩或苍穹转换核心（每次消耗 10,000 AE）");
        translations.put("message.sakuramemorial.memorial_staff.no_energy", "AE 能量不足（需要 10,000 AE）");
        translations.put("gui.sakuramemorial.slot.function.title", "功能槽");
        translations.put("gui.sakuramemorial.slot.function.accepts", "可放入的模块 / 模具：");
        translations.put("gui.sakuramemorial.slot.function.molds", "各类成型 / 打包 / 拆解模具");
        translations.put("gui.sakuramemorial.slot.function.presses", "压印模板（AE2 与繁樱幻忆）");
        translations.put("gui.sakuramemorial.slot.function.world_triggers", "装满的流体桶 / 微型 TNT");
        translations.put("gui.sakuramemorial.slot.function.more", "……以及其余 %s 种模块");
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
        translations.put("tooltip.sakuramemorial.fusion_module.energy_overdrive", "繁樱聚合核心装有至少 1 张终极能量卡时：电量上限提升至 %s AE");
        translations.put("gui.sakuramemorial.chemical_input", "化学品输入槽");
        translations.put("gui.sakuramemorial.chemical_output", "化学品输出槽");
        translations.put("gui.sakuramemorial.priority", "优先级");
        translations.put("gui.sakuramemorial.export_input_ae", "将输入栏输出至 AE 网络");
        translations.put("gui.sakuramemorial.export_output_ae", "将输出栏输出至 AE 网络");
        translations.put("gui.sakuramemorial.ae_export_priority.ae_first", "导出优先：优先输出至 ME 网络");
        translations.put("gui.sakuramemorial.ae_export_priority.io_first", "导出优先：优先尊重机器侧面 IO");
        translations.put("gui.sakuramemorial.ae_export_priority.hint", "点击切换导出优先级");
        translations.put("gui.sakuramemorial.clear_tank", "清空槽位");
        translations.put("gui.sakuramemorial.exact_count", "精确数量: %s");
        translations.put("jei.sakuramemorial.collapsor.any_item", "任意物品（排除物质球、奇点、奇点立方）");
        translations.put("jei.sakuramemorial.collapsor.any_fluid", "任意液体");
        translations.put("gui.sakuramemorial.show_recipes", "显示配方");
        translations.put("gui.sakuramemorial.jade.module", "功能模块: %s");
        translations.put("gui.sakuramemorial.jade.none", "无");
        translations.put("gui.sakuramemorial.jade.progress", "进度: %s");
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
        translations.put("gui.sakuramemorial.mode.enlightening", "辉光");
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
        translations.put("tooltip.sakuramemorial.storage_cell.whitelist", "仅限存储繁樱幻忆专属 AE 键");
        translations.put("item.sakuramemorial.sakura_memorial_cell_housing", "繁樱幻忆元件外壳");
        translations.put("block.sakuramemorial.sakura_dreamweaver", "繁樱织梦仪");
        translations.put("gui.sakuramemorial.mode.dreamweaving", "织梦合成");
        translations.put("gui.sakuramemorial.ae_key_input", "AE 键输入（仅预览）");
        translations.put("gui.sakuramemorial.ae_key_output", "AE 键输出（仅预览）");
        translations.put("gui.sakuramemorial.ae_key_empty", "空");
        translations.put("item.sakuramemorial.lightning_assembly_module", "闪电装配室模块");
        translations.put("item.sakuramemorial.lightning_simulation_module", "闪电模拟室模块");
        translations.put("item.sakuramemorial.overload_processing_module", "过载处理工厂模块");
        translations.put("item.sakuramemorial.data_reassembler_module", "数据重组器模块");
        translations.put("item.sakuramemorial.data_integrated_charger_module", "整合数据充能器模块");
        translations.put("item.sakuramemorial.gravity_factory_module", "引力加工厂模块");
        translations.put("item.sakuramemorial.heavy_water_module", "重水模块");
        translations.put("item.sakuramemorial.heat_module", "加热模块");
        translations.put("item.sakuramemorial.superheat_module", "超级加热模块");
        translations.put("item.sakuramemorial.create_compacting_module", "动力塑形模块");
        translations.put("item.sakuramemorial.create_compacting_heated_module", "加热动力塑形模块");
        translations.put("item.sakuramemorial.create_compacting_superheated_module", "超热动力塑形模块");
        translations.put("item.sakuramemorial.create_mixing_module", "动力搅拌模块");
        translations.put("item.sakuramemorial.create_mixing_heated_module", "加热动力搅拌模块");
        translations.put("item.sakuramemorial.create_mixing_superheated_module", "超热动力搅拌模块");
        translations.put("item.sakuramemorial.create_milling_module", "动力研磨模块");
        translations.put("item.sakuramemorial.create_crushing_module", "动力粉碎模块");
        translations.put("item.sakuramemorial.create_splashing_module", "鼓风洗涤模块");
        translations.put("item.sakuramemorial.create_haunting_module", "鼓风缠魂模块");
        translations.put("item.sakuramemorial.create_polishing_module", "砂纸打磨模块");
        translations.put("item.sakuramemorial.create_mechanical_crafting_module", "动力合成模块");
        translations.put("item.sakuramemorial.create_sequenced_assembly_module", "序列组装模块");
        translations.put("item.sakuramemorial.ec_basic_table_module", "基础合成台模块");
        translations.put("item.sakuramemorial.ec_advanced_table_module", "高级合成台模块");
        translations.put("item.sakuramemorial.ec_elite_table_module", "精英合成台模块");
        translations.put("item.sakuramemorial.ec_ultimate_table_module", "终极合成台模块");
        translations.put("item.sakuramemorial.ec_combination_module", "组合合成模块");
        translations.put("item.sakuramemorial.ec_ender_crafting_module", "末影合成模块");
        translations.put("item.sakuramemorial.ec_flux_crafting_module", "通量合成模块");
        translations.put("item.sakuramemorial.ec_compressor_module", "量子压缩模块");
        translations.put("item.sakuramemorial.avaritia_sculk_table_module", "幽匿工作台模块");
        translations.put("item.sakuramemorial.avaritia_nether_table_module", "下界工作台模块");
        translations.put("item.sakuramemorial.avaritia_end_table_module", "末地工作台模块");
        translations.put("item.sakuramemorial.avaritia_extreme_table_module", "终极工作台模块");
        translations.put("item.sakuramemorial.avaritia_smithing_module", "终极锻造模块");
        translations.put("item.sakuramemorial.avaritia_compressor_module", "中子压缩模块");
        translations.put("item.sakuramemorial.fd_cooking_module", "厨锅烹饪模块");
        translations.put("item.sakuramemorial.fd_cutting_module", "砧板切割模块");
        translations.put("item.sakuramemorial.avaritia_cooking_module", "终极厨锅模块");
        translations.put("item.sakuramemorial.avaritia_stove_module", "终极炉灶模块");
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

        formatChineseModuleAndMoldNames(translations, false);
        translations.forEach(this::add);
    }

    private void addTraditionalChineseTranslations() {
        Map<String, String> translations = new HashMap<>();

        // 創造模式標籤
        translations.put("itemGroup.sakuramemorial", "AE2: 繁櫻幻憶");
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
        translations.put("item.sakuramemorial.nugget_mold", "模具：粒");
        translations.put("item.sakuramemorial.ingot_mold", "模具：錠");
        translations.put("item.sakuramemorial.gem_mold", "模具：寶石");
        translations.put("item.sakuramemorial.block_mold", "模具：方塊");
        translations.put("item.sakuramemorial.rod_mold", "模具：棒");
        translations.put("item.sakuramemorial.plate_mold", "模具：板");
        translations.put("item.sakuramemorial.gear_mold", "模具：齒輪");
        translations.put("item.sakuramemorial.wire_mold", "模具：電線");
        translations.put("item.sakuramemorial.ball_mold", "模具：球");
        translations.put("item.sakuramemorial.coin_mold", "模具：硬幣");
        translations.put("item.sakuramemorial.unpacking_mold", "模具：拆解");
        translations.put("item.sakuramemorial.packing_mold_2x2", "模具：打包 2x2");
        translations.put("item.sakuramemorial.packing_mold_3x3", "模具：打包 3x3");
        translations.put("item.sakuramemorial.basic_fusion_module", "基礎聚合模塊");
        translations.put("item.sakuramemorial.wyvern_fusion_module", "飛龍聚合模塊");
        translations.put("item.sakuramemorial.draconic_fusion_module", "神龍聚合模塊");
        translations.put("item.sakuramemorial.chaotic_fusion_module", "混沌聚合模塊");
        translations.put("item.sakuramemorial.carpet_mold", "模具：地毯");
        translations.put("item.sakuramemorial.pane_mold", "模具：玻璃板");
        translations.put("item.sakuramemorial.ladder_mold", "模具：梯子");
        translations.put("item.sakuramemorial.rail_mold", "模具：鐵軌");
        translations.put("item.sakuramemorial.chain_mold", "模具：鎖鏈");
        translations.put("item.sakuramemorial.leather_mold", "模具：皮革");
        translations.put("item.sakuramemorial.droplet_mold", "模具：液滴");
        translations.put("item.sakuramemorial.crafting_table_mold", "模具：工作台");
        translations.put("item.sakuramemorial.furnace_mold", "模具：熔爐");
        translations.put("item.sakuramemorial.anvil_mold", "模具：鐵砧");
        translations.put("item.sakuramemorial.composter_mold", "模具：堆肥桶");
        translations.put("item.sakuramemorial.cauldron_mold", "模具：鍋釜");
        translations.put("item.sakuramemorial.chest_mold", "模具：箱子");
        translations.put("item.sakuramemorial.barrel_mold", "模具：木桶");
        translations.put("item.sakuramemorial.coral_mold", "模具：珊瑚");
        translations.put("item.sakuramemorial.coral_fan_mold", "模具：珊瑚扇");
        translations.put("item.sakuramemorial.minecart_mold", "模具：礦車");
        translations.put("item.sakuramemorial.boat_mold", "模具：船");
        translations.put("item.sakuramemorial.head_mold", "模具：頭顱");
        translations.put("item.sakuramemorial.helmet_mold", "模具：頭盔");
        translations.put("item.sakuramemorial.chestplate_mold", "模具：胸甲");
        translations.put("item.sakuramemorial.legging_mold", "模具：護腿");
        translations.put("item.sakuramemorial.boot_mold", "模具：靴子");
        translations.put("item.sakuramemorial.horse_armor_mold", "模具：馬鎧");
        translations.put("item.sakuramemorial.wolf_armor_mold", "模具：狼鎧");
        translations.put("item.sakuramemorial.sword_mold", "模具：劍");
        translations.put("item.sakuramemorial.pickaxe_mold", "模具：鎬");
        translations.put("item.sakuramemorial.axe_mold", "模具：斧");
        translations.put("item.sakuramemorial.shovel_mold", "模具：鏟");
        translations.put("item.sakuramemorial.hoe_mold", "模具：鋤");
        translations.put("item.sakuramemorial.bow_mold", "模具：弓");
        translations.put("item.sakuramemorial.crossbow_mold", "模具：弩");
        translations.put("item.sakuramemorial.fishing_rod_mold", "模具：釣竿");
        translations.put("item.sakuramemorial.trident_mold", "模具：三叉戟");
        translations.put("item.sakuramemorial.hammer_mold", "模具：錘");
        translations.put("item.sakuramemorial.shear_mold", "模具：剪刀");
        translations.put("item.sakuramemorial.bucket_mold", "模具：桶");
        translations.put("item.sakuramemorial.arrow_mold", "模具：箭");
        translations.put("item.sakuramemorial.banner_pattern_mold", "模具：旗幟圖案");
        translations.put("item.sakuramemorial.pottery_sherd_mold", "模具：陶片");
        translations.put("item.sakuramemorial.template_mold", "模具：模板");
        translations.put("item.sakuramemorial.key_mold", "模具：鑰匙");
        translations.put("item.sakuramemorial.horn_mold", "模具：角");
        translations.put("item.sakuramemorial.disc_mold", "模具：唱片");
        translations.put("item.sakuramemorial.crystal_mold", "模具：水晶");
        translations.put("item.sakuramemorial.shard_mold", "模具：碎片");
        translations.put("item.sakuramemorial.clump_mold", "模具：團塊");
        translations.put("item.sakuramemorial.cable_mold", "模具：線纜");
        translations.put("item.sakuramemorial.elytra_mold", "模具：鞘翅");
        translations.put("item.sakuramemorial.installer_mold", "模具：安裝器");
        translations.put("item.sakuramemorial.upgrade_mold", "模具：升級");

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
        translations.put("item.sakuramemorial.enlightened_astral_nugget", "輝光星宇粒");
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
        translations.put("item.sakuramemorial.blank_mold", "空白模具");
        translations.put("item.sakuramemorial.blank_module", "空白模塊");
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
        translations.put("item.sakuramemorial.energy_card", "能量卡");
        translations.put("item.sakuramemorial.advanced_energy_card", "高級能量卡");
        translations.put("item.sakuramemorial.elite_energy_card", "精英能量卡");
        translations.put("item.sakuramemorial.ultimate_energy_card", "終極能量卡");
        translations.put("item.sakuramemorial.capacity_card", "容量卡");
        translations.put("item.sakuramemorial.advanced_capacity_card", "高級容量卡");
        translations.put("item.sakuramemorial.elite_capacity_card", "精英容量卡");
        translations.put("item.sakuramemorial.ultimate_capacity_card", "終極容量卡");
        translations.put("item.sakuramemorial.parallel_card", "並行卡");
        translations.put("item.sakuramemorial.advanced_parallel_card", "高級並行卡");
        translations.put("item.sakuramemorial.elite_parallel_card", "精英並行卡");
        translations.put("item.sakuramemorial.ultimate_parallel_card", "終極並行卡");
        translations.put("item.sakuramemorial.ae_output_card", "AE輸出卡");

        // 功能模塊
        translations.put("item.sakuramemorial.melting_module", "熔融模塊");
        translations.put("item.sakuramemorial.solidification_module", "凝固模塊");
        translations.put("item.sakuramemorial.vaporization_module", "蒸發模塊");
        translations.put("item.sakuramemorial.condensation_module", "冷凝模塊");
        translations.put("item.sakuramemorial.sublimation_module", "昇華模塊");
        translations.put("item.sakuramemorial.deposition_module", "凝華模塊");
        translations.put("item.sakuramemorial.furnace_module", "熔爐模塊");
        translations.put("item.sakuramemorial.blast_furnace_module", "高爐模塊");
        translations.put("item.sakuramemorial.smoker_module", "煙熏爐模塊");
        translations.put("item.sakuramemorial.campfire_module", "營火模塊");
        translations.put("item.sakuramemorial.mekanism_smelting_module", "通用機械熔煉模塊");
        translations.put("item.sakuramemorial.enderio_smelting_module", "末影接口熔煉模塊");
        translations.put("item.sakuramemorial.crystal_module", "水晶模塊");
        translations.put("item.sakuramemorial.crystal_dust_module", "水晶粉模塊");
        translations.put("item.sakuramemorial.crystal_cluster_module", "水晶簇模塊");
        translations.put("item.sakuramemorial.large_crystal_bud_module", "大水晶芽模塊");
        translations.put("item.sakuramemorial.medium_crystal_bud_module", "中水晶芽模塊");
        translations.put("item.sakuramemorial.small_crystal_bud_module", "小水晶芽模塊");
        translations.put("item.sakuramemorial.planting_module", "種植模塊");
        translations.put("item.sakuramemorial.matter_ball_module", "物質球模塊");
        translations.put("item.sakuramemorial.singularity_module", "奇點模塊");
        translations.put("item.sakuramemorial.singularity_block_module", "奇點立方模塊");
        translations.put("item.sakuramemorial.ae_crushing_module", "AE粉碎模塊");
        translations.put("item.sakuramemorial.mekanism_crushing_module", "通用機械粉碎模塊");
        translations.put("item.sakuramemorial.enderio_crushing_module", "末影接口粉碎模塊");
        translations.put("item.sakuramemorial.actually_additions_crushing_module", "實用拓展粉碎模塊");
        translations.put("item.sakuramemorial.decomposition_module", "分解模塊");
        translations.put("item.sakuramemorial.processor_module", "處理器模塊");
        translations.put("item.sakuramemorial.alloying_module_2x", "合金模塊2x");
        translations.put("item.sakuramemorial.alloying_module_3x", "合金模塊3x");
        translations.put("item.sakuramemorial.dyeing_module", "染色模塊");
        translations.put("item.sakuramemorial.charger_module", "AE充能台模塊");
        translations.put("item.sakuramemorial.enlightening_module", "輝光模塊");
        translations.put("item.sakuramemorial.atomic_reconstructor_module", "原子再構模塊");
        translations.put("item.sakuramemorial.empowerer_module", "賦能模塊");
        translations.put("item.sakuramemorial.energizing_orb_module", "Powah充能台模塊");
        translations.put("item.sakuramemorial.gravity_module", "引力模塊");
        translations.put("item.sakuramemorial.lightning_module", "閃電模塊");
        translations.put("item.sakuramemorial.natural_lightning_module", "自然閃電模塊");
        translations.put("item.sakuramemorial.firmament_conversion_module", "天穹轉換模塊");
        translations.put("item.sakuramemorial.data_energistics_conversion_module", "數據能源轉化模塊");
        translations.put("item.sakuramemorial.crystal_fixer_module", "水晶修復模塊");
        translations.put("item.sakuramemorial.circuit_cutter_module", "電路切片機模塊");
        translations.put("item.sakuramemorial.crystal_assembler_module", "水晶裝配器模塊");
        translations.put("item.sakuramemorial.circuit_cutter_plus_module", "超級電路切片機模塊");
        translations.put("item.sakuramemorial.crystal_assembler_plus_module", "超級水晶裝配器模塊");
        translations.put("item.sakuramemorial.reaction_chamber_module", "反應室模塊");
        translations.put("item.sakuramemorial.eco_working_station_module", "ECO工作站模塊");
        translations.put("item.sakuramemorial.eco_large_working_station_module", "ECO大工作站模塊");
        translations.put("item.sakuramemorial.ecop_processor_assembler_module", "ECOP處理器組裝機模塊");
        translations.put("item.sakuramemorial.meteorite_dissociator_module", "隕石解離機模塊");
        translations.put("item.sakuramemorial.circuit_etcher_module", "電路蝕刻機模塊");
        translations.put("item.sakuramemorial.crystal_aggregator_module", "晶能聚合器模塊");
        translations.put("item.sakuramemorial.crystal_infuser_module", "水晶注能機模塊");
        translations.put("item.sakuramemorial.crystal_pulverizer_module", "水晶粉碎機模塊");
        translations.put("item.sakuramemorial.entropy_reaction_chamber_module", "熵變反應室模塊");
        translations.put("item.sakuramemorial.pulse_centrifuge_module", "脈衝離心機模塊");
        translations.put("item.sakuramemorial.genesis_synthesizer_module", "創世合成儀模塊");
        translations.put("item.sakuramemorial.metallurgic_infuser_module", "冶金灌注機模塊");
        translations.put("item.sakuramemorial.osmium_compressor_module", "鋨壓縮機模塊");
        translations.put("item.sakuramemorial.purification_chamber_module", "淨化室模塊");
        translations.put("item.sakuramemorial.chemical_injection_chamber_module", "化學壓射室模塊");
        translations.put("item.sakuramemorial.chemical_dissolution_chamber_module", "化學溶解室模塊");
        translations.put("item.sakuramemorial.chemical_washer_module", "化學清洗機模塊");
        translations.put("item.sakuramemorial.pressurized_reaction_chamber_module", "加壓反應室模塊");
        translations.put("item.sakuramemorial.isotopic_centrifuge_module", "同位素離心機模塊");
        translations.put("item.sakuramemorial.nutritional_liquifier_module", "營養液化器模塊");
        translations.put("item.sakuramemorial.pigment_extractor_module", "顏料提取機模塊");
        translations.put("item.sakuramemorial.painting_machine_module", "上色機模塊");
        translations.put("item.sakuramemorial.solar_neutron_activator_module", "太陽能中子活化器模塊");
        translations.put("item.sakuramemorial.antiprotonic_nucleosynthesizer_module", "反質子核合成器模塊");
        translations.put("item.sakuramemorial.chemical_infuser_module", "化學灌注器模塊");
        translations.put("item.sakuramemorial.electrolytic_separator_module", "電解分離器模塊");
        translations.put("item.sakuramemorial.pigment_mixer_module", "顏料混合機模塊");
        translations.put("item.sakuramemorial.thermal_evaporation_module", "熱力蒸發塔模塊");
        translations.put("item.sakuramemorial.sps_module", "SPS超臨界移相器模塊");
        translations.put("item.sakuramemorial.canola_press_module", "油菜壓榨機模塊");
        translations.put("item.sakuramemorial.fermenting_barrel_module", "發酵桶模塊");
        translations.put("item.sakuramemorial.precision_sawmill_module", "精密鋸木機模塊");
        translations.put("item.sakuramemorial.recycler_module", "回收機模塊");
        translations.put("item.sakuramemorial.slice_n_splice_module", "頭顱切片機模塊");
        translations.put("item.sakuramemorial.soul_binder_module", "靈魂綁定機模塊");
        translations.put("item.sakuramemorial.time_transform_module", "時間轉換模塊");
        translations.put("item.sakuramemorial.memorial_staff", "幻憶手杖");
        translations.put("block.sakuramemorial.omni_galvanizer", "萬象凝能儀");
        translations.put("block.sakuramemorial.sakura_generator", "繁櫻發電儀");
        translations.put("block.sakuramemorial.sakura_mixer", "繁櫻混合儀");
        translations.put("block.sakuramemorial.sakura_bottling_station", "繁櫻灌裝站");
        translations.put("block.sakuramemorial.sakura_fusion_core", "繁櫻聚合核心");
        translations.put("block.sakuramemorial.basic_sakura_memorial_energy_cell", "基礎繁櫻幻憶能源元件");
        translations.put("block.sakuramemorial.advanced_sakura_memorial_energy_cell", "高級繁櫻幻憶能源元件");
        translations.put("block.sakuramemorial.elite_sakura_memorial_energy_cell", "精英繁櫻幻憶能源元件");
        translations.put("block.sakuramemorial.ultimate_sakura_memorial_energy_cell", "終極繁櫻幻憶能源元件");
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
        translations.put("tooltip.sakuramemorial.memorial_staff.desc", "右鍵採集各類母岩、基岩或蒼穹轉換核心（每次消耗 10,000 AE）");
        translations.put("message.sakuramemorial.memorial_staff.no_energy", "AE 能量不足（需要 10,000 AE）");
        translations.put("gui.sakuramemorial.slot.function.title", "功能槽");
        translations.put("gui.sakuramemorial.slot.function.accepts", "可放入的模塊 / 模具：");
        translations.put("gui.sakuramemorial.slot.function.molds", "各類成型 / 打包 / 拆解模具");
        translations.put("gui.sakuramemorial.slot.function.presses", "壓印模板（AE2 與繁櫻幻憶）");
        translations.put("gui.sakuramemorial.slot.function.world_triggers", "裝滿的流體桶 / 微型 TNT");
        translations.put("gui.sakuramemorial.slot.function.more", "……以及其餘 %s 種模塊");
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
        translations.put("tooltip.sakuramemorial.fusion_module.energy_overdrive", "繁櫻聚合核心裝有至少 1 張終極能量卡時：電量上限提升至 %s AE");
        translations.put("gui.sakuramemorial.chemical_input", "化學品輸入槽");
        translations.put("gui.sakuramemorial.chemical_output", "化學品輸出槽");
        translations.put("gui.sakuramemorial.priority", "優先級");
        translations.put("gui.sakuramemorial.export_input_ae", "將輸入欄輸出至 AE 網路");
        translations.put("gui.sakuramemorial.export_output_ae", "將輸出欄輸出至 AE 網路");
        translations.put("gui.sakuramemorial.ae_export_priority.ae_first", "匯出優先：優先輸出至 ME 網路");
        translations.put("gui.sakuramemorial.ae_export_priority.io_first", "匯出優先：優先尊重機器側面 IO");
        translations.put("gui.sakuramemorial.ae_export_priority.hint", "點擊切換匯出優先級");
        translations.put("gui.sakuramemorial.clear_tank", "清空槽位");
        translations.put("gui.sakuramemorial.exact_count", "精確數量: %s");
        translations.put("jei.sakuramemorial.collapsor.any_item", "任意物品（排除物質球、奇點、奇點立方）");
        translations.put("jei.sakuramemorial.collapsor.any_fluid", "任意液體");
        translations.put("gui.sakuramemorial.show_recipes", "顯示配方");
        translations.put("gui.sakuramemorial.jade.module", "功能模塊: %s");
        translations.put("gui.sakuramemorial.jade.none", "無");
        translations.put("gui.sakuramemorial.jade.progress", "進度: %s");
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
        translations.put("gui.sakuramemorial.mode.enlightening", "輝光");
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
        translations.put("tooltip.sakuramemorial.storage_cell.whitelist", "僅限存儲繁櫻幻憶專屬 AE 鍵");
        translations.put("item.sakuramemorial.sakura_memorial_cell_housing", "繁櫻幻憶元件外殼");
        translations.put("block.sakuramemorial.sakura_dreamweaver", "繁櫻織夢儀");
        translations.put("gui.sakuramemorial.mode.dreamweaving", "織夢合成");
        translations.put("gui.sakuramemorial.ae_key_input", "AE 鍵輸入（僅預覽）");
        translations.put("gui.sakuramemorial.ae_key_output", "AE 鍵輸出（僅預覽）");
        translations.put("gui.sakuramemorial.ae_key_empty", "空");
        translations.put("item.sakuramemorial.lightning_assembly_module", "閃電裝配室模塊");
        translations.put("item.sakuramemorial.lightning_simulation_module", "閃電模擬室模塊");
        translations.put("item.sakuramemorial.overload_processing_module", "過載處理工廠模塊");
        translations.put("item.sakuramemorial.data_reassembler_module", "數據重組器模塊");
        translations.put("item.sakuramemorial.data_integrated_charger_module", "整合數據充能器模塊");
        translations.put("item.sakuramemorial.gravity_factory_module", "引力加工廠模塊");
        translations.put("item.sakuramemorial.heavy_water_module", "重水模塊");
        translations.put("item.sakuramemorial.heat_module", "加熱模塊");
        translations.put("item.sakuramemorial.superheat_module", "超級加熱模塊");
        translations.put("item.sakuramemorial.create_compacting_module", "動力塑形模塊");
        translations.put("item.sakuramemorial.create_compacting_heated_module", "加熱動力塑形模塊");
        translations.put("item.sakuramemorial.create_compacting_superheated_module", "超熱動力塑形模塊");
        translations.put("item.sakuramemorial.create_mixing_module", "動力攪拌模塊");
        translations.put("item.sakuramemorial.create_mixing_heated_module", "加熱動力攪拌模塊");
        translations.put("item.sakuramemorial.create_mixing_superheated_module", "超熱動力攪拌模塊");
        translations.put("item.sakuramemorial.create_milling_module", "動力研磨模塊");
        translations.put("item.sakuramemorial.create_crushing_module", "動力粉碎模塊");
        translations.put("item.sakuramemorial.create_splashing_module", "鼓風洗滌模塊");
        translations.put("item.sakuramemorial.create_haunting_module", "鼓風纏魂模塊");
        translations.put("item.sakuramemorial.create_polishing_module", "砂紙打磨模塊");
        translations.put("item.sakuramemorial.create_mechanical_crafting_module", "動力合成模塊");
        translations.put("item.sakuramemorial.create_sequenced_assembly_module", "序列組裝模塊");
        translations.put("item.sakuramemorial.ec_basic_table_module", "基礎合成台模塊");
        translations.put("item.sakuramemorial.ec_advanced_table_module", "高級合成台模塊");
        translations.put("item.sakuramemorial.ec_elite_table_module", "精英合成台模塊");
        translations.put("item.sakuramemorial.ec_ultimate_table_module", "終極合成台模塊");
        translations.put("item.sakuramemorial.ec_combination_module", "組合合成模塊");
        translations.put("item.sakuramemorial.ec_ender_crafting_module", "末影合成模塊");
        translations.put("item.sakuramemorial.ec_flux_crafting_module", "通量合成模塊");
        translations.put("item.sakuramemorial.ec_compressor_module", "量子壓縮模塊");
        translations.put("item.sakuramemorial.avaritia_sculk_table_module", "幽匿工作台模塊");
        translations.put("item.sakuramemorial.avaritia_nether_table_module", "下界工作台模塊");
        translations.put("item.sakuramemorial.avaritia_end_table_module", "末地工作台模塊");
        translations.put("item.sakuramemorial.avaritia_extreme_table_module", "終極工作台模塊");
        translations.put("item.sakuramemorial.avaritia_smithing_module", "終極鍛造模塊");
        translations.put("item.sakuramemorial.avaritia_compressor_module", "中子壓縮模塊");
        translations.put("item.sakuramemorial.fd_cooking_module", "廚鍋烹飪模塊");
        translations.put("item.sakuramemorial.fd_cutting_module", "砧板切割模塊");
        translations.put("item.sakuramemorial.avaritia_cooking_module", "終極廚鍋模塊");
        translations.put("item.sakuramemorial.avaritia_stove_module", "終極爐灶模塊");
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

        formatChineseModuleAndMoldNames(translations, true);
        translations.forEach(this::add);
    }

    private static void formatChineseModuleAndMoldNames(Map<String, String> translations, boolean traditional) {
        String modLabel = traditional ? "模塊" : "模块";
        String moldLabel = "模具";
        for (Map.Entry<String, String> entry : translations.entrySet()) {
            String key = entry.getKey();
            if (!key.startsWith("item.sakuramemorial.")) {
                continue;
            }
            String path = key.substring("item.sakuramemorial.".length());
            if ("blank_module".equals(path) || "blank_mold".equals(path)) {
                continue;
            }
            String val = entry.getValue();
            if (path.endsWith("_module") || path.contains("_module_")) {
                String stripped = val.replace(modLabel, "").replaceFirst("^[\\s:：]+", "").trim();
                entry.setValue(modLabel + ": " + stripped);
            } else if (path.endsWith("_mold") || path.contains("_mold_")) {
                String stripped = val.replace(moldLabel, "").replaceFirst("^[\\s:：]+", "").trim();
                entry.setValue(moldLabel + ": " + stripped);
            }
        }
    }

    private String toItemDisplayName(String path) {
        if ("blank_module".equals(path) || "blank_mold".equals(path)) {
            return toDisplayName(path);
        }
        if (path.endsWith("_module")) {
            String base = path.substring(0, path.length() - "_module".length());
            return "Module: " + toDisplayName(base);
        }
        if (path.contains("_module_")) {
            String base = path.replace("_module_", "_");
            return "Module: " + toDisplayName(base);
        }
        if (path.endsWith("_mold")) {
            String base = path.substring(0, path.length() - "_mold".length());
            return "Mold: " + toDisplayName(base);
        }
        if (path.contains("_mold_")) {
            String base = path.replace("_mold_", "_");
            return "Mold: " + toDisplayName(base);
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
