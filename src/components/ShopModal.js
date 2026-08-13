import React from 'react';
import { Modal, View, Text, StyleSheet, FlatList, TouchableOpacity } from 'react-native';
import { SKINS } from '../data/skins';

export default function ShopModal({ visible, selectedSkin, unlockedSkins, coins, onClose, onSelectSkin, onUnlockSkin }) {
  const renderItem = ({ item }) => {
    const isEquipped = item.id === selectedSkin;
    const isUnlocked = unlockedSkins.includes(item.id);

    return (
      <TouchableOpacity
        style={[
          styles.card,
          isEquipped && styles.cardEquipped,
        ]}
        activeOpacity={0.85}
        onPress={() => {
          if (isUnlocked) {
            onSelectSkin(item.id);
          } else {
            onUnlockSkin(item);
          }
        }}
      >
        <View style={styles.topRow}>
          <View style={styles.colorPreviewRow}>
            <View style={[styles.colorBox, { backgroundColor: item.accent, shadowColor: item.accent }]} />
            <View>
              <Text style={styles.skinName}>{item.name}</Text>
              <Text style={styles.descText}>{item.desc}</Text>
            </View>
          </View>
        </View>

        {/* Mini Visual Preview of Tile and Fever Aura */}
        <View style={styles.visualPreviewBox}>
          <View style={[styles.feverPreview, { backgroundColor: item.feverAura }]} />
          <View style={[styles.miniTile, { backgroundColor: item.accent, borderColor: '#ffffff' }]}>
            <Text style={styles.miniTileText}>♫</Text>
          </View>
          <Text style={styles.previewLabel}>TILE & AURA PREVIEW</Text>
        </View>

        <View style={styles.cardFooter}>
          {isUnlocked ? (
            <View style={[styles.statusBadge, isEquipped ? styles.badgeEquipped : styles.badgeUnlocked]}>
              <Text style={styles.statusText}>{isEquipped ? 'EQUIPPED' : 'EQUIP SKIN'}</Text>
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
              <Text style={styles.headerTitle}>Skin Store</Text>
              <Text style={styles.headerSub}>Customize your tiles & fever aura</Text>
            </View>
            <TouchableOpacity style={styles.closeBtn} onPress={onClose}>
              <Text style={styles.closeBtnText}>✕</Text>
            </TouchableOpacity>
          </View>

          <View style={styles.coinHeader}>
            <Text style={styles.coinText}>BALANCE: 🪙 {coins.toLocaleString()}</Text>
          </View>

          <FlatList
            data={SKINS}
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
  coinHeader: {
    backgroundColor: 'rgba(255,209,102,0.12)',
    borderColor: 'rgba(255,209,102,0.3)',
    borderWidth: 1,
    paddingVertical: 8,
    paddingHorizontal: 14,
    borderRadius: 16,
    alignItems: 'center',
    marginBottom: 16,
  },
  coinText: {
    color: '#ffd166',
    fontSize: 13,
    fontWeight: '900',
    letterSpacing: 1,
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
  cardEquipped: {
    backgroundColor: 'rgba(115,103,240,0.15)',
    borderColor: '#7367f0',
    borderWidth: 2,
  },
  topRow: {
    marginBottom: 10,
  },
  colorPreviewRow: {
    flexDirection: 'row',
    alignItems: 'center',
  },
  colorBox: {
    width: 24,
    height: 24,
    borderRadius: 12,
    borderWidth: 2,
    borderColor: '#ffffff',
    marginRight: 12,
    elevation: 4,
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.8,
    shadowRadius: 4,
  },
  skinName: {
    color: '#ffffff',
    fontSize: 17,
    fontWeight: '900',
  },
  descText: {
    color: 'rgba(255,255,255,0.6)',
    fontSize: 12,
    fontWeight: '600',
    marginTop: 2,
  },
  visualPreviewBox: {
    position: 'relative',
    height: 48,
    backgroundColor: 'rgba(0,0,0,0.3)',
    borderRadius: 12,
    overflow: 'hidden',
    justifyContent: 'center',
    alignItems: 'center',
    marginTop: 6,
    borderWidth: 1,
    borderColor: 'rgba(255,255,255,0.08)',
  },
  feverPreview: {
    ...StyleSheet.absoluteFillObject,
  },
  miniTile: {
    width: 60,
    height: 28,
    borderRadius: 6,
    borderWidth: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  miniTileText: {
    color: '#ffffff',
    fontSize: 12,
    fontWeight: 'bold',
  },
  previewLabel: {
    position: 'absolute',
    bottom: 2,
    right: 8,
    color: 'rgba(255,255,255,0.35)',
    fontSize: 8,
    fontWeight: '900',
    letterSpacing: 1,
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
  badgeEquipped: {
    backgroundColor: '#7367f0',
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
