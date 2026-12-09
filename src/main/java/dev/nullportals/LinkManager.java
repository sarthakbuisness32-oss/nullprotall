package dev.nullportals;

import org.bukkit.*;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;
import java.io.IOException;
import java.util.*;

public final class LinkManager {
    private final NullPortalsPlugin plugin;
    private final List<PortalLink> links = new ArrayList<>();
    private final File file;
    public LinkManager(NullPortalsPlugin plugin) { this.plugin=plugin; this.file=new File(plugin.getDataFolder(),"links.yml"); load(); }
    public List<PortalLink> all(){ return Collections.unmodifiableList(links); }
    public void add(PortalEnd a,PortalEnd b) {
        links.removeIf(l -> l.a().equals(a)||l.b().equals(a)||l.a().equals(b)||l.b().equals(b));
        links.add(new PortalLink(UUID.randomUUID(),a,b)); save();
    }
    public boolean unlink(PortalEnd end) { boolean changed=links.removeIf(l->l.a().equals(end)||l.b().equals(end)); if(changed)save(); return changed; }
    public Optional<Map.Entry<PortalLink,PortalEnd>> find(Location location) {
        return links.stream().filter(l -> l.a().contains(location)||l.b().contains(location))
          .map(l -> Map.entry(l,l.a().contains(location)?l.a():l.b())).findFirst();
    }
    public void validateLinks() {
        boolean changed=links.removeIf(l -> !intact(l.a()) || !intact(l.b())); if(changed)save();
    }
    private boolean intact(PortalEnd e) {
        World w=Bukkit.getWorld(e.world()); if(w==null)return false;
        for(int yy=1;yy<=3;yy++) for(int ww=1;ww<=2;ww++) {
            int x=e.x()+(e.axis().equals("X")?ww:0),z=e.z()+(e.axis().equals("Z")?ww:0);
            if(w.getBlockAt(x,e.y()+yy,z).getType()!=Material.NETHER_PORTAL)return false;
        }
        return true;
    }
    private void load() {
        if(!file.exists())return; YamlConfiguration y=YamlConfiguration.loadConfiguration(file);
        for(String key:y.getKeys(false)) try {
            ConfigurationSection s=y.getConfigurationSection(key); if(s==null)continue;
            PortalEnd a=read(s.getConfigurationSection("a")),b=read(s.getConfigurationSection("b"));
            if(a!=null&&b!=null)links.add(new PortalLink(UUID.fromString(key),a,b));
        } catch(Exception ex){ plugin.getLogger().warning("Skipping invalid portal link "+key+": "+ex.getMessage()); }
    }
    private PortalEnd read(ConfigurationSection s) { if(s==null)return null; return new PortalEnd(s.getString("world"),s.getInt("x"),s.getInt("y"),s.getInt("z"),s.getString("axis","X")); }
    private void save() {
        YamlConfiguration y=new YamlConfiguration();
        for(PortalLink l:links){ ConfigurationSection s=y.createSection(l.id().toString()); write(s.createSection("a"),l.a());write(s.createSection("b"),l.b()); }
        try { if(!plugin.getDataFolder().exists())plugin.getDataFolder().mkdirs(); y.save(file); }
        catch(IOException e){plugin.getLogger().severe("Could not save portal links: "+e.getMessage());}
    }
    private void write(ConfigurationSection s,PortalEnd e){s.set("world",e.world());s.set("x",e.x());s.set("y",e.y());s.set("z",e.z());s.set("axis",e.axis());}
}
