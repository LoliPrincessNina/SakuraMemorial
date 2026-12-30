package com.sakurarina.sakuramemorial.recipe;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import net.neoforged.neoforge.registries.datamaps.builtin.Waxable;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Resolves vanilla right-click tool block transformations ({@code sakuramemorial:vanilla_tool_right_click})
 * and copper waxing ({@code sakuramemorial:waxing}) for Sakura Starbreaker, using NeoForge's
 * non-deprecated {@link NeoForgeDataMaps#WAXABLES} data map.
 */
public final class SakuraStarbreakerRightClickHelper {

    public static final int BASE_TICKS = 20;

    public record Outcome(List<ItemStack> outputs, Item toolIcon) {
        public List<ItemStack> copyOutputs() {
            List<ItemStack> copy = new ArrayList<>(outputs.size());
            for (ItemStack s : outputs) {
                copy.add(s.copy());
            }
            return copy;
        }
    }

    public record JeiEntry(ItemStack input, ItemStack toolIcon, boolean consumeSecond, List<ItemStack> outputs) {
    }

    private SakuraStarbreakerRightClickHelper() {
    }

    private static Map<Block, Block> buildWaxOnMap() {
        Map<Block, Block> map = new HashMap<>();
        var dataMap = BuiltInRegistries.BLOCK.getDataMap(NeoForgeDataMaps.WAXABLES);
        for (Map.Entry<ResourceKey<Block>, Waxable> entry : dataMap.entrySet()) {
            Block unwaxed = BuiltInRegistries.BLOCK.get(entry.getKey());
            if (unwaxed != null && unwaxed != Blocks.AIR && entry.getValue() != null) {
                Block waxed = entry.getValue().waxed();
                if (waxed != null && waxed != Blocks.AIR) {
                    map.put(unwaxed, waxed);
                }
            }
        }
        return map;
    }

    private static Map<Block, Block> buildWaxOffMap() {
        Map<Block, Block> map = new HashMap<>();
        for (Map.Entry<Block, Block> e : buildWaxOnMap().entrySet()) {
            map.put(e.getValue(), e.getKey());
        }
        return map;
    }

    @Nullable
    public static ItemStack resolveWaxedOutput(ItemStack inputStack) {
        if (inputStack.isEmpty() || !(inputStack.getItem() instanceof BlockItem bi)) {
            return null;
        }
        Waxable data = BuiltInRegistries.BLOCK.wrapAsHolder(bi.getBlock()).getData(NeoForgeDataMaps.WAXABLES);
        if (data == null || data.waxed() == null) {
            return null;
        }
        Item outItem = data.waxed().asItem();
        return outItem != Items.AIR ? new ItemStack(outItem) : null;
    }

    public static boolean isAllowedWaxingInput(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return stack.is(Items.HONEYCOMB) || resolveWaxedOutput(stack) != null;
    }

    public static boolean isAllowedInput(ItemStack stack) {
        return !stack.isEmpty() && !resolveOutcomes(stack).isEmpty();
    }

    public static List<Outcome> resolveOutcomes(ItemStack inputStack) {
        if (inputStack.isEmpty() || !(inputStack.getItem() instanceof BlockItem bi)) {
            return List.of();
        }
        return resolveBlockOutcomes(bi.getBlock(), buildWaxOffMap());
    }

    private static List<Outcome> resolveBlockOutcomes(Block block, Map<Block, Block> waxOffMap) {
        if (block == Blocks.AIR) {
            return List.of();
        }
        BlockState state = block.defaultBlockState();
        List<Outcome> out = new ArrayList<>(2);

        // 1. Axe: Strip logs / woods / bamboo blocks
        BlockState stripped = AxeItem.getAxeStrippingState(state);
        if (stripped != null && stripped.getBlock() != block) {
            Item outItem = stripped.getBlock().asItem();
            if (outItem != Items.AIR) {
                out.add(new Outcome(List.of(new ItemStack(outItem)), Items.DIAMOND_AXE));
            }
        }

        // 2. Axe: Wax off waxed copper blocks (via non-deprecated NeoForgeDataMaps.WAXABLES)
        Block unwaxed = waxOffMap.get(block);
        if (unwaxed != null && unwaxed != block) {
            Item outItem = unwaxed.asItem();
            if (outItem != Items.AIR) {
                out.add(new Outcome(List.of(new ItemStack(outItem)), Items.DIAMOND_AXE));
            }
        }

        // 3. Axe: Scrape oxidized / weathered / exposed copper
        Optional<BlockState> scraped = WeatheringCopper.getPrevious(state);
        if (scraped.isPresent() && scraped.get().getBlock() != block) {
            Item outItem = scraped.get().getBlock().asItem();
            if (outItem != Items.AIR) {
                out.add(new Outcome(List.of(new ItemStack(outItem)), Items.DIAMOND_AXE));
            }
        }

        // 4. Shears: Carve pumpkin -> carved_pumpkin + 4 pumpkin_seeds
        if (block == Blocks.PUMPKIN) {
            out.add(new Outcome(
                    List.of(new ItemStack(Items.CARVED_PUMPKIN), new ItemStack(Items.PUMPKIN_SEEDS, 4)),
                    Items.SHEARS));
        }

        // 5. Brush: Suspicious sand / gravel -> sand / gravel
        if (block == Blocks.SUSPICIOUS_SAND) {
            out.add(new Outcome(List.of(new ItemStack(Items.SAND)), Items.BRUSH));
        } else if (block == Blocks.SUSPICIOUS_GRAVEL) {
            out.add(new Outcome(List.of(new ItemStack(Items.GRAVEL)), Items.BRUSH));
        }

        // 6. Hoe: Till soil variants
        if (block == Blocks.GRASS_BLOCK || block == Blocks.DIRT || block == Blocks.DIRT_PATH) {
            out.add(new Outcome(List.of(new ItemStack(Items.FARMLAND)), Items.DIAMOND_HOE));
        } else if (block == Blocks.COARSE_DIRT) {
            out.add(new Outcome(List.of(new ItemStack(Items.DIRT)), Items.DIAMOND_HOE));
        } else if (block == Blocks.ROOTED_DIRT) {
            out.add(new Outcome(
                    List.of(new ItemStack(Items.DIRT), new ItemStack(Items.HANGING_ROOTS)),
                    Items.DIAMOND_HOE));
        }

        // 7. Shovel: Flatten soil variants -> dirt_path
        if (block == Blocks.GRASS_BLOCK
                || block == Blocks.DIRT
                || block == Blocks.PODZOL
                || block == Blocks.COARSE_DIRT
                || block == Blocks.MYCELIUM
                || block == Blocks.ROOTED_DIRT) {
            out.add(new Outcome(List.of(new ItemStack(Items.DIRT_PATH)), Items.DIAMOND_SHOVEL));
        }

        return out;
    }

    /**
     * Enumerates all vanilla right-click tool transformations AND copper waxing entries for JEI display.
     */
    public static List<JeiEntry> buildAllJeiEntries() {
        List<JeiEntry> entries = new ArrayList<>();
        Map<Block, Block> waxOnMap = buildWaxOnMap();
        Map<Block, Block> waxOffMap = new HashMap<>(waxOnMap.size());
        for (Map.Entry<Block, Block> e : waxOnMap.entrySet()) {
            waxOffMap.put(e.getValue(), e.getKey());
        }

        for (Block block : BuiltInRegistries.BLOCK) {
            Item inItem = block.asItem();
            if (inItem == Items.AIR) {
                continue;
            }
            for (Outcome o : resolveBlockOutcomes(block, waxOffMap)) {
                entries.add(new JeiEntry(new ItemStack(inItem), new ItemStack(o.toolIcon()), false, o.copyOutputs()));
            }
            Block waxed = waxOnMap.get(block);
            if (waxed != null && waxed.asItem() != Items.AIR) {
                entries.add(new JeiEntry(
                        new ItemStack(inItem),
                        new ItemStack(Items.HONEYCOMB),
                        true,
                        List.of(new ItemStack(waxed.asItem()))));
            }
        }
        return entries;
    }
}
