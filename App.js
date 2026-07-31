import React, { useState, useEffect } from 'react';
import { StyleSheet, View, StatusBar, SafeAreaView } from 'react-native';
import Header from './src/components/Header';
import SongSelectModal from './src/components/SongSelectModal';
import ShopModal from './src/components/ShopModal';
import GameOverModal from './src/components/GameOverModal';
import GameCanvas from './src/components/GameCanvas';
import { SONGS } from './src/data/songs';
import { SKINS } from './src/data/skins';
import { StorageService } from './src/utils/storage';

export default function App() {
  const [coins, setCoins] = useState(100);
  const [currentSong, setCurrentSong] = useState(SONGS[0]);
  const [unlockedSongs, setUnlockedSongs] = useState(['sunflower']);
  const [selectedSkin, setSelectedSkin] = useState('neon');
  const [unlockedSkins, setUnlockedSkins] = useState(['neon']);
  const [diffKey, setDiffKey] = useState('normal');

  const [showSongsModal, setShowSongsModal] = useState(false);
  const [showShopModal, setShowShopModal] = useState(false);
  const [showGameOverModal, setShowGameOverModal] = useState(false);

  const [gameStats, setGameStats] = useState(null);
  const [bestScore, setBestScore] = useState(0);
  const [isNewBest, setIsNewBest] = useState(false);
  const [gameKey, setGameKey] = useState(0); // forces canvas reset on play again

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    const c = await StorageService.getCoins();
    const uSongs = await StorageService.getUnlockedSongs();
    const uSkins = await StorageService.getUnlockedSkins();
    const sSkin = await StorageService.getSelectedSkin();
    const bScore = await StorageService.getBestScore(currentSong.id, diffKey);

    setCoins(c);
    setUnlockedSongs(uSongs);
    setUnlockedSkins(uSkins);
    setSelectedSkin(sSkin);
    setBestScore(bScore);
  };

  const handleSelectSong = async (song) => {
    setCurrentSong(song);
    setShowSongsModal(false);
    const bScore = await StorageService.getBestScore(song.id, diffKey);
    setBestScore(bScore);
    setGameKey(prev => prev + 1);
  };

  const handleUnlockSong = async (song) => {
    if (coins < song.price) return;
    const remainingCoins = await StorageService.deductCoins(song.price);
    if (remainingCoins !== false) {
      setCoins(remainingCoins);
      const updatedUnlocked = await StorageService.unlockSong(song.id);
      setUnlockedSongs(updatedUnlocked);
      handleSelectSong(song);
    }
  };

  const handleSelectSkin = async (skinId) => {
    setSelectedSkin(skinId);
    await StorageService.setSelectedSkin(skinId);
    setShowShopModal(false);
    setGameKey(prev => prev + 1);
  };

  const handleUnlockSkin = async (skin) => {
    if (coins < skin.price) return;
    const remainingCoins = await StorageService.deductCoins(skin.price);
    if (remainingCoins !== false) {
      setCoins(remainingCoins);
      const updatedUnlocked = await StorageService.unlockSkin(skin.id);
      setUnlockedSkins(updatedUnlocked);
      handleSelectSkin(skin.id);
    }
  };

  const handleGameOver = async (stats) => {
    const newRecord = await StorageService.saveBestScore(currentSong.id, diffKey, stats.score);
    setIsNewBest(newRecord);

    if (stats.coinsEarned > 0) {
      const updatedCoins = await StorageService.addCoins(stats.coinsEarned);
      setCoins(updatedCoins);
    }

    const updatedBest = await StorageService.getBestScore(currentSong.id, diffKey);
    setBestScore(updatedBest);
    setGameStats(stats);
    setShowGameOverModal(true);
  };

  const handleToggleDiff = async () => {
    const diffs = ['easy', 'normal', 'hard'];
    const nextDiff = diffs[(diffs.indexOf(diffKey) + 1) % diffs.length];
    setDiffKey(nextDiff);
    const bScore = await StorageService.getBestScore(currentSong.id, nextDiff);
    setBestScore(bScore);
    setGameKey(prev => prev + 1);
  };

  const handleRestart = () => {
    setShowGameOverModal(false);
    setGameKey(prev => prev + 1);
  };

  return (
    <SafeAreaView style={styles.container}>
      <StatusBar barStyle="light-content" backgroundColor="#070710" />

      <Header
        coins={coins}
        currentSong={currentSong}
        diffKey={diffKey}
        onToggleDiff={handleToggleDiff}
        onOpenSongs={() => setShowSongsModal(true)}
        onOpenShop={() => setShowShopModal(true)}
      />

      <View style={styles.gameWrapper}>
        <GameCanvas
          key={gameKey}
          song={currentSong}
          diffKey={diffKey}
          skinId={selectedSkin}
          onGameOver={handleGameOver}
        />
      </View>

      <SongSelectModal
        visible={showSongsModal}
        currentSong={currentSong}
        unlockedSongs={unlockedSongs}
        coins={coins}
        onClose={() => setShowSongsModal(false)}
        onSelectSong={handleSelectSong}
        onUnlockSong={handleUnlockSong}
      />

      <ShopModal
        visible={showShopModal}
        selectedSkin={selectedSkin}
        unlockedSkins={unlockedSkins}
        coins={coins}
        onClose={() => setShowShopModal(false)}
        onSelectSkin={handleSelectSkin}
        onUnlockSkin={handleUnlockSkin}
      />

      <GameOverModal
        visible={showGameOverModal}
        stats={gameStats}
        song={currentSong}
        diffKey={diffKey}
        bestScore={bestScore}
        isNewBest={isNewBest}
        onRestart={handleRestart}
        onChangeSong={() => {
          setShowGameOverModal(false);
          setShowSongsModal(true);
        }}
      />
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#05050a',
  },
  gameWrapper: {
    flex: 1,
  },
});
