package br.musicavoz;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

@Mod(value = "musicavoz", dist = Dist.CLIENT)
public class MusicaVoz {

    private static final KeyMapping ABRIR = new KeyMapping("key.musicavoz.abrir",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.musicavoz");

    public MusicaVoz(IEventBus bus) {
        Tocador.pasta();
        bus.addListener((RegisterKeyMappingsEvent e) -> e.register(ABRIR));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            while (ABRIR.consumeClick()) {
                Minecraft.getInstance().setScreen(new TelaMusicas());
            }
        });
    }
}
