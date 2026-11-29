Kotlin Hex Grid (Insert Cooler Name Here)

A Kotlin Multiplatform hex grid builder with a 2.5D (extruded prism) renderer, built with Compose Multiplatform. The project is strictly about building and displaying grids: there is no game logic (no pathfinding, movement, ownership, or turns).

The math and terminology follow Red Blob Games' hexagonal grid guide.

Goals
Build hex grids of arbitrary shape (hexagon, parallelogram, rectangle, and more).
Store per-tile data (such as height and terrain) in a generic grid.
Render the grid in 2.5D: flat-top hexes squashed to fake a tilted view, extruded into shaded prisms, drawn back-to-front.
Convert between hex coordinates and pixels in both directions, for drawing and for mouse picking.
Keep the grid logic completely independent from the UI so the renderer can be swapped.
Non-goals
Game rules, AI, pathfinding, movement cost, or unit/ownership systems.
Real 3D rendering. If the Compose Canvas approach ever hits a wall (tens of thousands of tiles, heavy animation), a game engine such as KorGE or libGDX would be the next step.