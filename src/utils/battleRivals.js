export const RIVALS = [
  { id: 'bot_neon', name: 'NeonNinja ⚡', rank: 'Pro', avatar: '🥷', baseAccuracy: 91, difficultyMult: 1.0 },
  { id: 'bot_maestro', name: 'CyberMaestro 🎹', rank: 'Master', avatar: '👑', baseAccuracy: 95, difficultyMult: 1.15 },
  { id: 'bot_solana', name: 'SolanaKing 💎', rank: 'Grandmaster', avatar: '🦁', baseAccuracy: 97, difficultyMult: 1.3 },
  { id: 'bot_rhythm', name: 'RhythmQueen 👑', rank: 'Legend', avatar: '👸', baseAccuracy: 94, difficultyMult: 1.1 }
];

export function getRandomRival() {
  const idx = Math.floor(Math.random() * RIVALS.length);
  return RIVALS[idx];
}
