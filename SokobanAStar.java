
import java.util.*;
import java.util.stream.Collectors;

public class SokobanAStar {
    private SokobanGrid grid;
    private PriorityQueue<SokobanState> openList;
    private Set<SokobanState> closedList;
    private Map<SokobanState, Integer> gScore;
    private SokobanState solutionState;
    public int nodesExplored;
    public long startTime, endTime;

    private static final int[][] DIRECTIONS = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
    private static final String[] DIR_NAMES = {"Haut", "Bas", "Gauche", "Droite"};
    private static final int MAX_NODES = 5_000_000;
    
    // Cache pour les deadlocks statiques (coins, etc.)
    private Set<ImmutablePoint> staticDeadlocks;

    public SokobanAStar(SokobanGrid grid) {
        this.grid = grid;
        this.openList = new PriorityQueue<>((a, b) -> {
            int cmp = Double.compare(a.f, b.f);
            if (cmp != 0) return cmp;
            return Integer.compare(a.g, b.g);
        });
        this.closedList = new HashSet<>();
        this.gScore = new HashMap<>();
        this.nodesExplored = 0;
        
        // Pré-calculer les deadlocks statiques
        this.staticDeadlocks = computeStaticDeadlocks();
    }

    /**
     * Pré-calcule tous les coins morts (positions où une caisse est définitivement bloquée)
     */
    private Set<ImmutablePoint> computeStaticDeadlocks() {
        Set<ImmutablePoint> deadlocks = new HashSet<>();
        Set<ImmutablePoint> targets = grid.getTargetsAsImmutable();
        
        for (int y = 0; y < grid.getHeight(); y++) {
            for (int x = 0; x < grid.getWidth(); x++) {
                if (grid.isWall(x, y)) continue;
                
                ImmutablePoint p = new ImmutablePoint(x, y);
                if (targets.contains(p)) continue;
                
                boolean wL = grid.isWall(x-1, y);
                boolean wR = grid.isWall(x+1, y);
                boolean wU = grid.isWall(x, y-1);
                boolean wD = grid.isWall(x, y+1);
                
                // Coin mort
                if ((wL && wU) || (wL && wD) || (wR && wU) || (wR && wD)) {
                    deadlocks.add(p);
                }
            }
        }
        
        System.out.println("[INIT] " + deadlocks.size() + " deadlocks statiques pré-calculés");
        return deadlocks;
    }

