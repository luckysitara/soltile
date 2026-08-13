import React, { useState, useEffect } from 'react';
import { StyleSheet, View, Text, StatusBar } from 'react-native';
import Header from './src/components/Header';
import SongSelectModal from './src/components/SongSelectModal';
import ShopModal from './src/components/ShopModal';
import GameOverModal from './src/components/GameOverModal';
import BattleModal from './src/components/BattleModal';
import GameCanvas from './src/components/GameCanvas';
import { SONGS } from './src/data/songs';
import { SKINS } from './src/data/skins';
import { StorageService } from './src/utils/storage';

class ErrorBoundary extends React.Component {
  constructor(props) {
    super(props);
    this.state = { hasError: false, error: null, errorInfo: null };
  }

  static getDerivedStateFromError(error) {
    return { hasError: true, error };
  }

  componentDidCatch(error, errorInfo) {
    this.setState({ errorInfo });
  }

  render() {
    if (this.state.hasError) {
      return (
        <View style={{ flex: 1, backgroundColor: '#05050a', padding: 24, justifyContent: 'center', alignItems: 'center' }}>
          <Text style={{ color: '#ff4757', fontSize: 22, fontWeight: '900', marginBottom: 12 }}>⚠️ Diagnostic Notice</Text>
          <Text style={{ color: '#ffffff', fontSize: 14, fontWeight: '700', marginBottom: 16, textAlign: 'center' }}>
            {this.state.error ? this.state.error.toString() : 'Unknown Exception'}
          </Text>
          <Text style={{ color: 'rgba(255,255,255,0.6)', fontSize: 11, textAlign: 'left' }}>
            {this.state.errorInfo ? JSON.stringify(this.state.errorInfo.componentStack) : ''}
          </Text>
        </View>
      );
    }
    return this.props.children;
  }
}

export default function App() {
  return (
    <ErrorBoundary>
      <MainApp />
    </ErrorBoundary>
  );
}

function MainApp() {
  const [coins, setCoins] = useState(250);
  const [currentSong, setCurrentSong] = useState(SONGS[0]);
  const [unlockedSongs, setUnlockedSongs] = useState(['sunflower']);
  const [selectedSkin, setSelectedSkin] = useState('neon');
  const [unlockedSkins, setUnlockedSkins] = useState(['neon']);
  const [diffKey, setDiffKey] = useState('normal');

  const [showSongsModal, setShowSongsModal] = useState(false);
  const [showShopModal, setShowShopModal] = useState(false);
  const [showGameOverModal, setShowGameOverModal] = useState(false);
  const [showBattleModal, setShowBattleModal] = useState(false);

  const [activeBattleRival, setActiveBattleRival] = useState(null);
  const [gameStats, setGameStats] = useState(null);
  const [bestScore, setBestScore] = useState(0);
  const [isNewBest, setIsNewBest] = useState(false);
  const [gameKey, setGameKey] = useState(0);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      const c = await StorageService.getCoins();
      const uSongs = await StorageService.getUnlockedSongs();
      const uSkins = await StorageService.getUnlockedSkins();
      const sSkin = await StorageService.getSelectedSkin();
      const songId = currentSong?.id || 'sunflower';
      const bScore = await StorageService.getBestScore(songId, diffKey);

      setCoins(c || 250);
      setUnlockedSongs(uSongs || ['sunflower']);
      setUnlockedSkins(uSkins || ['neon']);
      setSelectedSkin(sSkin || 'neon');
      setBestScore(bScore || 0);
    } catch (e) {}
  };

  const handleSelectSong = async (song) => {
    setCurrentSong(song);
    setShowSongsModal(false);
    const bScore = await StorageService.getBestScore(song.id, diffKey);
    setBestScore(bScore);
    setActiveBattleRival(null);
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

  const handleStartBattle = (rival) => {
    setActiveBattleRival(rival);
    setShowBattleModal(false);
    setGameKey(prev => prev + 1);
  };

  const handleGameOver = async (stats) => {
    let bonusCoins = stats.coinsEarned || 0;
    if (activeBattleRival) {
      const isWin = stats.score > (activeBattleRival.baseAccuracy * 35);
      if (isWin) {
        bonusCoins += 150;
        await StorageService.recordBattleWin();
      }
    }

    const newRecord = await StorageService.saveBestScore(currentSong.id, diffKey, stats.score);
    setIsNewBest(newRecord);

    if (bonusCoins > 0) {
      const updatedCoins = await StorageService.addCoins(bonusCoins);
      setCoins(updatedCoins);
    }

    const updatedBest = await StorageService.getBestScore(currentSong.id, diffKey);
    setBestScore(updatedBest);
    setGameStats({ ...stats, coinsEarned: bonusCoins });
    setShowGameOverModal(true);
  };

  const handleRevive = async () => {
    if (coins < 50) return;
    const remainingCoins = await StorageService.deductCoins(50);
    if (remainingCoins !== false) {
      setCoins(remainingCoins);
      setShowGameOverModal(false);
      setGameKey(prev => prev + 1);
    }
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
    <View style={styles.container}>
      <StatusBar barStyle="light-content" backgroundColor="transparent" translucent={true} />

      <Header
        coins={coins}
        currentSong={currentSong}
        diffKey={diffKey}
        onToggleDiff={handleToggleDiff}
        onOpenSongs={() => setShowSongsModal(true)}
        onOpenShop={() => setShowShopModal(true)}
        onOpenBattle={() => setShowBattleModal(true)}
      />

      <View style={styles.gameWrapper}>
        <GameCanvas
          key={gameKey}
          song={currentSong}
          diffKey={diffKey}
          skinId={selectedSkin}
          battleRival={activeBattleRival}
          onGameOver={handleGameOver}
        />
      </View>

      <SongSelectModal
        visible={showSongsModal}
        currentSong={currentSong}
        unlockedSongs={unlockedSongs}
        coins={coins}
        diffKey={diffKey}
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

      <BattleModal
        visible={showBattleModal}
        song={currentSong}
        diffKey={diffKey}
        onClose={() => setShowBattleModal(false)}
        onStartBattle={handleStartBattle}
      />

      <GameOverModal
        visible={showGameOverModal}
        stats={gameStats}
        song={currentSong}
        coins={coins}
        diffKey={diffKey}
        bestScore={bestScore}
        isNewBest={isNewBest}
        battleRival={activeBattleRival}
        onRestart={handleRestart}
        onRevive={handleRevive}
        onChangeSong={() => {
          setShowGameOverModal(false);
          setShowSongsModal(true);
        }}
      />
    </View>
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
