import AsyncStorage from '@react-native-async-storage/async-storage';

const KEYS = {
  COINS: 'magictiles_coins',
  UNLOCKED_SONGS: 'magictiles_unlocked_songs',
  UNLOCKED_SKINS: 'magictiles_unlocked_skins',
  SELECTED_SKIN: 'magictiles_selected_skin',
  SCORES: 'magictiles_scores_',
  STARS: 'magictiles_stars_',
  CROWNS: 'magictiles_crowns_',
  BATTLE_WINS: 'magictiles_battle_wins'
};

export const StorageService = {
  async getCoins() {
    try {
      const val = await AsyncStorage.getItem(KEYS.COINS);
      return val ? parseInt(val, 10) : 250; // start with 250 bonus coins
    } catch (e) {
      return 250;
    }
  },

  async addCoins(amount) {
    try {
      const current = await this.getCoins();
      const updated = current + amount;
      await AsyncStorage.setItem(KEYS.COINS, updated.toString());
      return updated;
    } catch (e) {
      return 0;
    }
  },

  async deductCoins(amount) {
    try {
      const current = await this.getCoins();
      if (current < amount) return false;
      const updated = current - amount;
      await AsyncStorage.setItem(KEYS.COINS, updated.toString());
      return updated;
    } catch (e) {
      return false;
    }
  },

  async getUnlockedSongs() {
    try {
      const val = await AsyncStorage.getItem(KEYS.UNLOCKED_SONGS);
      return val ? JSON.parse(val) : ['sunflower'];
    } catch (e) {
      return ['sunflower'];
    }
  },

  async unlockSong(songId) {
    try {
      const unlocked = await this.getUnlockedSongs();
      if (!unlocked.includes(songId)) {
        unlocked.push(songId);
        await AsyncStorage.setItem(KEYS.UNLOCKED_SONGS, JSON.stringify(unlocked));
      }
      return unlocked;
    } catch (e) {
      return [];
    }
  },

  async getUnlockedSkins() {
    try {
      const val = await AsyncStorage.getItem(KEYS.UNLOCKED_SKINS);
      return val ? JSON.parse(val) : ['neon'];
    } catch (e) {
      return ['neon'];
    }
  },

  async unlockSkin(skinId) {
    try {
      const unlocked = await this.getUnlockedSkins();
      if (!unlocked.includes(skinId)) {
        unlocked.push(skinId);
        await AsyncStorage.setItem(KEYS.UNLOCKED_SKINS, JSON.stringify(unlocked));
      }
      return unlocked;
    } catch (e) {
      return [];
    }
  },

  async getSelectedSkin() {
    try {
      return (await AsyncStorage.getItem(KEYS.SELECTED_SKIN)) || 'neon';
    } catch (e) {
      return 'neon';
    }
  },

  async setSelectedSkin(skinId) {
    try {
      await AsyncStorage.setItem(KEYS.SELECTED_SKIN, skinId);
    } catch (e) {}
  },

  async getBestScore(songId, diffKey) {
    try {
      const val = await AsyncStorage.getItem(`${KEYS.SCORES}${songId}_${diffKey}`);
      return val ? parseInt(val, 10) : 0;
    } catch (e) {
      return 0;
    }
  },

  async saveBestScore(songId, diffKey, score, stars = 0, crowns = 0) {
    try {
      const current = await this.getBestScore(songId, diffKey);
      let isNew = false;
      if (score > current) {
        await AsyncStorage.setItem(`${KEYS.SCORES}${songId}_${diffKey}`, score.toString());
        isNew = true;
      }
      if (stars > 0) {
        const curStars = parseInt((await AsyncStorage.getItem(`${KEYS.STARS}${songId}_${diffKey}`)) || '0', 10);
        if (stars > curStars) await AsyncStorage.setItem(`${KEYS.STARS}${songId}_${diffKey}`, stars.toString());
      }
      if (crowns > 0) {
        const curCrowns = parseInt((await AsyncStorage.getItem(`${KEYS.CROWNS}${songId}_${diffKey}`)) || '0', 10);
        if (crowns > curCrowns) await AsyncStorage.setItem(`${KEYS.CROWNS}${songId}_${diffKey}`, crowns.toString());
      }
      return isNew;
    } catch (e) {
      return false;
    }
  },

  async getSongStars(songId, diffKey) {
    try {
      const val = await AsyncStorage.getItem(`${KEYS.STARS}${songId}_${diffKey}`);
      return val ? parseInt(val, 10) : 0;
    } catch (e) { return 0; }
  },

  async getSongCrowns(songId, diffKey) {
    try {
      const val = await AsyncStorage.getItem(`${KEYS.CROWNS}${songId}_${diffKey}`);
      return val ? parseInt(val, 10) : 0;
    } catch (e) { return 0; }
  },

  async getBattleWins() {
    try {
      const val = await AsyncStorage.getItem(KEYS.BATTLE_WINS);
      return val ? parseInt(val, 10) : 0;
    } catch (e) { return 0; }
  },

  async recordBattleWin() {
    try {
      const cur = await this.getBattleWins();
      const updated = cur + 1;
      await AsyncStorage.setItem(KEYS.BATTLE_WINS, updated.toString());
      return updated;
    } catch (e) { return 0; }
  }
};
