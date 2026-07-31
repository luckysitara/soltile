import React from 'react';
import { Modal, View, Text, StyleSheet, FlatList, TouchableOpacity, SafeAreaView } from 'react-native';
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
        <View style={styles.colorPreviewRow}>
          <View style={[styles.colorBox, { backgroundColor: item.accent }]} />
          <Text style={styles.skinName}>{item.name}</Text>
        </View>

        <Text style={styles.descText}>{item.desc}</Text>

        <View style={styles.cardFooter}>
          {isUnlocked ? (
            <View style={[styles.statusBadge, isEquipped ? styles.badgeEquipped : styles.badgeUnlocked]}>
              <Text style={styles.statusText}>{isEquipped ? 'EQUIPPED' : 'EQUIP'}</Text>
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
      <SafeAreaView style={styles.overlay}>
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
            <Text style={styles.coinText}>YOUR BALANCE: 🪙 {coins.toLocaleString()}</Text>
          </View>

          <FlatList
            data={SKINS}
            keyExtractor={(item) => item.id}
            renderItem={renderItem}
            contentContainerStyle={styles.listContainer}
            showsVerticalScrollIndicator={false}
          />
        </View>
      </SafeAreaView>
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
    backgroundColor: 'rgba(255,255,255,0.05)',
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
  colorPreviewRow: {
    flexDirection: 'row',
    alignItems: 'center',
    marginBottom: 6,
  },
  colorBox: {
    width: 18,
    height: 18,
    borderRadius: 9,
    borderWidth: 2,
    borderColor: '#ffffff',
    marginRight: 10,
  },
  skinName: {
    color: '#ffffff',
    fontSize: 18,
    fontWeight: '900',
  },
  descText: {
    color: 'rgba(255,255,255,0.6)',
    fontSize: 12,
    fontWeight: '600',
    marginTop: 2,
  },
  cardFooter: {
    marginTop: 14,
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
