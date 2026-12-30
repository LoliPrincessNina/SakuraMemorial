package com.sakurarina.sakuramemorial.client.screen;

import com.sakurarina.sakuramemorial.client.ClientModuleNameResolver;
import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.module.ModuleRecipeGroups;
import com.sakurarina.sakuramemorial.network.SetModuleRecipeGroupPayload;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Dedicated Sakura-Slate themed Creative Mode configuration screen for {@code blank} / {@code filled} modules.
 * <ul>
 *   <li>Decouples search input from row selection so clicking a row never collapses the list and double-click works on every row.</li>
 *   <li>Preserves search text &amp; selection across window resizes and {@link GuiLengthMode} changes (unlimited {@code FULL} rows).</li>
 *   <li>Supports interactive clickable/draggable scrollbar and Up/Down keyboard navigation.</li>
 * </ul>
 */
public class ModuleConfigScreen extends Screen {

    private static final int PANEL_WIDTH = 304;
    private static final int ENTRY_HEIGHT = 22;
    private static final int SCROLLBAR_W = 6;
    private static final MultiblockGuiDraw.Theme THEME = MultiblockGuiDraw.Theme.AE2_SAKURA;

    private int visibleRows = 6;
    private int panelHeight = 236;

    private final InteractionHand hand;
    @Nullable
    private final ResourceLocation initialGroup;
    private final ItemStack headerIcon = new ItemStack(ModItems.FILLED_MODULE.get());

    private record GroupEntry(ResourceLocation id, String displayName, String searchText) {}

    private final List<GroupEntry> allEntries = new ArrayList<>();
    private final List<GroupEntry> filteredEntries = new ArrayList<>();

    private EditBox inputBox;
    private Button confirmButton;
    private String persistedSearchText = null;
    @Nullable
    private ResourceLocation selectedGroupId = null;
    private int scrollOffset = 0;
    private boolean draggingScrollbar = false;
    private long lastClickTime = 0L;
    private int lastClickedIndex = -1;

    private int panelLeft;
    private int panelTop;
    private int listLeft;
    private int listTop;
    private int listWidth;
    private int listHeight;

    public ModuleConfigScreen(InteractionHand hand, @Nullable ResourceLocation initialGroup) {
        super(Component.translatable("gui.sakuramemorial.module_config.title"));
        this.hand = hand;
        this.initialGroup = initialGroup;
        this.selectedGroupId = initialGroup;
    }

