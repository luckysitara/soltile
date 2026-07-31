import React, { useState } from 'react';
import { Modal, View, Text, StyleSheet, TouchableOpacity, SafeAreaView } from 'react-native';
import { getRandomRival } from '../utils/battleRivals';

export default function BattleModal({ visible, song, diffKey = 'normal', onClose, onStartBattle }) {
  const [rival, setRival] = useState(() => getRandomRival());

  const handleReroll = () => {
    setRival(getRandomRival());
  };

  if (!song) return null;

  return (
    <Modal visible={visible} animationType="slide" transparent={true} onRequestClose={onClose}>
      <SafeAreaView style={styles.overlay}>
        <View style={styles.card}>
          <View style={styles.topHeader}>
            <Text style={styles.badgeText}>⚔️ 1v1 RHYTHM BATTLE</Text>
            <TouchableOpacity style={styles.closeBtn} onPress={onClose}>
              <Text style={styles.closeBtnText}>✕</Text>
            </TouchableOpacity>
          </View>

          <Text style={styles.titleText}>Matchmaking Opponent</Text>
          <Text style={styles.songText}>{song.title} • {diffKey.toUpperCase()}</Text>

          <View style={styles.versusRow}>
            <View style={styles.playerBox}>
              <Text style={styles.avatar}>😎</Text>
              <Text style={styles.name}>YOU</Text>
              <Text style={styles.rank}>Challenger</Text>
            </View>

            <View style={styles.vsCircle}>
              <Text style={styles.vsText}>VS</Text>
            </View>

            <View style={styles.playerBox}>
              <Text style={styles.avatar}>{rival.avatar}</Text>
              <Text style={styles.name}>{rival.name}</Text>
              <Text style={[styles.rank, { color: '#ff9ff3' }]}>{rival.rank}</Text>
            </View>
          </View>

          <View style={styles.rewardCard}>
            <Text style={styles.rewardLabel}>VICTORY PRIZE</Text>
            <Text style={styles.rewardVal}>🪙 150 COINS + 🏆 1 WIN</Text>
          </View>

          <View style={styles.actionRow}>
            <TouchableOpacity style={styles.rerollBtn} onPress={handleReroll}>
              <Text style={styles.rerollText}>🔄 NEXT RIVAL</Text>
            </TouchableOpacity>

            <TouchableOpacity style={styles.startBtn} onPress={() => onStartBattle(rival)}>
              <Text style={styles.startText}>READY & BATTLE</Text>
            </TouchableOpacity>
          </View>
        </View>
      </SafeAreaView>
    </Modal>
  );
}

const styles = StyleSheet.create({
  overlay: {
    flex: 1,
    backgroundColor: 'rgba(5, 5, 12, 0.95)',
    justifyContent: 'center',
    alignItems: 'center',
    padding: 20,
  },
  card: {
    width: '100%',
    maxWidth: 400,
    backgroundColor: '#0d0d1e',
    borderRadius: 28,
    borderWidth: 1,
    borderColor: 'rgba(255,255,255,0.15)',
    padding: 22,
    alignItems: 'center',
  },
  topHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    width: '100%',
    marginBottom: 12,
  },
  badgeText: {
    color: '#ff9f43',
    fontSize: 11,
    fontWeight: '900',
    letterSpacing: 1.5,
  },
  closeBtn: {
    width: 32,
    height: 32,
    borderRadius: 16,
    backgroundColor: 'rgba(255,255,255,0.1)',
    justifyContent: 'center',
    alignItems: 'center',
  },
  closeBtnText: {
    color: '#ffffff',
    fontSize: 14,
    fontWeight: '800',
  },
  titleText: {
    color: '#ffffff',
    fontSize: 22,
    fontWeight: '900',
  },
  songText: {
    color: 'rgba(255,255,255,0.5)',
    fontSize: 12,
    fontWeight: '600',
    marginTop: 3,
    marginBottom: 24,
  },
  versusRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    width: '100%',
    marginBottom: 24,
  },
  playerBox: {
    flex: 1,
    alignItems: 'center',
    backgroundColor: 'rgba(255,255,255,0.04)',
    paddingVertical: 14,
    borderRadius: 20,
    borderWidth: 1,
    borderColor: 'rgba(255,255,255,0.08)',
  },
  avatar: {
    fontSize: 36,
    marginBottom: 6,
  },
  name: {
    color: '#ffffff',
    fontSize: 13,
    fontWeight: '900',
  },
  rank: {
    color: '#48dbfb',
    fontSize: 10,
    fontWeight: '800',
    marginTop: 2,
  },
  vsCircle: {
    width: 44,
    height: 44,
    borderRadius: 22,
    backgroundColor: '#ff4757',
    justifyContent: 'center',
    alignItems: 'center',
    marginHorizontal: 8,
    shadowColor: '#ff4757',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.5,
    shadowRadius: 8,
    elevation: 4,
  },
  vsText: {
    color: '#ffffff',
    fontSize: 14,
    fontWeight: '900',
    fontStyle: 'italic',
  },
  rewardCard: {
    width: '100%',
    backgroundColor: 'rgba(255,209,102,0.12)',
    borderColor: 'rgba(255,209,102,0.3)',
    borderWidth: 1,
    paddingVertical: 10,
    borderRadius: 18,
    alignItems: 'center',
    marginBottom: 24,
  },
  rewardLabel: {
    color: 'rgba(255,209,102,0.7)',
    fontSize: 9,
    fontWeight: '800',
    letterSpacing: 1.5,
  },
  rewardVal: {
    color: '#ffd166',
    fontSize: 14,
    fontWeight: '900',
    marginTop: 2,
  },
  actionRow: {
    flexDirection: 'row',
    width: '100%',
  },
  rerollBtn: {
    flex: 1,
    paddingVertical: 14,
    borderRadius: 25,
    backgroundColor: 'rgba(255,255,255,0.1)',
    alignItems: 'center',
    marginRight: 10,
  },
  rerollText: {
    color: '#ffffff',
    fontSize: 11,
    fontWeight: '800',
  },
  startBtn: {
    flex: 1.4,
    paddingVertical: 14,
    borderRadius: 25,
    backgroundColor: '#ff4757',
    alignItems: 'center',
  },
  startText: {
    color: '#ffffff',
    fontSize: 11,
    fontWeight: '900',
    letterSpacing: 1,
  },
});
