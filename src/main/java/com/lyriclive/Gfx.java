package com.lyriclive;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * TOUS les appels de dessin sont ici : si une signature change en 26.3,
 * il n'y a qu'un seul fichier a corriger.
 */
final class Gfx {
	/** Texte brut a (x,y), sans ombre. argb = couleur avec alpha. */
	static void text(GuiGraphicsExtractor g, Font f, String s, int x, int y, int argb) {
		g.text(f, s, x, y, argb, false);
	}

	/** Texte centre en cx, avec echelle et option de lueur. */
	static void centered(GuiGraphicsExtractor g, Font f, String s, float cx, float y, float scale,
						 int rgb, int alpha, boolean glow) {
		float w = f.width(s) * scale;
		g.pose().pushMatrix();
		g.pose().translate(cx - w / 2f, y);
		g.pose().scale(scale, scale);
		if (glow) {
			int gc = ((Math.max(8, alpha / 5)) << 24) | rgb;
			for (int dx = -2; dx <= 2; dx++)
				for (int dy = -2; dy <= 2; dy++)
					if (dx != 0 || dy != 0) text(g, f, s, dx, dy, gc);
		}
		text(g, f, s, 0, 0, (alpha << 24) | rgb);
		g.pose().popMatrix();
	}
}
