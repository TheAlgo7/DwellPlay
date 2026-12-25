# DwellPlay: one player unit

## Direction

Decided on 25 December 2026, with 0.5.0. It replaces Dark Cinema and its liquid glass, which didn't suit the app. DwellPlay is drawn and works as a piece of hardware: one soft graphite material, keys that stand out of it, grooves and screens pressed into it. The look only earns its place because the app works that way too, so nothing here is a flat page with shadows added.

Someone picks a film on a phone, or settles into a parked car in a dim cabin, and the interface must not compete with the picture.

## How it works

**The deck is the app.** There is no tab bar, no library page and no page for managing sources.

- **The unit.** A screen, a progress groove and one large play key. The screen shows what is playing, or was last. Swipe it to go through what was being watched; the key carries on. Pressing the screen opens the player.
- **Source keys.** YouTube, Phone, Links and each folder or server, as keys that latch like a car stereo's: one is always in, with its lamp lit, and its videos are listed below. The last key adds a link, a folder or a server. The key left in is remembered. On a short car screen (a 7-inch one) the search slot moves up between Android Auto's corners and the keys become one row that slides, fading at its ends.
- **The slot.** "Search or paste a link" is one place for both. On a phone it lies at the foot, where the thumb is, with the Settings key beside it. Find and Settings open over the deck and close with Back. What is playing shows there as a slab.
- **Wide windows.** The unit stays put on the left; the slot, the keys and the list are on the right.

**The player.** Title, seek groove, then the jog wheel with play in its middle. Turning the wheel moves through the film: a full turn is a twenty-fourth of its length, never under 30 seconds or over 5 minutes, with a soft tick every 12 degrees. The groove follows while the finger is down, and the film moves when it lifts. Previous, next and the two skips stand around the wheel. Under it, keys that latch: Mute, Captions, Fill. A key that only does something (Full screen, Add) has no lamp. The same console is the phone's remote while the picture is in the car. Screen readers and rotary knobs use the groove and the skip keys, which do the same job as the wheel.

Never crop or draw over the live YouTube player.

## Material

`ui/Neumorph.kt` draws every surface, from one light at the top left:

- **Raised**: can be pressed, or holds something up. **Sunken**: holds something, or is switched on. **Flush**: quiet until pressed. A press pushes a key in, and on the phone it is felt (`ui/Touch.kt`): one short tick, with on and off told apart, and its own switch in Settings > Playback. Never from the car screen, where only the phone in a pocket would buzz.
- The light side stays short and faint, and a lamp barely blooms. Wider or brighter, it reads as a glow around the key.
- The canvas is a mid dark, about 25% lightness in OKLCH terms, on purpose. On near-black a shadow has nowhere to go and the relief disappears.
- Relief alone never marks an edge that matters: fields have an outline of at least 3:1, and what is chosen also changes colour or lights a lamp.
- Pictures lie on plain material. Nothing raised floats over artwork except the full screen bar, which has its own solid slab.
- Icons are one rounded stroke set with a soft shade; dark icons on an accent key catch light on their lower edge instead.

## Colour

Champagne Gold is the default. DwellPlay doesn't carry The Algothrim's crimson as its own colour; it is one of the choices. Settings > Look offers Champagne Gold #C9AD7F, Ice Blue #8ABCE8, Titanium Silver #D1D5DB, Warm Amber #E8A65D, Electric Violet #A78BFA, Crimson and Doom. Each theme's graphite is tinted a little towards its accent. The choice changes the phone, the car, the splash and the home screen icon.

`tools/icon/themes.py` holds the seven accents, works out every other colour, checks the contrast (text 4.5:1 or better, field edges 3:1) and writes the launcher icons and splash marks. Change colours there, then paste its `--kotlin` output into `Theme.kt`.

The accent is for intent only: progress, what is on, the primary key. Never small text.

## Type and size

Android's system sans. Car headings 32sp, titles 28sp, labels 24sp. Targets are at least 48dp on a phone and 76dp in a car, where the play key is 88dp. At large font sizes, labels wrap and pages scroll; targets don't shrink.

## Rules that stay

- A setting's state is a word in a pill, On or Off; never a switch or a tick.
- "Parked. Ready when you are." keeps its wording and its deliberate Resume.
- Focus is one ring everywhere: 3dp of light with a 2dp dark line inside it (`focusRing`).
- Clearing history and removing a server, folder or video ask once first.
- Full screen puts nothing in the top corners, where Android Auto takes the touches.
- A copied link is offered at the top of the deck. Only the clipboard's description is read until Add is pressed. The car doesn't show it.

## Platform invariants

Preserve Android Auto's measured 1.31 density correction, host corner exclusions, activity visibility reports, personal/store manifest differences and YouTube lifecycle rules. The driving cover remains fully opaque. No heavyweight new design library or alpha Material dependency is needed.

## Motion

Short fades and key travel, 110 to 250ms, no bounce. The wheel moves only under a finger. The system's animation setting is respected.

## Checking

Real renders, not mock-ups: phone portrait and landscape, 200% text, a 1280x720 and an 800x480 car screen, YouTube beside its controls, the phone as remote, every theme. A pretend car screen on an emulator is described in [docs/testing.md](docs/testing.md).
