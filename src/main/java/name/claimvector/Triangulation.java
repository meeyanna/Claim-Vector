package name.claimvector;

import java.util.List;

/** Finds where the flight lines of two or three throws cross. No Minecraft types. */
final class Triangulation {
    private Triangulation() {}

    /** A throw: where it started and the horizontal direction it flew, in radians. */
    record Throw(double x, double z, double angle) {}

    record Point(double x, double z) {}

    /** Average of every pair of lines that cross ahead of both throws, or null if none do. */
    static Point solve(List<Throw> throwsList) {
        double sumX = 0, sumZ = 0;
        int count = 0;
        for (int i = 0; i < throwsList.size(); i++) {
            for (int j = i + 1; j < throwsList.size(); j++) {
                Point p = cross(throwsList.get(i), throwsList.get(j));
                if (p == null) continue;
                sumX += p.x();
                sumZ += p.z();
                count++;
            }
        }
        return count == 0 ? null : new Point(sumX / count, sumZ / count);
    }

    private static Point cross(Throw a, Throw b) {
        double ax = Math.cos(a.angle()), az = Math.sin(a.angle());
        double bx = Math.cos(b.angle()), bz = Math.sin(b.angle());
        double det = ax * bz - az * bx;
        if (Math.abs(det) < 0.00001) return null;   // parallel
        double ta = ((b.x() - a.x()) * bz - (b.z() - a.z()) * bx) / det;
        double tb = ((b.x() - a.x()) * az - (b.z() - a.z()) * ax) / det;
        if (ta < 0 || tb < 0) return null;          // the lines only meet behind a throw
        return new Point(a.x() + ta * ax, a.z() + ta * az);
    }
}
