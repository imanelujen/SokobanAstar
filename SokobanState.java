
import java.awt.Point;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Représente l'état complet du jeu Sokoban
 */
public class SokobanState implements Comparable<SokobanState> {
    public ImmutablePoint playerPos;
    public Set<ImmutablePoint> boxPositions;
    public int g;
    public double f;
    public SokobanState parent;
    public String move;

    // CONSTRUCTEUR ORIGINAL (A* utilise celui-ci)
    public SokobanState(ImmutablePoint playerPos, Set<ImmutablePoint> boxPositions) {
        this.playerPos = playerPos;
        this.boxPositions = new HashSet<>(boxPositions);
        this.g = 0;
        this.f = 0;
        this.parent = null;
        this.move = "";
    }

    // NOUVEAU CONSTRUCTEUR (GUI utilise celui-ci)
    public SokobanState(Point playerPos, Set<Point> boxPositions) {
        this.playerPos = new ImmutablePoint(playerPos.x, playerPos.y);
        this.boxPositions = boxPositions.stream()
            .map(p -> new ImmutablePoint(p.x, p.y))
            .collect(Collectors.toSet());
        this.g = 0;
        this.f = 0;
        this.parent = null;
        this.move = "";
    }

    @Override
    public int compareTo(SokobanState other) {
        return Double.compare(this.f, other.f);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SokobanState)) return false;
        SokobanState that = (SokobanState) o;
        return playerPos.equals(that.playerPos) && boxPositions.equals(that.boxPositions);
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerPos, boxPositions);
    }

    public SokobanState copy() {
        SokobanState copy = new SokobanState(playerPos, boxPositions);
        copy.g = this.g;
        copy.f = this.f;
        copy.parent = this.parent;
        copy.move = this.move;
        return copy;
    }

    public SokobanState copyForAnimation() {
        return new SokobanState(playerPos, boxPositions);
    }
}