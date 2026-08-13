import React, { useState, useEffect, useRef } from 'react';
import { StyleSheet, View, Text, TouchableOpacity, useWindowDimensions, Platform } from 'react-native';
import { SKINS } from '../data/skins';
import { AudioSynth } from '../utils/audioSynth';
import { triggerHaptic } from '../utils/haptics';

const DIFFICULTIES = {
  easy: { baseSpeed: 3.0, maxLives: 5, scoreMult: 0.85, speedRamp: 3500, holdFreq: 0.15, twinFreq: 0.04 },
  normal: { baseSpeed: 4.2, maxLives: 4, scoreMult: 1.0, speedRamp: 2600, holdFreq: 0.22, twinFreq: 0.10 },
  hard: { baseSpeed: 5.6, maxLives: 3, scoreMult: 1.4, speedRamp: 1800, holdFreq: 0.30, twinFreq: 0.20 }
};

const KEY_MAPPINGS = {
  KeyA: 0, Digit1: 0, ArrowLeft: 0,
  KeyS: 1, Digit2: 1, ArrowDown: 1,
  KeyD: 2, Digit3: 2, ArrowUp: 2,
  KeyF: 3, Digit4: 3, ArrowRight: 3
};

const LANE_LABELS = ['A', 'S', 'D', 'F'];

