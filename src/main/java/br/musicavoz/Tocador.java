package br.musicavoz;

import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatClientApi;
import de.maxhenkel.voicechat.api.audiochannel.ClientStaticAudioChannel;
import de.maxhenkel.voicechat.api.mp3.Mp3Decoder;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Stream;

public final class Tocador {

    private static final int TAMANHO_QUADRO = 960; // 20 ms a 48 kHz

    static volatile VoicechatApi api;
    static volatile float volume = 0.5F;
    static volatile String status = "Nada tocando";

    private static volatile Faixa faixa;
    private static volatile int pedido;
    private static ClientStaticAudioChannel retorno; // para voce tambem ouvir

    private static final class Faixa {
        final short[] audio;
        int posicao;

        Faixa(short[] audio) {
            this.audio = audio;
        }
    }

    static Path pasta() {
        Path pasta = FMLPaths.GAMEDIR.get().resolve("musicas");
        try {
            Files.createDirectories(pasta);
        } catch (IOException e) {
            status = "Nao consegui criar a pasta musicas";
        }
        return pasta;
    }

    static List<Path> listar() {
        try (Stream<Path> arquivos = Files.list(pasta())) {
            return arquivos.filter(p -> {
                String n = p.getFileName().toString().toLowerCase(Locale.ROOT);
                return n.endsWith(".mp3") || n.endsWith(".wav");
            }).sorted().toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    static synchronized void tocar(Path arquivo) {
        faixa = null;
        int meu = ++pedido;
        String nome = arquivo.getFileName().toString();
        status = "Carregando " + nome;
        Thread t = new Thread(() -> {
            try {
                short[] audio = carregar(arquivo);
                synchronized (Tocador.class) {
                    if (meu != pedido) return; // outra musica foi pedida ou parada
                    faixa = new Faixa(audio);
                    status = "Tocando " + nome;
                }
            } catch (Exception e) {
                if (meu == pedido) status = "Erro ao abrir " + nome;
                e.printStackTrace();
            }
        }, "musicavoz-carregar");
        t.setDaemon(true);
        t.start();
    }

    private static short[] carregar(Path arquivo) throws Exception {
        if (arquivo.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".wav")) {
            return Audio.lerWav(arquivo);
        }
        VoicechatApi atual = api;
        if (atual == null) throw new IllegalStateException("Voice chat ainda nao iniciou");
        try (InputStream entrada = Files.newInputStream(arquivo)) {
            Mp3Decoder mp3 = atual.createMp3Decoder(entrada);
            if (mp3 == null) throw new IOException("Leitor de MP3 indisponivel");
            short[] audio = mp3.decode();
            return Audio.para48kMono(audio, mp3.getAudioFormat().getChannels(), mp3.getAudioFormat().getSampleRate());
        }
    }

    static synchronized void parar() {
        pedido++;
        faixa = null;
        status = "Nada tocando";
    }

    static synchronized void limparCanal() {
        retorno = null;
    }

    /** Chamado pelo voice chat a cada 20 ms. Retorna null se nao ha musica. */
    static synchronized short[] proximoQuadro(VoicechatClientApi cliente) {
        Faixa atual = faixa;
        if (atual == null) return null;
        if (atual.posicao >= atual.audio.length) {
            parar();
            return null;
        }
        short[] quadro = new short[TAMANHO_QUADRO];
        int n = Math.min(TAMANHO_QUADRO, atual.audio.length - atual.posicao);
        for (int i = 0; i < n; i++) {
            quadro[i] = (short) (atual.audio[atual.posicao + i] * volume);
        }
        atual.posicao += n;

        if (retorno == null) retorno = cliente.createStaticAudioChannel(UUID.randomUUID());
        retorno.play(quadro);
        return quadro;
    }
}
