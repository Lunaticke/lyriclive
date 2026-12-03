package com.lyriclive;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Menu de configuration (touche L par defaut). */
public class LyricLiveScreen extends Screen {
	private EditBox titleBox, artistBox;
	private Button playBtn, autoBtn, glowBtn, colorBtn, enabledBtn, offsetBtn;

	public LyricLiveScreen() {
		super(Component.literal("LyricLive"));
	}

	private static Component t(String s) { return Component.literal(s); }

	@Override
	protected void init() {
		Config c = Config.I;
		SongState s = SongState.I;
		int left = this.width / 2 - 155, right = this.width / 2 + 5, bw = 150, full = 310;
		int y = 34, row = 23;

		titleBox = new EditBox(this.font, left, y, full, 20, t("Titre"));
		titleBox.setMaxLength(120);
		titleBox.setHint(t("Titre du morceau"));
		titleBox.setValue(s.title());
		addRenderableWidget(titleBox);
		y += row;

		artistBox = new EditBox(this.font, left, y, full, 20, t("Artiste"));
		artistBox.setMaxLength(120);
		artistBox.setHint(t("Artiste"));
		artistBox.setValue(s.artist());
		addRenderableWidget(artistBox);
		y += row;

		addRenderableWidget(Button.builder(t("Chercher + demarrer"), b -> {
			String ti = titleBox.getValue().trim(), ar = artistBox.getValue().trim();
			if (ti.isEmpty()) return;
			s.load(ti, ar, 0);
			s.setPosition(0, true);
			refresh();
		}).bounds(left, y, bw, 20).build());
		playBtn = addRenderableWidget(Button.builder(t(""), b -> { s.setPlaying(!s.playing()); refresh(); })
				.bounds(right, y, bw, 20).build());
		y += row;

		addRenderableWidget(Button.builder(t("Revenir a 0:00"), b -> s.setPosition(0, s.playing()))
				.bounds(left, y, bw, 20).build());
		autoBtn = addRenderableWidget(Button.builder(t(""), b -> { c.autoDetect = !c.autoDetect; refresh(); })
				.bounds(right, y, bw, 20).build());
		y += row;

		addRenderableWidget(Button.builder(t("Synchro -250 ms"), b -> { c.offsetMs -= 250; refresh(); })
				.bounds(left, y, 100, 20).build());
		offsetBtn = addRenderableWidget(Button.builder(t(""), b -> { c.offsetMs = 0; refresh(); })
				.bounds(left + 105, y, 100, 20).build());
		addRenderableWidget(Button.builder(t("Synchro +250 ms"), b -> { c.offsetMs += 250; refresh(); })
				.bounds(left + 210, y, 100, 20).build());
		y += row;

		addRenderableWidget(Button.builder(t("Taille -"), b -> { c.scale = Math.max(0.6f, c.scale - 0.2f); })
				.bounds(left, y, bw, 20).build());
		addRenderableWidget(Button.builder(t("Taille +"), b -> { c.scale = Math.min(4f, c.scale + 0.2f); })
				.bounds(right, y, bw, 20).build());
		y += row;

		addRenderableWidget(Button.builder(t("Monter"), b -> { c.yPercent = Math.max(2, c.yPercent - 3); })
				.bounds(left, y, bw, 20).build());
		addRenderableWidget(Button.builder(t("Descendre"), b -> { c.yPercent = Math.min(95, c.yPercent + 3); })
				.bounds(right, y, bw, 20).build());
		y += row;

		colorBtn = addRenderableWidget(Button.builder(t(""), b -> { c.colorIndex = (c.colorIndex + 1) % Config.COLORS.length; refresh(); })
				.bounds(left, y, bw, 20).build());
		glowBtn = addRenderableWidget(Button.builder(t(""), b -> { c.glow = !c.glow; refresh(); })
				.bounds(right, y, bw, 20).build());
		y += row;

		enabledBtn = addRenderableWidget(Button.builder(t(""), b -> { c.enabled = !c.enabled; refresh(); })
				.bounds(left, y, bw, 20).build());
		addRenderableWidget(Button.builder(t("Terminer"), b -> onClose())
				.bounds(right, y, bw, 20).build());

		refresh();
	}

	private void refresh() {
		Config c = Config.I;
		playBtn.setMessage(t(SongState.I.playing() ? "Pause" : "Lecture"));
		autoBtn.setMessage(t("Detection auto : " + (c.autoDetect ? "OUI" : "NON")));
		offsetBtn.setMessage(t("Decalage : " + c.offsetMs + " ms"));
		colorBtn.setMessage(t("Couleur : " + Config.COLOR_NAMES[c.colorIndex % Config.COLORS.length]));
		glowBtn.setMessage(t("Lueur : " + (c.glow ? "OUI" : "NON")));
		enabledBtn.setMessage(t("Affichage : " + (c.enabled ? "ON" : "OFF")));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(g, mouseX, mouseY, partialTick);
		Gfx.centered(g, this.font, "LyricLive", this.width / 2f, 12, 1.5f, 0xFFFFFF, 255, false);
		String st = SongState.I.status();
		if (!st.isEmpty()) Gfx.centered(g, this.font, st, this.width / 2f, this.height - 14, 1f, 0xAAAAAA, 255, false);
	}

	@Override
	public void removed() {
		Config.save();
	}
}
