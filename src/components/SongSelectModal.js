import React, { useEffect, useState } from 'react';
import { Modal, View, Text, StyleSheet, FlatList, TouchableOpacity } from 'react-native';
import { SONGS } from '../data/songs';
import { StorageService } from '../utils/storage';

const CATEGORIES = ['ALL', 'POP', 'CLASSICAL', 'EDM', 'GAMING'];

export default function SongSelectModal({ visible, currentSong, unlockedSongs, coins, diffKey = 'normal', onClose, onSelectSong, onUnlockSong }) {
  const [songScores, setSongScores] = useState({});
  const [selectedCategory, setSelectedCategory] = useState('ALL');

  useEffect(() => {
    if (visible) {
      loadScores();
    }
  }, [visible, diffKey]);

  const loadScores = async () => {
    const scores = {};
    for (const song of SONGS) {
      const score = await StorageService.getBestScore(song.id, diffKey);
      scores[song.id] = score;
    }
    setSongScores(scores);
  };

  const calculateBadges = (score) => {
    if (score >= 4000) return '👑👑👑';
    if (score >= 3000) return '👑👑';
    if (score >= 2200) return '👑';
    if (score >= 1500) return '⭐⭐⭐';
    if (score >= 900) return '⭐⭐';
    if (score >= 400) return '⭐';
    return '';
  };

  const filteredSongs = SONGS.filter(song => {
    if (selectedCategory === 'ALL') return true;
    const cat = (song.genre || '').toUpperCase();
    if (selectedCategory === 'POP') return cat.includes('POP');
    if (selectedCategory === 'CLASSICAL') return cat.includes('CLASSICAL') || cat.includes('MASTERPIECE');
    if (selectedCategory === 'EDM') return cat.includes('EDM') || cat.includes('PARTY');
    if (selectedCategory === 'GAMING') return cat.includes('GAMING') || cat.includes('SYNTH');
    return true;
  });

  const renderItem = ({ item }) => {
    const isSelected = item.id === (currentSong?.id || '');
    const isUnlocked = unlockedSongs.includes(item.id);
    const bestScore = songScores[item.id] || 0;
    const badges = calculateBadges(bestScore);

    return (
      <TouchableOpacity
        style={[
          styles.card,
          isSelected && styles.cardSelected,
          !isUnlocked && styles.cardLocked
        ]}
        activeOpacity={0.85}
        onPress={() => {
          if (isUnlocked) {
            onSelectSong(item);
          } else {
            onUnlockSong(item);
          }
        }}
      >
        <View style={styles.cardHeader}>
          <View style={[styles.genreBadge, { backgroundColor: 'rgba(255,255,255,0.08)', borderColor: item.color || '#48dbfb' }]}>
            <Text style={[styles.genreText, { color: item.accent || '#48dbfb' }]}>{(item.genre || 'POP').toUpperCase()}</Text>
          </View>
          <Text style={styles.starsText}>{badges || '⭐⭐⭐'}</Text>
        </View>

        <Text style={styles.titleText}>{item.title}</Text>
        <Text style={styles.composerText}>{item.composer}</Text>

        <View style={styles.metaRow}>
          <Text style={styles.bpmText}>⚡ {item.bpm} BPM</Text>
          {bestScore > 0 && (
            <Text style={styles.scoreText}>🏆 BEST: {bestScore.toLocaleString()}</Text>
          )}
        </View>

        <View style={styles.cardFooter}>
          {isUnlocked ? (
            <View style={[styles.statusBadge, isSelected ? styles.badgeActive : styles.badgeUnlocked]}>
              <Text style={styles.statusText}>{isSelected ? 'PLAYING NOW' : 'SELECT TRACK'}</Text>
            </View>
          ) : (
            <View style={styles.unlockBtn}>
              <Text style={styles.unlockText}>UNLOCK 🪙 {item.price}</Text>
            </View>
          )}
        </View>
      </TouchableOpacity>
    );
  };

  return (
    <Modal visible={visible} animationType="slide" transparent={true} onRequestClose={onClose}>
      <View style={styles.overlay}>
        <View style={styles.modalCard}>
          <View style={styles.topBar}>
            <View>
              <Text style={styles.headerTitle}>Song Select</Text>
              <Text style={styles.headerSub}>Magic Tiles Catalog • {diffKey.toUpperCase()}</Text>
            </View>
            <TouchableOpacity style={styles.closeBtn} onPress={onClose}>
              <Text style={styles.closeBtnText}>✕</Text>
            </TouchableOpacity>
          </View>

          {/* Category Tabs */}
          <View style={styles.categoryRow}>
            {CATEGORIES.map(cat => (
              <TouchableOpacity
                key={cat}
                style={[styles.categoryTab, selectedCategory === cat && styles.categoryTabActive]}
                onPress={() => setSelectedCategory(cat)}
              >
                <Text style={[styles.categoryTabText, selectedCategory === cat && styles.categoryTabTextActive]}>
                  {cat}
                </Text>
              </TouchableOpacity>
            ))}
          </View>

          <FlatList
            data={filteredSongs}
            keyExtractor={(item) => item.id}
            renderItem={renderItem}
            contentContainerStyle={styles.listContainer}
            showsVerticalScrollIndicator={false}
          />
        </View>
      </View>
    </Modal>
  );
}

