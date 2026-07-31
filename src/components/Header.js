import React from 'react';
import { View, Text, StyleSheet, TouchableOpacity, SafeAreaView } from 'react-native';

export default function Header({ coins = 0, currentSong = {}, diffKey = 'normal', onToggleDiff, onOpenSongs, onOpenShop }) {
  const songTitle = currentSong?.title || 'Sunflower';
  const songComposer = currentSong?.composer || 'Post Malone & Swae Lee';

  const diffColors = {
    easy: '#1dd1a1',
    normal: '#48dbfb',
    hard: '#ff6b6b',
  };

  const diffColor = diffColors[diffKey] || '#48dbfb';

  return (
    <View style={styles.container}>
      <TouchableOpacity style={styles.songSelectorBtn} onPress={onOpenSongs} activeOpacity={0.8}>
        <Text style={styles.songTag}>🎵 TRACK</Text>
        <Text style={styles.songTitle} numberOfLines={1}>{songTitle}</Text>
        <Text style={styles.songComposer} numberOfLines={1}>{songComposer}</Text>
      </TouchableOpacity>

      <View style={styles.rightActions}>
        <TouchableOpacity 
          style={[styles.diffBtn, { borderColor: diffColor, backgroundColor: diffColor + '22' }]} 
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

const styles = StyleSheet.create({
  safeArea: {
    backgroundColor: '#070710',
  },
  container: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    paddingHorizontal: 16,
    paddingVertical: 10,
    backgroundColor: '#0c0c1a',
    borderBottomWidth: 1,
    borderBottomColor: 'rgba(255,255,255,0.1)',
  },
  songSelectorBtn: {
    flex: 1,
    paddingRight: 12,
  },
  songTag: {
    color: '#48dbfb',
    fontSize: 10,
    fontWeight: '800',
    letterSpacing: 1.5,
  },
  songTitle: {
    color: '#ffffff',
    fontSize: 16,
    fontWeight: '900',
    marginTop: 1,
  },
  songComposer: {
    color: 'rgba(255,255,255,0.5)',
    fontSize: 11,
    fontWeight: '600',
  },
  rightActions: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
  },
  diffBtn: {
    paddingHorizontal: 9,
    paddingVertical: 5,
    borderRadius: 16,
    borderWidth: 1,
  },
  diffText: {
    fontSize: 10,
    fontWeight: '900',
    letterSpacing: 1,
  },
  shopBtn: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 4,
    backgroundColor: 'rgba(115,103,240,0.2)',
    borderColor: 'rgba(115,103,240,0.4)',
    borderWidth: 1,
    paddingHorizontal: 10,
    paddingVertical: 6,
    borderRadius: 20,
  },
  shopIcon: {
    fontSize: 12,
  },
  shopText: {
    color: '#7367f0',
    fontSize: 11,
    fontWeight: '800',
    letterSpacing: 1,
  },
  coinPill: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 4,
    backgroundColor: 'rgba(255,209,102,0.15)',
    borderColor: 'rgba(255,209,102,0.3)',
    borderWidth: 1,
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 20,
  },
  coinIcon: {
    fontSize: 13,
  },
  coinVal: {
    color: '#ffd166',
    fontSize: 13,
    fontWeight: '800',
  },
});
