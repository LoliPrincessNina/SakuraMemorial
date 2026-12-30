package com.sakurarina.sakuramemorial.recipe;

import appeng.api.implementations.items.IAEItemPowerStorage;
import appeng.api.storage.cells.IBasicCellItem;
import appeng.api.storage.cells.ICellWorkbenchItem;
import appeng.crafting.pattern.EncodedPatternItem;
import com.sakurarina.sakuramemorial.block.AstralSpireControllerBlock;
import com.sakurarina.sakuramemorial.block.AstralSpireUnitBlock;
import com.sakurarina.sakuramemorial.block.MnemosyneAthenaeumCoreBlock;
import com.sakurarina.sakuramemorial.block.MnemosyneAthenaeumUnitBlock;
import com.sakurarina.sakuramemorial.block.PermafrostPantheonControllerBlock;
import com.sakurarina.sakuramemorial.block.PermafrostPantheonUnitBlock;
import com.sakurarina.sakuramemorial.block.SakuraWonderlandCoreBlock;
import com.sakurarina.sakuramemorial.block.SakuraWonderlandUnitBlock;
import com.sakurarina.sakuramemorial.block.SomniumPlanisphereControllerBlock;
import com.sakurarina.sakuramemorial.block.SomniumPlanisphereUnitBlock;
import com.sakurarina.sakuramemorial.config.SakuraServerConfig;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.item.SakuraModuleItem;
import com.sakurarina.sakuramemorial.util.ModTags;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.Tags;

import java.util.Set;

/**
 * Shared protection filter preventing valuable items, gear, containers, storage cells, and modules
 * from being accidentally destroyed by junk-consuming recipes:
 * <ul>
 *   <li>Sakura Collapsor (Matter Ball condensing)</li>
 *   <li>Sakura Starbreaker (AE2GVT Graviton Collector &amp; Data Energistics Data Sanctum)</li>
 * </ul>
 * Controlled via {@link SakuraServerConfig} ({@code [machines.junk_protection]}) and item tags
 * ({@code #sakuramemorial:junk_condense_blacklist} / {@code #sakuramemorial:junk_condense_whitelist}).
 */
public final class JunkCondenseFilter {

    private JunkCondenseFilter() {
    }

    /**
     * Returns {@code true} if the stack is protected and MUST NOT be consumed as junk.
     */
    public static boolean isProtectedFromJunkConsumption(ItemStack stack) {
        if (stack == null || stack.isEmpty() || ModItems.isPlaceholder(stack)
                || stack.getItem() instanceof com.sakurarina.sakuramemorial.item.EnvironmentCardItem) {
            return true;
        }
        if (!SakuraServerConfig.isJunkProtectionEnabled()) {
            return false;
        }

        Item item = stack.getItem();
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);

        // 1. Explicit whitelist override (tag or server config)
        if (stack.is(ModTags.Items.JUNK_CONDENSE_WHITELIST)
                || matchesIdOrTag(stack, itemId,
                SakuraServerConfig.getJunkExtraWhitelistIds(),
                SakuraServerConfig.getJunkExtraWhitelistTags())) {
            return false;
        }

        // 2. Explicit blacklist (tag or server config)
        if (stack.is(ModTags.Items.JUNK_CONDENSE_BLACKLIST)
                || matchesIdOrTag(stack, itemId,
                SakuraServerConfig.getJunkExtraBlacklistIds(),
                SakuraServerConfig.getJunkExtraBlacklistTags())) {
            return true;
        }

        // 3. Tools, armor, weapons, equipables, Curios, and damageable gear
        if (SakuraServerConfig.isJunkExcludeToolsAndArmor() && isToolOrArmor(stack, item)) {
            return true;
        }

        // 4. Container items (Shulker Boxes, Bundles, items carrying container/bundle components)
        if (SakuraServerConfig.isJunkExcludeContainers() && isContainerItem(stack, item)) {
            return true;
        }

        // 5. AE2 storage cells, encoded patterns, Sakura modules, multiblock cores/units
        if (SakuraServerConfig.isJunkExcludeStorageAndModules() && isStorageOrModuleItem(stack, item, itemId)) {
            return true;
        }

        // 6. Enchanted items, enchanted books, and custom-named items
        if (SakuraServerConfig.isJunkExcludeEnchantedOrNamed() && isEnchantedOrCustomNamed(stack)) {
            return true;
        }

