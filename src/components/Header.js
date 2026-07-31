import React from 'react';
import { View, Text, StyleSheet, TouchableOpacity, Platform, StatusBar } from 'react-native';

export default function Header({ coins = 0, currentSong = {}, diffKey = 'normal', onToggleDiff, onOpenSongs, onOpenShop, onOpenBattle }) {
  const songTitle = currentSong?.title || 'Sunflower';
  const songComposer = currentSong?.composer || 'Post Malone & Swae Lee';

  const diffColors = {
    easy: '#1dd1a1',
    normal: '#48dbfb',
    hard: '#ff6b6b',
  };

  const diffBgColors = {
    easy: 'rgba(29, 209, 161, 0.2)',
    normal: 'rgba(72, 219, 251, 0.2)',
    hard: 'rgba(255, 107, 107, 0.2)',
  };

  const diffColor = diffColors[diffKey] || '#48dbfb';
  const diffBgColor = diffBgColors[diffKey] || 'rgba(72, 219, 251, 0.2)';

  return (
    <View style={styles.container}>
      <TouchableOpacity style={styles.songSelectorBtn} onPress={onOpenSongs} activeOpacity={0.8}>
        <Text style={styles.songTag}>🎵 TRACK</Text>
        <Text style={styles.songTitle} numberOfLines={1}>{songTitle}</Text>
        <Text style={styles.songComposer} numberOfLines={1}>{songComposer}</Text>
      </TouchableOpacity>

      <View style={styles.rightActions}>
        <TouchableOpacity style={styles.battleBtn} onPress={onOpenBattle} activeOpacity={0.8}>
          <Text style={styles.battleText}>⚔️ 1v1</Text>
        </TouchableOpacity>

        <TouchableOpacity 
          style={[styles.diffBtn, { borderColor: diffColor, backgroundColor: diffBgColor }]} 
          onPress={onToggleDiff} 
          activeOpacity={0.8}
        >
          <Text style={[styles.diffText, { color: diffColor }]}>{diffKey.toUpperCase()}</Text>
        </TouchableOpacity>

        <TouchableOpacity style={styles.shopBtn} onPress={onOpenShop} activeOpacity={0.8}>
          <Text style={styles.shopIcon}>🛍️</Text>
          <Text style={styles.shopText}>SHOP</Text>
        </TouchableOpacity>

        <View style={styles.coinPill}>
          <Text style={styles.coinIcon}>🪙</Text>
          <Text style={styles.coinVal}>{(coins || 0).toLocaleString()}</Text>
        </View>
      </View>
    </View>
  );
}

const statusBarHeight = Platform.OS === 'android' ? (StatusBar.currentHeight || 24) : 0;

const styles = StyleSheet.create({
  container: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    paddingHorizontal: 16,
    paddingTop: statusBarHeight + 12,
    paddingBottom: 12,
    backgroundColor: '#0c0c1e',
    borderBottomWidth: 1,
    borderBottomColor: 'rgba(255,255,255,0.08)',
  },
  songSelectorBtn: {
    flex: 1,
    paddingRight: 12,
    backgroundColor: 'rgba(255,255,255,0.04)',
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 14,
    borderWidth: 1,
    borderColor: 'rgba(255,255,255,0.08)',
  },
  songTag: {
    color: '#48dbfb',
    fontSize: 9,
    fontWeight: '900',
    letterSpacing: 1.5,
  },
  songTitle: {
    color: '#ffffff',
    fontSize: 15,
    fontWeight: '900',
    marginTop: 1,
  },
  songComposer: {
    color: 'rgba(255,255,255,0.5)',
    fontSize: 10,
    fontWeight: '600',
  },
  rightActions: {
    flexDirection: 'row',
    alignItems: 'center',
  },
  battleBtn: {
    backgroundColor: 'rgba(255,159,67,0.18)',
    borderColor: 'rgba(255,159,67,0.4)',
    borderWidth: 1,
    paddingHorizontal: 9,
    paddingVertical: 7,
    borderRadius: 16,
    marginRight: 5,
  },
  battleText: {
    color: '#ff9f43',
    fontSize: 10,
    fontWeight: '900',
    letterSpacing: 1,
  },
  diffBtn: {
    paddingHorizontal: 10,
    paddingVertical: 7,
    borderRadius: 16,
    borderWidth: 1,
    marginRight: 5,
  },
  diffText: {
    fontSize: 10,
    fontWeight: '900',
    letterSpacing: 1,
  },
  shopBtn: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: 'rgba(115,103,240,0.18)',
    borderColor: 'rgba(115,103,240,0.4)',
    borderWidth: 1,
    paddingHorizontal: 10,
    paddingVertical: 7,
    borderRadius: 16,
    marginRight: 5,
  },
  shopIcon: {
    fontSize: 11,
    marginRight: 3,
  },
  shopText: {
    color: '#7367f0',
    fontSize: 10,
    fontWeight: '900',
    letterSpacing: 1,
  },
  coinPill: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: 'rgba(255,209,102,0.15)',
    borderColor: 'rgba(255,209,102,0.35)',
    borderWidth: 1,
    paddingHorizontal: 10,
    paddingVertical: 7,
    borderRadius: 16,
  },
  coinIcon: {
    fontSize: 11,
  },
  coinVal: {
    color: '#ffd166',
    fontSize: 11,
    fontWeight: '900',
  },
});
