# Magic Tiles 3 (Solana Seeker Edition) 🎹✨

A high-performance, polished piano rhythm and music game built natively with **Android Jetpack Compose**, featuring low-latency polyphonic sound synthesis, 1v1 PvP rhythm battles, song catalog progression, custom keyboard & note visual themes, and **Solana Seeker / `.skr` wallet integration**.

---

## 🌟 Key Features

### 🎵 1. Real-Time Multi-Instrument Audio Synthesis
- **Zero-Latency Audio Engine**: Pure Kotlin/Android `AudioTrack` PCM multi-voice synthesizer generating realistic acoustic harmonics, ADSR envelopes, and note polyphony without relying on heavy external audio assets.
- **5 Selectable Sound Engines**:
  - 🎹 **Grand Piano**: Full resonance and natural acoustic decay.
  - ⚡ **EDM Synth**: Saturated saw/pulse waves with rich chorus.
  - 🔔 **Music Box**: Pure sine chimes with crystalline upper harmonics.
  - 👾 **8-Bit Retro**: Classic square-wave vintage arcade chiptune.
  - 🎸 **Acoustic Guitar**: Plucked string simulation with warm attack.

---

### 🎮 2. Gameplay Modes & Song Library
- **Classic Rhythm Mode**: 4-lane falling tile action with standard, hold, and rapid-tap bonus notes.
- **3 Difficulty Tiers**:
  - **Easy**: Relaxed scroll speed and forgiving hit windows.
  - **Medium**: Balanced note density with hold-note chords.
  - **Hard / Master**: High-velocity cascades and precision timing.
- **Endless Rush**: Accelerating tempo and infinite survival mode with multiplier combos (2x, 3x, 4x, Fever Mode).
- **Extensive Song Catalog**:
  - *Für Elise* (Beethoven)
  - *Canon in D* (Pachelbel)
  - *Moonlight Sonata* (Beethoven)
  - *Faded Echoes* (EDM/Pop)
  - *Megalovania* (Retro Chiptune)
  - *Turkish March* (Mozart)
  - *Clair de Lune* (Debussy)
  - *Spring Symphony* (Vivaldi)
  - *Astral Velocity* (High-speed Synthwave)

---

### ⚔️ 3. 1v1 PvP Battles & Live Competitions
- **Real-Time Rival Matchmaking**: Race against simulated opponents with dynamic scoring, mistake probability, and live combo multipliers.
- **Interactive Emoji Taunts**: Send and receive live expressive reactions during battles (😎, 🔥, 💥, 👏, 😱).
- **Match Rewards**: Wager coins, earn trophies, and climb the Global Leaderboards.

---

### 🪐 4. Solana Seeker & `.skr` Integration
- **Solana Mobile Wallet Adapter (MWA)**: Seamless connection for Solana Seeker hardware Seed Vault and standard Web3 wallets (Phantom, Solflare).
- **Custom `.skr` Domain Handles**: Link or customize your unique on-chain identity (e.g. `maestro.skr`, `pianist.skr`).
- **Genesis Reward Bonus**: Receive +500 Coins & +25 Diamonds upon connecting your Seeker wallet.
- **Seeker Badging**: Verified Seeker badge displayed in Top Bar, PvP Arena, and Player Profile.

---

### 🎨 5. Themes, VIP Pass & Rewards
- **Custom Tile & Lane Themes**:
  - 💎 *Neon Cyberpunk*
  - 🎹 *Classic Ivory & Ebony*
  - 🌌 *Midnight Galaxy*
  - 👑 *Golden Luxury*
- **Daily Lucky Wheel**: Interactive spinning wheel with animated rewards (Coins, Diamonds, Free Song Unlocks).
- **Daily Login Streak**: Cumulative consecutive-day claim bonuses.
- **VIP Golden Pass**: Ad-free experience, exclusive songs, 2x XP boost, and legendary skins.

---

## 🛠️ Technology Stack & Architecture

- **UI & Design**: 100% Jetpack Compose with Material Design 3 (M3).
- **Architecture**: MVVM (Model-View-ViewModel) with Kotlin Coroutines & `StateFlow`.
- **Local Persistence**: **Room Database** (`AppDatabase`) caching player level, XP, high scores, purchased skins, and Seeker credentials.
- **Audio Processing**: High-fidelity procedural PCM synthesis via Android `AudioTrack` and thread pools.
- **Testing**: Robolectric & Roborazzi screenshot verification.

---

## 🚀 Getting Started & Building

### Requirements
- Android Studio Ladybug / Meerkat or later
- JDK 17+
- Android SDK (API 26 to API 35)

### Build Commands

```bash
# Compile and build debug APK
gradle :app:assembleDebug

# Run JVM & Robolectric Unit Tests
gradle :app:testDebugUnitTest
```

---

## 📁 Project Structure

```
app/src/main/java/com/example/
├── audio/            # Low-latency multi-instrument PCM synthesis engine
├── data/
│   ├── db/           # Room Database, DAO entities (UserStats, SongRecord, etc.)
│   └── model/        # Song, Theme, and Game state data models
├── game/             # GameViewModel, SongData, PvP logic & engine controllers
├── solana/           # SeekerWalletManager (MWA & Seed Vault bridge)
├── ui/
│   ├── components/   # TopBar, BottomBar, Modals, Audio visualizers
│   ├── screens/      # GameScreen, HomeScreen, ShopScreen, PvP, Profile
│   └── theme/        # Material 3 Color Schemes, Typography, Shapes
└── MainActivity.kt   # Main Entrypoint, Navigation routing & Lifecycle management
```
