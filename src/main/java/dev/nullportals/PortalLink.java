package dev.nullportals;
import java.util.UUID;
public record PortalLink(UUID id, PortalEnd a, PortalEnd b) {
    public PortalEnd other(PortalEnd end) { return a.equals(end) ? b : a; }
}
