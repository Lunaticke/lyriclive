package com.lyriclive;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

/**
 * Petit serveur HTTP local (127.0.0.1 uniquement) qui recoit ce que tu ecoutes
 * depuis le userscript du navigateur (YouTube, YouTube Music, Spotify Web).
 */
public final class Bridge {
	private static HttpServer server;

	public static void start() {
		try {
			server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), Config.I.port), 0);
			server.createContext("/ping", ex -> reply(ex, 200, "LyricLive"));
			server.createContext("/now", Bridge::handleNow);
			server.setExecutor(Executors.newSingleThreadExecutor(r -> {
				Thread t = new Thread(r, "LyricLive-Bridge");
				t.setDaemon(true);
				return t;
			}));
			server.start();
			LyricLiveClient.LOG.info("Pont LyricLive sur 127.0.0.1:{}", Config.I.port);
		} catch (Exception e) {
			LyricLiveClient.LOG.warn("Pont LyricLive indisponible (port {} occupe ?)", Config.I.port, e);
		}
	}

	private static void handleNow(HttpExchange ex) {
		try {
			if (!"POST".equals(ex.getRequestMethod())) { reply(ex, 405, ""); return; }
			if (!Config.I.autoDetect) { reply(ex, 204, ""); return; }
			String body = new String(ex.getRequestBody().readNBytes(8192), StandardCharsets.UTF_8);
			JsonObject o = JsonParser.parseString(body).getAsJsonObject();
			String source = str(o, "source");
			String[] ta = TitleCleaner.clean(str(o, "title"), str(o, "artist"), source);
			double pos = o.has("position") ? o.get("position").getAsDouble() : 0;
			double dur = o.has("duration") ? o.get("duration").getAsDouble() : 0;
			boolean playing = o.has("playing") && o.get("playing").getAsBoolean();
			if (ta[0].isBlank()) { reply(ex, 204, ""); return; }

			SongState s = SongState.I;
			long posMs = (long) (pos * 1000);
			if (!s.sameTrack(ta[0], ta[1])) {
				s.load(ta[0], ta[1], dur);
				s.setPosition(posMs, playing);
			} else if (s.playing() != playing || Math.abs(s.positionMs() - posMs) > 400) {
				s.setPosition(posMs, playing); // on ne corrige que si ca derive
			}
			reply(ex, 204, "");
		} catch (Exception e) {
			reply(ex, 400, "bad request");
		}
	}

	private static String str(JsonObject o, String k) {
		return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsString() : "";
	}

	private static void reply(HttpExchange ex, int code, String msg) {
		try {
			byte[] b = msg.getBytes(StandardCharsets.UTF_8);
			ex.sendResponseHeaders(code, code == 204 ? -1 : b.length);
			if (code != 204) ex.getResponseBody().write(b);
		} catch (Exception ignored) {
		} finally {
			ex.close();
		}
	}
}
