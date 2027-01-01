package com.sakurarina.sakuramemorial.recipe;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import net.neoforged.neoforge.registries.datamaps.builtin.Waxable;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Resolves vanilla and NeoForge-modded right-click tool block transformations
 * ({@code sakuramemorial:vanilla_tool_right_click}) and copper waxing ({@code sakuramemorial:waxing})
 * for Sakura Starbreaker, supporting {@link AxeItem#getAxeStrippingState},
 * {@link Block#getToolModifiedState}, {@link net.neoforged.neoforge.event.level.BlockEvent.BlockToolModificationEvent},
 * {@link NeoForgeDataMaps#WAXABLES}, and registry stripped-log conventions.
 */
public final class SakuraStarbreakerRightClickHelper {

    public static final int BASE_TICKS = 20;

    private static final Map<Block, List<Outcome>> OUTCOME_CACHE = new ConcurrentHashMap<>();
    private static volatile boolean cacheBuiltWithLevel = false;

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

    private static final class ProbeUseOnContext extends UseOnContext {
        ProbeUseOnContext(@Nullable Level level, ItemStack toolStack) {
            super(level, null, InteractionHand.MAIN_HAND, toolStack,
                    new BlockHitResult(Vec3.ZERO, Direction.UP, BlockPos.ZERO, false));
        }
    }

    private SakuraStarbreakerRightClickHelper() {
    }

    public static void clearCache() {
        OUTCOME_CACHE.clear();
        cacheBuiltWithLevel = false;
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
        return isAllowedInput(null, stack);
    }

    public static boolean isAllowedInput(@Nullable Level level, ItemStack stack) {
        return !stack.isEmpty() && !resolveOutcomes(level, stack).isEmpty();
    }

    public static List<Outcome> resolveOutcomes(ItemStack inputStack) {
        return resolveOutcomes(null, inputStack);
    }

    public static List<Outcome> resolveOutcomes(@Nullable Level level, ItemStack inputStack) {
        if (inputStack.isEmpty() || !(inputStack.getItem() instanceof BlockItem bi)) {
            return List.of();
        }
        Block block = bi.getBlock();
        if (level != null && !cacheBuiltWithLevel) {
            OUTCOME_CACHE.clear();
            cacheBuiltWithLevel = true;
        }
        List<Outcome> cached = OUTCOME_CACHE.get(block);
        if (cached != null) {
            return cached;
        }
        List<Outcome> computed = List.copyOf(resolveBlockOutcomes(level, block, buildWaxOffMap()));
        OUTCOME_CACHE.put(block, computed);
        return computed;
    }

    @Nullable
    private static BlockState probeToolModifiedState(
            @Nullable Level level, BlockState state, ItemAbility ability, Item tool) {
        UseOnContext ctx = new ProbeUseOnContext(level, new ItemStack(tool));
        if (level != null) {
            try {
                // Executes both Block#getToolModifiedState and NeoForge's BlockToolModificationEvent
                BlockState modified = state.getToolModifiedState(ctx, ability, true);
                if (modified != null && modified.getBlock() != state.getBlock()) {
                    return modified;
                }
                return null;
            } catch (Throwable ignored) {
                // Fall back to direct block query if an event listener expects a non-null Player
            }
        }
        try {
            BlockState modified = state.getBlock().getToolModifiedState(state, ctx, ability, true);
            if (modified != null && modified.getBlock() != state.getBlock()) {
                return modified;
            }
        } catch (Throwable ignored) {
            // Block implementation requires a live world/player; handled by fallbacks
        }
        return null;
    }

    @Nullable
    private static Block resolveStrippedBlock(@Nullable Level level, Block block, BlockState state) {
        // 1a. Vanilla AxeItem.STRIPPABLES
        BlockState stripped = AxeItem.getAxeStrippingState(state);
        if (stripped != null && stripped.getBlock() != block) {
            return stripped.getBlock();
        }

        // 1b. NeoForge Block#getToolModifiedState + BlockToolModificationEvent (covers this mod & other mods)
        BlockState moddedStripped = probeToolModifiedState(level, state, ItemAbilities.AXE_STRIP, Items.DIAMOND_AXE);
        if (moddedStripped != null && moddedStripped.getBlock() != block) {
            return moddedStripped.getBlock();
        }

        // 1c. Universal Minecraft/modded stripped log/wood registry naming fallback
        if (block instanceof RotatedPillarBlock || state.is(BlockTags.LOGS)) {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
            String path = id.getPath();
            if (!path.startsWith("stripped_")) {
                ResourceLocation strippedId = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "stripped_" + path);
                if (BuiltInRegistries.BLOCK.containsKey(strippedId)) {
                    Block candidate = BuiltInRegistries.BLOCK.get(strippedId);
                    if (candidate != Blocks.AIR && candidate != block) {
                        return candidate;
                    }
                }
            }
        }

        return null;
    }

    private static void addUniqueOutcome(List<Outcome> out, List<ItemStack> outputs, Item toolIcon) {
        if (outputs.isEmpty()) {
            return;
        }
        Item primaryOut = outputs.get(0).getItem();
        for (Outcome existing : out) {
            if (existing.toolIcon() == toolIcon
                    && !existing.outputs().isEmpty()
                    && existing.outputs().get(0).getItem() == primaryOut) {
                return;
            }
        }
        out.add(new Outcome(outputs, toolIcon));
    }

    private static List<Outcome> resolveBlockOutcomes(@Nullable Level level, Block block, Map<Block, Block> waxOffMap) {
        if (block == Blocks.AIR) {
            return List.of();
        }
        BlockState state = block.defaultBlockState();
        List<Outcome> out = new ArrayList<>(2);

        // 1. Axe: Strip logs / woods / stems / hyphae / bamboo blocks (vanilla + modded)
        Block strippedBlock = resolveStrippedBlock(level, block, state);
        if (strippedBlock != null && strippedBlock != block) {
            Item outItem = strippedBlock.asItem();
            if (outItem != Items.AIR) {
                addUniqueOutcome(out, List.of(new ItemStack(outItem)), Items.DIAMOND_AXE);
            }
        }

        // 2. Axe: Wax off waxed copper / modded waxed blocks
        Block unwaxed = waxOffMap.get(block);
        if (unwaxed == null) {
            BlockState moddedUnwaxed = probeToolModifiedState(level, state, ItemAbilities.AXE_WAX_OFF, Items.DIAMOND_AXE);
            if (moddedUnwaxed != null) {
                unwaxed = moddedUnwaxed.getBlock();
            }
        }
        if (unwaxed != null && unwaxed != block) {
            Item outItem = unwaxed.asItem();
            if (outItem != Items.AIR) {
                addUniqueOutcome(out, List.of(new ItemStack(outItem)), Items.DIAMOND_AXE);
            }
        }

        // 3. Axe: Scrape oxidized / weathered / exposed copper (vanilla + modded)
        Block scrapedBlock = null;
        Optional<BlockState> scraped = WeatheringCopper.getPrevious(state);
        if (scraped.isPresent() && scraped.get().getBlock() != block) {
            scrapedBlock = scraped.get().getBlock();
        } else {
            BlockState moddedScraped = probeToolModifiedState(level, state, ItemAbilities.AXE_SCRAPE, Items.DIAMOND_AXE);
            if (moddedScraped != null && moddedScraped.getBlock() != block) {
                scrapedBlock = moddedScraped.getBlock();
            }
        }
        if (scrapedBlock != null) {
            Item outItem = scrapedBlock.asItem();
            if (outItem != Items.AIR) {
                addUniqueOutcome(out, List.of(new ItemStack(outItem)), Items.DIAMOND_AXE);
            }
        }

        // 4. Shears: Carve pumpkin -> carved_pumpkin + 4 pumpkin_seeds
        if (block == Blocks.PUMPKIN) {
            addUniqueOutcome(out,
                    List.of(new ItemStack(Items.CARVED_PUMPKIN), new ItemStack(Items.PUMPKIN_SEEDS, 4)),
                    Items.SHEARS);
        }

        // 5. Brush: Suspicious sand / gravel -> sand / gravel
        if (block == Blocks.SUSPICIOUS_SAND) {
            addUniqueOutcome(out, List.of(new ItemStack(Items.SAND)), Items.BRUSH);
        } else if (block == Blocks.SUSPICIOUS_GRAVEL) {
            addUniqueOutcome(out, List.of(new ItemStack(Items.GRAVEL)), Items.BRUSH);
        }

        // 6. Hoe: Till soil variants (vanilla + modded)
        boolean matchedVanillaHoe = false;
        if (block == Blocks.GRASS_BLOCK || block == Blocks.DIRT || block == Blocks.DIRT_PATH) {
            addUniqueOutcome(out, List.of(new ItemStack(Items.FARMLAND)), Items.DIAMOND_HOE);
            matchedVanillaHoe = true;
        } else if (block == Blocks.COARSE_DIRT) {
            addUniqueOutcome(out, List.of(new ItemStack(Items.DIRT)), Items.DIAMOND_HOE);
            matchedVanillaHoe = true;
        } else if (block == Blocks.ROOTED_DIRT) {
            addUniqueOutcome(out,
                    List.of(new ItemStack(Items.DIRT), new ItemStack(Items.HANGING_ROOTS)),
                    Items.DIAMOND_HOE);
            matchedVanillaHoe = true;
        }
        if (!matchedVanillaHoe) {
            BlockState moddedTilled = probeToolModifiedState(level, state, ItemAbilities.HOE_TILL, Items.DIAMOND_HOE);
            if (moddedTilled != null && moddedTilled.getBlock() != block) {
                Item outItem = moddedTilled.getBlock().asItem();
                if (outItem != Items.AIR) {
                    addUniqueOutcome(out, List.of(new ItemStack(outItem)), Items.DIAMOND_HOE);
                }
            }
        }

        // 7. Shovel: Flatten soil variants -> dirt_path (vanilla + modded)
        boolean matchedVanillaShovel = false;
        if (block == Blocks.GRASS_BLOCK
                || block == Blocks.DIRT
                || block == Blocks.PODZOL
                || block == Blocks.COARSE_DIRT
                || block == Blocks.MYCELIUM
                || block == Blocks.ROOTED_DIRT) {
            addUniqueOutcome(out, List.of(new ItemStack(Items.DIRT_PATH)), Items.DIAMOND_SHOVEL);
            matchedVanillaShovel = true;
        }
        if (!matchedVanillaShovel) {
            BlockState moddedFlattened = probeToolModifiedState(level, state, ItemAbilities.SHOVEL_FLATTEN, Items.DIAMOND_SHOVEL);
            if (moddedFlattened != null && moddedFlattened.getBlock() != block) {
                Item outItem = moddedFlattened.getBlock().asItem();
                if (outItem != Items.AIR) {
                    addUniqueOutcome(out, List.of(new ItemStack(outItem)), Items.DIAMOND_SHOVEL);
                }
            }
        }

        return out;
    }

    /**
     * Enumerates all vanilla &amp; modded right-click tool transformations AND copper waxing entries for JEI display.
     */
    public static List<JeiEntry> buildAllJeiEntries(@Nullable Level level) {
        clearCache();
        if (level != null) {
            cacheBuiltWithLevel = true;
        }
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
            List<Outcome> outcomes = List.copyOf(resolveBlockOutcomes(level, block, waxOffMap));
            OUTCOME_CACHE.put(block, outcomes);
            for (Outcome o : outcomes) {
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
