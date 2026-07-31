import React, { useState, useEffect, useRef } from 'react';
import { StyleSheet, View, Text, TouchableOpacity, useWindowDimensions, Platform } from 'react-native';
import Svg, { Polygon, Rect, Line, Circle, Text as SvgText, G, Defs, LinearGradient, Stop } from 'react-native-svg';
import * as Haptics from 'expo-haptics';
import { Audio } from 'expo-av';
import { AUDIO_DATA } from '../data/audioData';
import { SKINS } from '../data/skins';

const DIFFICULTIES = {
  easy: { baseSpeed: 2.8, maxLives: 5, scoreMult: 0.85, speedRamp: 3200, holdFreq: 0.14, twinFreq: 0.04 },
  normal: { baseSpeed: 3.6, maxLives: 4, scoreMult: 1.0, speedRamp: 2400, holdFreq: 0.20, twinFreq: 0.10 },
  hard: { baseSpeed: 4.8, maxLives: 3, scoreMult: 1.4, speedRamp: 1600, holdFreq: 0.28, twinFreq: 0.20 }
};

export default function GameCanvas({ song = {}, diffKey = 'normal', skinId = 'neon', onGameOver, onScoreUpdate }) {
  const { width: winWidth, height: winHeight } = useWindowDimensions();
  const screenWidth = winWidth > 0 ? winWidth : 360;
  const screenHeight = winHeight > 0 ? winHeight : 800;

  const config = DIFFICULTIES[diffKey] || DIFFICULTIES.normal;
  const skinObj = SKINS.find(s => s?.id === skinId) || SKINS[0] || {};
  const accentColor = skinObj?.accent || '#48dbfb';
  const feverAuraColor = skinObj?.feverAura || 'rgba(72, 219, 251, 0.4)';

  const [gameState, setGameState] = useState('menu'); // menu, countdown, playing, gameover
  const [countdownNum, setCountdownNum] = useState(3);
  const [score, setScore] = useState(0);
  const [combo, setCombo] = useState(0);
  const [lives, setLives] = useState(config.maxLives);
  const [feverMeter, setFeverMeter] = useState(0);
  const [isFever, setIsFever] = useState(false);
  const [comboPop, setComboPop] = useState(null);

  const [tiles, setTiles] = useState([]);

  const soundObjRef = useRef(null);
  const audioCtxRef = useRef(null);
  const noteIndexRef = useRef(0);
  const speedRef = useRef(config.baseSpeed);
  const distSinceSpawnRef = useRef(0);
  const tilesRef = useRef([]);
  const scoreRef = useRef(0);
  const comboRef = useRef(0);
  const maxComboRef = useRef(0);
  const livesRef = useRef(config.maxLives);
  const stateRef = useRef('menu');
  const songNotes = song?.notes || [293.66, 329.63, 369.99, 440.00];

  const lanes = 4;
  const trackWidth = Math.min(screenWidth, 520);
  const trackHeight = screenHeight;
  const hitLineY = Math.round(trackHeight * 0.72);
  const topWidthRatio = 0.62;

  const getLaneBounds = (lane, y) => {
    const safeH = trackHeight > 0 ? trackHeight : 800;
    const safeW = trackWidth > 0 ? trackWidth : 360;
    const t = Math.max(0, Math.min(1, y / safeH));
    const ratio = topWidthRatio + (1 - topWidthRatio) * t;
    const totalW = safeW * ratio;
    const xOffset = (safeW - totalW) / 2;
    const laneW = totalW / lanes;
    return { left: isNaN(xOffset) ? 0 : xOffset + lane * laneW, width: isNaN(laneW) ? 80 : laneW };
  };

  useEffect(() => {
    stateRef.current = gameState;
  }, [gameState]);

  // Configure Native iOS & Android Audio Session Mode
  useEffect(() => {
    const setupAudio = async () => {
      try {
        if (Platform.OS !== 'web' && Audio && Audio.setAudioModeAsync) {
          await Audio.setAudioModeAsync({
            allowsRecordingIOS: false,
            staysActiveInBackground: false,
            playsInSilentModeIOS: true,
            shouldDuckAndroid: true,
          });
        }
      } catch (e) {}
    };
    setupAudio();
  }, []);

  // Web Audio Context Setup
  const getAudioContext = () => {
    if (audioCtxRef.current) return audioCtxRef.current;
    try {
      const AudioCtxClass = typeof window !== 'undefined' ? (window.AudioContext || window.webkitAudioContext) : null;
      if (AudioCtxClass) {
        audioCtxRef.current = new AudioCtxClass();
      }
    } catch(e) {}
    return audioCtxRef.current;
  };

  const playPianoNote = (freq) => {
    const ctx = getAudioContext();
    if (ctx && ctx.state === 'suspended') {
      try { ctx.resume(); } catch(e) {}
    }

    const noteFreq = freq || songNotes[noteIndexRef.current % songNotes.length];
    noteIndexRef.current++;

    if (!ctx) return;

    try {
      const t = ctx.currentTime;
      const osc1 = ctx.createOscillator();
      const g1 = ctx.createGain();
      osc1.type = 'sine';
      osc1.frequency.value = noteFreq;
      g1.gain.setValueAtTime(0.001, t);
      g1.gain.exponentialRampToValueAtTime(0.5, t + 0.008);
      g1.gain.exponentialRampToValueAtTime(0.001, t + 0.45);

      const osc2 = ctx.createOscillator();
      const g2 = ctx.createGain();
      osc2.type = 'triangle';
      osc2.frequency.value = noteFreq * 2;
      g2.gain.setValueAtTime(0.001, t);
      g2.gain.exponentialRampToValueAtTime(0.2, t + 0.008);
      g2.gain.exponentialRampToValueAtTime(0.001, t + 0.35);

      osc1.connect(g1); g1.connect(ctx.destination);
      osc2.connect(g2); g2.connect(ctx.destination);

      osc1.start(t); osc1.stop(t + 0.5);
      osc2.start(t); osc2.stop(t + 0.4);
    } catch (e) {}
  };

  const triggerHaptic = (type) => {
    if (Platform.OS === 'web') return;
    try {
      if (Haptics && Haptics.impactAsync) {
        if (type === 'light') Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Light).catch(() => {});
        else if (type === 'error') Haptics.notificationAsync(Haptics.NotificationFeedbackType.Error).catch(() => {});
        else if (type === 'success') Haptics.notificationAsync(Haptics.NotificationFeedbackType.Success).catch(() => {});
      }
    } catch (e) {}
  };

  const startGame = () => {
    try {
      const ctx = getAudioContext();
      if (ctx && ctx.state === 'suspended') ctx.resume();
    } catch(e) {}

    setGameState('countdown');
    setCountdownNum(3);
    scoreRef.current = 0;
    comboRef.current = 0;
    maxComboRef.current = 0;
    livesRef.current = config.maxLives;
    speedRef.current = config.baseSpeed;
    distSinceSpawnRef.current = 0;
    setScore(0);
    setCombo(0);
    setLives(config.maxLives);
    setFeverMeter(0);
    setIsFever(false);

    // Initial 3D Tiles starting from top of track
    tilesRef.current = [
      { id: 't0', lane: 1, y: -160, height: 160, hit: false, failed: false, isHold: false, isHeart: false, isStar: false },
      { id: 't1', lane: 2, y: -480, height: 160, hit: false, failed: false, isHold: false, isHeart: false, isStar: false },
      { id: 't2', lane: 0, y: -800, height: 160, hit: false, failed: false, isHold: false, isHeart: false, isStar: false },
    ];
    setTiles([...tilesRef.current]);

    let count = 3;
    const interval = setInterval(() => {
      count--;
      if (count > 0) {
        setCountdownNum(count);
        playPianoNote(440 + (3 - count) * 80);
      } else {
        clearInterval(interval);
        setGameState('playing');
      }
    }, 650);
  };

  const spawnTile = () => {
    const isTwin = Math.random() < config.twinFreq;
    const idSeed = Date.now() + Math.random();

    if (isTwin) {
      const l1 = Math.floor(Math.random() * lanes);
      const l2 = (l1 + 1 + Math.floor(Math.random() * (lanes - 1))) % lanes;
      tilesRef.current.push(
        { id: 'twin1_' + idSeed, lane: l1, y: -160, height: 160, hit: false, failed: false, isHold: false, isHeart: false, isStar: false },
        { id: 'twin2_' + idSeed, lane: l2, y: -160, height: 160, hit: false, failed: false, isHold: false, isHeart: false, isStar: false }
      );
    } else {
      const lane = Math.floor(Math.random() * lanes);
      const isHeart = livesRef.current < config.maxLives && Math.random() < 0.12;
      const isStar = !isHeart && Math.random() < 0.16;
      const isHold = !isHeart && !isStar && Math.random() < config.holdFreq;
      const h = isHold ? 280 : 160;

      tilesRef.current.push({
        id: 'tile_' + idSeed,
        lane,
        y: -h,
        height: h,
        hit: false,
        failed: false,
        isHold,
        isHeart,
        isStar
      });
    }

    distSinceSpawnRef.current = 0;
  };

  // 60 FPS Native Animation Loop
  useEffect(() => {
    let animationFrameId;

    const loop = () => {
      if (stateRef.current === 'playing') {
        speedRef.current = Math.min(13.0, config.baseSpeed + scoreRef.current / config.speedRamp);
        distSinceSpawnRef.current += speedRef.current;

        if (distSinceSpawnRef.current >= 320) {
          spawnTile();
        }

        const nextTiles = [];
        for (let i = 0; i < tilesRef.current.length; i++) {
          const t = tilesRef.current[i];
          t.y += speedRef.current;

          // Fail ONLY if tile passes completely past the bottom hit line untouched!
          if (!t.hit && !t.failed && t.y > hitLineY + 60) {
            t.failed = true;
            handleMiss(t);
          }

          if (t.y < trackHeight + 60) {
            nextTiles.push(t);
          }
        }

        tilesRef.current = nextTiles;
        setTiles([...tilesRef.current]);
      }

      animationFrameId = requestAnimationFrame(loop);
    };

    animationFrameId = requestAnimationFrame(loop);
    return () => cancelAnimationFrame(animationFrameId);
  }, [gameState, diffKey]);

  const handleMiss = (tile) => {
    comboRef.current = 0;
    setCombo(0);
    triggerHaptic('error');

    livesRef.current = Math.max(0, livesRef.current - 1);
    setLives(livesRef.current);

    if (livesRef.current <= 0) {
      setGameState('gameover');
      triggerHaptic('error');
      if (onGameOver) {
        onGameOver({
          score: scoreRef.current,
          maxCombo: maxComboRef.current,
          accuracy: Math.min(100, Math.max(60, 100 - (config.maxLives - livesRef.current) * 8)),
          coinsEarned: Math.floor(scoreRef.current / 10 + maxComboRef.current * 0.5)
        });
      }
    }
  };

  const handleLaneTap = (laneIndex) => {
    if (stateRef.current !== 'playing') return;

    let targetTile = null;
    let minDist = Infinity;

    for (const t of tilesRef.current) {
      if (t.lane !== laneIndex || t.hit || t.failed) continue;
      if (t.y + t.height >= 0 && t.y <= hitLineY + 60) {
        const dist = Math.abs(t.y - hitLineY);
        if (dist < minDist) {
          minDist = dist;
          targetTile = t;
        }
      }
    }

    if (!targetTile) return;

    targetTile.hit = true;
    playPianoNote();
    triggerHaptic('light');

    comboRef.current += 1;
    if (comboRef.current > maxComboRef.current) maxComboRef.current = comboRef.current;
    setCombo(comboRef.current);

    let basePts = 60;
    if (minDist < 22) {
      basePts = 200;
    } else if (minDist < 50) {
      basePts = 150;
    } else if (minDist < 100) {
      basePts = 100;
    }

    const multiplier = 1 + Math.floor(comboRef.current / 10) * 0.4;
    const hitScore = Math.floor(basePts * multiplier * (isFever ? 2 : 1));
    scoreRef.current += hitScore;
    setScore(scoreRef.current);
    if (onScoreUpdate) onScoreUpdate(scoreRef.current);

    if (targetTile.isHeart && livesRef.current < config.maxLives) {
      livesRef.current += 1;
      setLives(livesRef.current);
      triggerHaptic('success');
    }

    if (targetTile.isStar) {
      setFeverMeter(prev => {
        const next = prev + 25;
        if (next >= 100) {
          setIsFever(true);
          setTimeout(() => setIsFever(false), 8000);
          return 0;
        }
        return next;
      });
    }

    if (comboRef.current > 0 && comboRef.current % 10 === 0) {
      setComboPop(comboRef.current);
      setTimeout(() => setComboPop(null), 600);
    }
  };

  return (
    <View style={styles.container}>
      <Svg width={trackWidth} height={trackHeight} style={styles.svgTrack}>
        <Defs>
          <LinearGradient id="bgGrad" x1="0" y1="0" x2="0" y2="1">
            <Stop offset="0" stopColor="#05050a" />
            <Stop offset="0.5" stopColor={isFever ? feverAuraColor : '#0c0c1e'} />
            <Stop offset="1" stopColor="#05050a" />
          </LinearGradient>

          <LinearGradient id="hitLineGrad" x1="0" y1="0" x2="1" y2="0">
            <Stop offset="0" stopColor="transparent" />
            <Stop offset="0.5" stopColor={accentColor} />
            <Stop offset="1" stopColor="transparent" />
          </LinearGradient>
        </Defs>

        <Rect x="0" y="0" width={trackWidth} height={trackHeight} fill="url(#bgGrad)" />

        {(() => {
          const topL = getLaneBounds(0, 0);
          const botL = getLaneBounds(0, trackHeight);
          const topR = getLaneBounds(lanes - 1, 0);
          const botR = getLaneBounds(lanes - 1, trackHeight);

          return (
            <G>
              <Polygon
                points={`0,0 ${topL.left},0 ${botL.left},${trackHeight} 0,${trackHeight}`}
                fill="rgba(10,6,26,0.45)"
              />
              <Polygon
                points={`${trackWidth},0 ${topR.left + topR.width},0 ${botR.left + botR.width},${trackHeight} ${trackWidth},${trackHeight}`}
                fill="rgba(10,6,26,0.45)"
              />
            </G>
          );
        })()}

        {[0, 1, 2, 3, 4].map((i) => {
          const topB = getLaneBounds(0, 0);
          const botB = getLaneBounds(0, trackHeight);
          const xTop = topB.left + (i / lanes) * (trackWidth - 2 * topB.left);
          const xBot = botB.left + (i / lanes) * (trackWidth - 2 * botB.left);

          return (
            <Line
              key={i}
              x1={xTop}
              y1="0"
              x2={xBot}
              y2={trackHeight}
              stroke="rgba(255,255,255,0.20)"
              strokeWidth="1.5"
            />
          );
        })}

        <Line
          x1="0"
          y1={hitLineY}
          x2={trackWidth}
          y2={hitLineY}
          stroke="url(#hitLineGrad)"
          strokeWidth="3"
          strokeDasharray={[9, 9]}
        />

        {tiles.map((t) => {
          if (t.hit) return null;
          const pad = 3;
          const top = getLaneBounds(t.lane, t.y);
          const bot = getLaneBounds(t.lane, t.y + t.height);

          const tl = { x: top.left + pad, y: t.y };
          const tr = { x: top.left + top.width - pad, y: t.y };
          const br = { x: bot.left + bot.width - pad, y: t.y + t.height };
          const bl = { x: bot.left + pad, y: t.y + t.height };
          const depth = 6;

          const color = t.failed ? '#6a2f2f' : t.isHeart ? '#ff4757' : t.isStar ? '#ffd166' : accentColor;

          return (
            <G key={t.id}>
              <Polygon
                points={`${tr.x},${tr.y} ${br.x},${br.y} ${br.x + depth},${br.y + depth} ${tr.x + depth},${tr.y + depth}`}
                fill={t.failed ? 'rgba(60,10,10,0.85)' : 'rgba(0,0,0,0.55)'}
              />
              <Polygon
                points={`${bl.x},${bl.y} ${br.x},${br.y} ${br.x + depth},${br.y + depth} ${bl.x + depth},${bl.y + depth}`}
                fill={t.failed ? 'rgba(50,8,8,0.8)' : 'rgba(0,0,0,0.45)'}
              />
              <Polygon
                points={`${tl.x},${tl.y} ${tr.x},${tr.y} ${br.x},${br.y} ${bl.x},${bl.y}`}
                fill={color}
                opacity={t.failed ? 0.4 : 0.95}
                stroke="rgba(255,255,255,0.4)"
                strokeWidth="1.5"
              />

              {t.isHeart && (
                <SvgText x={(tl.x + tr.x + bl.x + br.x) / 4} y={(tl.y + tr.y + bl.y + br.y) / 4 + 6} fill="#fff" fontSize="22" textAnchor="middle">
                  💖
                </SvgText>
              )}
              {t.isStar && (
                <SvgText x={(tl.x + tr.x + bl.x + br.x) / 4} y={(tl.y + tr.y + bl.y + br.y) / 4 + 6} fill="#fff" fontSize="22" textAnchor="middle">
                  ⭐
                </SvgText>
              )}
            </G>
          );
        })}
      </Svg>

      <View style={styles.touchOverlay}>
        {[0, 1, 2, 3].map((laneIdx) => (
          <TouchableOpacity
            key={laneIdx}
            style={styles.laneTouchArea}
            activeOpacity={0.85}
            onPressIn={() => handleLaneTap(laneIdx)}
          />
        ))}
      </View>

      {/* Start Screen Overlay */}
      {gameState === 'menu' && (
        <View style={styles.startOverlay}>
          <Text style={styles.gameTitle}>Solana Tiles 3D</Text>
          <Text style={styles.gameSub}>{song.title || 'Sunflower'} • {diffKey.toUpperCase()}</Text>
          <TouchableOpacity style={styles.playBtn} onPress={startGame} activeOpacity={0.8}>
            <Text style={styles.playBtnText}>PLAY NOW</Text>
          </TouchableOpacity>
        </View>
      )}

      {/* Countdown Overlay */}
      {gameState === 'countdown' && (
        <View style={styles.countdownWrap}>
          <Text style={[styles.countdownText, { color: accentColor }]}>{countdownNum}</Text>
        </View>
      )}

      {/* Playing HUD */}
      {gameState === 'playing' && (
        <View style={styles.hudHeader}>
          <View>
            <Text style={styles.hudLabel}>SCORE</Text>
            <Text style={styles.hudScore}>{score.toLocaleString()}</Text>
            <View style={styles.livesRow}>
              {Array.from({ length: config.maxLives }).map((_, i) => (
                <Text key={i} style={[styles.heart, i >= lives && styles.lostHeart]}>❤</Text>
              ))}
            </View>
          </View>

          {isFever && (
            <View style={styles.feverBadge}>
              <Text style={styles.feverText}>🔥 FEVER 2X</Text>
            </View>
          )}
        </View>
      )}

      {/* Combo Pop Milestone */}
      {comboPop !== null && (
        <View style={styles.comboPopWrap}>
          <Text style={styles.comboNum}>{comboPop}</Text>
          <Text style={styles.comboLabel}>COMBO</Text>
        </View>
      )}
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#05050a',
    alignItems: 'center',
    justifyContent: 'center',
  },
  svgTrack: {
    position: 'absolute',
    top: 0,
    left: 0,
    right: 0,
    bottom: 0,
  },
  touchOverlay: {
    position: 'absolute',
    top: 0,
    left: 0,
    right: 0,
    bottom: 0,
    flexDirection: 'row',
    zIndex: 10,
  },
  laneTouchArea: {
    flex: 1,
    height: '100%',
  },
  startOverlay: {
    position: 'absolute',
    top: 0,
    left: 0,
    right: 0,
    bottom: 0,
    backgroundColor: 'rgba(5, 5, 12, 0.92)',
    justifyContent: 'center',
    alignItems: 'center',
    zIndex: 20,
    padding: 24,
  },
  gameTitle: {
    color: '#ffffff',
    fontSize: 32,
    fontWeight: '900',
    letterSpacing: 1,
    marginBottom: 6,
  },
  gameSub: {
    color: 'rgba(255,255,255,0.6)',
    fontSize: 14,
    fontWeight: '700',
    marginBottom: 30,
  },
  playBtn: {
    paddingHorizontal: 44,
    paddingVertical: 16,
    borderRadius: 30,
    backgroundColor: '#4facfe',
    shadowColor: '#4facfe',
    shadowOffset: { width: 0, height: 6 },
    shadowOpacity: 0.4,
    shadowRadius: 10,
    elevation: 6,
  },
  playBtnText: {
    color: '#ffffff',
    fontSize: 16,
    fontWeight: '900',
    letterSpacing: 1.5,
  },
  countdownWrap: {
    position: 'absolute',
    top: 0,
    left: 0,
    right: 0,
    bottom: 0,
    justifyContent: 'center',
    alignItems: 'center',
    zIndex: 15,
  },
  countdownText: {
    fontSize: 90,
    fontWeight: '900',
    textShadowColor: 'rgba(255,255,255,0.6)',
    textShadowOffset: { width: 0, height: 0 },
    textShadowRadius: 20,
  },
  hudHeader: {
    position: 'absolute',
    top: 20,
    left: 20,
    right: 20,
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'flex-start',
    zIndex: 12,
  },
  hudLabel: {
    color: 'rgba(255,255,255,0.5)',
    fontSize: 10,
    fontWeight: '800',
    letterSpacing: 2,
  },
  hudScore: {
    color: '#ffffff',
    fontSize: 28,
    fontWeight: '900',
  },
  livesRow: {
    flexDirection: 'row',
    marginTop: 4,
  },
  heart: {
    color: '#ff4757',
    fontSize: 16,
    marginRight: 4,
  },
  lostHeart: {
    opacity: 0.3,
  },
  feverBadge: {
    backgroundColor: '#ff9f43',
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 16,
  },
  feverText: {
    color: '#ffffff',
    fontSize: 12,
    fontWeight: '900',
    letterSpacing: 1,
  },
  comboPopWrap: {
    position: 'absolute',
    top: '25%',
    alignItems: 'center',
    zIndex: 14,
  },
  comboNum: {
    color: '#ffffff',
    fontSize: 54,
    fontWeight: '900',
    textShadowColor: 'rgba(255,255,255,0.8)',
    textShadowOffset: { width: 0, height: 0 },
    textShadowRadius: 15,
  },
  comboLabel: {
    color: '#ffd166',
    fontSize: 12,
    fontWeight: '900',
    letterSpacing: 3,
  },
});