export default function GameCanvas({ song = {}, diffKey = 'normal', skinId = 'neon', battleRival = null, onGameOver, onScoreUpdate }) {
  const { width: winWidth, height: winHeight } = useWindowDimensions();
  const screenWidth = winWidth > 0 ? winWidth : 360;
  const screenHeight = winHeight > 0 ? winHeight : 800;

  const config = DIFFICULTIES[diffKey] || DIFFICULTIES.normal;
  const skinObj = SKINS.find(s => s?.id === skinId) || SKINS[0] || {};
  const accentColor = skinObj?.accent || '#48dbfb';
  const feverAura = skinObj?.feverAura || 'rgba(72, 219, 251, 0.4)';

  const [gameState, setGameState] = useState('menu'); // menu, countdown, playing, gameover
  const [countdownNum, setCountdownNum] = useState(3);
  const [score, setScore] = useState(0);
  const [combo, setCombo] = useState(0);
  const [lives, setLives] = useState(config.maxLives);
  const [feverMeter, setFeverMeter] = useState(0);
  const [isFever, setIsFever] = useState(false);
  const [rivalScore, setRivalScore] = useState(0);

  const [tiles, setTiles] = useState([]);
  const [hitPopups, setHitPopups] = useState([]);
  const [activeLaneHits, setActiveLaneHits] = useState([false, false, false, false]);

  const speedRef = useRef(config.baseSpeed);
  const distSinceSpawnRef = useRef(0);
  const tilesRef = useRef([]);
  const scoreRef = useRef(0);
  const comboRef = useRef(0);
  const maxComboRef = useRef(0);
  const livesRef = useRef(config.maxLives);
  const stateRef = useRef('menu');
  const lastLaneRef = useRef(-1);
  const noteIndexRef = useRef(0);
  const rivalScoreRef = useRef(0);

  const lanes = 4;
  const trackWidth = Math.min(screenWidth, 480);
  const trackHeight = screenHeight;
  const hitLineY = Math.round(trackHeight * 0.72);
  const laneWidth = trackWidth / lanes;

  useEffect(() => {
    stateRef.current = gameState;
  }, [gameState]);

  // Web Keyboard Event Listeners (Safe check for Web vs Android Native)
  useEffect(() => {
    if (Platform.OS !== 'web' || typeof window === 'undefined' || typeof window.addEventListener !== 'function') return;

    const handleKeyDown = (e) => {
      if (stateRef.current !== 'playing') return;
      const laneIdx = KEY_MAPPINGS[e.code];
      if (laneIdx !== undefined) {
        e.preventDefault();
        handleLaneTap(laneIdx);
      }
    };

    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, []);

  const startGame = () => {
    AudioSynth.init();
    setGameState('countdown');
    setCountdownNum(3);
    scoreRef.current = 0;
    comboRef.current = 0;
    maxComboRef.current = 0;
    livesRef.current = config.maxLives;
    speedRef.current = config.baseSpeed;
    distSinceSpawnRef.current = 0;
    noteIndexRef.current = 0;
    rivalScoreRef.current = 0;

    setScore(0);
    setCombo(0);
    setLives(config.maxLives);
    setFeverMeter(0);
    setIsFever(false);
    setRivalScore(0);
    setHitPopups([]);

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
        AudioSynth.playNote(440, 0.15);
      } else {
        clearInterval(interval);
        AudioSynth.playNote(880, 0.3);
        setGameState('playing');
      }
    }, 650);
  };

  const spawnTile = () => {
    const isTwin = Math.random() < config.twinFreq;
    const idSeed = Date.now() + Math.random();

    if (isTwin) {
      const l1 = Math.floor(Math.random() * lanes);
      let l2 = (l1 + 1 + Math.floor(Math.random() * (lanes - 1))) % lanes;
      tilesRef.current.push(
        { id: 'twin1_' + idSeed, lane: l1, y: -160, height: 160, hit: false, failed: false, isHold: false, isHeart: false, isStar: false },
        { id: 'twin2_' + idSeed, lane: l2, y: -160, height: 160, hit: false, failed: false, isHold: false, isHeart: false, isStar: false }
      );
      lastLaneRef.current = l2;
    } else {
      let lane = Math.floor(Math.random() * lanes);
      if (lane === lastLaneRef.current) {
        lane = (lane + 1 + Math.floor(Math.random() * 3)) % lanes;
      }
      lastLaneRef.current = lane;

      const isHeart = livesRef.current < config.maxLives && Math.random() < 0.14;
      const isStar = !isHeart && Math.random() < 0.18;
      const isHold = !isHeart && !isStar && Math.random() < config.holdFreq;
      const h = isHold ? 260 : 160;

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

  useEffect(() => {
    let animationFrameId;

    const loop = () => {
      if (stateRef.current === 'playing') {
        speedRef.current = Math.min(14.0, config.baseSpeed + scoreRef.current / config.speedRamp);
        distSinceSpawnRef.current += speedRef.current;

        if (distSinceSpawnRef.current >= 300) {
          spawnTile();
        }

        // Simulate Battle Rival progress
        if (battleRival) {
          const rivalSpeed = (battleRival.baseAccuracy / 100) * 14 * (battleRival.difficultyMult || 1.0);
          rivalScoreRef.current += Math.floor(rivalSpeed);
          setRivalScore(rivalScoreRef.current);
        }

        const nextTiles = [];
        for (let i = 0; i < tilesRef.current.length; i++) {
          const t = tilesRef.current[i];
          t.y += speedRef.current;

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
  }, [gameState, diffKey, battleRival]);

  const handleMiss = (tile) => {
    comboRef.current = 0;
    setCombo(0);
    AudioSynth.playMissSound();

    livesRef.current = Math.max(0, livesRef.current - 1);
    setLives(livesRef.current);

    if (livesRef.current <= 0) {
      setGameState('gameover');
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

  const showJudgementPopup = (laneIndex, text, color) => {
    const id = Date.now() + Math.random();
    setHitPopups(prev => [...prev.slice(-4), { id, laneIndex, text, color }]);
    setTimeout(() => {
      setHitPopups(prev => prev.filter(p => p.id !== id));
    }, 600);
  };

  const triggerLaneFlash = (laneIndex) => {
    setActiveLaneHits(prev => {
      const next = [...prev];
      next[laneIndex] = true;
      return next;
    });
    setTimeout(() => {
      setActiveLaneHits(prev => {
        const next = [...prev];
        next[laneIndex] = false;
        return next;
      });
    }, 120);
  };

  const handleLaneTap = (laneIndex) => {
    if (stateRef.current !== 'playing') return;

    triggerLaneFlash(laneIndex);

    let targetTile = null;
    let minDist = Infinity;

    for (const t of tilesRef.current) {
      if (t.lane !== laneIndex || t.hit || t.failed) continue;
      if (t.y + t.height >= 0 && t.y <= hitLineY + 80) {
        const dist = Math.abs(t.y - hitLineY);
        if (dist < minDist) {
          minDist = dist;
          targetTile = t;
        }
      }
    }

    if (!targetTile) return;

    targetTile.hit = true;
    triggerHaptic();

    // Play next song melody note!
    const noteList = song?.notes && song.notes.length > 0 ? song.notes : [440];
    const freq = noteList[noteIndexRef.current % noteList.length];
    noteIndexRef.current++;
    AudioSynth.playNote(freq, targetTile.isHold ? 0.6 : 0.4);

    comboRef.current += 1;
    if (comboRef.current > maxComboRef.current) maxComboRef.current = comboRef.current;
    setCombo(comboRef.current);

    let basePts = 60;
    let judgementText = 'GOOD!';
    let judgementColor = '#a55eea';

    if (minDist < 25) {
      basePts = 200;
      judgementText = 'PERFECT!!';
      judgementColor = '#feca57';
    } else if (minDist < 55) {
      basePts = 140;
      judgementText = 'GREAT!';
      judgementColor = '#1dd1a1';
    }

    showJudgementPopup(laneIndex, judgementText, judgementColor);

    const multiplier = 1 + Math.floor(comboRef.current / 10) * 0.4;
    const hitScore = Math.floor(basePts * multiplier * (isFever ? 2 : 1));
    scoreRef.current += hitScore;
    setScore(scoreRef.current);
    if (onScoreUpdate) onScoreUpdate(scoreRef.current);

    if (targetTile.isHeart && livesRef.current < config.maxLives) {
      livesRef.current += 1;
      setLives(livesRef.current);
    }

    if (targetTile.isStar) {
      setFeverMeter(prev => {
        const next = prev + 25;
        if (next >= 100) {
          setIsFever(true);
          AudioSynth.playFeverSound();
          setTimeout(() => setIsFever(false), 8000);
          return 0;
        }
        return next;
      });
    }
  };

  return (
    <View style={styles.container}>
      {/* Fever Backdrop Aura */}
      {isFever && <View style={[styles.feverOverlay, { backgroundColor: feverAura }]} />}

      {/* 4 Corridor Tracks */}
      <View style={[styles.track, { width: trackWidth, height: trackHeight }]}>
        {[0, 1, 2, 3].map((i) => (
          <View key={i} style={[styles.lane, { left: i * laneWidth, width: laneWidth }, activeLaneHits[i] && styles.laneActiveFlash]}>
            {/* Keyboard Key Hint */}
            <View style={styles.keyHintContainer}>
              <Text style={[styles.keyHintText, { color: accentColor }]}>{LANE_LABELS[i]}</Text>
            </View>
          </View>
        ))}

        {/* Target Hit Line */}
        <View style={[styles.hitLine, { top: hitLineY, width: trackWidth, borderColor: accentColor }]} />

        {/* Render Falling Tiles */}
        {tiles.map((t) => {
          if (t.hit) return null;
          const left = t.lane * laneWidth + 4;
          const w = laneWidth - 8;
          const tileBg = t.failed ? '#6a2f2f' : t.isHeart ? '#ff4757' : t.isStar ? '#ffd166' : accentColor;

          return (
            <View
              key={t.id}
              style={[
                styles.tile,
                {
                  left,
                  top: t.y,
                  width: w,
                  height: t.height,
                  backgroundColor: tileBg,
                  opacity: t.failed ? 0.35 : 0.95,
                  shadowColor: tileBg,
                }
              ]}
            >
              {t.isHeart && <Text style={styles.tileIcon}>💖</Text>}
              {t.isStar && <Text style={styles.tileIcon}>⭐</Text>}
              {t.isHold && <View style={styles.holdLineBar} />}
            </View>
          );
        })}

        {/* Render Hit Judgement Popups */}
        {hitPopups.map((p) => {
          const popLeft = p.laneIndex * laneWidth + laneWidth / 2 - 40;
          return (
            <View key={p.id} style={[styles.popupWrap, { left: popLeft, top: hitLineY - 35 }]}>
              <Text style={[styles.popupText, { color: p.color }]}>{p.text}</Text>
            </View>
          );
        })}

        {/* 4 Transparent Touch Columns */}
        <View style={styles.touchOverlay}>
          {[0, 1, 2, 3].map((laneIdx) => (
            <TouchableOpacity
              key={laneIdx}
              style={styles.touchCol}
              activeOpacity={0.85}
              onPressIn={() => handleLaneTap(laneIdx)}
            />
          ))}
        </View>
      </View>

      {/* Start Screen Overlay */}
      {gameState === 'menu' && (
        <View style={styles.startOverlay}>
          <Text style={styles.gameTitle}>Solana Tiles 3D</Text>
          <Text style={styles.gameSub}>{song.title || 'Sunflower'} • {diffKey.toUpperCase()}</Text>

          <View style={styles.keyInstructions}>
            <Text style={styles.keyInstTitle}>CONTROLS</Text>
            <Text style={styles.keyInstText}>TAP tiles or press keys [ A  S  D  F ]</Text>
          </View>

          <TouchableOpacity style={styles.playBtn} onPress={startGame} activeOpacity={0.8}>
            <Text style={styles.playBtnText}>START PLAYING</Text>
          </TouchableOpacity>
        </View>
      )}

      {/* Countdown Overlay */}
      {gameState === 'countdown' && (
        <View style={styles.countdownWrap}>
          <Text style={[styles.countdownText, { color: accentColor }]}>{countdownNum}</Text>
        </View>
      )}

      {/* HUD Header */}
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

          {/* 1v1 Battle HUD Indicator */}
          {battleRival && (
            <View style={styles.rivalHudBox}>
              <Text style={styles.rivalHudLabel}>VS {battleRival.name.toUpperCase()}</Text>
              <Text style={styles.rivalHudScore}>{rivalScore.toLocaleString()}</Text>
              <Text style={[styles.rivalStatusText, { color: score >= rivalScore ? '#1dd1a1' : '#ff6b6b' }]}>
                {score >= rivalScore ? 'LEADING 🔥' : 'BEHIND ⚠️'}
              </Text>
            </View>
          )}

          {combo > 3 && (
            <View style={styles.comboWrap}>
              <Text style={styles.comboNum}>{combo}</Text>
              <Text style={styles.comboLbl}>COMBO</Text>
            </View>
          )}

          {isFever && (
            <View style={styles.feverBadge}>
              <Text style={styles.feverText}>🔥 FEVER 2X</Text>
            </View>
          )}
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
  feverOverlay: {
    ...StyleSheet.absoluteFillObject,
    opacity: 0.3,
    zIndex: 1,
  },
  track: {
    position: 'relative',
    backgroundColor: '#0c0c1e',
    overflow: 'hidden',
    borderLeftWidth: 1,
    borderRightWidth: 1,
    borderColor: 'rgba(255,255,255,0.15)',
  },
  lane: {
    position: 'absolute',
    top: 0,
    bottom: 0,
    borderRightWidth: 1,
    borderRightColor: 'rgba(255,255,255,0.1)',
    justifyContent: 'flex-end',
    alignItems: 'center',
    paddingBottom: 16,
  },
  laneActiveFlash: {
    backgroundColor: 'rgba(255,255,255,0.08)',
  },
  keyHintContainer: {
    width: 28,
    height: 28,
    borderRadius: 6,
    backgroundColor: 'rgba(255,255,255,0.06)',
    borderWidth: 1,
    borderColor: 'rgba(255,255,255,0.15)',
    justifyContent: 'center',
    alignItems: 'center',
  },
  keyHintText: {
    fontSize: 12,
    fontWeight: '900',
  },
  hitLine: {
    position: 'absolute',
    left: 0,
    borderBottomWidth: 3,
    borderStyle: 'dashed',
    zIndex: 5,
  },
  tile: {
    position: 'absolute',
    borderRadius: 10,
    borderWidth: 1.5,
    borderColor: 'rgba(255,255,255,0.9)',
    justifyContent: 'center',
    alignItems: 'center',
    zIndex: 4,
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.5,
    shadowRadius: 6,
    elevation: 5,
  },
  tileIcon: {
    fontSize: 24,
  },
  holdLineBar: {
    width: 6,
    height: '70%',
    backgroundColor: 'rgba(255,255,255,0.6)',
    borderRadius: 3,
  },
  popupWrap: {
    position: 'absolute',
    width: 80,
    alignItems: 'center',
    zIndex: 15,
  },
  popupText: {
    fontSize: 13,
    fontWeight: '900',
    letterSpacing: 0.5,
    textShadowColor: 'rgba(0,0,0,0.8)',
    textShadowOffset: { width: 0, height: 2 },
    textShadowRadius: 4,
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
  touchCol: {
    flex: 1,
    height: '100%',
  },
  startOverlay: {
    position: 'absolute',
    top: 0,
    left: 0,
    right: 0,
    bottom: 0,
    backgroundColor: 'rgba(5, 5, 12, 0.94)',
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
    marginBottom: 24,
  },
  keyInstructions: {
    backgroundColor: 'rgba(255,255,255,0.06)',
    borderWidth: 1,
    borderColor: 'rgba(255,255,255,0.12)',
    borderRadius: 16,
    paddingHorizontal: 20,
    paddingVertical: 10,
    alignItems: 'center',
    marginBottom: 30,
  },
  keyInstTitle: {
    color: '#48dbfb',
    fontSize: 10,
    fontWeight: '900',
    letterSpacing: 1.5,
  },
  keyInstText: {
    color: '#ffffff',
    fontSize: 12,
    fontWeight: '700',
    marginTop: 4,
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
  rivalHudBox: {
    backgroundColor: 'rgba(255,71,87,0.15)',
    borderColor: 'rgba(255,71,87,0.35)',
    borderWidth: 1,
    borderRadius: 14,
    paddingHorizontal: 12,
    paddingVertical: 6,
    alignItems: 'center',
  },
  rivalHudLabel: {
    color: 'rgba(255,255,255,0.6)',
    fontSize: 9,
    fontWeight: '900',
    letterSpacing: 1,
  },
  rivalHudScore: {
    color: '#ffffff',
    fontSize: 16,
    fontWeight: '900',
  },
  rivalStatusText: {
    fontSize: 9,
    fontWeight: '900',
    marginTop: 1,
  },
  comboWrap: {
    alignItems: 'center',
    backgroundColor: 'rgba(254, 202, 87, 0.15)',
    borderColor: 'rgba(254, 202, 87, 0.4)',
    borderWidth: 1,
    borderRadius: 14,
    paddingHorizontal: 10,
    paddingVertical: 4,
  },
  comboNum: {
    color: '#feca57',
    fontSize: 18,
    fontWeight: '900',
  },
  comboLbl: {
    color: '#feca57',
    fontSize: 8,
    fontWeight: '900',
    letterSpacing: 1,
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
});
