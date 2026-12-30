package com.sakurarina.sakuramemorial.block;

/**
 * Configuration holder for the Author Fumo plushie skin lookup.
 * <p>
 * Replace {@link #AUTHOR_MINECRAFT_ID} below with your Minecraft player name
 * so the Author Fumo fetches your live Mojang skin (falling back to the
 * built-in
 * pastel-sakura skin when left as placeholder or offline).
 */
public final class AuthorFumoProfile {

    public static final String AUTHOR_MINECRAFT_ID = "SakuraRina";

    private AuthorFumoProfile() {
    }

    public static boolean isConfigured() {
        return AUTHOR_MINECRAFT_ID != null
                && !AUTHOR_MINECRAFT_ID.isBlank()
                && !"YOUR_MINECRAFT_ID_HERE".equals(AUTHOR_MINECRAFT_ID.trim());
    }
}
