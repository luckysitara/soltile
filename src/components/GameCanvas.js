import React, { useState, useEffect, useRef } from 'react';
import { StyleSheet, View, Text, TouchableOpacity, useWindowDimensions } from 'react-native';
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

  const [gameState, setGameState] = useState('menu'); // menu, countdown, playing, gameover
  const [countdownNum, setCountdownNum] = useState(3);
  const [score, setScore] = useState(0);
  const [combo, setCombo] = useState(0);
  const [lives, setLives] = useState(config.maxLives);
  const [feverMeter, setFeverMeter] = useState(0);
  const [isFever, setIsFever] = useState(false);

  const [tiles, setTiles] = useState([]);

  const speedRef = useRef(config.baseSpeed);
  const distSinceSpawnRef = useRef(0);
  const tilesRef = useRef([]);
  const scoreRef = useRef(0);
  const comboRef = useRef(0);
  const maxComboRef = useRef(0);
  const livesRef = useRef(config.maxLives);
  const stateRef = useRef('menu');

  const lanes = 4;
  const trackWidth = Math.min(screenWidth, 480);
  const trackHeight = screenHeight;
  const hitLineY = Math.round(trackHeight * 0.72);
  const laneWidth = trackWidth / lanes;

  useEffect(() => {
    stateRef.current = gameState;
  }, [gameState]);

  const startGame = () => {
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

    comboRef.current += 1;
    if (comboRef.current > maxComboRef.current) maxComboRef.current = comboRef.current;
    setCombo(comboRef.current);

    let basePts = 60;
    if (minDist < 22) basePts = 200;
    else if (minDist < 50) basePts = 150;
    else if (minDist < 100) basePts = 100;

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
          setTimeout(() => setIsFever(false), 8000);
          return 0;
        }
        return next;
      });
    }
  };

  return (
    <View style={styles.container}>
      {/* 4 Corridor Tracks */}
      <View style={[styles.track, { width: trackWidth, height: trackHeight }]}>
        {[0, 1, 2, 3].map((i) => (
          <View key={i} style={[styles.lane, { left: i * laneWidth, width: laneWidth }]} />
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
                  opacity: t.failed ? 0.4 : 0.95,
                }
              ]}
            >
              {t.isHeart && <Text style={styles.tileIcon}>💖</Text>}
              {t.isStar && <Text style={styles.tileIcon}>⭐</Text>}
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
  track: {
    position: 'relative',
    backgroundColor: '#0c0c1e',
    overflow: 'hidden',
  },
  lane: {
    position: 'absolute',
    top: 0,
    bottom: 0,
    borderRightWidth: 1,
    borderRightColor: 'rgba(255,255,255,0.12)',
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
    borderRadius: 8,
    borderWidth: 1,
    borderColor: '#ffffff',
    justifyContent: 'center',
    alignItems: 'center',
    zIndex: 4,
  },
  tileIcon: {
    fontSize: 22,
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
});
