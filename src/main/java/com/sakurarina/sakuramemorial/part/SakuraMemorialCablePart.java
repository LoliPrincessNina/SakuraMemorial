package com.sakurarina.sakuramemorial.part;

import appeng.api.networking.GridFlags;
import appeng.api.networking.IManagedGridNode;
import appeng.api.parts.BusSupport;
import appeng.api.util.AEColor;
import appeng.items.parts.ColoredPartItem;
import appeng.parts.networking.SmartCablePart;
import net.minecraft.world.entity.player.Player;

/**
 * Single-color bright <b>Sakura Memorial Cable</b> (繁櫻幻憶線纜).
 * <ul>
 *   <li>Exact same form factor &amp; hitbox as AE2's Smart Cable ({@code 5..11}).</li>
 *   <li>Accepts every AE2 {@code cable_part} (buses, interfaces, pattern providers, planes, P2P, facades).</li>
 *   <li>Uses {@link AEColor#TRANSPARENT} to connect universally to all cable colors, and cannot be dyed.</li>
 *   <li>When connected to a formed <b>Mnemosyne Athenaeum</b> network, carries the entire frequency pool
 *       without AE2's 8/32 channel cap (via {@code GridNodeMixin}). Each channel-requiring machine still
 *       consumes only {@code 1} channel from the shared pool — attaching the cable itself consumes {@code 0}.</li>
 * </ul>
 */
public class SakuraMemorialCablePart extends SmartCablePart {

    public SakuraMemorialCablePart(ColoredPartItem<?> partItem) {
        super(partItem);
    }

    @Override
    protected IManagedGridNode createMainNode() {
        return super.createMainNode()
                .setFlags(GridFlags.DENSE_CAPACITY)
                .setIdlePowerUsage(0.0);
    }

    @Override
    public BusSupport supportsBuses() {
        return BusSupport.CABLE;
    }

    @Override
    public boolean changeColor(AEColor newColor, Player who) {
        // Single-variant cable: intentionally not dyeable into 16 colors.
        return false;
    }

    @Override
    public AEColor getCableColor() {
        return AEColor.TRANSPARENT;
    }
}
