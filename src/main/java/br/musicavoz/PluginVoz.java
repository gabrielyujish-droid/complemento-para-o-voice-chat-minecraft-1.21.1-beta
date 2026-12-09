package br.musicavoz;

import de.maxhenkel.voicechat.api.ForgeVoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.ClientVoicechatConnectionEvent;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MergeClientSoundEvent;

@ForgeVoicechatPlugin
public class PluginVoz implements VoicechatPlugin {

    @Override
    public String getPluginId() {
        return "musicavoz";
    }

    @Override
    public void initialize(VoicechatApi api) {
        Tocador.api = api;
    }

    @Override
    public void registerEvents(EventRegistration registro) {
        registro.registerEvent(MergeClientSoundEvent.class, evento -> {
            short[] quadro = Tocador.proximoQuadro(evento.getVoicechat());
            if (quadro != null) evento.mergeAudio(quadro);
        });
        registro.registerEvent(ClientVoicechatConnectionEvent.class, evento -> {
            Tocador.parar();
            Tocador.limparCanal();
        });
    }
}
