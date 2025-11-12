
import java.awt.Point;
import java.util.Objects;

/**
 * Point immuable pour éviter les bugs de mutation et améliorer les performances
 */
public class ImmutablePoint {
    public final int x;
    public final int y;
    
    public ImmutablePoint(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    public ImmutablePoint(Point p) {
        this.x = p.x;
        this.y = p.y;
    }
    
    public Point toPoint() {
        return new Point(x, y);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ImmutablePoint)) return false;
        ImmutablePoint that = (ImmutablePoint) o;
        return x == that.x && y == that.y;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
    
    @Override
    public String toString() {
        return "(" + x + "," + y + ")";
    }
}