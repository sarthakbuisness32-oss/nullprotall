package dev.nullportals;

import org.bukkit.Location;
import org.bukkit.World;

public record PortalEnd(String world, int x, int y, int z, String axis) {
    public Location center() {
        World w = org.bukkit.Bukkit.getWorld(world);
        if (w == null) return null;
        return axis.equals("X") ? new Location(w, x + 2.0, y + 1.0, z + 0.5) : new Location(w, x + 0.5, y + 1.0, z + 2.0);
    }
    public boolean sameWorld(Location l) { return l.getWorld() != null && l.getWorld().getName().equals(world); }
    public boolean contains(Location l) {
        if (!sameWorld(l)) return false;
        int dx = l.getBlockX() - x, dy = l.getBlockY() - y, dz = l.getBlockZ() - z;
        return dy >= 1 && dy <= 3 && (axis.equals("X") ? dx >= 1 && dx <= 2 && dz == 0 : dz >= 1 && dz <= 2 && dx == 0);
    }
}
