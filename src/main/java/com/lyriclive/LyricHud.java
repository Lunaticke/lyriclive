package com.lyriclive;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.List;

/** Affichage des paroles dans le HUD. */
public final class LyricHud {
	public static void extract(GuiGraphicsExtractor g, DeltaTracker dt) {
		Config c = Config.I;
		if (!c.enabled) return;
		Minecraft mc = Minecraft.getInstance();
		Font f = mc.font;
		SongState s = SongState.I;
		int w = mc.getWindow().getGuiScaledWidth();
		int h = mc.getWindow().getGuiScaledHeight();
		float cx = w / 2f;
		float cy = h * c.yPercent / 100f;

		List<SongState.Line> lines = s.lines();
		if (lines.isEmpty()) {
			if (!s.status().isEmpty() && !s.title().isBlank()) {
				Gfx.centered(g, f, s.status() + "  (" + s.title() + ")", cx, cy, 1f, 0xAAAAAA, 200, false);
			}
			return;
		}

		long pos = s.positionMs() + c.offsetMs;
		int idx = s.indexAt(pos);
		float step = f.lineHeight * c.scale * 1.45f;

		for (int d = -c.neighbors; d <= c.neighbors; d++) {
			int i = idx + d;
			if (i < 0 || i >= lines.size()) continue;
			String t = lines.get(i).text();
			if (t.isBlank()) continue;

			float sc = d == 0 ? c.scale : c.scale * 0.7f;
			int alpha;
			if (d == 0) {
				long since = pos - lines.get(i).ms();
				alpha = (int) Math.min(255, 90 + since * 165 / 250.0); // fondu d'entree
			} else {
				alpha = 120 / Math.abs(d);
			}
			float maxW = w * 0.92f;
			float tw = f.width(t) * sc;
			if (tw > maxW) sc *= maxW / tw; // evite de sortir de l'ecran

			int rgb = d == 0 ? c.color() : 0xFFFFFF;
			Gfx.centered(g, f, t, cx, cy + d * step, sc, rgb, Math.max(30, alpha), c.glow && d == 0);
		}
	}
}
