package com.example.playlistmod.client;

import com.example.playlistmod.Config;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class PlaylistScreen extends Screen {
    private static final int PER_PAGE = 7;
    private static int page = 0;

    public PlaylistScreen() {
        super(Component.literal("Плейлист"));
    }

    private static int pageCount(int n) {
        return Math.max(1, (n + PER_PAGE - 1) / PER_PAGE);
    }

    @Override
    protected void init() {
        List<Track> all = TrackLibrary.all();
        int pages = pageCount(all.size());
        page = Mth.clamp(page, 0, pages - 1);

        int w = 240;
        int x = (width - w) / 2;
        int y = 34;

        for (int i = 0; i < PER_PAGE; i++) {
            int idx = page * PER_PAGE + i;
            if (idx >= all.size()) break;
            Track t = all.get(idx);
            boolean now = PlaylistPlayer.isRunning() && PlaylistPlayer.currentIndex() == idx;
            String label = font.plainSubstrByWidth((now ? "♪ " : "") + t.title(), w - 10);
            addRenderableWidget(Button.builder(Component.literal(label), b -> {
                PlaylistPlayer.play(idx);
                rebuildWidgets();
            }).bounds(x, y + i * 22, w, 20).build());
        }

        int y0 = y + PER_PAGE * 22 + 6;
        int third = (w - 8) / 3;
        addRenderableWidget(Button.builder(Component.literal("« Пред."), b -> {
            PlaylistPlayer.previous();
            rebuildWidgets();
        }).bounds(x, y0, third, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Стоп"), b -> {
            PlaylistPlayer.stop();
            rebuildWidgets();
        }).bounds(x + third + 4, y0, third, 20).build());
        addRenderableWidget(Button.builder(Component.literal("След. »"), b -> {
            PlaylistPlayer.next();
            rebuildWidgets();
        }).bounds(x + 2 * (third + 4), y0, third, 20).build());

        int y1 = y0 + 24;
        int half = (w - 4) / 2;
        addRenderableWidget(Button.builder(shuffleLabel(), b -> {
            Config.SHUFFLE.set(!Config.SHUFFLE.get());
            Config.SHUFFLE.save();
            b.setMessage(shuffleLabel());
        }).bounds(x, y1, half, 20).build());
        addRenderableWidget(Button.builder(subtitlesLabel(), b -> {
            Config.SUBTITLES.set(!Config.SUBTITLES.get());
            Config.SUBTITLES.save();
            b.setMessage(subtitlesLabel());
        }).bounds(x + half + 4, y1, half, 20).build());

        int y2 = y1 + 24;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            page--;
            rebuildWidgets();
        }).bounds(x, y2, 30, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            page++;
            rebuildWidgets();
        }).bounds(x + w - 30, y2, 30, 20).build());

        int y3 = y2 + 24;
        addRenderableWidget(Button.builder(Component.literal("Обновить список"), b -> {
            TrackLibrary.rescan();
            rebuildWidgets();
        }).bounds(x, y3, half, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> onClose())
                .bounds(x + half + 4, y3, half, 20).build());
    }

    private static Component shuffleLabel() {
        return Component.literal("Перемешать: " + (Config.SHUFFLE.get() ? "да" : "нет"));
    }

    private static Component subtitlesLabel() {
        return Component.literal("Субтитры: " + (Config.SUBTITLES.get() ? "вкл" : "выкл"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick); // draws background + widgets
        g.drawCenteredString(font, title, width / 2, 12, 0xFFFFFF);

        List<Track> all = TrackLibrary.all();
        int w = 240;
        int x = (width - w) / 2;
        int y2 = 34 + PER_PAGE * 22 + 6 + 48;
        g.drawCenteredString(font, "стр. " + (page + 1) + "/" + pageCount(all.size()), width / 2, y2 + 6, 0xAAAAAA);

        if (all.isEmpty()) {
            g.drawCenteredString(font, "Пока пусто. Положи .ogg файлы сюда:", width / 2, 50, 0xFFFFFF);
            g.drawCenteredString(font, font.plainSubstrByWidth(TrackLibrary.dir().toString(), width - 20),
                    width / 2, 64, 0xFFFF55);
            g.drawCenteredString(font, "и нажми «Обновить список»", width / 2, 78, 0xFFFFFF);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
