package dev.nullportals;

import org.bukkit.*;
import org.bukkit.block.Block;
import java.util.Optional;

public final class PortalBuilder {
    private PortalBuilder() {}
    public static Optional<PortalEnd> findSite(Location around, String axis) {
        World w = around.getWorld(); if (w == null) return Optional.empty();
        int bx=around.getBlockX(), by=around.getBlockY(), bz=around.getBlockZ();
        for (int r=0;r<=6;r++) for (int dy=-3;dy<=3;dy++) for (int dx=-r;dx<=r;dx++) for (int dz=-r;dz<=r;dz++) {
            if (Math.max(Math.abs(dx),Math.abs(dz)) != r) continue;
            int x=bx+dx, y=by+dy, z=bz+dz;
            if (y< w.getMinHeight()+1 || y+4>=w.getMaxHeight()) continue;
            if (fits(w,x,y,z,axis)) return Optional.of(new PortalEnd(w.getName(),x,y,z,axis));
        }
        return Optional.empty();
    }
    private static boolean fits(World w,int x,int y,int z,String axis) {
        for(int yy=0;yy<5;yy++) for(int ww=0;ww<4;ww++) {
            int xx=x+(axis.equals("X")?ww:0), zz=z+(axis.equals("Z")?ww:0);
            Block b=w.getBlockAt(xx,y+yy,zz);
            boolean frame=yy==0||yy==4||ww==0||ww==3;
            if(frame) { if(!b.getType().isAir() && b.getType()!=Material.OBSIDIAN) return false; }
            else if(!b.isPassable() || !b.isEmpty()) return false;
        }
        return true;
    }
    public static void place(PortalEnd end) {
        World w=Bukkit.getWorld(end.world()); if(w==null)return;
        int x=end.x(),y=end.y(),z=end.z(); String axis=end.axis();
        for(int yy=0;yy<5;yy++) for(int ww=0;ww<4;ww++) {
            int xx=x+(axis.equals("X")?ww:0), zz=z+(axis.equals("Z")?ww:0);
            boolean frame=yy==0||yy==4||ww==0||ww==3;
            Block b=w.getBlockAt(xx,y+yy,zz);
            if(frame) b.setType(Material.OBSIDIAN,false);
            else b.setType(Material.NETHER_PORTAL,false);
        }
    }
    public static Optional<PortalEnd> findExisting(Location near,int radius) {
        World w=near.getWorld(); if(w==null)return Optional.empty();
        for(int r=0;r<=radius;r++) for(int dy=-radius;dy<=radius;dy++) for(int dx=-r;dx<=r;dx++) for(int dz=-r;dz<=r;dz++) {
            if(Math.max(Math.abs(dx),Math.abs(dz))!=r)continue;
            int x=near.getBlockX()+dx,y=near.getBlockY()+dy,z=near.getBlockZ()+dz;
            Block b=w.getBlockAt(x,y,z); if(b.getType()!=Material.NETHER_PORTAL)continue;
            String axis="X";
            // Nether portal blocks are connected; infer the plane from neighboring portal blocks.
            if(w.getBlockAt(x+1,y,z).getType()==Material.NETHER_PORTAL || w.getBlockAt(x-1,y,z).getType()==Material.NETHER_PORTAL) axis="X";
            else axis="Z";
            int ax=x,az=z;
            for(int i=0;i<2;i++){int nx=ax-(axis.equals("X")?1:0),nz=az-(axis.equals("Z")?1:0);if(w.getBlockAt(nx,y,nz).getType()==Material.NETHER_PORTAL){ax=nx;az=nz;}}
            int ay=y; while(ay> w.getMinHeight() && w.getBlockAt(ax,ay-1,az).getType()==Material.NETHER_PORTAL)ay--;
            return Optional.of(new PortalEnd(w.getName(),ax,ay,az,axis));
        }
        return Optional.empty();
    }
}
