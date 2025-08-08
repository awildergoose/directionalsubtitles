package awildgoose.directionalsubtitles;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;

import static awildgoose.directionalsubtitles.DirectionalSubtitles.MOD_ID;

@Config(name = MOD_ID)
public class ModConfig implements ConfigData {
    boolean enabled = true;
    boolean anchorToHotbar = true;
    boolean filterFootsteps = true;
    int xOffset = 0;
    int yOffset = 0;
    double radius = 90;
    int subtitleLifetime = 3 * 20;
}