    @Override
    protected void init() {
        super.init();
        // Unlimited FULL rows based on viewport height (no artificial 16-row cap)
        this.visibleRows = GuiLengthMode.get().computeRows(4, 4, 6, 9, Integer.MAX_VALUE, this.height, 108, ENTRY_HEIGHT);
        this.panelHeight = 104 + this.visibleRows * ENTRY_HEIGHT;
        this.panelLeft = (this.width - PANEL_WIDTH) / 2;
        this.panelTop = (this.height - panelHeight) / 2;
        this.listLeft = panelLeft + 10;
        this.listTop = panelTop + 54;
        this.listWidth = PANEL_WIDTH - 20;
        this.listHeight = visibleRows * ENTRY_HEIGHT;

        allEntries.clear();
        for (ResourceLocation group : ModuleRecipeGroups.getAllKnownGroups()) {
            String display = ClientModuleNameResolver.resolveGroupDisplayString(group);
            String search = (display + " " + group.toString()).toLowerCase(Locale.ROOT);
            allEntries.add(new GroupEntry(group, display, search));
        }

        String seedQuery = persistedSearchText != null ? persistedSearchText : "";
        this.inputBox = new EditBox(
                this.font,
                panelLeft + 10,
                panelTop + 30,
                PANEL_WIDTH - 20,
                18,
                Component.translatable("gui.sakuramemorial.module_config.search_hint")
        );
        this.inputBox.setMaxLength(128);
        this.inputBox.setHint(Component.translatable("gui.sakuramemorial.module_config.search_hint"));
        this.inputBox.setValue(seedQuery);
        this.inputBox.setResponder(this::onSearchChanged);
        this.addRenderableWidget(this.inputBox);
        this.setInitialFocus(this.inputBox);

        int btnY = panelTop + panelHeight - 28;
        int btnW = (PANEL_WIDTH - 28) / 2;
        this.confirmButton = Button.builder(
                Component.translatable("gui.sakuramemorial.module_config.confirm"),
                b -> confirmAndClose()
        ).bounds(panelLeft + 10, btnY, btnW, 20).build();
        this.addRenderableWidget(this.confirmButton);

        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.sakuramemorial.module_config.cancel"),
                b -> onClose()
        ).bounds(panelLeft + 18 + btnW, btnY, btnW, 20).build());

        onSearchChanged(this.inputBox.getValue());
    }

    private void onSearchChanged(String rawText) {
        persistedSearchText = rawText == null ? "" : rawText;
        String query = persistedSearchText.trim().toLowerCase(Locale.ROOT);
        filteredEntries.clear();
        for (GroupEntry entry : allEntries) {
            if (query.isEmpty() || entry.searchText().contains(query)) {
                filteredEntries.add(entry);
            }
        }
        scrollOffset = Mth.clamp(scrollOffset, 0, Math.max(0, filteredEntries.size() - visibleRows));
        updateConfirmButtonState();
    }

    @Nullable
    private ResourceLocation resolveTargetGroup() {
        if (selectedGroupId != null) {
            return selectedGroupId;
        }
        String text = inputBox != null ? inputBox.getValue().trim() : "";
        if (text.contains(":")) {
            ResourceLocation parsed = ResourceLocation.tryParse(text);
            if (parsed != null) {
                return parsed;
            }
        }
        if (filteredEntries.size() == 1) {
            return filteredEntries.getFirst().id();
        }
        return null;
    }

    private void updateConfirmButtonState() {
        if (confirmButton != null) {
            confirmButton.active = resolveTargetGroup() != null;
        }
    }

    private void confirmAndClose() {
        ResourceLocation target = resolveTargetGroup();
        if (target == null) return;
        PacketDistributor.sendToServer(new SetModuleRecipeGroupPayload(hand == InteractionHand.MAIN_HAND, target));
        onClose();
    }

    private int getLengthTabY() {
        return GuideMeBridge.isLoaded() ? (panelTop + 26) : (panelTop + 4);
    }

    private int getWingHeight() {
        return GuideMeBridge.isLoaded() ? 50 : 28;
    }

    private void scrollFromMouseY(double mouseY) {
        int maxScroll = Math.max(0, filteredEntries.size() - visibleRows);
        if (maxScroll <= 0) {
            scrollOffset = 0;
            return;
        }
        double frac = Mth.clamp((mouseY - listTop) / Math.max(1.0, (double) listHeight), 0.0, 1.0);
        scrollOffset = Mth.clamp((int) Math.round(frac * maxScroll), 0, maxScroll);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (mouseX >= listLeft && mouseX <= listLeft + listWidth
                && mouseY >= listTop && mouseY <= listTop + listHeight) {
            int maxScroll = Math.max(0, filteredEntries.size() - visibleRows);
            scrollOffset = Mth.clamp(scrollOffset - (int) Math.signum(scrollY), 0, maxScroll);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int tx = panelLeft - SakuraMachineScreen.LEFT_WING_W + 4;
        if ((button == 0 || button == 1) && GuiLengthMode.isHit(mouseX, mouseY, tx, getLengthTabY())) {
            GuiLengthMode.cycle(button == 1);
            rebuildWidgets();
            return true;
        }
        if (button == 0 && isToolHelpHit(mouseX, mouseY, panelLeft, panelTop)) {
            if (minecraft != null && minecraft.player != null) {
                GuideMeBridge.openPage(minecraft.player, "sakuramemorial/upgrades/modules_and_molds.md");
            }
            return true;
        }
        // Interactive scrollbar track click (strictly separate from list item hitbox!)
        boolean hasBar = filteredEntries.size() > visibleRows;
        int barX = listLeft + listWidth - SCROLLBAR_W;
        if (button == 0 && hasBar && mouseX >= barX && mouseX <= listLeft + listWidth
                && mouseY >= listTop && mouseY <= listTop + listHeight) {
            draggingScrollbar = true;
            scrollFromMouseY(mouseY);
            return true;
        }
        int contentRight = hasBar ? barX : (listLeft + listWidth);
        if (button == 0 && mouseX >= listLeft && mouseX < contentRight
                && mouseY >= listTop && mouseY <= listTop + listHeight) {
            int row = (int) ((mouseY - listTop) / ENTRY_HEIGHT);
            int idx = scrollOffset + row;
            if (idx >= 0 && idx < filteredEntries.size()) {
                GroupEntry entry = filteredEntries.get(idx);
                selectedGroupId = entry.id();
                updateConfirmButtonState();

                long now = System.currentTimeMillis();
                if (idx == lastClickedIndex && (now - lastClickTime) < 350L) {
                    confirmAndClose();
                }
                lastClickedIndex = idx;
                lastClickTime = now;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (draggingScrollbar && button == 0) {
            scrollFromMouseY(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingScrollbar = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_DOWN || keyCode == GLFW.GLFW_KEY_UP) {
            if (!filteredEntries.isEmpty()) {
                int cur = findSelectedIndex();
                int next = keyCode == GLFW.GLFW_KEY_DOWN
                        ? Math.min(filteredEntries.size() - 1, cur + 1)
                        : Math.max(0, cur <= 0 ? 0 : cur - 1);
                selectedGroupId = filteredEntries.get(next).id();
                if (next < scrollOffset) scrollOffset = next;
                else if (next >= scrollOffset + visibleRows) scrollOffset = next - visibleRows + 1;
                updateConfirmButtonState();
                return true;
            }
        }
        if ((keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER)
                && (getFocused() == null || getFocused() == inputBox || getFocused() == confirmButton)) {
            confirmAndClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private int findSelectedIndex() {
        if (selectedGroupId == null) return -1;
        for (int i = 0; i < filteredEntries.size(); i++) {
            if (filteredEntries.get(i).id().equals(selectedGroupId)) return i;
        }
        return -1;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);

        MultiblockGuiDraw.drawThemedPanel(g, panelLeft, panelTop, PANEL_WIDTH, panelHeight, THEME);

        // Left utility wing: compact height (no blank hole when GuideME absent)
        MultiblockGuiDraw.drawLeftWing(g, panelLeft, panelTop, getWingHeight(), THEME);
        int tx = panelLeft - SakuraMachineScreen.LEFT_WING_W + 4;
        int sz = SakuraMachineScreen.TAB_SIZE;
        if (GuideMeBridge.isLoaded()) {
            MultiblockGuiDraw.drawThemedSquareButton(g, tx, panelTop + 4, sz,
                    MultiblockGuiDraw.isInside(mouseX, mouseY, tx, panelTop + 4, sz, sz), false, THEME);
            SakuraMachineScreen.drawHelpIcon(g, tx, panelTop + 4);
        }
        int lenY = getLengthTabY();
        GuiLengthMode.drawButton(g, tx, lenY, GuiLengthMode.isHit(mouseX, mouseY, tx, lenY), THEME);

        // Header
        g.renderFakeItem(headerIcon, panelLeft + 10, panelTop + 6);
        g.drawCenteredString(this.font, this.title, panelLeft + PANEL_WIDTH / 2 + 6, panelTop + 10, THEME.textDark());
        MultiblockGuiDraw.drawHeaderDivider(g, panelLeft, panelTop + 25, PANEL_WIDTH, THEME);

        // List container well
        MultiblockGuiDraw.drawScreenWell(g, listLeft, listTop, listWidth, listHeight, THEME);

        boolean hasBar = filteredEntries.size() > visibleRows;
        int contentRight = hasBar ? (listLeft + listWidth - SCROLLBAR_W - 1) : (listLeft + listWidth - 1);
        int maxIdx = Math.min(filteredEntries.size(), scrollOffset + visibleRows);
        for (int i = scrollOffset; i < maxIdx; i++) {
            int rowY = listTop + (i - scrollOffset) * ENTRY_HEIGHT;
            GroupEntry entry = filteredEntries.get(i);
            boolean hovered = mouseX >= listLeft + 1 && mouseX < contentRight
                    && mouseY >= rowY && mouseY < rowY + ENTRY_HEIGHT;
            boolean selected = entry.id().equals(selectedGroupId);

            if (selected) {
                g.fill(listLeft + 1, rowY + 1, contentRight, rowY + ENTRY_HEIGHT - 1, 0x90B05288);
                g.fill(listLeft + 1, rowY + 1, listLeft + 3, rowY + ENTRY_HEIGHT - 1, THEME.accent());
            } else if (hovered) {
                g.fill(listLeft + 1, rowY + 1, contentRight, rowY + ENTRY_HEIGHT - 1, 0x40FFFFFF);
            }

            int textMax = (contentRight - listLeft) - 10;
            String name = this.font.plainSubstrByWidth(entry.displayName(), textMax);
            String idStr = this.font.plainSubstrByWidth(entry.id().toString(), textMax);
            g.drawString(this.font, name, listLeft + 6, rowY + 2, 0xFFFFFFFF, false);
            g.drawString(this.font, idStr, listLeft + 6, rowY + 12, 0xFFAFA2BC, false);
        }

        if (hasBar) {
            MultiblockGuiDraw.drawScrollbar(g, listLeft + listWidth - SCROLLBAR_W + 1, listTop + 2, listHeight - 4,
                    filteredEntries.size(), visibleRows, scrollOffset, 0x40FFFFFF, 0xFFE690BF, 0xFFA84E7D);
        }

        // Truncated Status line below list
        ResourceLocation resolved = resolveTargetGroup();
        int statusY = listTop + listHeight + 5;
        if (resolved != null) {
            String selTxt = MultiblockGuiDraw.truncPx(font,
                    Component.translatable("gui.sakuramemorial.module_config.selected", resolved.toString()).getString(),
                    listWidth);
            g.drawString(this.font, selTxt, listLeft, statusY, 0xFF1F6E42, false);
        } else {
            String invTxt = MultiblockGuiDraw.truncPx(font,
                    Component.translatable("gui.sakuramemorial.module_config.invalid").getString(),
                    listWidth);
            g.drawString(this.font, invTxt, listLeft, statusY, 0xFFB02B3D, false);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int tx = panelLeft - SakuraMachineScreen.LEFT_WING_W + 4;
        if (isToolHelpHit(mouseX, mouseY, panelLeft, panelTop)) {
            g.renderTooltip(font, Component.translatable("gui.sakuramemorial.open_guide"), mouseX, mouseY);
        } else if (GuiLengthMode.isHit(mouseX, mouseY, tx, getLengthTabY())) {
            GuiLengthMode.renderTooltip(g, font, mouseX, mouseY);
        }
    }

    // ==================== Shared Tool Help-Only Wing Helpers ====================

    static boolean isToolHelpHit(double mouseX, double mouseY, int panelLeft, int panelTop) {
        if (!GuideMeBridge.isLoaded()) return false;
        int tx = panelLeft - SakuraMachineScreen.LEFT_WING_W + 4;
        int sz = SakuraMachineScreen.TAB_SIZE;
        return MultiblockGuiDraw.isInside(mouseX, mouseY, tx, panelTop + 4, sz, sz);
    }

    static void drawThemedToolHelpWing(
            GuiGraphics g, int panelLeft, int panelTop, int mouseX, int mouseY, MultiblockGuiDraw.Theme theme
    ) {
        if (!GuideMeBridge.isLoaded()) return;
        MultiblockGuiDraw.drawLeftWing(g, panelLeft, panelTop, 28, theme);
        int tx = panelLeft - SakuraMachineScreen.LEFT_WING_W + 4;
        int sz = SakuraMachineScreen.TAB_SIZE;
        MultiblockGuiDraw.drawThemedSquareButton(g, tx, panelTop + 4, sz,
                MultiblockGuiDraw.isInside(mouseX, mouseY, tx, panelTop + 4, sz, sz), false, theme);
        SakuraMachineScreen.drawHelpIcon(g, tx, panelTop + 4);
    }

    static void renderToolHelpWingTooltip(GuiGraphics g, Font font, int panelLeft, int panelTop, int mouseX, int mouseY) {
        if (isToolHelpHit(mouseX, mouseY, panelLeft, panelTop)) {
            g.renderTooltip(font, Component.translatable("gui.sakuramemorial.open_guide"), mouseX, mouseY);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
