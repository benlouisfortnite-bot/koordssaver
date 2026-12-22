package de.koordsaver;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Locale;

public class KoordSaver implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("koordsaver", "main"));

        KeyMapping saveKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.koordsaver.save",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (saveKey.consumeClick()) {
                save(client);
            }
        });
    }

    private static void save(Minecraft client) {
        if (client.player == null) return;

        // Gleiches Format wie "XYZ" im F3-Menü
        String line = String.format(Locale.ROOT, "%.3f %.5f %.3f%n",
                client.player.getX(), client.player.getY(), client.player.getZ());

        Path file = FabricLoader.getInstance().getGameDir().resolve("koordinaten.txt");
        try {
            Files.writeString(file, line, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
            // absichtlich still: keine Meldung, kein Log
        }
    }
}
