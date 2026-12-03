package com.lyriclive;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Recupere les paroles synchronisees (format LRC) via l'API gratuite LRCLIB. */
public final class LyricsFetcher {
	private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
	private static final Pattern TS = Pattern.compile("\\[(\\d+):(\\d+)(?:[.:](\\d+))?]");

	private static String enc(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8); }

	private static CompletableFuture<String> get(String url) {
		HttpRequest req = HttpRequest.newBuilder(URI.create(url))
				.timeout(Duration.ofSeconds(10))
				.header("User-Agent", "LyricLive-MinecraftMod/1.0")
				.GET().build();
		return HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString())
				.thenApply(r -> r.statusCode() == 200 ? r.body() : null)
				.exceptionally(e -> null);
	}

	public static CompletableFuture<List<SongState.Line>> fetch(String title, String artist, double dur) {
		String exact = "https://lrclib.net/api/get?track_name=" + enc(title) + "&artist_name=" + enc(artist)
				+ (dur > 0 ? "&duration=" + Math.round(dur) : "");
		return get(exact).thenCompose(body -> {
			List<SongState.Line> r = parseObject(body);
			if (!r.isEmpty()) return CompletableFuture.completedFuture(r);
			String search = "https://lrclib.net/api/search?q=" + enc((artist + " " + title).trim());
			return get(search).thenApply(LyricsFetcher::parseSearch);
		});
	}

	private static List<SongState.Line> parseObject(String body) {
		if (body == null) return List.of();
		try {
			JsonObject o = JsonParser.parseString(body).getAsJsonObject();
			return parseLrc(o.get("syncedLyrics"));
		} catch (Exception e) { return List.of(); }
	}

	private static List<SongState.Line> parseSearch(String body) {
		if (body == null) return List.of();
		try {
			JsonArray a = JsonParser.parseString(body).getAsJsonArray();
			for (JsonElement el : a) {
				List<SongState.Line> r = parseLrc(el.getAsJsonObject().get("syncedLyrics"));
				if (!r.isEmpty()) return r;
			}
		} catch (Exception ignored) {}
		return List.of();
	}

	static List<SongState.Line> parseLrc(JsonElement el) {
		if (el == null || el.isJsonNull()) return List.of();
		List<SongState.Line> out = new ArrayList<>();
		for (String raw : el.getAsString().split("\\R")) {
			Matcher m = TS.matcher(raw);
			List<Long> times = new ArrayList<>();
			int end = 0;
			while (m.find() && m.start() == end) {
				long min = Long.parseLong(m.group(1)), sec = Long.parseLong(m.group(2));
				long ms = 0;
				String f = m.group(3);
				if (f != null) {
					ms = Long.parseLong(f);
					if (f.length() == 1) ms *= 100; else if (f.length() == 2) ms *= 10;
				}
				times.add(min * 60_000 + sec * 1000 + ms);
				end = m.end();
			}
			if (times.isEmpty()) continue;
			String text = raw.substring(end).trim();
			for (long t : times) out.add(new SongState.Line(t, text));
		}
		out.sort(Comparator.comparingLong(SongState.Line::ms));
		return out;
	}
}
