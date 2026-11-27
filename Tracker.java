package pl.visualsy;

import net.minecraft.client.MinecraftClient;

import java.util.ArrayDeque;
import java.util.Deque;

/** Zbiera dane co tick: predkosc gracza i CPS. */
public final class Tracker {
    public static double speed = 0;
    private static double px, pz;
    private static boolean hasPrev = false;
    private static final Deque<Long> lmb = new ArrayDeque<>();
    private static final Deque<Long> rmb = new ArrayDeque<>();
    private static boolean prevL, prevR;

    private Tracker() {}

    public static void tick(MinecraftClient mc) {
        if (mc.player == null) {
            hasPrev = false;
            speed = 0;
            return;
        }
        double x = mc.player.getX(), z = mc.player.getZ();
        if (hasPrev) {
            double raw = Math.hypot(x - px, z - pz) * 20.0;
            speed = speed * 0.7 + raw * 0.3;
        }
        px = x;
        pz = z;
        hasPrev = true;

        boolean l = mc.options.attackKey.isPressed();
        boolean r = mc.options.useKey.isPressed();
        long now = System.currentTimeMillis();
        if (l && !prevL) lmb.addLast(now);
        if (r && !prevR) rmb.addLast(now);
        prevL = l;
        prevR = r;
    }

    public static int cpsL() {
        return count(lmb);
    }

    public static int cpsR() {
        return count(rmb);
    }

    private static int count(Deque<Long> q) {
        long now = System.currentTimeMillis();
        while (!q.isEmpty() && now - q.peekFirst() > 1000L) q.pollFirst();
        return q.size();
    }
}
