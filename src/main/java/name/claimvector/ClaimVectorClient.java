package name.claimvector;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class ClaimVectorClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("claimvector", "main"));
        KeyMapping clearKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.claimvector.clear", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_I, category));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registries) -> ClaimVectorCommand.register(dispatcher));
        ClientEntityEvents.ENTITY_LOAD.register(ClaimTracker::onEntityLoad);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (clearKey.consumeClick()) {
                if (client.player == null) continue;
                if (ClaimTracker.result() == null && ClaimTracker.recordedCount() == 0) continue;
                ClaimTracker.clear();
                client.player.displayClientMessage(Component.translatable("claimvector.cleared"), true);
            }
            ClaimTracker.tick(client);
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("claimvector", "claim"), ClaimHud::render);
    }
}
