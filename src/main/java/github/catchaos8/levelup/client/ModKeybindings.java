package github.catchaos8.levelup.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

public class ModKeybindings {
    public static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath("levelup", "main"));

    // 92 = tecla "\"
    public static final KeyMapping OPEN_STATS_SCREEN = new KeyMapping(
            "key.levelup.opengui", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 92, CATEGORY);
}
