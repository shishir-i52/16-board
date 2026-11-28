package com.sixteenboard.logic;

import com.sixteenboard.model.Position;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public final class BoardGraph {
    public static final int GRID = 5;
   
    public static final double TRIANGLE_HEIGHT = 1.0;

    public record Jump(int from, int over, int landing) { }

    private final Position[] positions = new Position[Position.COUNT];
    private final List<int[]> lines = new ArrayList<>();
    private final List<List<Jump>> jumps = new ArrayList<>();

    public BoardGraph() {
        createPositions();
        createLines();
        connectPositions();
    }

    public static int gridId(int x, int y) {
        return y * GRID + x;
    }

    private void createPositions() {
        for (int y = 0; y < GRID; y++) {
            for (int x = 0; x < GRID; x++) {
                positions[gridId(x, y)] = new Position(gridId(x, y), x, y);
            }
        }
        
        double[][] top = {
                {25, 1.0, -1.0}, {26, 2.0, -1.0}, {27, 3.0, -1.0},
                {28, 1.5, -0.5}, {29, 2.0, -0.5}, {30, 2.5, -0.5}
        };
        for (double[] t : top) {
            positions[(int) t[0]] = new Position((int) t[0], t[1], t[2]);
          
            int mirrorId = (int) t[0] + 6;
            positions[mirrorId] = new Position(mirrorId, t[1], 4 - t[2]);
        }
    }

    private void createLines() {
       
        for (int y = 0; y < GRID; y++) {
            int[] row = new int[GRID];
            for (int x = 0; x < GRID; x++) row[x] = gridId(x, y);
            lines.add(row);
        }
        for (int x = 0; x < GRID; x++) {
            if (x == 2) continue; 
            int[] col = new int[GRID];
            for (int y = 0; y < GRID; y++) col[y] = gridId(x, y);
            lines.add(col);
        }
      
        lines.add(new int[]{26, 29, 2, 7, 12, 17, 22, 35, 32});

        int[][] directions = {{1, 1}, {1, -1}};
        for (int[] d : directions) {
            for (int y = 0; y < GRID; y++) {
                for (int x = 0; x < GRID; x++) {
                    if ((x + y) % 2 != 0) continue;
                    if (inGrid(x - d[0], y - d[1])) continue; 
                    List<Integer> chain = new ArrayList<>();
                    int cx = x, cy = y;
                    while (inGrid(cx, cy)) {
                        chain.add(gridId(cx, cy));
                        cx += d[0];
                        cy += d[1];
                    }
                   
                    if (chain.get(0) == 2)  chain.addAll(0, List.of(25, 28));
                    if (chain.get(chain.size() - 1) == 2)  chain.addAll(List.of(30, 27));
                    if (chain.get(0) == 22) chain.addAll(0, List.of(31, 34));
                    if (chain.get(chain.size() - 1) == 22) chain.addAll(List.of(36, 33));
                    if (chain.size() >= 2) {
                        lines.add(chain.stream().mapToInt(Integer::intValue).toArray());
                    }
                }
            }
        }


        lines.add(new int[]{25, 26, 27});
        lines.add(new int[]{28, 29, 30});
        lines.add(new int[]{31, 32, 33});
        lines.add(new int[]{34, 35, 36});
    }

    private static boolean inGrid(int x, int y) {
        return x >= 0 && x < GRID && y >= 0 && y < GRID;
    }

    private void connectPositions() {
        for (int i = 0; i < Position.COUNT; i++) jumps.add(new ArrayList<>());
        for (int[] line : lines) {
            for (int i = 0; i + 1 < line.length; i++) {
                positions[line[i]].addConnection(positions[line[i + 1]]);
                positions[line[i + 1]].addConnection(positions[line[i]]);
            }
            for (int i = 0; i + 2 < line.length; i++) {
                jumps.get(line[i]).add(new Jump(line[i], line[i + 1], line[i + 2]));
                jumps.get(line[i + 2]).add(new Jump(line[i + 2], line[i + 1], line[i]));
            }
        }
    }

    public Position position(int id) { return positions[id]; }

    public int size() { return positions.length; }

    public List<int[]> lines() { return Collections.unmodifiableList(lines); }

    public boolean areConnected(int a, int b) { return positions[a].isConnectedTo(b); }

    public List<Integer> neighbours(int id) {
        List<Integer> result = new ArrayList<>();
        for (Position p : positions[id].connections()) result.add(p.id());
        return result;
    }

    public List<Jump> jumpsFrom(int id) { return Collections.unmodifiableList(jumps.get(id)); }

    public int connectionCount() {
        int total = 0;
        for (Position p : positions) total += p.connections().size();
        return total / 2;
    }
}
