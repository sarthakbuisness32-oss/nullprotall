package dev.nullportals;

import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPortalEvent;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.*;

public final class NullPortalsPlugin extends JavaPlugin implements Listener, CommandExecutor, TabCompleter {
    private LinkManager links;
    @Override public void onEnable() {
        links=new LinkManager(this);
        Objects.requireNonNull(getCommand("portal")).setExecutor(this);
        Objects.requireNonNull(getCommand("portal")).setTabCompleter(this);
        Bukkit.getPluginManager().registerEvents(this,this);
        Bukkit.getScheduler().runTaskTimer(this,links::validateLinks,20L,20L);
        getLogger().info("Null Portals enabled.");
    }
    public LinkManager links(){return links;}
    @EventHandler(ignoreCancelled=true)
    public void onPortal(EntityPortalEvent event) {
        Location from=event.getFrom();
        Optional<Map.Entry<PortalLink,PortalEnd>> match=links.find(from);
        if(match.isEmpty()) {
            // Event coordinates may point at the edge of the portal; probe nearby blocks.
            for(int dx=-1;dx<=1&&match.isEmpty();dx++)for(int dy=-1;dy<=1&&match.isEmpty();dy++)for(int dz=-1;dz<=1&&match.isEmpty();dz++)
                match=links.find(from.clone().add(dx,dy,dz));
        }
        if(match.isEmpty())return;
        PortalLink link=match.get().getKey(); PortalEnd entered=match.get().getValue();
        Location destination=link.other(entered).center();
        if(destination==null)return;
        destination.setYaw(from.getYaw()); destination.setPitch(from.getPitch());
        event.setTo(destination);
        event.setCanCreatePortal(false);
    }
    @Override public boolean onCommand(CommandSender sender,Command command,String label,String[] args) {
        if(!sender.hasPermission("nullportals.admin")){sender.sendMessage(ChatColor.RED+"You don't have permission.");return true;}
        if(args.length==0){help(sender);return true;}
        if(args[0].equalsIgnoreCase("open")) return open(sender,args);
        if(args[0].equalsIgnoreCase("link")) return link(sender,args);
        if(args[0].equalsIgnoreCase("unlink")) return unlink(sender);
        help(sender);return true;
    }
    private boolean open(CommandSender sender,String[] args) {
        if(!(sender instanceof Player player)){sender.sendMessage(ChatColor.RED+"Run this command in-game.");return true;}
        Location target; World targetWorld=player.getWorld();
        if(args.length==2) {
            Player targetPlayer=Bukkit.getPlayerExact(args[1]);
            if(targetPlayer==null){sender.sendMessage(ChatColor.RED+"Player not found or not online.");return true;}
            target=targetPlayer.getLocation(); targetWorld=target.getWorld();
        } else if(args.length>=4) {
            try { double x=parseCoord(args[1],player.getLocation().getX()), y=parseCoord(args[2],player.getLocation().getY()), z=parseCoord(args[3],player.getLocation().getZ());
                if(args.length>=5){World found=Bukkit.getWorld(args[4]);if(found==null){sender.sendMessage(ChatColor.RED+"World not found.");return true;}targetWorld=found;}
                target=new Location(targetWorld,x,y,z);
            } catch(NumberFormatException ex){sender.sendMessage(ChatColor.RED+"Coordinates must be numbers or ~-relative values.");return true;}
        } else {sender.sendMessage(ChatColor.RED+"Usage: /portal open <player> OR /portal open <x> <y> <z> [world]");return true;}
        String axis=player.getFacing().getModX()!=0?"Z":"X";
        Optional<PortalEnd> source=PortalBuilder.findSite(player.getLocation().add(player.getLocation().getDirection().multiply(3)),axis);
        Optional<PortalEnd> destination=PortalBuilder.findSite(target,axis);
        if(source.isEmpty()||destination.isEmpty()){sender.sendMessage(ChatColor.RED+"No safe space for a portal at one of the locations.");return true;}
        if(source.get().equals(destination.get())){sender.sendMessage(ChatColor.RED+"Those locations are too close together.");return true;}
        PortalBuilder.place(source.get()); PortalBuilder.place(destination.get()); links.add(source.get(),destination.get());
        sender.sendMessage(ChatColor.GREEN+"Opened and linked portals at "+describe(source.get())+" and "+describe(destination.get())+".");return true;
    }
    private boolean link(CommandSender sender,String[] args) {
        if(!(sender instanceof Player player)){sender.sendMessage(ChatColor.RED+"Run this command in-game.");return true;}
        if(args.length<4){sender.sendMessage(ChatColor.RED+"Usage: /portal link <x> <y> <z> [world]");return true;}
        World w=player.getWorld(); if(args.length>=5){w=Bukkit.getWorld(args[4]);if(w==null){sender.sendMessage(ChatColor.RED+"World not found.");return true;}}
        Location target;
        try{target=new Location(w,parseCoord(args[1],player.getLocation().getX()),parseCoord(args[2],player.getLocation().getY()),parseCoord(args[3],player.getLocation().getZ()));}
        catch(NumberFormatException ex){sender.sendMessage(ChatColor.RED+"Invalid coordinates.");return true;}
        Optional<PortalEnd> a=PortalBuilder.findExisting(player.getLocation(),6),b=PortalBuilder.findExisting(target,3);
        if(a.isEmpty()){sender.sendMessage(ChatColor.RED+"Stand next to the portal you want to link (within 6 blocks).");return true;}
        if(b.isEmpty()){sender.sendMessage(ChatColor.RED+"No portal found within 3 blocks of the given coordinates.");return true;}
        if(a.get().equals(b.get())){sender.sendMessage(ChatColor.RED+"That is the same portal.");return true;}
        links.add(a.get(),b.get());sender.sendMessage(ChatColor.GREEN+"Linked "+describe(a.get())+" to "+describe(b.get())+".");return true;
    }
    private boolean unlink(CommandSender sender) {
        if(!(sender instanceof Player player)){sender.sendMessage(ChatColor.RED+"Run this command in-game.");return true;}
        Optional<PortalEnd> near=PortalBuilder.findExisting(player.getLocation(),6);
        if(near.isEmpty()){sender.sendMessage(ChatColor.RED+"No portal within 6 blocks.");return true;}
        if(!links.unlink(near.get())){sender.sendMessage(ChatColor.RED+"That portal has no link.");return true;}
        sender.sendMessage(ChatColor.GREEN+"Link removed. The portal now works like a normal one.");return true;
    }
    private double parseCoord(String value,double base){return value.startsWith("~")?(value.length()==1?base:base+Double.parseDouble(value.substring(1))):Double.parseDouble(value);}
    private String describe(PortalEnd e){return e.world()+" "+e.x()+" "+e.y()+" "+e.z();}
    private void help(CommandSender s){s.sendMessage(ChatColor.GOLD+"Null Portals commands:");s.sendMessage(ChatColor.YELLOW+"/portal open <player>");s.sendMessage(ChatColor.YELLOW+"/portal open <x> <y> <z> [world]");s.sendMessage(ChatColor.YELLOW+"/portal link <x> <y> <z> [world]");s.sendMessage(ChatColor.YELLOW+"/portal unlink");}
    @Override public List<String> onTabComplete(CommandSender sender,Command command,String alias,String[] args){
        if(args.length==1)return List.of("open","link","unlink").stream().filter(s->s.startsWith(args[0].toLowerCase())).toList();
        if(args.length==2&&args[0].equalsIgnoreCase("open"))return Bukkit.getOnlinePlayers().stream().map(Player::getName).filter(n->n.toLowerCase().startsWith(args[1].toLowerCase())).toList();
        return Collections.emptyList();
    }
}
