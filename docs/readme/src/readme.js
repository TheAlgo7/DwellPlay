// DwellPlay's README pictures, drawn by the README Kit (Work\Playbooks\README Kit\render.py).
// Every wide picture has a "-mobile" twin that the README swaps in on screens up to 600 px.
// The assets are real captures of DwellPlay 0.5.3 on an emulator: its car window on a second display at
// the Curvv's 1920x720 and at the 10-, 9- and 7-inch presets in tools/dhu (dpi x 1.31, as Android Auto
// does), and the phone's own screen, all with official trailers as demo content.
const GOLD = '#C9AD7F', INK = '#f2f2f2';
const GRAPHITE = (at) => `radial-gradient(900px 720px at ${at}, #463823 0%, rgba(70,56,35,0) 70%), linear-gradient(180deg,#1f1c19,#0f0e0c)`;
const CUT = 'linear-gradient(180deg,#1f1c19,#0f0e0c)';

window.README = {
  name: 'DwellPlay', icon: 'icon.png',
  layouts: {
    hero: {
      w: 1600, h: 820, bg: GRAPHITE('76% 58%'), color: INK, accent: GOLD,
      brand: { x: 80, y: 74, size: 30 },
      head: { x: 76, y: 236, size: 150, max: 600, lines: ["The car's", 'big screen'] },
      sub: { x: 80, width: 500, size: 27, gap: 34, text: "Your videos on the car's screen while you're parked: phone videos, YouTube, Jellyfin and streams." },
      line: { width: 20, color: GOLD, points: [[-40, 770], [300, 724], [640, 708], [900, 772], [1200, 714], [1640, 752]] },
      items: [
        { type: 'car', src: 'car-home.webp', x: 720, y: 92, w: 830, rot: -4, aspect: 1920 / 690 },
        { type: 'phone', src: 'phone-home.webp', x: 700, y: 330, w: 220, rot: -5, z: 22 },
        { type: 'phone', src: 'phone-remote.webp', x: 900, y: 285, w: 240, rot: 4, z: 24 },
      ],
    },
    'hero-mobile': {
      w: 1080, h: 1350, bg: GRAPHITE('60% 76%'), color: INK, accent: GOLD,
      brand: { x: 70, y: 70, size: 38 },
      head: { x: 64, y: 196, size: 200, max: 950, lines: ["The car's", 'big screen'] },
      sub: { x: 70, width: 930, size: 38, text: "Your videos on the car's screen while you're parked: phone videos, YouTube, Jellyfin and streams." },
      line: { width: 26, color: GOLD, points: [[-40, 1300], [300, 1250], [600, 1296], [1120, 1222]] },
      items: [
        { type: 'car', src: 'car-home.webp', x: 120, y: 790, w: 900, rot: -4, aspect: 1920 / 690 },
        { type: 'phone', src: 'phone-home.webp', x: 40, y: 870, w: 210, rot: -5, z: 22 },
        { type: 'phone', src: 'phone-remote.webp', x: 240, y: 830, w: 230, rot: 4, z: 24 },
      ],
    },

    parked: {
      w: 1600, h: 760, bg: GRAPHITE('70% 50%'), color: INK, accent: GOLD,
      head: { x: 76, y: 190, size: 150, max: 530, lines: ['It waits', 'for park'] },
      sub: { x: 80, width: 500, size: 27, text: "The picture shows only while the car says it's parked. After a drive it waits for your tap, and YouTube never plays on the move." },
      line: { width: 20, color: GOLD, points: [[-40, 712], [400, 690], [800, 730], [1640, 650]] },
      items: [
        { type: 'car', src: 'car-parked.webp', x: 680, y: 70, w: 870, rot: -3 },
        { type: 'car', src: 'car-playing.webp', x: 760, y: 420, w: 640, rot: 2, z: 22 },
      ],
    },
    'parked-mobile': {
      w: 1080, h: 1240, bg: GRAPHITE('60% 70%'), color: INK, accent: GOLD,
      head: { x: 64, y: 80, size: 180, max: 950, lines: ['It waits', 'for park'] },
      sub: { x: 70, width: 930, size: 36, text: "The picture shows only while the car says it's parked. After a drive it waits for your tap." },
      line: { width: 26, color: GOLD, points: [[-40, 1200], [400, 1160], [800, 1210], [1120, 1150]] },
      items: [
        { type: 'car', src: 'car-parked.webp', x: 40, y: 560, w: 930, rot: -3 },
        { type: 'car', src: 'car-playing.webp', x: 260, y: 880, w: 760, rot: 2, z: 22 },
      ],
    },

    screens: {
      w: 1600, h: 760, bg: CUT, color: INK, accent: GOLD,
      head: { x: 76, y: 190, size: 150, max: 530, lines: ['Fits every', 'head unit'] },
      sub: { x: 80, width: 500, size: 27, text: 'Panoramic screens get the picture and controls side by side, 16:9 screens play full screen, and a 7-inch puts search on top and the keys in one sliding row.' },
      items: [
        { type: 'car', src: 'car-player.webp', x: 680, y: 60, w: 880 },
        { type: 'car', src: 'vw10-home.webp', x: 690, y: 470, w: 340, aspect: 1280 / 720 },
        { type: 'car', src: 'nine-home.webp', x: 1060, y: 497, w: 290, aspect: 1280 / 720 },
        { type: 'car', src: 'seven-home.webp', x: 1378, y: 534, w: 196, aspect: 800 / 480 },
      ],
    },
    'screens-mobile': {
      w: 1080, h: 1240, bg: CUT, color: INK, accent: GOLD,
      head: { x: 64, y: 80, size: 180, max: 950, lines: ['Fits every', 'head unit'] },
      sub: { x: 70, width: 930, size: 36, text: 'Panoramic screens get picture and controls side by side; 16:9 and 7-inch screens get their own layouts.' },
      items: [
        { type: 'car', src: 'car-player.webp', x: 40, y: 560, w: 976 },
        { type: 'car', src: 'vw10-home.webp', x: 40, y: 990, w: 380, aspect: 1280 / 720 },
        { type: 'car', src: 'nine-home.webp', x: 444, y: 1016, w: 330, aspect: 1280 / 720 },
        { type: 'car', src: 'seven-home.webp', x: 798, y: 1050, w: 226, aspect: 800 / 480 },
      ],
    },

    remote: {
      w: 1600, h: 760, bg: GRAPHITE('74% 60%'), color: INK, accent: GOLD,
      head: { x: 76, y: 190, size: 150, max: 530, lines: ['Your phone,', 'the remote'] },
      sub: { x: 80, width: 500, size: 27, text: 'Pick a film on the phone and it opens on the car screen. The phone keeps the controls, never the picture.' },
      line: { width: 20, color: GOLD, points: [[-40, 712], [400, 690], [800, 730], [1640, 650]] },
      items: [
        { type: 'car', src: 'car-doomsday.webp', x: 690, y: 70, w: 860, rot: -3 },
        { type: 'phone', src: 'phone-remote.webp', x: 650, y: 250, w: 230, rot: -5, z: 24, glow: GOLD },
      ],
    },
    'remote-mobile': {
      w: 1080, h: 1220, bg: GRAPHITE('60% 70%'), color: INK, accent: GOLD,
      head: { x: 64, y: 80, size: 180, max: 950, lines: ['Your phone,', 'the remote'] },
      sub: { x: 70, width: 930, size: 36, text: 'Pick a film on the phone and it opens on the car screen. The phone keeps the controls.' },
      line: { width: 26, color: GOLD, points: [[-40, 1180], [400, 1140], [800, 1190], [1120, 1130]] },
      items: [
        { type: 'car', src: 'car-doomsday.webp', x: 120, y: 590, w: 900, rot: -3 },
        { type: 'phone', src: 'phone-remote.webp', x: 40, y: 690, w: 240, rot: -5, z: 24, glow: GOLD },
      ],
    },

    'clip-frame': {
      w: 960, h: 400, bg: '#0f0e0c', grain: false, margin: 4,
      items: [{ type: 'car', src: null, x: 8.96, y: 16.96, w: 920, glare: false }],
    },
  },
  clips: [{
    name: 'tour', frame: 'clip-frame', fps: 12, quality: 58,
    parts: [
      { video: '../Promo Videos/public/footage/dwellplay/car_053_tour.mp4', start: 3.4, dur: 4 },
      { video: '../Promo Videos/public/footage/dwellplay/car_053_tour.mp4', start: 30, dur: 2.4, wipe: GOLD },
      { video: '../Promo Videos/public/footage/dwellplay/car_053_tour.mp4', start: 37.4, dur: 3.2, wipe: GOLD },
    ],
  }],
};
