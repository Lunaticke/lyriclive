package com.lyriclive;

import java.util.List;

/** Etat global : morceau courant, paroles, position de lecture. */
public final class SongState {
	public static final SongState I = new SongState();

	public record Line(long ms, String text) {}

	private volatile List<Line> lines = List.of();
	private volatile String title = "", artist = "", status = "";
	private volatile boolean playing;
	private volatile long baseMs, baseWall = System.currentTimeMillis();
	private volatile int generation;

	public List<Line> lines() { return lines; }
	public String title() { return title; }
	public String artist() { return artist; }
	public String status() { return status; }
	public boolean playing() { return playing; }

	public long positionMs() {
		return playing ? baseMs + (System.currentTimeMillis() - baseWall) : baseMs;
	}

	public synchronized void setPosition(long posMs, boolean isPlaying) {
		baseMs = Math.max(0, posMs);
		baseWall = System.currentTimeMillis();
		playing = isPlaying;
	}

	public synchronized void setPlaying(boolean p) { setPosition(positionMs(), p); }

	public boolean sameTrack(String t, String a) {
		return title.equalsIgnoreCase(t) && artist.equalsIgnoreCase(a);
	}

	/** Change de morceau et lance la recherche des paroles. */
	public synchronized void load(String t, String a, double durationSec) {
		title = t;
		artist = a;
		lines = List.of();
		status = "Recherche des paroles...";
		final int gen = ++generation;
		LyricsFetcher.fetch(t, a, durationSec).whenComplete((res, err) -> {
			if (gen != generation) return; // morceau change entre-temps
			if (err != null || res == null || res.isEmpty()) {
				status = "Paroles introuvables";
				lines = List.of();
			} else {
				status = "";
				lines = res;
			}
		});
	}

	/** Index de la ligne en cours a l'instant posMs, -1 si avant la premiere. */
	public int indexAt(long posMs) {
		List<Line> l = lines;
		int lo = 0, hi = l.size() - 1, ans = -1;
		while (lo <= hi) {
			int mid = (lo + hi) >>> 1;
			if (l.get(mid).ms() <= posMs) { ans = mid; lo = mid + 1; } else hi = mid - 1;
		}
		return ans;
	}
}
