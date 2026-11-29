package com.example.playlistmod.client;

import com.example.playlistmod.Config;
import com.example.playlistmod.PlaylistMod;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Draws lyrics (or the track title) as floating text orbiting around players who are playing music. */
@EventBusSubscriber(modid = PlaylistMod.ID, value = Dist.CLIENT)
public final class SubtitleRenderer {
    private static final double ORBIT_SPEED = 0.010; // radians per tick
    private static final float SCALE = 0.022F;

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        if (!Config.SUBTITLES.get()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        PoseStack pose = event.getPoseStack();
        Camera camera = event.getCamera();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();

        if (PlaylistPlayer.isRunning() && PlaylistPlayer.currentTrack() != null) {
            drawFor(mc, pose, camera, buffers, partial, mc.player.getPosition(partial),
                    PlaylistPlayer.currentTrack(), PlaylistPlayer.elapsedMs(partial));
        }
        for (RemotePlayback.View v : RemotePlayback.views(partial)) {
            Player p = mc.level.getPlayerByUUID(v.id());
            if (p != null) {
                drawFor(mc, pose, camera, buffers, partial, p.getPosition(partial), v.track(), v.elapsedMs());
            }
        }
        buffers.endBatch();
    }

    private static void drawFor(Minecraft mc, PoseStack pose, Camera camera, MultiBufferSource.BufferSource buffers,
                                float partial, Vec3 center, Track track, long elapsedMs) {
        String prev = null, cur = null, next = null;
        Lyrics ly = track.lyrics();
        if (ly == null || ly.isEmpty()) {
            if (elapsedMs < 6000) cur = track.title();
        } else {
            int i = ly.indexAt(elapsedMs);
            if (i >= 0) cur = ly.text(i);
            if (i - 1 >= 0) prev = ly.text(i - 1);
            if (i + 1 < ly.size()) next = ly.text(i + 1);
        }

        double radius = Config.SUBTITLE_RADIUS.get();
        double base = (mc.level.getGameTime() + partial) * ORBIT_SPEED;
        drawLine(mc.font, pose, camera, buffers, center, base - 1.2, radius, 1.95, prev, 0x88FFFFFF);
        drawLine(mc.font, pose, camera, buffers, center, base, radius, 1.5, cur, 0xFFFFE066);
        drawLine(mc.font, pose, camera, buffers, center, base + 1.2, radius, 1.05, next, 0x99FFFFFF);
    }

    private static void drawLine(Font font, PoseStack pose, Camera camera, MultiBufferSource buffers,
                                 Vec3 center, double angle, double radius, double height,
                                 String text, int argb) {
        if (text == null || text.isBlank()) return;
        Vec3 cam = camera.getPosition();
        double x = center.x + Math.cos(angle) * radius;
        double z = center.z + Math.sin(angle) * radius;
        double y = center.y + height;

        pose.pushPose();
        pose.translate(x - cam.x, y - cam.y, z - cam.z);
        pose.mulPose(camera.rotation());
        pose.scale(-SCALE, -SCALE, SCALE);
        float w = font.width(text);
        font.drawInBatch(text, -w / 2f, 0f, argb, false, pose.last().pose(), buffers,
                Font.DisplayMode.SEE_THROUGH, 0x55000000, 0xF000F0);
        pose.popPose();
    }

    private SubtitleRenderer() {}
}
