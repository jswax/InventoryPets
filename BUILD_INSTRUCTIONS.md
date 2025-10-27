# ItemSkins Plugin - Build Instructions

## Quick Build (For Your Server)

### Option 1: Use Eclipse or IntelliJ IDEA

1. **Open the project** in your IDE
2. **Export as JAR:**
   - Right-click the project → Export → JAR File
   - Select all the Java files
   - Include the `plugin.yml` and `config.yml`
   - Save as `ItemSkins.jar`

### Option 2: Manual JAR Creation

1. Compile all Java files in `src/main/java/com/inventorypets/`
2. Create a JAR file with:
   - All compiled `.class` files
   - `plugin.yml` in the root
   - `config.yml` in the root

### Option 3: Use Gradle (If Installed)

```bash
gradle build shadowJar
```

The JAR will be in `build/libs/ItemSkins-1.0.0.jar`

## Installation

1. Copy `ItemSkins.jar` to your server's `plugins` folder
2. Restart your server
3. The plugin will create a config file automatically

## Testing

Use these commands in-game:
- `/skin list` - See all available skins
- `/skin give angel_wings` - Get angel wings skin item
- `/skin give demon_wings` - Get demon wings skin item
- `/skin give flame_sword` - Get flame sword skin item

Then drag the skin item onto your equipment to apply!

## Files Needed

- `ItemSkins.jar` - Main plugin file
- `config.yml` - Auto-generated in plugins/ItemSkins folder
- `resourcepack/` - Optional resource pack for 3D models
