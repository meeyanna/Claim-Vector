package name.claimvector;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** The claim location box in the top right corner. */
final class ClaimHud {
    private ClaimHud() {}

    static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft client = Minecraft.getInstance();
        Triangulation.Point claim = ClaimTracker.result();
        if (claim == null || client.player == null || client.options.hideGui
                || client.getDebugOverlay().showDebugScreen()) return;

        int x = (int) Math.round(claim.x()), z = (int) Math.round(claim.z());
        int away = (int) Math.round(Math.hypot(claim.x() - client.player.getX(), claim.z() - client.player.getZ()));
        Component coords = Component.translatable("claimvector.hud.coords", x, z);
        Component distance = Component.translatable("claimvector.hud.distance", away);

        Font font = client.font;
        int width = Math.max(font.width(coords), font.width(distance)) + 12;
        int left = g.guiWidth() - width - 4;
        // sit below the potion effect icons when there are any
        int top = client.player.getActiveEffects().isEmpty() ? 4 : 54;

        g.fill(left, top, left + width, top + 26, 0xC0101010);
        g.drawString(font, coords, left + 6, top + 4, 0xFFFFFFFF, true);
        g.drawString(font, distance, left + 6, top + 15, 0xFFA0A0A0, true);
    }
}