    private double manhattan(ImmutablePoint a, ImmutablePoint b) {
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y);
    }

    /**
     * Heuristique améliorée avec:
     * - Attribution hongroise approximative
     * - Pénalités pour les caisses éloignées
     * - Détection des patterns bloquants
     */
    private double calculateHeuristic(SokobanState state) {
        Set<ImmutablePoint> boxes = state.boxPositions;
        Set<ImmutablePoint> targets = grid.getTargetsAsImmutable();
        
        if (boxes.equals(targets)) return 0;

        List<ImmutablePoint> boxList = new ArrayList<>(boxes);
        List<ImmutablePoint> targetList = new ArrayList<>(targets);
        double total = 0;
        boolean[] assigned = new boolean[targets.size()];

        // Attribution glouton des caisses aux cibles
        for (ImmutablePoint box : boxList) {
            double minDist = Double.MAX_VALUE;
            int best = -1;
            
            for (int i = 0; i < targetList.size(); i++) {
                if (!assigned[i]) {
                    double d = manhattan(box, targetList.get(i));
                    if (d < minDist) {
                        minDist = d;
                        best = i;
                    }
                }
            }
            
            if (best != -1) {
                assigned[best] = true;
                total += minDist;
                
                // Pénalités progressives
                if (minDist > 3) total += minDist * 0.5;
                if (minDist > 6) total += minDist * 1.0;
            }
        }

        // Pénalité pour le joueur éloigné des caisses
        double minPlayerDist = Double.MAX_VALUE;
        for (ImmutablePoint box : boxes) {
            if (!targets.contains(box)) {
                double d = manhattan(state.playerPos, box);
                minPlayerDist = Math.min(minPlayerDist, d);
            }
        }
        if (minPlayerDist != Double.MAX_VALUE && minPlayerDist > 4) {
            total += minPlayerDist * 0.3;
        }

        // DEADLOCK MASSIF : détection ultra-agressive
        for (ImmutablePoint box : boxes) {
            if (isDeadlock(box, boxes)) {
                return 999999; // État invalide
            }
        }

        return total;
    }

    /**
     * Détection de deadlocks renforcée
     */
    private boolean isDeadlock(ImmutablePoint box, Set<ImmutablePoint> allBoxes) {
        Set<ImmutablePoint> targets = grid.getTargetsAsImmutable();
        
        // Déjà sur une cible = OK
        if (targets.contains(box)) return false;
        
        // Deadlock statique (coin mort)
        if (staticDeadlocks.contains(box)) return true;
        
        int x = box.x, y = box.y;
        boolean wL = grid.isWall(x-1, y);
        boolean wR = grid.isWall(x+1, y);
        boolean wU = grid.isWall(x, y-1);
        boolean wD = grid.isWall(x, y+1);

        // Ligne/colonne sans cible
        boolean hasTargetRow = targets.stream().anyMatch(t -> t.y == y);
        boolean hasTargetCol = targets.stream().anyMatch(t -> t.x == x);

        if ((wL && wR) && !hasTargetRow) return true;
        if ((wU && wD) && !hasTargetCol) return true;

        // Caisse coincée entre deux caisses + mur
        boolean boxL = allBoxes.contains(new ImmutablePoint(x-1, y));
        boolean boxR = allBoxes.contains(new ImmutablePoint(x+1, y));
        boolean boxU = allBoxes.contains(new ImmutablePoint(x, y-1));
        boolean boxD = allBoxes.contains(new ImmutablePoint(x, y+1));
        
        if (boxL && boxR && (wU || wD)) return true;
        if (boxU && boxD && (wL || wR)) return true;
        
        // Pattern 2x2 de caisses (souvent bloquant)
        if (boxR && boxD && allBoxes.contains(new ImmutablePoint(x+1, y+1))) {
            boolean anyTarget = targets.contains(box) || 
                               targets.contains(new ImmutablePoint(x+1, y)) ||
                               targets.contains(new ImmutablePoint(x, y+1)) ||
                               targets.contains(new ImmutablePoint(x+1, y+1));
            if (!anyTarget) return true;
        }

        return false;
    }

    /**
     * Génère tous les successeurs valides
     */
    private List<SokobanState> getSuccessors(SokobanState state) {
        List<SokobanState> successors = new ArrayList<>();
        ImmutablePoint player = state.playerPos;

        for (int i = 0; i < DIRECTIONS.length; i++) {
            int[] dir = DIRECTIONS[i];
            int nx = player.x + dir[0];
            int ny = player.y + dir[1];
            ImmutablePoint nextPos = new ImmutablePoint(nx, ny);

            if (!grid.isInsideGrid(nx, ny) || grid.isWall(nx, ny)) {
                continue;
            }

            // Mouvement simple
            if (!state.boxPositions.contains(nextPos)) {
                SokobanState move = state.copy();
                move.playerPos = nextPos;
                move.parent = state;
                move.move = DIR_NAMES[i];
                successors.add(move);
            } 
            // Poussée de caisse
            else {
                int bx = nx + dir[0];
                int by = ny + dir[1];
                ImmutablePoint boxNext = new ImmutablePoint(bx, by);

                if (grid.isInsideGrid(bx, by) && !grid.isWall(bx, by) && 
                    !state.boxPositions.contains(boxNext)) {
                    
                    Set<ImmutablePoint> newBoxes = new HashSet<>(state.boxPositions);
                    newBoxes.remove(nextPos);
                    newBoxes.add(boxNext);

                    // Vérification deadlock AVANT de créer l'état
                    if (!isDeadlock(boxNext, newBoxes)) {
                        SokobanState push = state.copy();
                        push.playerPos = nextPos;
                        push.boxPositions = newBoxes;
                        push.parent = state;
                        push.move = DIR_NAMES[i] + " (pousse)";
                        successors.add(push);
                    }
                }
            }
        }
        return successors;
    }

    /**
     * Algorithme A* optimisé
     */
    public boolean solve() {
        startTime = System.currentTimeMillis();
        
        SokobanState start = new SokobanState(
            new ImmutablePoint(grid.getInitialPlayerPos()),
            grid.getInitialBoxes().stream()
                .map(ImmutablePoint::new)
                .collect(Collectors.toSet())
        );
        start.f = calculateHeuristic(start);

        openList.clear();
        closedList.clear();
        gScore.clear();

        openList.add(start);
        gScore.put(start, 0);

        Set<ImmutablePoint> targetSet = grid.getTargetsAsImmutable();
        System.out.println("[A*] Démarrage avec " + start.boxPositions.size() + " caisses");
        System.out.println("[A*] Heuristique initiale: " + start.f);

        while (!openList.isEmpty()) {
            SokobanState curr = openList.poll();
            nodesExplored++;

            if (nodesExplored % 50000 == 0) {
                long elapsed = System.currentTimeMillis() - startTime;
                System.out.printf("[PROGRESS] %,d nœuds | f=%.1f | g=%d | open: %,d | %d ms\n",
                    nodesExplored, curr.f, curr.g, openList.size(), elapsed);
            }

            // But atteint
            if (curr.boxPositions.equals(targetSet)) {
                solutionState = curr;
                endTime = System.currentTimeMillis();
                System.out.printf("\n✓ [SUCCÈS] %d mouvements | %,d nœuds | %d ms\n",
                    curr.g, nodesExplored, (endTime - startTime));
                return true;
            }

            if (closedList.contains(curr)) continue;
            closedList.add(curr);

            for (SokobanState succ : getSuccessors(curr)) {
                int tentativeG = curr.g + 1;
                
                if (!gScore.containsKey(succ) || tentativeG < gScore.get(succ)) {
                    gScore.put(succ, tentativeG);
                    succ.g = tentativeG;
                    succ.f = tentativeG + calculateHeuristic(succ);

                    if (!openList.contains(succ)) {
                        openList.add(succ);
                    }
                }
            }

            if (nodesExplored > MAX_NODES) {
                endTime = System.currentTimeMillis();
                System.out.println("\n✗ [LIMITE] " + nodesExplored + " nœuds atteints");
                return false;
            }
        }

        endTime = System.currentTimeMillis();
        System.out.println("\n✗ [ÉCHEC] Aucune solution trouvée");
        return false;
    }

    /**
     * Reconstruit le chemin solution
     */
    public List<String> getSolutionPath() {
        if (solutionState == null) return null;
        
        List<String> path = new ArrayList<>();
        SokobanState s = solutionState;
        
        while (s.parent != null) {
            path.add(0, s.move);
            s = s.parent;
        }
        
        return path;
    }
}