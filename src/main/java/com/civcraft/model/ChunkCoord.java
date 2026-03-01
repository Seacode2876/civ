package com.civcraft.model;

import org.bukkit.Chunk;
import java.util.Objects;

public class ChunkCoord {
    private final int x;
    private final int z;
    private final String world;

    public ChunkCoord(Chunk chunk) {
        this.x = chunk.getX();
        this.z = chunk.getZ();
        this.world = chunk.getWorld().getName();
    }

    public ChunkCoord(int x, int z, String world) {
        this.x = x;
        this.z = z;
        this.world = world;
    }

    public int getX() { return x; }
    public int getZ() { return z; }
    public String getWorld() { return world; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ChunkCoord)) return false;
        ChunkCoord that = (ChunkCoord) o;
        return x == that.x && z == that.z && world.equals(that.world);
    }

    @Override
    public int hashCode() { return Objects.hash(x, z, world); }

    @Override
    public String toString() { return world + "," + x + "," + z; }

    public static ChunkCoord fromString(String s) {
        String[] parts = s.split(",");
        return new ChunkCoord(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]), parts[0]);
    }
}
