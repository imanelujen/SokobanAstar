
import javax.swing.*;
import java.awt.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Interface graphique pour visualiser la résolution de Sokoban
 */
public class SokobanGUI extends JFrame {
    private JPanel gridPanel;
    private JTextArea solutionArea;
    private JLabel metricsLabel;
    private JButton nextStepButton;
    private JButton prevStepButton;
    private JButton autoPlayButton;
    private SokobanGrid grid;
    private SokobanAStar solver;
    private List<String> solution;
    private int currentStep = 0;
    private Timer animationTimer;
    private SokobanState currentState;
    
    private static final int CELL_SIZE = 50;
    
    public SokobanGUI(String[] gridLines) {
        this.grid = new SokobanGrid(gridLines);
        this.solver = new SokobanAStar(grid);
        
        setTitle("Sokoban A* Solver - Animation");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        // Panel pour la grille
        gridPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawGrid(g);
            }
        };
        gridPanel.setPreferredSize(new Dimension(
            grid.getWidth() * CELL_SIZE + 20, 
            grid.getHeight() * CELL_SIZE + 60
        ));
        gridPanel.setBackground(Color.WHITE);
        
        // Panel de contrôle
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton solveButton = new JButton("🔍 Résoudre");
        solveButton.setFont(new Font("Arial", Font.BOLD, 14));
        solveButton.addActionListener(e -> solve());
        
        JButton resetButton = new JButton("🔄 Réinitialiser");
        resetButton.setFont(new Font("Arial", Font.BOLD, 14));
        resetButton.addActionListener(e -> reset());
        
        prevStepButton = new JButton("◀ Précédent");
        prevStepButton.setFont(new Font("Arial", Font.BOLD, 14));
        prevStepButton.setEnabled(false);
        prevStepButton.addActionListener(e -> previousStep());
        
        nextStepButton = new JButton("Suivant ▶");
        nextStepButton.setFont(new Font("Arial", Font.BOLD, 14));
        nextStepButton.setEnabled(false);
        nextStepButton.addActionListener(e -> nextStep());
        
        autoPlayButton = new JButton("▶ Auto");
        autoPlayButton.setFont(new Font("Arial", Font.BOLD, 14));
        autoPlayButton.setEnabled(false);
        autoPlayButton.addActionListener(e -> toggleAutoPlay());
        
        controlPanel.add(solveButton);
        controlPanel.add(resetButton);
        controlPanel.add(prevStepButton);
        controlPanel.add(nextStepButton);
        controlPanel.add(autoPlayButton);
        
        // Zone de texte pour la solution
        solutionArea = new JTextArea(15, 35);
        solutionArea.setEditable(false);
        solutionArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(solutionArea);
        
        // Label pour les métriques
        metricsLabel = new JLabel("Prêt à résoudre...");
        metricsLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        metricsLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        // Panel principal
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.add(gridPanel, BorderLayout.CENTER);
        mainPanel.add(controlPanel, BorderLayout.SOUTH);
        
        // Panel droit pour info
        JPanel rightPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("📋 Solution:");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        rightPanel.add(titleLabel, BorderLayout.NORTH);
        rightPanel.add(scrollPane, BorderLayout.CENTER);
        rightPanel.add(metricsLabel, BorderLayout.SOUTH);
        
        add(mainPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
        
        pack();
        setLocationRelativeTo(null);
    }
    
    private void drawGrid(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
                            RenderingHints.VALUE_ANTIALIAS_ON);
        
        int offsetX = 10;
        int offsetY = 10;
        
        // État à afficher (initial ou actuel pendant l'animation)
         Point playerPos = (currentState != null) 
         ? currentState.playerPos.toPoint() 
         : grid.getInitialPlayerPos();

        java.util.Set<Point> boxes = (currentState != null) 
        ? currentState.boxPositions.stream().map(ImmutablePoint::toPoint).collect(Collectors.toSet())
        : grid.getInitialBoxes();

        for (int y = 0; y < grid.getHeight(); y++) {
            for (int x = 0; x < grid.getWidth(); x++) {
                int px = offsetX + x * CELL_SIZE;
                int py = offsetY + y * CELL_SIZE;
                
                Point pos = new Point(x, y);
                
                // Fond de la case
                if (grid.getTargets().contains(pos)) {
                    g2d.setColor(new Color(255, 255, 200)); // Jaune clair
                    g2d.fillRect(px, py, CELL_SIZE, CELL_SIZE);
                } else {
                    g2d.setColor(Color.WHITE);
                    g2d.fillRect(px, py, CELL_SIZE, CELL_SIZE);
                }
                
                // Bordure
                g2d.setColor(Color.LIGHT_GRAY);
                g2d.drawRect(px, py, CELL_SIZE, CELL_SIZE);
                
                // Éléments
                if (grid.isWall(x, y)) {
                    g2d.setColor(Color.DARK_GRAY);
                    g2d.fillRect(px, py, CELL_SIZE, CELL_SIZE);
                } else if (boxes.contains(pos)) {
                    // Caisse
                    boolean onTarget = grid.getTargets().contains(pos);
                    if (onTarget) {
                        g2d.setColor(new Color(34, 139, 34)); // Vert foncé (bien placée)
                    } else {
                        g2d.setColor(new Color(139, 69, 19)); // Marron
                    }
                    g2d.fillRect(px + 10, py + 10, CELL_SIZE - 20, CELL_SIZE - 20);
                    g2d.setColor(Color.BLACK);
                    g2d.drawRect(px + 10, py + 10, CELL_SIZE - 20, CELL_SIZE - 20);
                    
                    // Dessiner un $ au milieu
                    g2d.setFont(new Font("Arial", Font.BOLD, 20));
                    g2d.drawString("$", px + 18, py + 33);
                }
                
                if (grid.getTargets().contains(pos) && !boxes.contains(pos)) {
                    // Cible vide
                    g2d.setColor(Color.RED);
                    g2d.fillOval(px + 15, py + 15, CELL_SIZE - 30, CELL_SIZE - 30);
                    g2d.setColor(Color.WHITE);
                    g2d.setFont(new Font("Arial", Font.BOLD, 16));
                    g2d.drawString("T", px + 19, py + 34);
                }
                
                if (playerPos.equals(pos)) {
                    // Joueur
                    g2d.setColor(new Color(30, 144, 255)); // Bleu dodger
                    g2d.fillOval(px + 12, py + 12, CELL_SIZE - 24, CELL_SIZE - 24);
                    g2d.setColor(Color.WHITE);
                    g2d.setFont(new Font("Arial", Font.BOLD, 20));
                    g2d.drawString("@", px + 18, py + 35);
                }
            }
        }
        
        // Afficher le numéro de l'étape
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        if (solution != null && currentStep > 0) {
            g2d.drawString("📍 Étape: " + currentStep + "/" + solution.size(), 
                          offsetX, offsetY + grid.getHeight() * CELL_SIZE + 30);
        } else {
            g2d.drawString("État initial", offsetX, offsetY + grid.getHeight() * CELL_SIZE + 30);
        }
    }
    
   private void solve() {
    solutionArea.setText("Résolution en cours...\n");
    metricsLabel.setText("Calcul...");

    SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
        @Override
        protected Boolean doInBackground() {
            System.out.println("[DEBUG] Démarrage A*...");
            return solver.solve();
        }

@Override
protected void done() {
    try {
        boolean solved = get();
        if (solved) {
            solution = solver.getSolutionPath();
            currentStep = 0;
            currentState = new SokobanState(
            grid.getInitialPlayerPos(), 
            grid.getInitialBoxes()
            ).copyForAnimation();
            StringBuilder sb = new StringBuilder("SOLUTION TROUVÉE!\n\n");
            sb.append("Total: ").append(solution.size()).append(" mouvements\n");
            sb.append("━━━━━━━━━━━━━━━━━━━━━━\n\n");
            for (int i = 0; i < solution.size(); i++) {
                sb.append(String.format("%3d. %s\n", i + 1, solution.get(i)));
            }
            solutionArea.setText(sb.toString());

            long time = solver.endTime - solver.startTime;
            int nodes = solver.nodesExplored;
            int moves = solution.size();

            metricsLabel.setText(String.format(
                "<html><b>%d ms</b> | <b>%d nœuds</b> | <b>%d mouvements</b></html>",
                time, nodes, moves
            ));

            nextStepButton.setEnabled(true);
            autoPlayButton.setEnabled(true);

            JOptionPane.showMessageDialog(SokobanGUI.this,
                "Solution trouvée en " + moves + " mouvements !", "Succès", JOptionPane.INFORMATION_MESSAGE);
        } else {
            solutionArea.setText("Aucune solution trouvée.");
            metricsLabel.setText("Échec");
        }
    } catch (Exception e) {
        solutionArea.setText("ERREUR: " + e.getMessage());
        e.printStackTrace();
    }
}
    };

    worker.execute();
}
    
    private void nextStep() {
        if (solution == null || currentStep >= solution.size()) return;
        
        // Appliquer le mouvement
        String move = solution.get(currentStep);
        applyMove(move);
        currentStep++;
        
        prevStepButton.setEnabled(currentStep > 0);
        nextStepButton.setEnabled(currentStep < solution.size());
        
        gridPanel.repaint();
        
        // Scroll vers l'étape actuelle
        solutionArea.setCaretPosition(0);
    }
    
    private void previousStep() {
        if (solution == null || currentStep <= 0) return;
        
        currentStep--;
        
        // Reconstruire l'état depuis le début
        currentState = new SokobanState(grid.getInitialPlayerPos(), grid.getInitialBoxes());
        for (int i = 0; i < currentStep; i++) {
            applyMove(solution.get(i));
        }
        
        prevStepButton.setEnabled(currentStep > 0);
        nextStepButton.setEnabled(currentStep < solution.size());
        
        gridPanel.repaint();
    }
    
    private void applyMove(String move) {
    if (currentState == null) return;
    
    int dx = 0, dy = 0;
    
    if (move.contains("Haut")) dy = -1;
    else if (move.contains("Bas")) dy = 1;
    else if (move.contains("Gauche")) dx = -1;
    else if (move.contains("Droite")) dx = 1;
    
    ImmutablePoint oldPos = currentState.playerPos;
    ImmutablePoint newPlayerPos = new ImmutablePoint(oldPos.x + dx, oldPos.y + dy);
    
    Set<ImmutablePoint> newBoxes = new HashSet<>(currentState.boxPositions);
    
    if (newBoxes.contains(newPlayerPos)) {
        ImmutablePoint newBoxPos = new ImmutablePoint(newPlayerPos.x + dx, newPlayerPos.y + dy);
        newBoxes.remove(newPlayerPos);
        newBoxes.add(newBoxPos);
    }
    
    currentState = new SokobanState(newPlayerPos, newBoxes);
    currentState.g = currentState.g + 1;
    currentState.move = move;
}
    
    private void toggleAutoPlay() {
        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.stop();
            autoPlayButton.setText("▶ Auto");
        } else {
            animationTimer = new Timer(500, e -> {
                if (currentStep < solution.size()) {
                    nextStep();
                } else {
                    animationTimer.stop();
                    autoPlayButton.setText("▶ Auto");
                    JOptionPane.showMessageDialog(SokobanGUI.this, 
                        "Animation terminée!", 
                        "Fin", JOptionPane.INFORMATION_MESSAGE);
                }
            });
            animationTimer.start();
            autoPlayButton.setText("⏸ Pause");
        }
    }
    
    private void reset() {
        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.stop();
        }
        solver = new SokobanAStar(grid);
        solution = null;
        currentStep = 0;
        currentState = null;
        solutionArea.setText("");
        metricsLabel.setText("Prêt à résoudre...");
        nextStepButton.setEnabled(false);
        prevStepButton.setEnabled(false);
        autoPlayButton.setEnabled(false);
        autoPlayButton.setText("▶ Auto");
        gridPanel.repaint();
    }
    
    public static void main(String[] args) {
        // Grille de test simple
        String[] testGrid = {
            "■■■■■■■■■■",
            "■□□□□□□□□■",
            "■□■■□■■□□■",
            "■□$□T□$□□■",
            "■□■□@□■□□■",
            "■□$□T□$□□■",
            "■□■■□■■□□■",
            "■□□T□□T□□■",
            "■□□□□□□□□■",
            "■■■■■■■■■■"
        };

        
        SwingUtilities.invokeLater(() -> {
            SokobanGUI gui = new SokobanGUI(testGrid);
            gui.setVisible(true);
        });
    }
}