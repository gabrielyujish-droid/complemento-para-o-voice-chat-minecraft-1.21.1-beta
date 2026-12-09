package br.musicavoz;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Path;

/** Converte audio para o formato do voice chat: 48 kHz, 16 bits, mono. */
final class Audio {

    static short[] lerWav(Path arquivo) throws IOException, UnsupportedAudioFileException {
        try (AudioInputStream original = AudioSystem.getAudioInputStream(arquivo.toFile())) {
            AudioFormat f = original.getFormat();
            AudioFormat pcm = new AudioFormat(f.getSampleRate(), 16, f.getChannels(), true, false);
            try (AudioInputStream convertido = AudioSystem.getAudioInputStream(pcm, original)) {
                byte[] bytes = convertido.readAllBytes();
                short[] amostras = new short[bytes.length / 2];
                ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(amostras);
                return para48kMono(amostras, f.getChannels(), f.getSampleRate());
            }
        }
    }

    static short[] para48kMono(short[] entrada, int canais, float taxa) {
        int quadros = entrada.length / canais;
        short[] mono = new short[quadros];
        for (int i = 0; i < quadros; i++) {
            int soma = 0;
            for (int c = 0; c < canais; c++) soma += entrada[i * canais + c];
            mono[i] = (short) (soma / canais);
        }
        if (taxa == 48000F || quadros == 0) return mono;

        short[] saida = new short[(int) (quadros * 48000L / (long) taxa)];
        for (int i = 0; i < saida.length; i++) {
            double pos = i * (double) taxa / 48000D;
            int a = Math.min((int) pos, quadros - 1);
            int b = Math.min(a + 1, quadros - 1);
            double t = pos - a;
            saida[i] = (short) Math.round(mono[a] * (1 - t) + mono[b] * t);
        }
        return saida;
    }
}
