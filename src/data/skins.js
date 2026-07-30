export const SKINS = [
  {
    id: 'neon',
    name: 'Neon Glow',
    price: 0,
    unlocked: true,
    gradient: ['#2e2e38', '#09090c'],
    accent: '#48dbfb',
    feverBorder: 'linear-gradient(45deg, #ff007f, #00f2fe, #4facfe, #ff007f)',
    desc: 'Classic dark neon aesthetic with cyan hit glows'
  },
  {
    id: 'cyberpunk',
    name: 'Cyber Matrix',
    price: 200,
    unlocked: false,
    gradient: ['#0f3014', '#041006'],
    accent: '#2ed573',
    feverBorder: 'linear-gradient(45deg, #2ed573, #7bed9f, #2ed573)',
    desc: 'Matrix emerald green digital aesthetic'
  },
  {
    id: 'sakura',
    name: 'Sakura Blossom',
    price: 350,
    unlocked: false,
    gradient: ['#4a1c31', '#1f0813'],
    accent: '#ff78ae',
    feverBorder: 'linear-gradient(45deg, #ff78ae, #ffb8d2, #ff78ae)',
    desc: 'Soft pink Japanese cherry blossom theme'
  },
  {
    id: 'gold',
    name: 'Golden Empire',
    price: 600,
    unlocked: false,
    gradient: ['#3e2d09', '#171002'],
    accent: '#ffd166',
    feverBorder: 'linear-gradient(45deg, #ffd166, #fffc66, #ff9f43)',
    desc: 'Luxurious royal gold leaf theme'
  }
];

export const SOUND_PACKS = [
  { id: 'piano', name: 'Grand Piano', price: 0, unlocked: true, type: 'sine' },
  { id: 'synth', name: '80s Synthesizer', price: 250, unlocked: false, type: 'sawtooth' },
  { id: 'marimba', name: 'Chime Marimba', price: 400, unlocked: false, type: 'triangle' }
];
