package de.prisma;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class Prisma implements ClientModInitializer {

    public static final String MOD_ID = "prisma";

    /** Wird vom Befehl /prisma gesetzt und im nächsten Tick abgearbeitet (Chat schließt sich sonst wieder). */
    private static volatile boolean openRequested;

    @Override
    public void onInitializeClient() {
        PrismaConfig.load();

        KeyMapping.Category category =
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        KeyMapping openKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.prisma.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean pressed = false;
            while (openKey.consumeClick()) {
                pressed = true;
            }
            if ((pressed || openRequested) && client.screen == null && client.player != null) {
                openRequested = false;
                client.setScreen(new PrismaScreen());
            }
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "hud"), PrismaHud::render);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("prisma").executes(context -> {
                    openRequested = true;
                    return 1;
                })));
    }
}
