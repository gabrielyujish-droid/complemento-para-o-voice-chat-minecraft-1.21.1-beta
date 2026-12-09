package br.musicavoz;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.nio.file.Path;
import java.util.List;

public class TelaMusicas extends Screen {

    private static final int POR_PAGINA = 6;
    private int pagina;
    private boolean vazia;

    public TelaMusicas() {
        super(Component.literal("Musicas"));
    }

    @Override
    protected void init() {
        List<Path> musicas = Tocador.listar();
        vazia = musicas.isEmpty();
        int paginas = Math.max(1, (musicas.size() + POR_PAGINA - 1) / POR_PAGINA);
        pagina = Math.max(0, Math.min(pagina, paginas - 1));
        int x = width / 2 - 100;
        int y = 40;

        for (int i = pagina * POR_PAGINA; i < Math.min(musicas.size(), (pagina + 1) * POR_PAGINA); i++) {
            Path musica = musicas.get(i);
            addRenderableWidget(Button.builder(Component.literal(musica.getFileName().toString()),
                    b -> Tocador.tocar(musica)).bounds(x, y, 200, 20).build());
            y += 22;
        }

        y = 40 + POR_PAGINA * 22 + 4;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            pagina--;
            rebuildWidgets();
        }).bounds(x, y, 30, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Parar"), b -> Tocador.parar())
                .bounds(x + 34, y, 132, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            pagina++;
            rebuildWidgets();
        }).bounds(x + 170, y, 30, 20).build());

        addRenderableWidget(new AbstractSliderButton(x, y + 24, 200, 20, Component.empty(), Tocador.volume) {
            {
                updateMessage();
            }

            @Override
            protected void updateMessage() {
                setMessage(Component.literal("Volume: " + (int) (value * 100) + "%"));
            }

            @Override
            protected void applyValue() {
                Tocador.volume = (float) value;
            }
        });
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float parcial) {
        super.render(g, mouseX, mouseY, parcial);
        g.drawCenteredString(font, Tocador.status, width / 2, 20, 0xFFFFFF);
        if (vazia) {
            g.drawCenteredString(font, "Coloque .mp3 ou .wav na pasta 'musicas'", width / 2, 60, 0xAAAAAA);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
