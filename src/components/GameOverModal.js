import React from 'react';
import { Modal, View, Text, StyleSheet, TouchableOpacity } from 'react-native';

export default function GameOverModal({
  visible,
  stats,
  song,
  coins = 0,
  diffKey = 'normal',
  bestScore = 0,
  isNewBest = false,
  battleRival = null,
  onRestart,
  onRevive,
  onChangeSong
}) {
  if (!stats || !song) return null;

  const accuracyVal = typeof stats.accuracy === 'number' ? stats.accuracy : 0;
  const scoreVal = typeof stats.score === 'number' ? stats.score : 0;
  const comboVal = typeof stats.maxCombo === 'number' ? stats.maxCombo : 0;
  const coinsVal = typeof stats.coinsEarned === 'number' ? stats.coinsEarned : 0;

  const starsCount = stats.stars || (accuracyVal > 90 ? 3 : accuracyVal > 60 ? 2 : 1);
  const crownsCount = stats.crowns || 0;

  const calculateGrade = (acc) => {
    if (acc >= 98) return { letter: 'SSS', color: '#feca57' };
    if (acc >= 94) return { letter: 'SS', color: '#ff9ff3' };
    if (acc >= 88) return { letter: 'S', color: '#1dd1a1' };
    if (acc >= 80) return { letter: 'A', color: '#54a0ff' };
    if (acc >= 70) return { letter: 'B', color: '#ff9f43' };
    return { letter: 'C', color: '#ff6b6b' };
  };

  const grade = calculateGrade(accuracyVal);

  const renderRankBadge = () => {
    if (crownsCount > 0) return '👑'.repeat(crownsCount);
    return '⭐'.repeat(starsCount);
  };

  const isBattleWin = battleRival && scoreVal > (battleRival.baseAccuracy * 35);
  const canRevive = coins >= 50;

  return (
    <Modal visible={visible} animationType="fade" transparent={true}>
      <View style={styles.overlay}>
        <View style={styles.card}>
          {battleRival ? (
            <Text style={[styles.titleText, { color: isBattleWin ? '#1dd1a1' : '#ff6b6b' }]}>
              {isBattleWin ? '⚔️ BATTLE VICTORY!' : '⚔️ BATTLE DEFEAT'}
            </Text>
          ) : (
            <Text style={styles.titleText}>{isNewBest ? '🏆 NEW BEST SCORE!' : 'GAME OVER'}</Text>
          )}

          <Text style={styles.songSub}>{(song?.title || 'Sunflower')} • {(diffKey || 'NORMAL').toUpperCase()}</Text>

          <View style={[styles.gradeBadge, { borderColor: grade.color }]}>
            <Text style={[styles.gradeText, { color: grade.color }]}>{grade.letter}</Text>
            <Text style={styles.accSub}>{accuracyVal.toFixed(1)}% ACCURACY</Text>
            <Text style={styles.starsSub}>{renderRankBadge()}</Text>
          </View>

          <View style={styles.statsGrid}>
            <View style={styles.statBox}>
              <Text style={styles.statVal}>{scoreVal.toLocaleString()}</Text>
              <Text style={styles.statLbl}>SCORE</Text>
            </View>

            <View style={styles.statBox}>
              <Text style={styles.statVal}>{comboVal}</Text>
              <Text style={styles.statLbl}>MAX COMBO</Text>
            </View>

            <View style={styles.statBox}>
              <Text style={[styles.statVal, { color: '#ffd166' }]}>+{coinsVal}</Text>
              <Text style={styles.statLbl}>COINS</Text>
            </View>
          </View>

          {/* Magic Tiles Revive Option */}
          {onRevive && (
            <TouchableOpacity
              style={[styles.reviveBtn, !canRevive && styles.reviveBtnDisabled]}
              onPress={onRevive}
              disabled={!canRevive}
              activeOpacity={0.8}
            >
              <Text style={styles.reviveText}>
                {canRevive ? '💖 REVIVE & CONTINUE (🪙 50)' : 'NEED 🪙 50 TO REVIVE'}
              </Text>
            </TouchableOpacity>
          )}

          <View style={styles.actionRow}>
            <TouchableOpacity style={styles.secondaryBtn} onPress={onChangeSong}>
              <Text style={styles.secondaryBtnText}>TRACKS</Text>
            </TouchableOpacity>

            <TouchableOpacity style={styles.primaryBtn} onPress={onRestart}>
              <Text style={styles.primaryBtnText}>PLAY AGAIN</Text>
            </TouchableOpacity>
          </View>
        </View>
      </View>
    </Modal>
  );
}

