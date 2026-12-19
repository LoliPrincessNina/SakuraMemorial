package com.loliprincessnina.sakuramemorial.client.screen;

import com.loliprincessnina.sakuramemorial.client.ClientModuleNameResolver;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import com.loliprincessnina.sakuramemorial.network.SetModuleRecipeGroupPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Lightweight Creative Mode configuration screen opened via {@code Shift + Right-Click}
 * while holding {@code blank} or {@code filled}.
 * Supports real-time keyword search across all registered {@code recipe_group} entries
 * as well as direct manual entry of any custom {@code namespace:path} ID (e.g. for KubeJS).
 */
public class ModuleConfigScreen extends Screen {

    private static final int PANEL_WIDTH = 280;
    private static final int PANEL_HEIGHT = 230;
    private static final int ENTRY_HEIGHT = 22;
    private static final int VISIBLE_ROWS = 6;

    private final InteractionHand hand;
    @Nullable
    private final ResourceLocation initialGroup;

    private record GroupEntry(ResourceLocation id, String displayName, String searchText) {}

    private final List<GroupEntry> allEntries = new ArrayList<>();
    private final List<GroupEntry> filteredEntries = new ArrayList<>();

    private EditBox inputBox;
    private Button confirmButton;
    private int scrollOffset = 0;
    private int selectedIndex = -1;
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
    }

    @Override
    protected void init() {
        super.init();
        this.panelLeft = (this.width - PANEL_WIDTH) / 2;
        this.panelTop = (this.height - PANEL_HEIGHT) / 2;
        this.listLeft = panelLeft + 10;
        this.listTop = panelTop + 50;
        this.listWidth = PANEL_WIDTH - 20;
        this.listHeight = VISIBLE_ROWS * ENTRY_HEIGHT;

        allEntries.clear();
        for (ResourceLocation group : ModuleRecipeGroups.getAllKnownGroups()) {
            String display = ClientModuleNameResolver.resolveGroupDisplayString(group);
            String search = (display + " " + group.toString()).toLowerCase(Locale.ROOT);
            allEntries.add(new GroupEntry(group, display, search));
        }

        this.inputBox = new EditBox(
                this.font,
                panelLeft + 10,
                panelTop + 24,
                PANEL_WIDTH - 20,
                18,
                Component.translatable("gui.sakuramemorial.module_config.search_hint")
        );
        this.inputBox.setMaxLength(128);
        this.inputBox.setHint(Component.translatable("gui.sakuramemorial.module_config.search_hint"));
        if (initialGroup != null) {
            this.inputBox.setValue(initialGroup.toString());
        }
        this.inputBox.setResponder(this::onSearchChanged);
        this.addRenderableWidget(this.inputBox);
        this.setInitialFocus(this.inputBox);

        int btnY = panelTop + PANEL_HEIGHT - 28;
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
        String query = rawText == null ? "" : rawText.trim().toLowerCase(Locale.ROOT);
        filteredEntries.clear();
        selectedIndex = -1;
        for (GroupEntry entry : allEntries) {
            if (query.isEmpty() || entry.searchText().contains(query)) {
                if (entry.id().toString().equals(query)) {
                    selectedIndex = filteredEntries.size();
                }
                filteredEntries.add(entry);
            }
        }
        scrollOffset = Mth.clamp(scrollOffset, 0, Math.max(0, filteredEntries.size() - VISIBLE_ROWS));
        updateConfirmButtonState();
    }

    @Nullable
    private ResourceLocation resolveTargetGroup() {
        String text = inputBox != null ? inputBox.getValue().trim() : "";
        if (text.contains(":")) {
            ResourceLocation parsed = ResourceLocation.tryParse(text);
            if (parsed != null) {
                return parsed;
            }
        }
        if (selectedIndex >= 0 && selectedIndex < filteredEntries.size()) {
            return filteredEntries.get(selectedIndex).id();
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
        if (target == null) {
            return;
        }
        PacketDistributor.sendToServer(new SetModuleRecipeGroupPayload(hand == InteractionHand.MAIN_HAND, target));
        onClose();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (mouseX >= listLeft && mouseX <= listLeft + listWidth
                && mouseY >= listTop && mouseY <= listTop + listHeight) {
            int maxScroll = Math.max(0, filteredEntries.size() - VISIBLE_ROWS);
            scrollOffset = Mth.clamp(scrollOffset - (int) Math.signum(scrollY), 0, maxScroll);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && mouseX >= listLeft && mouseX <= listLeft + listWidth
                && mouseY >= listTop && mouseY <= listTop + listHeight) {
            int row = (int) ((mouseY - listTop) / ENTRY_HEIGHT);
            int idx = scrollOffset + row;
            if (idx >= 0 && idx < filteredEntries.size()) {
                selectedIndex = idx;
                GroupEntry entry = filteredEntries.get(idx);
                inputBox.setValue(entry.id().toString());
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
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            confirmAndClose();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);

        // Panel background & border
        graphics.fill(panelLeft, panelTop, panelLeft + PANEL_WIDTH, panelTop + PANEL_HEIGHT, 0xE81C1822);
        graphics.renderOutline(panelLeft, panelTop, PANEL_WIDTH, PANEL_HEIGHT, 0xFFD68BB5);

        // Title
        graphics.drawCenteredString(this.font, this.title, panelLeft + PANEL_WIDTH / 2, panelTop + 8, 0xFFFFD6EC);

        // List container background
        graphics.fill(listLeft, listTop, listLeft + listWidth, listTop + listHeight, 0xC0120F17);
        graphics.renderOutline(listLeft, listTop, listWidth, listHeight, 0xFF6B4E62);

        // Render visible rows
        int maxIdx = Math.min(filteredEntries.size(), scrollOffset + VISIBLE_ROWS);
        for (int i = scrollOffset; i < maxIdx; i++) {
            int rowY = listTop + (i - scrollOffset) * ENTRY_HEIGHT;
            GroupEntry entry = filteredEntries.get(i);
            boolean hovered = mouseX >= listLeft + 1 && mouseX < listLeft + listWidth - 6
                    && mouseY >= rowY && mouseY < rowY + ENTRY_HEIGHT;
            boolean selected = (i == selectedIndex);

            if (selected) {
                graphics.fill(listLeft + 1, rowY + 1, listLeft + listWidth - 6, rowY + ENTRY_HEIGHT - 1, 0x90B05288);
            } else if (hovered) {
                graphics.fill(listLeft + 1, rowY + 1, listLeft + listWidth - 6, rowY + ENTRY_HEIGHT - 1, 0x50FFFFFF);
            }

            String name = this.font.plainSubstrByWidth(entry.displayName(), listWidth - 16);
            String idStr = this.font.plainSubstrByWidth(entry.id().toString(), listWidth - 16);
            graphics.drawString(this.font, name, listLeft + 5, rowY + 2, 0xFFFFFF, false);
            graphics.drawString(this.font, idStr, listLeft + 5, rowY + 12, 0x999999, false);
        }

        // Scrollbar
        if (filteredEntries.size() > VISIBLE_ROWS) {
            int barX = listLeft + listWidth - 5;
            int barH = Math.max(12, listHeight * VISIBLE_ROWS / filteredEntries.size());
            int maxScroll = filteredEntries.size() - VISIBLE_ROWS;
            int barY = listTop + (int) ((listHeight - barH) * (scrollOffset / (float) maxScroll));
            graphics.fill(barX, listTop + 1, barX + 4, listTop + listHeight - 1, 0x40FFFFFF);
            graphics.fill(barX, barY, barX + 4, barY + barH, 0xFFD68BB5);
        }

        // Status line below list
        ResourceLocation resolved = resolveTargetGroup();
        int statusY = listTop + listHeight + 5;
        if (resolved != null) {
            graphics.drawString(
                    this.font,
                    Component.translatable("gui.sakuramemorial.module_config.selected", resolved.toString()),
                    listLeft, statusY, 0x80FF9E, false
            );
        } else {
            graphics.drawString(
                    this.font,
                    Component.translatable("gui.sakuramemorial.module_config.invalid"),
                    listLeft, statusY, 0xFF7B7B, false
            );
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
