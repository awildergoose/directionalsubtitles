package awildgoose.directionalsubtitles;

import net.minecraft.util.math.Vec3d;

public record DirectionalSubtitle(String text, Vec3d soundPos, long timestamp, boolean audible) {}