const styles = StyleSheet.create({
  overlay: {
    flex: 1,
    backgroundColor: 'rgba(5, 5, 12, 0.94)',
    justifyContent: 'center',
    alignItems: 'center',
    padding: 24,
  },
  card: {
    width: '100%',
    maxWidth: 380,
    backgroundColor: '#0d0d1e',
    borderRadius: 28,
    borderWidth: 1,
    borderColor: 'rgba(255,255,255,0.15)',
    padding: 24,
    alignItems: 'center',
  },
  titleText: {
    color: '#ff6b6b',
    fontSize: 24,
    fontWeight: '900',
    letterSpacing: 1,
  },
  songSub: {
    color: 'rgba(255,255,255,0.5)',
    fontSize: 13,
    fontWeight: '700',
    marginTop: 4,
    marginBottom: 20,
  },
  gradeBadge: {
    width: 110,
    height: 110,
    borderRadius: 55,
    backgroundColor: 'rgba(255,255,255,0.05)',
    borderWidth: 3,
    justifyContent: 'center',
    alignItems: 'center',
    marginBottom: 20,
  },
  gradeText: {
    fontSize: 36,
    fontWeight: '900',
    lineHeight: 40,
  },
  accSub: {
    color: 'rgba(255,255,255,0.6)',
    fontSize: 9,
    fontWeight: '800',
    letterSpacing: 0.5,
    marginTop: 2,
  },
  starsSub: {
    fontSize: 12,
    marginTop: 3,
  },
  statsGrid: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    width: '100%',
    backgroundColor: 'rgba(255,255,255,0.04)',
    borderRadius: 18,
    padding: 14,
    borderWidth: 1,
    borderColor: 'rgba(255,255,255,0.08)',
    marginBottom: 16,
  },
  statBox: {
    alignItems: 'center',
    flex: 1,
  },
  statVal: {
    color: '#ffffff',
    fontSize: 17,
    fontWeight: '900',
  },
  statLbl: {
    color: 'rgba(255,255,255,0.4)',
    fontSize: 9,
    fontWeight: '800',
    letterSpacing: 1,
    marginTop: 4,
  },
  reviveBtn: {
    width: '100%',
    backgroundColor: 'rgba(255,71,87,0.2)',
    borderColor: '#ff4757',
    borderWidth: 1.5,
    paddingVertical: 12,
    borderRadius: 20,
    alignItems: 'center',
    marginBottom: 16,
  },
  reviveBtnDisabled: {
    opacity: 0.4,
  },
  reviveText: {
    color: '#ff4757',
    fontSize: 11,
    fontWeight: '900',
    letterSpacing: 1,
  },
  actionRow: {
    flexDirection: 'row',
    width: '100%',
  },
  secondaryBtn: {
    flex: 1,
    paddingVertical: 14,
    borderRadius: 25,
    backgroundColor: 'rgba(255,255,255,0.1)',
    borderWidth: 1,
    borderColor: 'rgba(255,255,255,0.2)',
    alignItems: 'center',
    marginRight: 12,
  },
  secondaryBtnText: {
    color: '#ffffff',
    fontSize: 12,
    fontWeight: '800',
    letterSpacing: 1,
  },
  primaryBtn: {
    flex: 1.4,
    paddingVertical: 14,
    borderRadius: 25,
    backgroundColor: '#4facfe',
    alignItems: 'center',
  },
  primaryBtnText: {
    color: '#ffffff',
    fontSize: 12,
    fontWeight: '900',
    letterSpacing: 1,
  },
});
