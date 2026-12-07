package com.awakening.superpower.fx;

import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

/** Layered, server-synchronised particle choreography for the artifact abilities. */
public final class CinematicFx {
    private static final DustParticleEffect VIOLET = dust(0.58f, 0.12f, 1.0f, 1.35f);
    private static final DustParticleEffect HOT_PINK = dust(1.0f, 0.12f, 0.72f, 1.15f);
    private static final DustParticleEffect LILAC = dust(0.78f, 0.55f, 1.0f, 0.9f);
    private static final DustParticleEffect CRIMSON = dust(1.0f, 0.035f, 0.12f, 1.25f);
    private static final DustParticleEffect GOLD = dust(1.0f, 0.48f, 0.08f, 0.9f);
    private static final DustParticleEffect CYAN = dust(0.12f, 0.88f, 1.0f, 1.1f);

    private CinematicFx() { }

    private static DustParticleEffect dust(float r, float g, float b, float scale) {
        return new DustParticleEffect(new Vector3f(r, g, b), scale);
    }

    private static void point(ServerWorld w, DustParticleEffect p, Vec3d v) {
        w.spawnParticles(p, v.x, v.y, v.z, 1, 0.012, 0.012, 0.012, 0.0);
    }

    /** Purple-pink body aura, twin orbit spirals, ground crawlers and rising energy tendrils. */
    public static void violetAwakening(ServerWorld w, Vec3d c) {
        // Three expanding ground rings: the layered radius gives the burst a readable silhouette.
        for (int ring = 0; ring < 3; ring++) {
            double radius = 0.85 + ring * 0.78;
            int points = 34 + ring * 10;
            for (int i = 0; i < points; i++) {
                double a = Math.PI * 2.0 * i / points;
                Vec3d p = c.add(Math.cos(a) * radius, 0.08 + ring * 0.025, Math.sin(a) * radius);
                point(w, ring == 1 ? HOT_PINK : VIOLET, p);
                if (i % 3 == 0) w.spawnParticles(ParticleTypes.END_ROD, p.x, p.y + 0.06, p.z, 1, 0, 0.025, 0, 0.015);
            }
        }

        // Two intertwined spirals wrap the player's silhouette like energy ribbons.
        for (int i = 0; i < 76; i++) {
            double t = i / 75.0;
            double angle = t * Math.PI * 5.5;
            double y = 0.18 + t * 2.15;
            double radius = 0.38 + 0.12 * Math.sin(t * Math.PI * 3.0);
            for (int side = 0; side < 2; side++) {
                double a = angle + side * Math.PI;
                Vec3d p = c.add(Math.cos(a) * radius, y, Math.sin(a) * radius);
                point(w, side == 0 ? HOT_PINK : LILAC, p);
            }
            if (i % 4 == 0) w.spawnParticles(ParticleTypes.END_ROD, c.x, c.y + y, c.z, 1, 0.18, 0.08, 0.18, 0.025);
        }

        // Four branching, serpentine tendrils travel outward across the ground, then curl upward.
        for (int arm = 0; arm < 4; arm++) {
            double base = Math.PI * 2.0 * arm / 4.0 + 0.32;
            double length = 3.1 + (arm % 2) * 0.75;
            Vec3d previous = c.add(0, 0.12, 0);
            for (int i = 1; i <= 38; i++) {
                double t = i / 38.0;
                double wave = Math.sin(t * Math.PI * 5.0 + arm * 1.7) * (0.12 + t * 0.22);
                double a = base + wave;
                double r = length * t;
                double lift = 0.08 + Math.pow(Math.max(0, t - 0.78) / 0.22, 2) * 0.95;
                Vec3d p = c.add(Math.cos(a) * r, lift, Math.sin(a) * r);
                Vec3d mid = previous.lerp(p, 0.5);
                point(w, i % 3 == 0 ? HOT_PINK : VIOLET, p);
                if (i % 2 == 0) point(w, LILAC, mid);
                if (i % 6 == 0) w.spawnParticles(ParticleTypes.END_ROD, p.x, p.y + 0.05, p.z, 1, 0.06, 0.08, 0.06, 0.02);
                previous = p;
            }
        }

        // Dense center flash and floating sparks.
        w.spawnParticles(ParticleTypes.FLASH, c.x, c.y + 1.0, c.z, 1, 0, 0, 0, 0);
        w.spawnParticles(ParticleTypes.DRAGON_BREATH, c.x, c.y + 0.9, c.z, 55, 0.65, 0.8, 0.65, 0.035);
        w.spawnParticles(HOT_PINK, c.x, c.y + 1.0, c.z, 42, 0.45, 0.8, 0.45, 0.025);
    }

    /** Red-hot projectile lane with a bright core, ember fringe and a circular impact crown. */
    public static void crimsonLance(ServerWorld w, Vec3d start, Vec3d end) {
        Vec3d delta = end.subtract(start);
        int steps = Math.max(12, (int) (delta.length() * 8));
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            Vec3d p = start.lerp(end, t);
            point(w, i % 3 == 0 ? GOLD : CRIMSON, p);
            if (i % 2 == 0) w.spawnParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 2, 0.045, 0.045, 0.045, 0.008);
            if (i % 4 == 0) w.spawnParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.025, 0.025, 0.025, 0.015);
        }
        impactCrown(w, end, 2.7, CRIMSON, GOLD);
        w.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, end.x, end.y, end.z, 1, 0, 0, 0, 0);
        w.spawnParticles(ParticleTypes.LAVA, end.x, end.y, end.z, 18, 0.45, 0.35, 0.45, 0.08);
    }

    /** Expanding ring plus radial spokes makes impacts read as a shockwave, not a particle puff. */
    public static void impactCrown(ServerWorld w, Vec3d c, double radius, DustParticleEffect main, DustParticleEffect accent) {
        for (int i = 0; i < 56; i++) {
            double a = Math.PI * 2.0 * i / 56.0;
            Vec3d p = c.add(Math.cos(a) * radius, 0.08, Math.sin(a) * radius);
            point(w, i % 4 == 0 ? accent : main, p);
        }
        for (int ray = 0; ray < 10; ray++) {
            double a = Math.PI * 2.0 * ray / 10.0;
            for (int j = 1; j <= 7; j++) {
                double r = radius * j / 7.0;
                Vec3d p = c.add(Math.cos(a) * r, 0.06 + j * 0.035, Math.sin(a) * r);
                point(w, j % 2 == 0 ? accent : main, p);
            }
        }
    }

    /** Fast cyan-magenta afterimage trail with a brief launch burst. */
    public static void aetherDash(ServerWorld w, Vec3d from, Vec3d to) {
        Vec3d delta = to.subtract(from);
        int steps = Math.max(10, (int) (delta.length() * 9));
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            Vec3d p = from.lerp(to, t);
            point(w, i % 3 == 0 ? HOT_PINK : CYAN, p);
            if (i % 2 == 0) w.spawnParticles(ParticleTypes.END_ROD, p.x, p.y + 0.45, p.z, 1, 0.08, 0.12, 0.08, 0.035);
            if (i % 3 == 0) w.spawnParticles(ParticleTypes.FIREWORK, p.x, p.y + 0.25, p.z, 1, 0.05, 0.08, 0.05, 0.02);
        }
        w.spawnParticles(ParticleTypes.FLASH, from.x, from.y + 0.8, from.z, 1, 0, 0, 0, 0);
        w.spawnParticles(CYAN, from.x, from.y + 0.8, from.z, 24, 0.35, 0.45, 0.35, 0.04);
    }
}
