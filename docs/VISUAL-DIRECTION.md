# Visual direction

Nexus uses restrained frosted surfaces, moderate corner rounding, and a soft spotlight that follows the focused item.

## Focus spotlight

On a TV, D-pad focus replaces a mouse cursor. The selected app tile gets a subtle mint radial halo, a clear outline, and a small elevation change. The effect animates gently and must remain legible without distracting from content. Pointer-capable devices can use the same focused-item treatment when pointer hover support is added.

## Surface geometry

- App cards: 18 dp corners
- Privacy panel: 16 dp corners
- App glyph tiles: 12 dp corners
- Frosted fill: translucent dark surfaces with a restrained 1 dp highlight border

The implementation intentionally uses a low-cost radial gradient rather than a continuously animated full-screen blur, to keep performance suitable for lower-powered TVs.
