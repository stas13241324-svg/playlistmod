package com.example.playlistmod.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class Keys {
    public static final String CATEGORY = "key.categories.playlistmod";
    public static final KeyMapping OPEN = new KeyMapping("key.playlistmod.open",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_M, CATEGORY);
    public static final KeyMapping NEXT = new KeyMapping("key.playlistmod.next",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_BRACKET, CATEGORY);
    public static final KeyMapping SUBTITLES = new KeyMapping("key.playlistmod.subtitles",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, CATEGORY);

    private Keys() {}
}
