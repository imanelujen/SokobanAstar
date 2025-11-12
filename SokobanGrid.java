
import java.awt.Point;
import java.util.*;
import java.util.stream.Collectors;

public class SokobanGrid {
    public static final char WALL = '■';
    public static final char EMPTY = '□';
    public static final char BOX = '$';
    public static final char TARGET = 'T';
    public static final char PLAYER = '@';
    public static final char BOX_ON_TARGET = '*';
    public static final char PLAYER_ON_TARGET = '+';
    
    private char[][] grid;
    private int width, height;
    
    // CHANGEMENT ICI : ImmutablePoint partout
    private ImmutablePoint initialPlayerPos;
    private Set<ImmutablePoint> initialBoxes;
    private Set<ImmutablePoint> targets;
    
    public SokobanGrid(String[] gridLines) {
        height = gridLines.length;
        width = gridLines[0].length();
        grid = new char[height][width];
        initialBoxes = new HashSet<>();
        targets = new HashSet<>();
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width && x < gridLines[y].length(); x++) {
                char c = gridLines[y].charAt(x);
                grid[y][x] = c;
                
                if (c == PLAYER || c == PLAYER_ON_TARGET) {
                    initialPlayerPos = new ImmutablePoint(x, y);
                    grid[y][x] = EMPTY; // Nettoie la case
                    if (c == PLAYER_ON_TARGET) {
                        targets.add(new ImmutablePoint(x, y));
                    }
                } else if (c == BOX || c == BOX_ON_TARGET) {
                    initialBoxes.add(new ImmutablePoint(x, y));
                    grid[y][x] = EMPTY;
                    if (c == BOX_ON_TARGET) {
                        targets.add(new ImmutablePoint(x, y));
                    }
                } else if (c == TARGET) {
                    targets.add(new ImmutablePoint(x, y));
                    grid[y][x] = EMPTY;
                } else if (c == WALL) {
                    grid[y][x] = WALL;
                } else {
                    grid[y][x] = EMPTY;
                }
            }
        }
    }
    
    public boolean isWall(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) return true;
        return grid[y][x] == WALL;
    }

    public boolean isInsideGrid(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    // GETTERS CORRIGÉS
public Point getInitialPlayerPos() { 
    return initialPlayerPos.toPoint();  // CORRECT !
}
    
public Set<Point> getInitialBoxes() { 
    Set<Point> points = new HashSet<>();
    for (ImmutablePoint ip : initialBoxes) {
        points.add(ip.toPoint());
    }
    return points;
}

public Set<Point> getTargets() { 
    Set<Point> points = new HashSet<>();
    for (ImmutablePoint ip : targets) {
        points.add(ip.toPoint());
    }
    return points;
}
public Set<ImmutablePoint> getTargetsAsImmutable() {
    return targets.stream()
        .map(p -> new ImmutablePoint(p.x, p.y))
        .collect(Collectors.toSet());
}
    
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    

}