const styles = StyleSheet.create({
  overlay: {
    flex: 1,
    backgroundColor: 'rgba(5, 5, 12, 0.95)',
    justifyContent: 'flex-end',
  },
  modalCard: {
    flex: 1,
    backgroundColor: '#0d0d1e',
    borderTopLeftRadius: 28,
    borderTopRightRadius: 28,
    paddingTop: 20,
    paddingHorizontal: 20,
  },
  topBar: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 12,
    paddingBottom: 12,
    borderBottomWidth: 1,
    borderBottomColor: 'rgba(255,255,255,0.1)',
  },
  headerTitle: {
    color: '#ffffff',
    fontSize: 22,
    fontWeight: '900',
    letterSpacing: 1,
  },
  headerSub: {
    color: 'rgba(255,255,255,0.5)',
    fontSize: 12,
    fontWeight: '600',
    marginTop: 2,
  },
  closeBtn: {
    width: 36,
    height: 36,
    borderRadius: 18,
    backgroundColor: 'rgba(255,255,255,0.12)',
    justifyContent: 'center',
    alignItems: 'center',
  },
  closeBtnText: {
    color: '#ffffff',
    fontSize: 16,
    fontWeight: '800',
  },
  categoryRow: {
    flexDirection: 'row',
    marginBottom: 16,
  },
  categoryTab: {
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 16,
    backgroundColor: 'rgba(255,255,255,0.06)',
    marginRight: 8,
  },
  categoryTabActive: {
    backgroundColor: '#4facfe',
  },
  categoryTabText: {
    color: 'rgba(255,255,255,0.6)',
    fontSize: 10,
    fontWeight: '800',
  },
  categoryTabTextActive: {
    color: '#ffffff',
  },
  listContainer: {
    paddingBottom: 40,
  },
  card: {
    backgroundColor: 'rgba(255,255,255,0.04)',
    borderRadius: 20,
    padding: 16,
    borderWidth: 1,
    borderColor: 'rgba(255,255,255,0.12)',
    marginBottom: 14,
  },
  cardSelected: {
    backgroundColor: 'rgba(79, 172, 254, 0.15)',
    borderColor: '#4facfe',
    borderWidth: 2,
  },
  cardLocked: {
    opacity: 0.85,
  },
  cardHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 8,
  },
  genreBadge: {
    paddingHorizontal: 8,
    paddingVertical: 3,
    borderRadius: 10,
    borderWidth: 1,
  },
  genreText: {
    fontSize: 9,
    fontWeight: '900',
    letterSpacing: 1,
  },
  starsText: {
    fontSize: 12,
  },
  titleText: {
    color: '#ffffff',
    fontSize: 18,
    fontWeight: '900',
  },
  composerText: {
    color: 'rgba(255,255,255,0.6)',
    fontSize: 13,
    fontWeight: '600',
    marginTop: 2,
  },
  metaRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginTop: 8,
  },
  bpmText: {
    color: 'rgba(255,255,255,0.45)',
    fontSize: 11,
    fontWeight: '700',
  },
  scoreText: {
    color: '#ffd166',
    fontSize: 11,
    fontWeight: '800',
  },
  cardFooter: {
    marginTop: 12,
    alignItems: 'flex-end',
  },
  statusBadge: {
    paddingHorizontal: 14,
    paddingVertical: 6,
    borderRadius: 16,
  },
  badgeActive: {
    backgroundColor: '#4facfe',
  },
  badgeUnlocked: {
    backgroundColor: 'rgba(255,255,255,0.15)',
  },
  statusText: {
    color: '#ffffff',
    fontSize: 11,
    fontWeight: '800',
    letterSpacing: 1,
  },
  unlockBtn: {
    backgroundColor: 'rgba(255,209,102,0.2)',
    borderColor: '#ffd166',
    borderWidth: 1,
    paddingHorizontal: 14,
    paddingVertical: 6,
    borderRadius: 16,
  },
  unlockText: {
    color: '#ffd166',
    fontSize: 12,
    fontWeight: '900',
    letterSpacing: 1,
  },
});
