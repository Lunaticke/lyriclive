// ==UserScript==
// @name         LyricLive bridge
// @namespace    lyriclive
// @version      1.0
// @description  Envoie le morceau en cours (YouTube, YouTube Music, Spotify Web) au mod Minecraft LyricLive
// @match        https://www.youtube.com/*
// @match        https://music.youtube.com/*
// @match        https://open.spotify.com/*
// @grant        GM_xmlhttpRequest
// @connect      127.0.0.1
// ==/UserScript==

(function () {
  'use strict';
  const PORT = 8765; // doit correspondre a "port" dans config/lyriclive.json
  const source = location.hostname.includes('spotify') ? 'spotify' : 'youtube';

  function toSec(txt) {
    if (!txt) return 0;
    const p = txt.trim().split(':').map(Number);
    if (p.some(isNaN)) return 0;
    return p.reduce((a, v) => a * 60 + v, 0);
  }

  function read() {
    const md = navigator.mediaSession && navigator.mediaSession.metadata;
    let title = md ? md.title : '';
    let artist = md ? md.artist : '';
    if (!title && source === 'youtube') {
      const h = document.querySelector('h1.ytd-watch-metadata, h1.title');
      title = h ? h.textContent : document.title.replace(/ - YouTube$/, '');
    }
    if (!title) return null;

    let position = 0, duration = 0, playing = false;
    const media = document.querySelector('video, audio');
    if (media && isFinite(media.duration) && media.duration > 0) {
      position = media.currentTime;
      duration = media.duration;
      playing = !media.paused;
    } else if (source === 'spotify') {
      const pos = document.querySelector('[data-testid="playback-position"]');
      const dur = document.querySelector('[data-testid="playback-duration"]');
      position = toSec(pos && pos.textContent);
      duration = toSec(dur && dur.textContent);
      playing = navigator.mediaSession && navigator.mediaSession.playbackState === 'playing';
    }
    return { source, title, artist, position, duration, playing };
  }

  setInterval(() => {
    const d = read();
    if (!d) return;
    GM_xmlhttpRequest({
      method: 'POST',
      url: 'http://127.0.0.1:' + PORT + '/now',
      headers: { 'Content-Type': 'text/plain' },
      data: JSON.stringify(d),
      onerror: () => {}
    });
  }, 500);
})();
