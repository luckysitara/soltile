import React, { useRef, useEffect } from 'react';
import { StyleSheet, View, Platform } from 'react-native';
import { WebView } from 'react-native-webview';
import * as Haptics from 'expo-haptics';
import { AUDIO_DATA } from '../data/audioData';
import { SKINS } from '../data/skins';

export default function GameCanvas({ song = {}, diffKey = 'normal', skinId = 'neon', onGameOver, onScoreUpdate }) {
  const webViewRef = useRef(null);

  const handleNativeMessage = (msgData) => {
    try {
      const data = typeof msgData === 'string' ? JSON.parse(msgData) : msgData;
      
      if (data.type === 'HAPTIC' && Platform.OS !== 'web') {
        try {
          if (data.pattern === 'light') Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Light);
          else if (data.pattern === 'medium') Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Medium);
          else if (data.pattern === 'heavy') Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Heavy);
          else if (data.pattern === 'error') Haptics.notificationAsync(Haptics.NotificationFeedbackType.Error);
          else if (data.pattern === 'success') Haptics.notificationAsync(Haptics.NotificationFeedbackType.Success);
        } catch (err) {}
      } else if (data.type === 'GAME_OVER') {
        if (onGameOver) onGameOver(data.stats);
      } else if (data.type === 'SCORE_UPDATE') {
        if (onScoreUpdate) onScoreUpdate(data.score);
      }
    } catch (e) {}
  };

  const handleMessage = (event) => {
    if (event?.nativeEvent?.data) {
      handleNativeMessage(event.nativeEvent.data);
    }
  };

  useEffect(() => {
    if (Platform.OS === 'web') {
      const onWebMessage = (e) => {
        if (e.data) handleNativeMessage(e.data);
      };
      window.addEventListener('message', onWebMessage);
      return () => window.removeEventListener('message', onWebMessage);
    }
  }, []);

  const generateGameHtml = () => {
    const safeNotes = song?.notes || [293.66, 329.63, 369.99, 440.00];
    const songAudioSrc = (song?.id && AUDIO_DATA[song.id]) ? AUDIO_DATA[song.id] : '';
    const skinObj = SKINS.find(s => s.id === skinId) || SKINS[0];
    const accentColor = skinObj.accent || '#48dbfb';

    return `
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no, viewport-fit=cover">
<meta name="apple-mobile-web-app-capable" content="yes">
<meta name="apple-mobile-web-app-status-bar-style" content="black-translucent">
<meta name="theme-color" content="#05050a">
<title>Solana Tiles 3D — Piano Tap</title>
<style>
  * { margin:0; padding:0; box-sizing:border-box; touch-action:none; user-select:none; -webkit-user-select:none; -webkit-tap-highlight-color:transparent; -webkit-touch-callout:none; }
  html, body { height:100%; overflow:hidden; overscroll-behavior:none; background:#05050a; font-family:'Segoe UI', system-ui, -apple-system, sans-serif; position:fixed; inset:0; }
  body { display:flex; justify-content:center; align-items:center; }
  #stage { position:relative; width:100%; height:100%; display:flex; justify-content:center; align-items:center; }
  #gameCanvas { display:block; width:100%; height:100%; box-shadow:0 0 90px rgba(80,120,255,0.22); }

  .hud { position:absolute; top:0; left:0; width:100%; display:flex; justify-content:space-between; align-items:flex-start;
         padding:calc(16px + env(safe-area-inset-top)) calc(16px + env(safe-area-inset-right)) 0 calc(16px + env(safe-area-inset-left));
         z-index:6; pointer-events:none; opacity:0; transition:opacity .3s; }
  .hud.show { opacity:1; }
  .hud .score-block { color:#fff; }
  .hud .score-block .label { font-size:.62rem; letter-spacing:3px; color:rgba(255,255,255,.55); font-weight:700; }
  .hud .score-block .value { font-size:1.9rem; font-weight:800; text-shadow:0 2px 10px rgba(0,0,0,.4); line-height:1.05; }
  .hud .lives-row { display:flex; gap:4px; margin-top:4px; }
  .hud .lives-row .heart { font-size:1.05rem; line-height:1; text-shadow:0 2px 6px rgba(0,0,0,.4); transition:transform .2s, opacity .2s; color:#ff4757; }
  .hud .lives-row .heart.lost { opacity:.28; transform:scale(.85); color:#777; }
  .hud .best-block { text-align:right; color:rgba(255,255,255,.7); font-size:.72rem; font-weight:600; }
  .hud .best-block span { color:#ffd166; font-weight:800; }

  #comboWrap { position:absolute; top:24%; left:50%; transform:translate(-50%,-50%); text-align:center; pointer-events:none; z-index:6; }
  #comboNum { font-size:3.2rem; font-weight:900; color:#fff; text-shadow:0 0 25px rgba(255,255,255,.6); opacity:0; transform:scale(.7); transition:opacity .12s, transform .12s; }
  #comboNum.show { opacity:1; transform:scale(1); }
  #comboLabel { font-size:.82rem; letter-spacing:4px; font-weight:700; color:#ffd166; opacity:0; transition:opacity .12s; }
  #comboLabel.show { opacity:1; }

  .overlay { position:absolute; inset:0; display:flex; flex-direction:column; justify-content:center; align-items:center;
             background:radial-gradient(circle at 50% 30%, rgba(40,20,70,.94), rgba(5,5,10,.97)); z-index:10; transition:opacity .4s ease;
             padding:calc(20px + env(safe-area-inset-top)) 20px calc(20px + env(safe-area-inset-bottom)); }
  .overlay.hidden { opacity:0 !important; display:none !important; pointer-events:none !important; }
  .overlay h1 { font-size:clamp(2rem,9vw,3.2rem); font-weight:900; letter-spacing:1px;
      background:linear-gradient(120deg,#8ec5fc,#e0c3fc,#ff9ff3,#8ec5fc); -webkit-background-clip:text; -webkit-text-fill-color:transparent;
      background-clip:text; background-size:300% 300%; animation:shimmer 4s ease-in-out infinite; margin-bottom:8px; text-align:center; }
  @keyframes shimmer { 0%,100%{background-position:0% 50%;} 50%{background-position:100% 50%;} }
  .overlay .sub { color:rgba(255,255,255,.5); font-size:.82rem; letter-spacing:2px; text-transform:uppercase; margin-bottom:24px; }
  .overlay p.desc { color:rgba(255,255,255,.55); font-size:.92rem; margin-bottom:30px; text-align:center; max-width:340px; line-height:1.5; }
  .btn { padding:16px 46px; font-size:1.05rem; font-weight:800; border:none; border-radius:50px; cursor:pointer;
         background:linear-gradient(135deg,#4facfe,#7367f0); color:#fff; box-shadow:0 6px 26px rgba(115,103,240,.45);
         transition:transform .15s, box-shadow .15s; text-transform:uppercase; letter-spacing:2px; touch-action:manipulation;
         pointer-events:auto !important; position:relative; z-index:20; }
  .btn:active { transform:translateY(2px) scale(.98); box-shadow:0 3px 14px rgba(115,103,240,.4); }
  .stat-row { display:flex; gap:40px; margin-bottom:28px; }
  .stat-row .item { text-align:center; }
  .stat-row .item .n { font-size:1.7rem; font-weight:900; }
  .stat-row .item .l { font-size:.6rem; letter-spacing:2px; color:rgba(255,255,255,.45); text-transform:uppercase; margin-top:2px; }

  #countdownWrap { position:absolute; inset:0; display:flex; justify-content:center; align-items:center; z-index:9; pointer-events:none; }
  #countdownNum { font-size:8rem; font-weight:900; color:transparent; -webkit-text-stroke:5px ${accentColor};
      text-shadow:0 0 40px ${accentColor}, 0 10px 0 rgba(0,0,0,.25); opacity:0; transform:scale(.6); }
  #countdownNum.pop { animation:pop .6s cubic-bezier(.2,1.4,.4,1) forwards; }
  @keyframes pop { 0%{opacity:0; transform:scale(.5);} 30%{opacity:1; transform:scale(1.15);} 70%{opacity:1; transform:scale(1);} 100%{opacity:0; transform:scale(1.3);} }

  #flashOverlay { position:absolute; inset:0; background:#ff4757; opacity:0; pointer-events:none; z-index:8; }
</style>
</head>
<body>
<div id="stage">
  <canvas id="gameCanvas"></canvas>

  <div class="hud" id="hud">
    <div class="score-block">
      <div class="label">SCORE</div>
      <div class="value" id="scoreVal">0</div>
      <div class="lives-row" id="livesRow"></div>
    </div>
    <div class="best-block">
      BEST<br><span id="bestVal">0</span>
    </div>
  </div>

  <div id="comboWrap">
    <div id="comboNum">0</div>
    <div id="comboLabel">COMBO</div>
  </div>

  <div id="countdownWrap"><div id="countdownNum">3</div></div>
  <div id="flashOverlay"></div>

  <div class="overlay" id="startScreen">
    <h1>Solana Tiles</h1>
    <div class="sub">Sunflower Piano Tap</div>
    <p class="desc">Tap the <b style="color:#fff">neon tiles</b> as they reach the line. You've got 3 lives — miss a tile, tap empty space, or let go of a hold note too soon, and you'll lose one.</p>
    <button class="btn" id="startBtn">Play</button>
  </div>

  <div class="overlay hidden" id="gameOverScreen">
    <h1 style="color:#ff6b6b; -webkit-text-fill-color:#ff6b6b; background:none;">Game Over</h1>
    <div class="sub">Nice run</div>
    <div class="stat-row">
      <div class="item"><div class="n" id="finalScore" style="color:#feca57">0</div><div class="l">Score</div></div>
      <div class="item"><div class="n" id="finalCombo" style="color:#48dbfb">0</div><div class="l">Max Combo</div></div>
    </div>
    <button class="btn" id="restartBtn">Play Again</button>
  </div>

  <audio id="bgAudio" loop preload="auto"></audio>
</div>

<script>
(function(){
  "use strict";

  function sendNative(msg) {
    if (window.ReactNativeWebView && window.ReactNativeWebView.postMessage) {
      window.ReactNativeWebView.postMessage(JSON.stringify(msg));
    } else if (window.parent && window.parent.postMessage) {
      window.parent.postMessage(JSON.stringify(msg), '*');
    }
  }

  const songNotes = ${JSON.stringify(safeNotes)};
  const audioSrc = "${songAudioSrc}";
  const diffKey = "${diffKey}";
  const accentColor = "${accentColor}";

  const DIFFICULTIES = {
    easy: { baseSpeed:2.6, tapTol:100, maxLives:5, scoreMult:0.85, speedRamp:3200, holdFreq:0.14, twinFreq:0.04 },
    normal: { baseSpeed:3.4, tapTol:85, maxLives:4, scoreMult:1.0, speedRamp:2400, holdFreq:0.20, twinFreq:0.10 },
    hard: { baseSpeed:4.8, tapTol:68, maxLives:3, scoreMult:1.4, speedRamp:1600, holdFreq:0.28, twinFreq:0.20 }
  };
  const config = DIFFICULTIES[diffKey] || DIFFICULTIES.normal;

  // Safe base64 to Blob conversion
  function base64ToBlob(base64Data, type) {
    try {
      const sliceSize = 1024;
      const byteCharacters = atob(base64Data);
      const bytesLength = byteCharacters.length;
      const slicesCount = Math.ceil(bytesLength / sliceSize);
      const byteArrays = new Array(slicesCount);
      for (let sliceIndex = 0; sliceIndex < slicesCount; sliceIndex++) {
        const begin = sliceIndex * sliceSize;
        const end = Math.min(begin + sliceSize, bytesLength);
        const bytes = new Array(end - begin);
        for (let offset = begin, i = 0; offset < end; offset++, i++) {
          bytes[i] = byteCharacters.charCodeAt(offset);
        }
        byteArrays[sliceIndex] = new Uint8Array(bytes);
      }
      return new Blob(byteArrays, { type: type });
    } catch(e) {
      return null;
    }
  }

  // ==================== AUDIO ENGINE ====================
  class AudioEngine {
    constructor(){
      this.ctx = null;
      this.ready = false;
      this.bgElement = document.getElementById('bgAudio');
      this.bgPlaying = false;
      this.bgFailed = false;
      this.noteIndex = 0;

      // Synth backing track loop (Sunflower 90 BPM in D Major)
      this.step = 0;
      this.stepTimer = null;
      this.stepDur = (60 / 90) / 4; // 16th note step = 0.1667s

      this.setupBlobAudio();
    }
    setupBlobAudio(){
      if (this.bgElement && audioSrc) {
        try {
          if (audioSrc.startsWith('data:audio/')) {
            const parts = audioSrc.split(',');
            const mime = parts[0].split(':')[1].split(';')[0];
            const blob = base64ToBlob(parts[1], mime);
            if (blob) {
              const blobUrl = URL.createObjectURL(blob);
              this.bgElement.src = blobUrl;
            } else {
              this.bgElement.src = audioSrc;
            }
          } else {
            this.bgElement.src = audioSrc;
          }
        } catch(e) {
          this.bgElement.src = audioSrc;
        }
      }
      if (this.bgElement) {
        this.bgElement.onerror = () => {
          this.bgFailed = true;
          if (this.bgPlaying) this.startSynthBackingTrack();
        };
      }
    }
    init(){
      if (this.ready) return;
      const AudioCtxClass = window.AudioContext || window.webkitAudioContext;
      if (AudioCtxClass) {
        this.ctx = new AudioCtxClass();
        this.ready = true;
      }
      if (!this.bgElement) {
        this.bgElement = document.getElementById('bgAudio');
        this.setupBlobAudio();
      }
    }
    resume(){
      if (this.ready && this.ctx && this.ctx.state === 'suspended') {
        this.ctx.resume();
      }
      if (this.bgElement && this.bgPlaying && this.bgElement.paused && !this.bgFailed) {
        const p = this.bgElement.play();
        if (p !== undefined) {
          p.catch(() => { this.startSynthBackingTrack(); });
        }
      }
    }
    startBgAudio(){
      this.init();
      this.resume();
      this.bgPlaying = true;

      let playedAudioTag = false;
      if (this.bgElement && this.bgElement.src && !this.bgFailed) {
        this.bgElement.volume = 0.6;
        const p = this.bgElement.play();
        if (p !== undefined) {
          p.then(() => {
            playedAudioTag = true;
          }).catch((err) => {
            this.startSynthBackingTrack();
          });
        }
      }
      this.startSynthBackingTrack();
    }
    stopBgAudio(){
      this.bgPlaying = false;
      if (this.bgElement) {
        try {
          this.bgElement.pause();
          this.bgElement.currentTime = 0;
        } catch(e){}
      }
      if (this.stepTimer) {
        clearInterval(this.stepTimer);
        this.stepTimer = null;
      }
    }
    startSynthBackingTrack(){
      if (this.stepTimer || !this.bgPlaying) return;
      this.init();
      this.step = 0;

      const playStep = () => {
        if (!this.bgPlaying || !this.ctx) return;
        const t = this.ctx.currentTime;
        const barStep = this.step % 64;
        const chordIndex = Math.floor(barStep / 16);

        const chords = [
          { notes: [293.66, 369.99, 440.00], bass: 73.42 },
          { notes: [392.00, 493.88, 587.33], bass: 98.00 },
          { notes: [329.63, 392.00, 493.88], bass: 82.41 },
          { notes: [440.00, 554.37, 659.25], bass: 110.00 }
        ];
        const chord = chords[chordIndex];

        if (barStep % 4 === 0) {
          chord.notes.forEach(f => {
            const osc = this.ctx.createOscillator();
            const g = this.ctx.createGain();
            osc.type = 'triangle';
            osc.frequency.value = f;
            g.gain.setValueAtTime(0.001, t);
            g.gain.exponentialRampToValueAtTime(0.06, t + 0.01);
            g.gain.exponentialRampToValueAtTime(0.001, t + 0.35);
            osc.connect(g); g.connect(this.ctx.destination);
            osc.start(t); osc.stop(t + 0.4);
          });
        }

        if (barStep % 8 === 0) {
          const bassOsc = this.ctx.createOscillator();
          const bassGain = this.ctx.createGain();
          bassOsc.type = 'sine';
          bassOsc.frequency.value = chord.bass;
          bassGain.gain.setValueAtTime(0.001, t);
          bassGain.exponentialRampToValueAtTime(0.15, t + 0.02);
          bassGain.exponentialRampToValueAtTime(0.001, t + 0.5);
          bassOsc.connect(bassGain); bassGain.connect(this.ctx.destination);
          bassOsc.start(t); bassOsc.stop(t + 0.55);
        }

        if (barStep % 16 === 0 || barStep % 16 === 8) {
          const kOsc = this.ctx.createOscillator();
          const kGain = this.ctx.createGain();
          kOsc.frequency.setValueAtTime(140, t);
          kOsc.frequency.exponentialRampToValueAtTime(35, t + 0.08);
          kGain.gain.setValueAtTime(0.2, t);
          kGain.gain.exponentialRampToValueAtTime(0.001, t + 0.12);
          kOsc.connect(kGain); kGain.connect(this.ctx.destination);
          kOsc.start(t); kOsc.stop(t + 0.14);
        }
        if (barStep % 16 === 4 || barStep % 16 === 12) {
          const sOsc = this.ctx.createOscillator();
          const sGain = this.ctx.createGain();
          sOsc.type = 'triangle';
          sOsc.frequency.setValueAtTime(220, t);
          sGain.gain.setValueAtTime(0.12, t);
          sGain.gain.exponentialRampToValueAtTime(0.001, t + 0.15);
          sOsc.connect(sGain); sGain.connect(this.ctx.destination);
          sOsc.start(t); sOsc.stop(t + 0.16);
        }

        this.step++;
      };

      playStep();
      this.stepTimer = setInterval(playStep, this.stepDur * 1000);
    }
    playPianoNote(freq, dur){
      this.init();
      this.resume();
      if (!this.ctx) return;

      freq = freq || songNotes[this.noteIndex % songNotes.length];
      dur = dur || 0.5;
      this.noteIndex++;

      const t = this.ctx.currentTime;
      const osc1 = this.ctx.createOscillator();
      const g1 = this.ctx.createGain();
      osc1.type = 'sine';
      osc1.frequency.value = freq;
      g1.gain.setValueAtTime(0.001, t);
      g1.gain.exponentialRampToValueAtTime(0.4, t + 0.008);
      g1.gain.exponentialRampToValueAtTime(0.001, t + dur);

      const osc2 = this.ctx.createOscillator();
      const g2 = this.ctx.createGain();
      osc2.type = 'triangle';
      osc2.frequency.value = freq * 2;
      g2.gain.setValueAtTime(0.001, t);
      g2.gain.exponentialRampToValueAtTime(0.15, t + 0.008);
      g2.gain.exponentialRampToValueAtTime(0.001, t + dur * 0.7);

      osc1.connect(g1); g1.connect(this.ctx.destination);
      osc2.connect(g2); g2.connect(this.ctx.destination);

      osc1.start(t); osc1.stop(t + dur + 0.05);
      osc2.start(t); osc2.stop(t + dur + 0.05);
    }
    playHoldNote(freq){
      this.playPianoNote(freq, 0.8);
    }
    playMiss(){
      this.stopBgAudio();
      this.init();
      if (!this.ctx) return;
      const t = this.ctx.currentTime;
      const osc = this.ctx.createOscillator();
      const g = this.ctx.createGain();
      osc.type = 'sawtooth';
      osc.frequency.value = 130;
      g.gain.setValueAtTime(0.25, t);
      g.gain.exponentialRampToValueAtTime(0.001, t + 0.28);
      osc.connect(g); g.connect(this.ctx.destination);
      osc.start(t); osc.stop(t + 0.3);
    }
    playHealth(){
      this.init();
      if (!this.ctx) return;
      const t = this.ctx.currentTime;
      [523.25, 659.25, 783.99, 1046.50].forEach((f, i) => {
        const osc = this.ctx.createOscillator();
        const g = this.ctx.createGain();
        osc.type = 'sine';
        osc.frequency.value = f;
        g.gain.setValueAtTime(0.001, t + i*0.05);
        g.gain.exponentialRampToValueAtTime(0.3, t + i*0.05 + 0.01);
        g.gain.exponentialRampToValueAtTime(0.001, t + i*0.05 + 0.22);
        osc.connect(g); g.connect(this.ctx.destination);
        osc.start(t + i*0.05); osc.stop(t + i*0.05 + 0.25);
      });
    }
    playGameOver(){
      this.init();
      if (!this.ctx) return;
      [392, 349.23, 311.13, 261.63].forEach((f, i) => {
        setTimeout(() => {
          if (!this.ctx) return;
          const t = this.ctx.currentTime;
          const osc = this.ctx.createOscillator();
          const g = this.ctx.createGain();
          osc.type = 'sawtooth';
          osc.frequency.value = f;
          g.gain.setValueAtTime(0.2, t);
          g.gain.exponentialRampToValueAtTime(0.001, t + 0.35);
          osc.connect(g); g.connect(this.ctx.destination);
          osc.start(t); osc.stop(t + 0.4);
        }, i * 130);
      });
    }
  }

  // ==================== VISUAL FX ====================
  class Particle {
    constructor(x, y, color){
      this.x = x; this.y = y;
      this.vx = (Math.random() - 0.5) * 7;
      this.vy = -Math.random() * 6 - 1;
      this.life = 1; this.decay = 0.025 + Math.random() * 0.03;
      this.size = 2 + Math.random() * 4;
      this.color = color;
    }
    update(){ this.x += this.vx; this.y += this.vy; this.vy += 0.25; this.life -= this.decay; this.size *= 0.96; }
    draw(ctx){
      ctx.globalAlpha = Math.max(0, this.life);
      ctx.fillStyle = this.color;
      ctx.beginPath(); ctx.arc(this.x, this.y, Math.max(0, this.size), 0, Math.PI * 2); ctx.fill();
      ctx.globalAlpha = 1;
    }
  }
  class Ripple {
    constructor(x, y, color){ this.x = x; this.y = y; this.r = 6; this.life = 1; this.color = color || 'rgba(255,255,255,0.9)'; }
    update(){ this.r += 4.5; this.life -= 0.045; }
    draw(ctx){
      ctx.globalAlpha = Math.max(0, this.life) * 0.6;
      ctx.strokeStyle = this.color;
      ctx.lineWidth = 3;
      ctx.beginPath(); ctx.arc(this.x, this.y, this.r, 0, Math.PI * 2); ctx.stroke();
      ctx.globalAlpha = 1;
    }
  }
  class FloatText {
    constructor(x, y, text, color, size){
      this.x = x; this.y = y; this.text = text; this.color = color; this.size = size || 22;
      this.life = 1; this.vy = -1.6;
    }
    update(){ this.y += this.vy; this.vy *= 0.98; this.life -= 0.02; }
    draw(ctx){
      ctx.globalAlpha = Math.max(0, this.life);
      ctx.fillStyle = this.color;
      ctx.font = \`900 \${this.size}px Segoe UI, sans-serif\`;
      ctx.textAlign = 'center';
      ctx.fillText(this.text, this.x, this.y);
      ctx.globalAlpha = 1;
    }
  }
  class Bokeh {
    constructor(w, h){ this.reset(w, h, true); }
    reset(w, h, initial){
      this.x = Math.random() * w;
      this.y = initial ? Math.random() * h : h + 40;
      this.r = 14 + Math.random() * 46;
      this.speed = 0.15 + Math.random() * 0.4;
      this.alpha = 0.03 + Math.random() * 0.05;
    }
    update(w, h){
      this.y -= this.speed;
      if (this.y < -this.r - 40) this.reset(w, h, false);
    }
    draw(ctx){
      ctx.globalAlpha = this.alpha;
      ctx.fillStyle = '#ffffff';
      ctx.beginPath(); ctx.arc(this.x, this.y, this.r, 0, Math.PI * 2); ctx.fill();
      ctx.globalAlpha = 1;
    }
  }

  // ==================== 3D PERSPECTIVE TILE ====================
  class Tile {
    constructor(lane, speed, isHold, isHeart, noteFreq){
      this.lane = lane;
      this.isHold = isHold;
      this.isHeart = isHeart;
      this.height = isHold ? 280 : 150;
      this.y = -this.height;
      this.speed = speed;
      this.hit = false;
      this.failed = false;
      this.holding = false;
      this.holdDone = false;
      this.glow = 0;
      this.markedRemove = false;
      this.noteFreq = noteFreq;
    }
    get bottom(){ return this.y + this.height; }
    update(){
      this.y += this.speed;
      if (this.glow > 0) this.glow -= 0.04;
    }
    draw(ctx, laneBounds){
      const pad = 3;
      const top = laneBounds(this.y);
      const bot = laneBounds(this.bottom);
      const tl = {x: top.left + pad, y: this.y};
      const tr = {x: top.left + top.width - pad, y: this.y};
      const br = {x: bot.left + bot.width - pad, y: this.bottom};
      const bl = {x: bot.left + pad, y: this.bottom};

      const depth = 6; // 3D extrusion offset

      ctx.save();

      // Right side extrusion face
      ctx.beginPath();
      ctx.moveTo(tr.x, tr.y);
      ctx.lineTo(br.x, br.y);
      ctx.lineTo(br.x + depth, br.y + depth);
      ctx.lineTo(tr.x + depth, tr.y + depth);
      ctx.closePath();
      ctx.fillStyle = this.failed ? 'rgba(60,10,10,0.85)' : 'rgba(0,0,0,0.55)';
      ctx.fill();

      // Bottom extrusion face
      ctx.beginPath();
      ctx.moveTo(bl.x, bl.y);
      ctx.lineTo(br.x, br.y);
      ctx.lineTo(br.x + depth, br.y + depth);
      ctx.lineTo(bl.x + depth, bl.y + depth);
      ctx.closePath();
      ctx.fillStyle = this.failed ? 'rgba(50,8,8,0.8)' : 'rgba(0,0,0,0.45)';
      ctx.fill();

      // Front face
      if (this.holding || this.glow > 0.4){
        ctx.shadowColor = accentColor;
        ctx.shadowBlur = 22;
      } else {
        ctx.shadowColor = 'rgba(0,0,0,0.4)';
        ctx.shadowBlur = 8;
      }
      ctx.beginPath();
      ctx.moveTo(tl.x, tl.y); ctx.lineTo(tr.x, tr.y); ctx.lineTo(br.x, br.y); ctx.lineTo(bl.x, bl.y);
      ctx.closePath();

      const grad = ctx.createLinearGradient(0, this.y, 0, this.bottom);
      if (this.failed){
        grad.addColorStop(0, '#6a2f2f');
        grad.addColorStop(1, '#220c0c');
      } else if (this.isHeart) {
        grad.addColorStop(0, '#ff4757');
        grad.addColorStop(1, '#991b1b');
      } else {
        grad.addColorStop(0, '#2c2c34');
        grad.addColorStop(0.55, '#17171b');
        grad.addColorStop(1, '#0a0a0d');
      }
      ctx.fillStyle = grad;
      ctx.fill();
      ctx.shadowBlur = 0;

      // Glossy top highlight sliver
      ctx.save();
      ctx.clip();
      const shineH = Math.max(10, this.height * 0.32);
      const shine = ctx.createLinearGradient(0, this.y, 0, this.y + shineH);
      shine.addColorStop(0, 'rgba(255,255,255,0.16)');
      shine.addColorStop(1, 'rgba(255,255,255,0)');
      ctx.fillStyle = shine;
      ctx.fillRect(tl.x - 2, this.y, (tr.x - tl.x) + 4, shineH);
      ctx.restore();

      // Edge outline
      ctx.lineWidth = 1.4;
      ctx.strokeStyle = 'rgba(255,255,255,0.08)';
      ctx.stroke();

      // Active glow border
      if (this.holding || this.glow > 0){
        ctx.strokeStyle = accentColor;
        ctx.globalAlpha = Math.max(this.holding ? 0.95 : this.glow, 0);
        ctx.lineWidth = 3;
        ctx.stroke();
        ctx.globalAlpha = 1;
      }

      // Heart icon
      if (this.isHeart && !this.failed) {
        const cx = (tl.x + tr.x + bl.x + br.x) / 4;
        const cy = this.y + this.height / 2;
        ctx.font = '22px sans-serif';
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        ctx.fillText('💖', cx, cy);
      }

      // Hold-note decoration
      if (this.isHold && !this.failed){
        const cxTop = (tl.x + tr.x)/2;
        const cxBot = (bl.x + br.x)/2;
        const circleFrac = 0.62;
        const cx = cxTop + (cxBot - cxTop) * circleFrac;
        const circleY = this.y + this.height * circleFrac;
        const topY = this.y + 14;

        ctx.strokeStyle = this.holding ? accentColor : 'rgba(255,255,255,0.28)';
        ctx.lineWidth = 3;
        ctx.setLineDash([6,7]);
        ctx.beginPath(); ctx.moveTo(cxTop, topY); ctx.lineTo(cx, circleY); ctx.stroke();
        ctx.setLineDash([]);

        ctx.beginPath();
        ctx.arc(cx, circleY, 12, 0, Math.PI*2);
        ctx.fillStyle = this.holding ? accentColor : 'rgba(255,255,255,0.12)';
        ctx.fill();
        ctx.lineWidth = 2.5;
        ctx.strokeStyle = this.holding ? '#eafcff' : 'rgba(255,255,255,0.4)';
        ctx.stroke();
        if (this.holding){
          ctx.shadowColor = accentColor;
          ctx.shadowBlur = 16;
          ctx.beginPath(); ctx.arc(cx, circleY, 12, 0, Math.PI*2); ctx.stroke();
          ctx.shadowBlur = 0;
        }
      }
      ctx.restore();
    }
  }

  // ==================== GAME ENGINE ====================
  class Game {
    constructor(){
      this.canvas = document.getElementById('gameCanvas');
      this.ctx = this.canvas.getContext('2d');
      this.audio = new AudioEngine();

      this.lanes = 4;
      this.w = 0; this.h = 0;
      this.dpr = Math.max(1, Math.min(3, window.devicePixelRatio || 1));
      this.laneWidth = 0;
      this.hitLineY = 0;
      this.tapTolerance = config.tapTol;

      this.topWidthRatio = 0.62; // 3D Perspective corridor ratio

      this.tiles = [];
      this.particles = [];
      this.ripples = [];
      this.floats = [];
      this.bokeh = [];

      this.activeHolds = new Map();

      this.state = 'menu'; // menu, countdown, playing, paused, gameover
      this.score = 0;
      this.combo = 0;
      this.maxCombo = 0;
      this.best = 0;

      this.perfectCount = 0;
      this.excellentCount = 0;
      this.goodCount = 0;
      this.missCount = 0;
      this.totalTaps = 0;

      this.speed = config.baseSpeed;
      this.distSinceSpawn = 0;
      this.requiredGap = 320;
      this.lastLane = -1;

      this.maxLives = config.maxLives;
      this.lives = this.maxLives;

      this.shake = 0;
      this.flashAlpha = 0;

      this.resize();
      window.addEventListener('resize', () => this.resize());
      window.addEventListener('orientationchange', () => setTimeout(() => this.resize(), 250));

      for (let i = 0; i < 18; i++) this.bokeh.push(new Bokeh(this.w, this.h));

      this.setupInput();
      this.setupUI();

      this.loop = this.loop.bind(this);
      requestAnimationFrame(this.loop);
    }

    resize(){
      const cssW = Math.min(window.innerWidth || 360, 520);
      const cssH = window.innerHeight || 640;
      this.w = cssW; this.h = cssH;
      this.dpr = Math.max(1, Math.min(3, window.devicePixelRatio || 1));

      this.canvas.style.width = cssW + 'px';
      this.canvas.style.height = cssH + 'px';
      this.canvas.width = Math.round(cssW * this.dpr);
      this.canvas.height = Math.round(cssH * this.dpr);
      this.ctx.setTransform(this.dpr, 0, 0, this.dpr, 0, 0);

      this.laneWidth = this.w / this.lanes;
      this.hitLineY = this.h - Math.max(120, this.h * 0.16);
    }

    laneBoundsAt(y){
      const t = Math.max(0, Math.min(1, y / this.h));
      const ratio = this.topWidthRatio + (1 - this.topWidthRatio) * t;
      const totalWidth = this.w * ratio;
      const xOffset = (this.w - totalWidth) / 2;
      const laneW = totalWidth / this.lanes;
      return (lane) => ({ left: xOffset + lane * laneW, width: laneW });
    }
    laneBoundsFor(lane){
      return (y) => this.laneBoundsAt(y)(lane);
    }

    setupUI(){
      const startBtn = document.getElementById('startBtn');
      const restartBtn = document.getElementById('restartBtn');
      const startScreen = document.getElementById('startScreen');

      let triggered = false;
      const triggerStart = (e) => {
        if (e) {
          try { e.preventDefault(); e.stopPropagation(); } catch(err){}
        }
        if (triggered) return;
        triggered = true;
        setTimeout(() => { triggered = false; }, 400);

        this.beginCountdown();
      };

      [startBtn, restartBtn, startScreen].forEach(el => {
        if (el) {
          el.addEventListener('pointerdown', triggerStart);
          el.addEventListener('touchstart', triggerStart);
          el.addEventListener('click', triggerStart);
        }
      });
    }

    beginCountdown(){
      if (this.state === 'countdown' || this.state === 'playing') return;
      this.state = 'countdown';

      const startScreen = document.getElementById('startScreen');
      const gameOverScreen = document.getElementById('gameOverScreen');
      if (startScreen) {
        startScreen.classList.add('hidden');
        startScreen.style.display = 'none';
      }
      if (gameOverScreen) {
        gameOverScreen.classList.add('hidden');
        gameOverScreen.style.display = 'none';
      }

      try {
        this.audio.init();
      } catch (err) {}
      
      this.resetRun();
      this.countdownStep(3);
    }

    countdownStep(n){
      const el = document.getElementById('countdownNum');
      if (!el) return;

      if (n <= 0){
        el.textContent = 'GO!';
        el.classList.remove('pop');
        void el.offsetWidth;
        el.classList.add('pop');

        // Sunflower music starts drop right on GO!
        try {
          this.audio.startBgAudio();
        } catch(err) {}

        setTimeout(() => {
          el.classList.remove('pop');
          el.style.opacity = '0';
          this.state = 'playing';
          const hud = document.getElementById('hud');
          if (hud) hud.classList.add('show');
        }, 400);
        return;
      }

      el.textContent = n;
      el.classList.remove('pop');
      void el.offsetWidth;
      el.classList.add('pop');

      try {
        this.audio.playPianoNote(440 + (3 - n) * 80, 0.18);
      } catch(e){}

      setTimeout(() => this.countdownStep(n - 1), 650);
    }

    resetRun(){
      this.score = 0; this.combo = 0; this.maxCombo = 0;
      this.lives = this.maxLives;
      this.perfectCount = 0; this.excellentCount = 0; this.goodCount = 0; this.missCount = 0; this.totalTaps = 0;
      this.tiles = []; this.particles = []; this.ripples = []; this.floats = [];
      this.activeHolds.clear();
      this.speed = config.baseSpeed;
      this.distSinceSpawn = 0;
      this.requiredGap = 320;
      this.lastLane = -1;
      this.shake = 0; this.flashAlpha = 0;

      // Initial tiles start from the top of the track
      this.spawnTile(-150);
      this.spawnTile(-480);
      this.spawnTile(-810);

      this.updateHUD();
    }

    setupInput(){
      const getLane = (clientX) => {
        const rect = this.canvas.getBoundingClientRect();
        const scaleX = this.w / rect.width;
        const x = (clientX - rect.left) * scaleX;
        const lane = Math.floor(x / this.laneWidth);
        return Math.max(0, Math.min(this.lanes - 1, lane));
      };

      this.canvas.addEventListener('pointerdown', (e) => {
        if (this.state !== 'playing') return;
        e.preventDefault();
        try { this.canvas.setPointerCapture(e.pointerId); } catch(err){}
        this.handleDown(getLane(e.clientX), e.pointerId);
      });
      this.canvas.addEventListener('pointerup', (e) => { e.preventDefault(); this.handleUp(e.pointerId); });
      this.canvas.addEventListener('pointercancel', (e) => { this.handleUp(e.pointerId); });

      window.addEventListener('keydown', (e) => {
        if (this.state !== 'playing') return;
        const map = {d:0, f:1, j:2, k:3};
        const key = e.key.toLowerCase();
        if (map.hasOwnProperty(key) && !e.repeat) this.handleDown(map[key], 'key'+key);
      });
      window.addEventListener('keyup', (e) => {
        if (this.state !== 'playing') return;
        const map = {d:0, f:1, j:2, k:3};
        const key = e.key.toLowerCase();
        if (map.hasOwnProperty(key)) this.handleUp('key'+key);
      });
    }

    handleDown(lane, pointerId){
      if (this.state !== 'playing') return;
      this.audio.resume();

      const found = this.findTappable(lane);
      const cx = lane * this.laneWidth + this.laneWidth / 2;

      this.totalTaps++;

      if (!found){
        if (diffKey === 'easy') {
          this.combo = 0;
          this.floats.push(new FloatText(cx, this.hitLineY - 24, 'MISS', '#ff6b6b', 20));
          this.updateHUD();
          return;
        }
        this.fail(cx, this.hitLineY, 'MISSED');
        return;
      }

      const tile = found.tile;
      const judgement = this.judgeFor(found.dist);

      if (tile.isHold){
        tile.holding = true;
        this.activeHolds.set(pointerId, tile);
        this.registerHit(tile, cx, judgement, true);
      } else {
        tile.hit = true;
        tile.glow = 1;
        this.registerHit(tile, cx, judgement, false);
      }
    }

    handleUp(pointerId){
      if (!this.activeHolds.has(pointerId)) return;
      const tile = this.activeHolds.get(pointerId);
      this.activeHolds.delete(pointerId);
      if (!tile || tile.hit || tile.failed) return;

      const cx = tile.lane * this.laneWidth + this.laneWidth / 2;
      if (tile.holdDone){
        tile.hit = true;
        tile.holding = false;
        tile.glow = 1;
        this.floats.push(new FloatText(cx, this.hitLineY - 24, 'EXCELLENT', '#1dd1a1', 22));
        this.updateHUD();
      } else {
        tile.holding = false;
        tile.failed = true;
        this.fail(cx, this.hitLineY, 'MISSED');
      }
    }

    findTappable(lane){
      let best = null, bestDist = Infinity;
      for (const t of this.tiles){
        if (t.lane !== lane || t.hit || t.failed) continue;
        const dist = Math.abs(t.y - this.hitLineY);
        if (t.y <= this.hitLineY + this.tapTolerance && t.bottom >= this.hitLineY - this.tapTolerance){
          if (dist < bestDist){ bestDist = dist; best = t; }
        }
      }
      return best ? {tile: best, dist: bestDist} : null;
    }

    judgeFor(dist){
      if (dist < 26) return { label:'PERFECT', color:'#feca57', size:26, base:150, type:'perfect' };
      if (dist < 52) return { label:'EXCELLENT', color:'#1dd1a1', size:22, base:110, type:'excellent' };
      return { label:'GOOD', color:'#54a0ff', size:19, base:75, type:'good' };
    }

    registerHit(tile, cx, judgement, isHoldStart){
      this.combo++;
      if (this.combo > this.maxCombo) this.maxCombo = this.combo;

      if (judgement.type === 'perfect') this.perfectCount++;
      else if (judgement.type === 'excellent') this.excellentCount++;
      else this.goodCount++;

      const mult = (1 + Math.floor(this.combo / 10) * 0.4) * config.scoreMult;
      const base = isHoldStart ? Math.round(judgement.base * 0.5) : judgement.base;
      this.score += Math.floor(base * mult);

      sendNative({ type: 'SCORE_UPDATE', score: this.score });
      sendNative({ type: 'HAPTIC', pattern: 'light' });

      if (tile.isHeart && this.lives < this.maxLives){
        this.lives++;
        this.audio.playHealth();
        sendNative({ type: 'HAPTIC', pattern: 'success' });
      } else if (isHoldStart){
        this.audio.playHoldNote(tile.noteFreq);
      } else {
        this.audio.playPianoNote(tile.noteFreq);
      }

      this.ripples.push(new Ripple(cx, this.hitLineY, accentColor));
      for (let i = 0; i < 10; i++) this.particles.push(new Particle(cx, this.hitLineY, accentColor));

      if (!isHoldStart){
        this.floats.push(new FloatText(cx, this.hitLineY - 24, judgement.label, judgement.color, judgement.size));
      }
      if (this.combo > 0 && this.combo % 10 === 0) this.popCombo();
      this.updateHUD();
    }

    fail(cx, y, label){
      this.combo = 0;
      this.missCount++;
      this.lives = Math.max(0, this.lives - 1);
      this.audio.playMiss();
      sendNative({ type: 'HAPTIC', pattern: 'error' });

      this.floats.push(new FloatText(cx, y - 24, label, '#ff6b6b', 22));
      for (let i = 0; i < 14; i++) this.particles.push(new Particle(cx, y, '#ff6b6b'));
      this.updateHUD();

      if (this.lives <= 0){
        this.gameOver();
      } else {
        this.shake = Math.max(this.shake, 7);
        this.flashAlpha = Math.max(this.flashAlpha, 0.28);
        this.pauseAndQuickResume();
      }
    }

    pauseAndQuickResume(){
      if (this.state !== 'playing') return;
      this.state = 'countdown';

      // Clear failed tiles immediately so they don't trigger repeat misses during resume
      this.tiles = this.tiles.filter(t => !t.failed && t.y <= this.hitLineY);

      setTimeout(() => {
        if (this.state === 'countdown') {
          this.countdownStep(3);
        }
      }, 500);
    }

    popCombo(){
      const num = document.getElementById('comboNum');
      const label = document.getElementById('comboLabel');
      num.textContent = this.combo;
      num.classList.remove('show'); void num.offsetWidth; num.classList.add('show');
      label.classList.remove('show'); void label.offsetWidth; label.classList.add('show');
      clearTimeout(this._comboTimer);
      this._comboTimer = setTimeout(() => {
        num.classList.remove('show'); label.classList.remove('show');
      }, 550);
    }

    updateHUD(){
      document.getElementById('scoreVal').textContent = this.score.toLocaleString();
      const bestShown = Math.max(this.best, this.score);
      document.getElementById('bestVal').textContent = bestShown.toLocaleString();

      const row = document.getElementById('livesRow');
      let html = '';
      for (let i = 0; i < this.maxLives; i++){
        html += \`<span class="heart\${i < this.lives ? '' : ' lost'}">❤</span>\`;
      }
      row.innerHTML = html;
    }

    gameOver(){
      if (this.state === 'gameover') return;
      this.state = 'gameover';
      this.audio.playGameOver();
      this.shake = 14;
      this.flashAlpha = 0.55;

      const totalHits = this.perfectCount + this.excellentCount + this.goodCount;
      const accuracy = this.totalTaps > 0 ? (totalHits / this.totalTaps) * 100 : 0;
      const coinsEarned = Math.floor(this.score / 10 + this.maxCombo * 0.5);

      document.getElementById('finalScore').textContent = this.score.toLocaleString();
      document.getElementById('finalCombo').textContent = this.maxCombo;
      document.getElementById('hud').classList.remove('show');

      setTimeout(() => {
        document.getElementById('gameOverScreen').classList.remove('hidden');
      }, 260);

      sendNative({
        type: 'GAME_OVER',
        stats: {
          score: this.score,
          maxCombo: this.maxCombo,
          accuracy: accuracy,
          coinsEarned: coinsEarned,
          perfectCount: this.perfectCount,
          excellentCount: this.excellentCount,
          goodCount: this.goodCount,
          missCount: this.missCount
        }
      });
    }

    spawnTile(initialY){
      const isTwin = Math.random() < (config.twinFreq || 0.10); // Twin Chord Pair

      if (isTwin) {
        let lane1 = Math.floor(Math.random() * this.lanes);
        let lane2 = (lane1 + 1 + Math.floor(Math.random() * (this.lanes - 1))) % this.lanes;
        this.lastLane = lane2;

        const noteFreq1 = songNotes[this.tiles.length % songNotes.length];
        const noteFreq2 = songNotes[(this.tiles.length + 1) % songNotes.length];

        const t1 = new Tile(lane1, this.speed, false, false, noteFreq1);
        const t2 = new Tile(lane2, this.speed, false, false, noteFreq2);
        if (initialY !== undefined) {
          t1.y = initialY;
          t2.y = initialY;
        }
        this.tiles.push(t1, t2);

        const gapBuffer = Math.max(90, 240 - this.speed * 5);
        this.requiredGap = t1.height + gapBuffer;
        this.distSinceSpawn = 0;
        return;
      }

      let lane = Math.floor(Math.random() * this.lanes);
      if (lane === this.lastLane && Math.random() < 0.7){
        lane = (lane + 1 + Math.floor(Math.random() * (this.lanes - 1))) % this.lanes;
      }
      this.lastLane = lane;

      const canSpawnHeart = this.lives < this.maxLives;
      const isHeart = canSpawnHeart && Math.random() < 0.15;
      const isHold = !isHeart && (Math.random() < config.holdFreq);
      const noteFreq = songNotes[this.tiles.length % songNotes.length];

      const tile = new Tile(lane, this.speed, isHold, isHeart, noteFreq);
      if (initialY !== undefined) {
        tile.y = initialY;
      }
      this.tiles.push(tile);

      const gapBuffer = Math.max(90, 240 - this.speed * 5);
      this.requiredGap = tile.height + gapBuffer;
      this.distSinceSpawn = 0;
    }

    update(){
      for (const b of this.bokeh) b.update(this.w, this.h);

      if (this.state !== 'playing'){
        this.stepFx();
        if (this.shake > 0) this.shake *= 0.9;
        if (this.flashAlpha > 0) this.flashAlpha *= 0.9;
        return;
      }

      this.speed = Math.min(13.0, config.baseSpeed + this.score / config.speedRamp);

      this.distSinceSpawn += this.speed;
      if (this.distSinceSpawn >= this.requiredGap) this.spawnTile();

      for (let i = this.tiles.length - 1; i >= 0; i--){
        const tile = this.tiles[i];
        tile.speed = this.speed;
        tile.update();

        if (tile.isHold && tile.holding && !tile.holdDone && tile.bottom >= this.hitLineY){
          tile.holdDone = true;
        }

        if (!tile.hit && !tile.failed){
          if (tile.isHold){
            if (!tile.holding && tile.y > this.hitLineY + this.tapTolerance){
              tile.failed = true;
              const cx = tile.lane * this.laneWidth + this.laneWidth / 2;
              this.fail(cx, this.hitLineY, 'MISSED');
            }
          } else if (tile.y > this.hitLineY + this.tapTolerance){
            tile.failed = true;
            const cx = tile.lane * this.laneWidth + this.laneWidth / 2;
            this.fail(cx, this.hitLineY, 'MISSED');
          }
        }

        if (tile.y > this.h + 60) tile.markedRemove = true;
        if (tile.markedRemove) this.tiles.splice(i, 1);
      }

      this.stepFx();
    }

    stepFx(){
      for (let i = this.particles.length - 1; i >= 0; i--){ this.particles[i].update(); if (this.particles[i].life <= 0) this.particles.splice(i, 1); }
      for (let i = this.ripples.length - 1; i >= 0; i--){ this.ripples[i].update(); if (this.ripples[i].life <= 0) this.ripples.splice(i, 1); }
      for (let i = this.floats.length - 1; i >= 0; i--){ this.floats[i].update(); if (this.floats[i].life <= 0) this.floats.splice(i, 1); }
    }

    draw(){
      const ctx = this.ctx, w = this.w, h = this.h;
      ctx.save();
      if (this.shake > 0.3){
        ctx.translate((Math.random() - 0.5) * this.shake, (Math.random() - 0.5) * this.shake);
      }

      // Pastel/Cyber background gradient from MVP demo
      const bg = ctx.createLinearGradient(0, 0, w, h);
      bg.addColorStop(0, '#8ec5fc');
      bg.addColorStop(0.45, '#b39ce8');
      bg.addColorStop(1, '#fbc2eb');
      ctx.fillStyle = bg;
      ctx.fillRect(0, 0, w, h);

      for (const b of this.bokeh) b.draw(ctx);

      // 3D perspective corridor walls
      const topBounds = this.laneBoundsAt(0)(0);
      const botLeftBounds = this.laneBoundsAt(h)(0);

      ctx.fillStyle = 'rgba(10,6,26,0.45)';
      ctx.beginPath();
      ctx.moveTo(0,0); ctx.lineTo(topBounds.left, 0); ctx.lineTo(botLeftBounds.left, h); ctx.lineTo(0, h); ctx.closePath(); ctx.fill();

      const topRightX = w - topBounds.left;
      const botRightX = w - botLeftBounds.left;
      ctx.beginPath();
      ctx.moveTo(w,0); ctx.lineTo(topRightX,0); ctx.lineTo(botRightX,h); ctx.lineTo(w,h); ctx.closePath(); ctx.fill();

      // Lane fills & converging separators
      for (let i = 0; i <= this.lanes; i++){
        const topX = topBounds.left + (i / this.lanes) * (w - 2 * topBounds.left);
        const botX = botLeftBounds.left + (i / this.lanes) * (w - 2 * botLeftBounds.left);
        if (i < this.lanes){
          const topX2 = topBounds.left + ((i+1)/this.lanes) * (w - 2*topBounds.left);
          const botX2 = botLeftBounds.left + ((i+1)/this.lanes) * (w - 2*botLeftBounds.left);
          ctx.fillStyle = i % 2 === 0 ? 'rgba(255,255,255,0.04)' : 'rgba(20,10,40,0.04)';
          ctx.beginPath();
          ctx.moveTo(topX,0); ctx.lineTo(topX2,0); ctx.lineTo(botX2,h); ctx.lineTo(botX,h); ctx.closePath(); ctx.fill();
        }
        ctx.strokeStyle = 'rgba(255,255,255,0.25)';
        ctx.lineWidth = 1.5;
        ctx.beginPath(); ctx.moveTo(topX,0); ctx.lineTo(botX,h); ctx.stroke();
      }

      // Hit line zone glow
      const zoneGrad = ctx.createLinearGradient(0, this.hitLineY - 30, 0, this.hitLineY + 30);
      zoneGrad.addColorStop(0, 'rgba(255,255,255,0)');
      zoneGrad.addColorStop(0.5, 'rgba(255,255,255,0.16)');
      zoneGrad.addColorStop(1, 'rgba(255,255,255,0)');
      ctx.fillStyle = zoneGrad;
      ctx.fillRect(0, this.hitLineY - 30, w, 60);

      // Hit line
      ctx.strokeStyle = accentColor;
      ctx.lineWidth = 2.5;
      ctx.setLineDash([9,9]);
      ctx.beginPath(); ctx.moveTo(0, this.hitLineY); ctx.lineTo(w, this.hitLineY); ctx.stroke();
      ctx.setLineDash([]);

      // Draw 3D tiles
      for (const t of this.tiles){
        t.draw(ctx, this.laneBoundsFor(t.lane));
      }

      for (const r of this.ripples) r.draw(ctx);
      for (const p of this.particles) p.draw(ctx);
      for (const f of this.floats) f.draw(ctx);

      ctx.restore();

      if (this.flashAlpha > 0.01){
        ctx.fillStyle = \`rgba(255,60,70,\${this.flashAlpha})\`;
        ctx.fillRect(0, 0, w, h);
      }
    }

    loop(){
      this.update();
      this.draw();
      requestAnimationFrame(this.loop);
    }
  }

  function bootGame() {
    if (window.__gameInstance) return;
    window.__gameInstance = new Game();
  }
  if (document.readyState === 'complete' || document.readyState === 'interactive') {
    setTimeout(bootGame, 1);
  } else {
    window.addEventListener('DOMContentLoaded', bootGame);
  }
})();
</script>
</body>
</html>
    `;
  };

  if (Platform.OS === 'web') {
    return (
      <View style={styles.container}>
        <iframe
          srcDoc={generateGameHtml()}
          style={styles.iframe}
          title="Solana Tiles Game"
        />
      </View>
    );
  }

  return (
    <View style={styles.container}>
      <WebView
        ref={webViewRef}
        originWhitelist={['*']}
        source={{ html: generateGameHtml() }}
        onMessage={handleMessage}
        scrollEnabled={false}
        bounces={false}
        overScrollMode="never"
        mediaPlaybackRequiresUserAction={false}
        allowsInlineMediaPlayback={true}
        javaScriptEnabled={true}
        domStorageEnabled={true}
        mixedContentMode="always"
        allowFileAccessFromFileURLs={true}
        allowUniversalAccessFromFileURLs={true}
        style={styles.webView}
      />
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#05050a',
  },
  webView: {
    flex: 1,
    backgroundColor: '#05050a',
  },
  iframe: {
    width: '100%',
    height: '100%',
    borderWidth: 0,
    backgroundColor: '#05050a',
  },
});
