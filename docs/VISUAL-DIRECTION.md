# Visual direction

Nexus uses frosted petrol-blue glass surfaces, moderate corner rounding, and a soft spotlight that follows the focused item.

## Palette

- Petrol gradient: `#176B78` → `#10566A` → `#0A3B52`
- Frosted cards: `#1B5A68` with translucent fills and thin light borders
- Focus card: `#267487`
- Soft mint spotlight: `#8DEBD8`
- High-contrast text: white and pale blue-gray

## Focus spotlight

On a TV, D-pad focus replaces a mouse cursor. The selected app tile gets a subtle mint radial halo, a clear outline, and a small elevation change. The effect animates gently and must remain legible without distracting from content. Pointer-capable devices can use the same focused-item treatment when pointer hover support is added.

## Surface geometry

- App cards: 18 dp corners
- Privacy panel: 16 dp corners
- App glyph tiles: 12 dp corners
- Frosted fill: translucent petrol-blue surfaces with a restrained 1 dp highlight border

The implementation intentionally uses a low-cost radial gradient rather than a continuously animated full-screen blur, to keep performance suitable for lower-powered TVs.
