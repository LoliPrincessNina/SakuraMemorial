package com.sakurarina.sakuramemorial.ae2.crafting;

import appeng.api.networking.IGrid;
import appeng.api.networking.crafting.ICraftingCPU;
import appeng.api.networking.crafting.ICraftingPlan;
import appeng.api.networking.crafting.ICraftingRequester;
import appeng.api.networking.crafting.ICraftingSubmitResult;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.menu.me.common.IncrementalUpdateHelper;
import appeng.menu.me.crafting.CraftingStatus;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Internal bridge interface implemented by both the primary {@link SomniumMainCraftingCpu}
 * and dynamically-split {@link SomniumSubCraftingCpu} instances so AE2's {@code CraftingService}
 * and {@code CraftingCPUMenu} / {@code CraftingStatusMenu} seamlessly drive, inspect, pause, and cancel them.
 */
public interface ISomniumCraftingCpu extends ICraftingCPU {

    boolean isActive();

    boolean isMainCpu();

    boolean canBeAutoSelectedFor(IActionSource source);

    boolean isPreferredFor(IActionSource source);

    boolean isJobSuspended();

    void setJobSuspended(boolean suspended);

    boolean isCantStoreItems();

    default long getCoProcessorsLong() {
        return getCoProcessors();
    }

    default java.math.BigInteger getCoProcessorsBig() {
        return java.math.BigInteger.valueOf(Math.max(0L, getCoProcessorsLong()));
    }

    void addListener(Consumer<AEKey> listener);

    void removeListener(Consumer<AEKey> listener);

    void getAllItems(KeyCounter out);

    CraftingStatus buildCraftingStatus(IncrementalUpdateHelper changes);

    ICraftingSubmitResult submitJob(
            IGrid grid,
            ICraftingPlan plan,
            IActionSource src,
            @Nullable ICraftingRequester requester
    );
}
