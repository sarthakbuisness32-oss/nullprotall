# Null Portals — Paper rewrite

Target: Paper 26.1.2, Java 25.

## Commands
- `/portal open <player>` — create a portal near you and the target player, then link them.
- `/portal open <x> <y> <z> [world]` — create a portal near you and at the given coordinates, then link them.
- `/portal link <x> <y> <z> [world]` — link the portal near you to an existing portal near the coordinates.
- `/portal unlink` — remove the link for the portal nearest you.

Coordinates accept absolute values and `~` relative values. Portal links are saved in `plugins/NullPortals/links.yml`.

Build with `mvn -B package`. The resulting JAR is in `target/`.

This is a Paper API rewrite, not a Fabric mod. Test it on a backup server first. The Paper 26.1.2 API snapshot must be available in the Paper Maven repository when the GitHub Actions build runs.