        // 7. Rechargeable FE / AE energy items
        if (SakuraServerConfig.isJunkExcludeEnergyItems() && isEnergyItem(stack, item)) {
            return true;
        }

        // 8. Rare / Epic rarity items
        if (SakuraServerConfig.isJunkExcludeRareItems() && isHighRarity(stack)) {
            return true;
        }

        return false;
    }

    private static boolean matchesIdOrTag(
            ItemStack stack,
            ResourceLocation itemId,
            Set<ResourceLocation> ids,
            Set<ResourceLocation> tags
    ) {
        if (!ids.isEmpty() && ids.contains(itemId)) {
            return true;
        }
        if (!tags.isEmpty()) {
            for (ResourceLocation tagId : tags) {
                if (stack.is(TagKey.create(Registries.ITEM, tagId))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isToolOrArmor(ItemStack stack, Item item) {
        if (stack.isDamageableItem() || stack.has(DataComponents.TOOL)) {
            return true;
        }
        if (item instanceof ArmorItem
                || item instanceof Equipable
                || item instanceof DiggerItem
                || item instanceof SwordItem
                || item instanceof TieredItem
                || item instanceof ShearsItem
                || item instanceof BowItem
                || item instanceof CrossbowItem
                || item instanceof TridentItem
                || item instanceof ShieldItem) {
            return true;
        }
        if (stack.is(Tags.Items.TOOLS) || stack.is(Tags.Items.ARMORS)) {
            return true;
        }
        // Any Curios accessory tag (curios:*)
        return stack.getTags().anyMatch(t -> "curios".equals(t.location().getNamespace()));
    }

    private static boolean isContainerItem(ItemStack stack, Item item) {
        if (stack.has(DataComponents.CONTAINER) || stack.has(DataComponents.BUNDLE_CONTENTS)) {
            return true;
        }
        return item instanceof BlockItem bi && bi.getBlock() instanceof ShulkerBoxBlock;
    }

    private static boolean isStorageOrModuleItem(ItemStack stack, Item item, ResourceLocation itemId) {
        if (item instanceof SakuraModuleItem) {
            return true;
        }
        if (item instanceof IBasicCellItem
                || item instanceof ICellWorkbenchItem
                || item instanceof EncodedPatternItem<?>) {
            return true;
        }
        if (item instanceof BlockItem bi) {
            Block blk = bi.getBlock();
            if (blk instanceof SomniumPlanisphereControllerBlock
                    || blk instanceof SomniumPlanisphereUnitBlock
                    || blk instanceof SakuraWonderlandCoreBlock
                    || blk instanceof SakuraWonderlandUnitBlock
                    || blk instanceof PermafrostPantheonControllerBlock
                    || blk instanceof PermafrostPantheonUnitBlock
                    || blk instanceof AstralSpireControllerBlock
                    || blk instanceof AstralSpireUnitBlock
                    || blk instanceof MnemosyneAthenaeumCoreBlock
                    || blk instanceof MnemosyneAthenaeumUnitBlock) {
                return true;
            }
        }
        // Common AE2 / addon utility tools (memory card, network tool, entangled singularity, wireless terminals)
        if ("ae2".equals(itemId.getNamespace())) {
            String path = itemId.getPath();
            if (path.contains("memory_card")
                    || path.contains("network_tool")
                    || path.contains("entangled_singularity")
                    || path.contains("wireless_")
                    || path.contains("storage_cell")
                    || path.contains("spatial_storage_cell")
                    || path.contains("portable_")) {
                return true;
            }
        }
        return false;
    }

    private static boolean isEnchantedOrCustomNamed(ItemStack stack) {
        if (stack.isEnchanted() || stack.has(DataComponents.CUSTOM_NAME)) {
            return true;
        }
        var stored = stack.get(DataComponents.STORED_ENCHANTMENTS);
        return stored != null && !stored.isEmpty();
    }

    private static boolean isEnergyItem(ItemStack stack, Item item) {
        if (item instanceof IAEItemPowerStorage) {
            return true;
        }
        try {
            return stack.getCapability(Capabilities.EnergyStorage.ITEM) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isHighRarity(ItemStack stack) {
        Rarity rarity = stack.getRarity();
        return rarity == Rarity.RARE || rarity == Rarity.EPIC;
    }
}
