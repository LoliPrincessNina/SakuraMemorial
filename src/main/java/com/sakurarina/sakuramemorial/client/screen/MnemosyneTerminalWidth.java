package com.sakurarina.sakuramemorial.client.screen;

import net.neoforged.fml.loading.FMLPaths;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Selectable column width preset for the wide <b>Mnemosyne Omniterminal</b> (default: {@link #W12}).
 * Width follows AE2's exact grid geometry ({@code cols * 18 + 33} px) with zero seams between columns.
 */
public enum MnemosyneTerminalWidth {
    W9(9, "9"),
    W12(12, "12"),
    W15(15, "15"),
    W18(18, "18");

    private static final String FILE_NAME = "sakuramemorial-terminal-width.txt";
    private static MnemosyneTerminalWidth cached;

    private final int cols;
    private final String label;

    MnemosyneTerminalWidth(int cols, String label) {
        this.cols = cols;
        this.label = label;
    }

    public int cols() {
        return cols;
    }

    public int screenWidth() {
        return cols * 18 + 33;
    }

    public String label() {
        return label;
    }

    public MnemosyneTerminalWidth next() {
        MnemosyneTerminalWidth[] all = values();
        return all[(ordinal() + 1) % all.length];
    }

    public MnemosyneTerminalWidth prev() {
        MnemosyneTerminalWidth[] all = values();
        return all[(ordinal() - 1 + all.length) % all.length];
    }

    public MnemosyneTerminalWidth fitForScreen(int screenWidthPx) {
        // Leave margin for left vertical toolbar + right upgrades/view cells
        int maxGui = Math.max(195, screenWidthPx - 80);
        MnemosyneTerminalWidth w = this;
        while (w.ordinal() > 0 && w.screenWidth() > maxGui) {
            w = values()[w.ordinal() - 1];
        }
        return w;
    }

    public static MnemosyneTerminalWidth getCurrent() {
        if (cached != null) {
            return cached;
        }
        cached = W12;
        try {
            Path p = FMLPaths.CONFIGDIR.get().resolve(FILE_NAME);
            if (Files.exists(p)) {
                String txt = Files.readString(p, StandardCharsets.UTF_8).trim();
                for (MnemosyneTerminalWidth v : values()) {
                    if (v.name().equalsIgnoreCase(txt) || v.label.equals(txt)) {
                        cached = v;
                        break;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return cached;
    }

    public static void setCurrent(MnemosyneTerminalWidth w) {
        if (w == null) return;
        cached = w;
        try {
            Path p = FMLPaths.CONFIGDIR.get().resolve(FILE_NAME);
            Files.writeString(p, w.name(), StandardCharsets.UTF_8);
        } catch (Throwable ignored) {
        }
    }
}
