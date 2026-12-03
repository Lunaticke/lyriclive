package com.lyriclive;

/** Nettoie les titres YouTube ("Artiste - Titre (Official Video)"). */
public final class TitleCleaner {
	public static String[] clean(String title, String artist, String source) {
		String t = title == null ? "" : title;
		String a = artist == null ? "" : artist;
		t = t.replaceAll("(?i)[(\\[][^)\\]]*(official|video|audio|lyrics?|visuali[sz]er|remaster|\\bhd\\b|\\bhq\\b|4k|\\bmv\\b|clip)[^)\\]]*[)\\]]", "");
		t = t.replaceAll("(?i)\\s*[(\\[]?(ft\\.|feat\\.|featuring)\\s.*$", "");
		a = a.replaceAll("(?i)\\s*-\\s*topic$", "").replaceAll("(?i)vevo$", "").trim();
		if (!"spotify".equalsIgnoreCase(source) && t.contains(" - ")) {
			int i = t.indexOf(" - ");
			a = t.substring(0, i).trim();
			t = t.substring(i + 3).trim();
		}
		return new String[]{t.trim(), a.trim()};
	}
}
