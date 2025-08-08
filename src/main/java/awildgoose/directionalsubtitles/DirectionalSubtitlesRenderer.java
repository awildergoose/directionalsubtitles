package awildgoose.directionalsubtitles;

import me.shedaniel.autoconfig.AutoConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class DirectionalSubtitlesRenderer {
    public static boolean enabled = false;

    public static void render(DrawContext drawContext, RenderTickCounter ignoredTickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null)
            return;

        ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();
        if (!enabled && config.enabled) {
            client.getSoundManager().registerListener(DirectionalSubtitleManager::onSoundPlayed);
            enabled = true;
        } else if (enabled && !config.enabled) {
            client.getSoundManager().unregisterListener(DirectionalSubtitleManager::onSoundPlayed);
            enabled = false;
            return;
        }

        if (!enabled)
            return;

        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        int anchorX = ((screenWidth / 2) - 16) + config.xOffset;
        int anchorY = (config.anchorToHotbar ? screenHeight : screenHeight / 2) + config.yOffset;

        Vec3d playerPos = client.player.getPos();
        float playerYaw = client.player.getYaw();

        long now = client.world.getTime();

        var iterator = DirectionalSubtitleManager.activeSubtitles.iterator();
        while (iterator.hasNext()) {
            var sub = iterator.next();
            if (now - sub.timestamp() > config.subtitleLifetime) {
                iterator.remove();
                continue;
            }

            if (!sub.audible()) continue;

            Vec3d toSound = sub.soundPos().subtract(playerPos);
            double angleToSound = Math.toDegrees(Math.atan2(toSound.z, toSound.x));
            double relativeAngle = (angleToSound - playerYaw + 360) % 360;

            double rad = Math.toRadians((relativeAngle + 180 + 360) % 360);
            int x = anchorX + (int) (Math.cos(rad) * config.radius);
            int y = anchorY + (int) (Math.sin(rad) * config.radius);

            int newAlpha = (int) map((now - sub.timestamp()), 0, config.subtitleLifetime, 255, 0);
            int color = ColorHelper.getArgb(newAlpha, 255, 255, 255);

            drawContext.drawTextWithShadow(client.textRenderer, sub.text(), x, y, color);
        }
    }

    public static float map(float value, float inMin, float inMax, float outMin, float outMax) {
        return outMin + ((value - inMin) / (inMax - inMin)) * (outMax - outMin);
    }
}
