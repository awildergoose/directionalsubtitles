package awildgoose.directionalsubtitles;

import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.WeightedSoundSet;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class DirectionalSubtitleManager {
    public static final List<DirectionalSubtitle> activeSubtitles = new ArrayList<>();

    public static void onSoundPlayed(SoundInstance sound, WeightedSoundSet soundSet, float range) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        Vec3d soundPos = new Vec3d(sound.getX(), sound.getY(), sound.getZ());
        Text text = soundSet.getSubtitle();
        if (text == null)
            return;

        ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();

        if (config.filterFootsteps)
            if (Objects.equals(text.getString(), "Footsteps"))
                return;

        boolean audible = canHearFrom(range, soundPos);
        activeSubtitles.add(new DirectionalSubtitle(text.getString(), soundPos, client.world.getTime(), audible));
    }

    @Nullable
    public static DirectionalSubtitle getNearestSound(Vec3d pos) {
        if (DirectionalSubtitleManager.activeSubtitles.isEmpty()) {
            return null;
        } else {
            return DirectionalSubtitleManager.activeSubtitles.size() == 1
                    ? DirectionalSubtitleManager.activeSubtitles.getFirst()
                    : DirectionalSubtitleManager.activeSubtitles.stream().min(Comparator.comparingDouble(soundPos -> soundPos.soundPos().distanceTo(pos))).orElse(null);
        }
    }

    public static boolean canHearFrom(float range, Vec3d pos) {
        if (Float.isInfinite(range)) {
            return true;
        } else {
            var soundEntry = getNearestSound(pos);
            return soundEntry != null && pos.isInRange(soundEntry.soundPos(), range);
        }
    }
}
