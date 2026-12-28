package name.claimvector;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.EyeOfEnder;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Follows thrown claim finders and works out the claim location. */
final class ClaimTracker {
    private ClaimTracker() {}

    enum Precision {
        LOW(3), MEDIUM(5), HIGH(10);

        final int minSamples;

        Precision(int minSamples) { this.minSamples = minSamples; }

        Component label() { return Component.translatable("claimvector.precision." + name().toLowerCase(java.util.Locale.ROOT)); }
    }

    static int mode = 2;
    static int minDistance = 30;
    static Precision precision = Precision.MEDIUM;

    private static final List<Triangulation.Throw> recorded = new ArrayList<>();
    private static final List<Flight> flights = new ArrayList<>();
    private static Triangulation.Point result;
    private static ClientLevel level;

    static Triangulation.Point result() { return result; }

    static int recordedCount() { return recorded.size(); }

    static void clear() {
        recorded.clear();
        flights.clear();
        result = null;
    }

    static void onEntityLoad(Entity entity, ClientLevel world) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !(entity instanceof EyeOfEnder eye)) return;
        // only finders that appear right next to you count as your own throws
        double dx = eye.getX() - player.getX(), dz = eye.getZ() - player.getZ();
        if (dx * dx + dz * dz > 5 * 5 || Math.abs(eye.getY() - player.getY()) > 5) return;
        checkLevel(world);
        flights.add(new Flight(eye));
    }

    static void tick(Minecraft client) {
        if (client.level == null || client.player == null) return;
        checkLevel(client.level);
        Iterator<Flight> it = flights.iterator();
        List<Flight> done = new ArrayList<>();
        while (it.hasNext()) {
            Flight f = it.next();
            if (f.eye.isRemoved()) {
                done.add(f);
                it.remove();
            } else {
                f.sample();
            }
        }
        for (Flight f : done) finish(client.player, f);
    }

    /** Changing world or dimension makes old throws meaningless. */
    private static void checkLevel(ClientLevel current) {
        if (level != current) {
            clear();
            level = current;
        }
    }

    private static void finish(LocalPlayer player, Flight f) {
        if (f.samples < precision.minSamples) {
            say(player, Component.translatable("claimvector.error.too_short"));
            return;
        }
        Triangulation.Throw next = f.toThrow();
        for (int i = 0; i < recorded.size(); i++) {
            Triangulation.Throw prev = recorded.get(i);
            if (Math.hypot(next.x() - prev.x(), next.z() - prev.z()) < minDistance) {
                say(player, Component.translatable("claimvector.error.too_close", i + 1, minDistance));
                return;
            }
        }
        if (recorded.isEmpty()) result = null;   // starting a new search replaces the old location
        recorded.add(next);
        if (recorded.size() < mode) {
            say(player, Component.translatable("claimvector.recorded", recorded.size(), mode));
            return;
        }
        Triangulation.Point found = Triangulation.solve(recorded);
        if (found == null) {
            recorded.remove(recorded.size() - 1);   // drop the bad throw so another can replace it
            say(player, Component.translatable("claimvector.error.no_cross"));
            return;
        }
        result = found;
        recorded.clear();
    }

    private static void say(LocalPlayer player, Component message) {
        player.displayClientMessage(message, false);
    }

    private static final class Flight {
        final EyeOfEnder eye;
        final double startX, startZ;
        double lastX, lastZ;
        int samples;

        Flight(EyeOfEnder eye) {
            this.eye = eye;
            this.startX = this.lastX = eye.getX();
            this.startZ = this.lastZ = eye.getZ();
        }

        void sample() {
            if (Math.hypot(eye.getX() - lastX, eye.getZ() - lastZ) <= 0.1) return;
            lastX = eye.getX();
            lastZ = eye.getZ();
            samples++;
        }

        Triangulation.Throw toThrow() {
            // start to furthest point gives a steadier direction than tick-by-tick steps
            return new Triangulation.Throw(startX, startZ, Math.atan2(lastZ - startZ, lastX - startX));
        }
    }
}
