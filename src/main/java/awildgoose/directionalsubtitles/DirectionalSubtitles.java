package awildgoose.directionalsubtitles;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.Toml4jConfigSerializer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class DirectionalSubtitles implements ClientModInitializer {
	public static final String MOD_ID = "directionalsubtitles";

	@Override
	public void onInitializeClient() {
		// Note for the dumbass who wrote this code
		// USE THE BUILD TASK FOR THE JAR NOT THE JAR TASK
		AutoConfig.register(ModConfig.class, Toml4jConfigSerializer::new);

		ClientLifecycleEvents.CLIENT_STARTED.register(client -> HudElementRegistry.addFirst(
				Identifier.of(MOD_ID, "subtitles"),
				DirectionalSubtitlesRenderer::render
		));
	}
}