# 16 BOARD

Two-player Sholo Guti (Sixteen Pieces) for Windows. Java 21, JavaFX 21, Maven, JUnit 5. Works offline.

## Run (IntelliJ or terminal)
    mvn clean javafx:run
or run `com.sixteenboard.Main` from IntelliJ.

## Test
    mvn test

## Build the Windows app
Run `package-windows.bat` (JDK 21 + Maven; WiX 3.x only for the installer .exe).
The portable app is created at `dist\16 BOARD\16 BOARD.exe`.

## How it works
- `model`  : plain data (Position, Piece, Player, Board, GameState).
- `logic`  : rules (BoardGraph, MoveValidator, CaptureManager, TurnManager, WinnerDetector). No JavaFX.
- `ui`     : JavaFX (GameApplication, GameScreen, BoardCanvas, PlayerPanel, GameController).

## Board graph
Positions 0..24 are the 5x5 grid (id = y*5 + x); 25..30 top triangle; 31..36 bottom triangle.
The board is a set of straight lines (`BoardGraph.createLines`). Two points are connected only when
neighbours on one line; a capture jumps over the middle point of three consecutive points on a line.
Diagonals exist through grid points where (x + y) is even. The triangles follow the reference picture: the tip is the
grid point (2,0) / (2,4) and two 45-degree sides widen outward. To change the triangle shape, edit
`createPositions` and the triangle lines in `createLines`; nothing else needs to change.

## Rules notes
- Starting player is random on every new match and every restart.
- Capturing is optional at the start of a turn. After a capture, the same piece must keep capturing
  while a capture is available (you choose the direction); there is no End Turn button.
- 12 captures win immediately; otherwise a player with no legal move on their turn loses.
