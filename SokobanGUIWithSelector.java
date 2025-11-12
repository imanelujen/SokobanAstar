
import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Interface graphique avec sélection de grilles
 */
public class SokobanGUIWithSelector extends JFrame {
    private static final Map<String, String[]> GRIDS = new HashMap<>();
    
    static {
        GRIDS.put("Facile 5x5 (1 caisse)", new String[] {
            "■■■■■",
            "■@$T■",
            "■□□□■",
            "■□□□■",
            "■■■■■"
        });
        
        GRIDS.put("Facile 7x7 (2 caisses)", new String[] {
            "■■■■■■■",
            "■□□□□□■",
            "■□$□T□■",
            "■□□@□□■",
            "■□$□T□■",
            "■□□□□□■",
            "■■■■■■■"
        });
        
        GRIDS.put("Moyen 7x7 (3 caisses)", new String[] {
            "■■■■■■■",
            "■□T□T□■",
            "■□$□$□■",
            "■□□@□□■",
            "■□□$□□■",
            "■□□T□□■",
            "■■■■■■■"
        });
        
        GRIDS.put("Moyen 9x9 (3 caisses)", new String[] {
            "■■■■■■■■■",
            "■□□□□□□□■",
            "■□$□□□□□■",
            "■□T□□□□□■",
            "■□$@□□□□■",
            "■□T$□□□□■",
            "■□□T□□□□■",
            "■□□□□□□□■",
            "■■■■■■■■■"
        });
        
        GRIDS.put("Difficile 10x10 (2 caisses)", new String[] {
            "■■■■■■■■■■",
            "■□□□□□□□□■",
            "■□□□□□□□□■",
            "■□□□□□□□□■",
            "■□$□@□$□□■",
            "■□T□□□T□□■",
            "■□□□□□□□□■",
            "■□□□□□□□□■",
            "■□□□□□□□□■",
            "■■■■■■■■■■"
        });
        
        GRIDS.put("Très Difficile 10x10 (4 caisses)", new String[] {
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
        });
        GRIDS.put("Très Difficile 10x10 2 (4 caisses)", new String[] {
            "■■■■■■■■■■",
            "■T□■□□■□T■",
            "■□■$□□$■□■",
            "■□■□□□□■□■",
            "■□□□@□□□□■",
            "■□■□□□□■□■",
            "■□■$□□$■□■",
            "■T□■□□■□T■",
            "■□□□□□□□□■",
            "■■■■■■■■■■"
        });
    }
    
    public SokobanGUIWithSelector() {
        setTitle("Sokoban A* - Sélection de grille");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(20, 20));
        
        JLabel titleLabel = new JLabel("Choisissez une grille Sokoban");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(0, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 50, 30, 50));
        
        // Créer un bouton pour chaque grille
        for (String gridName : GRIDS.keySet()) {
            JButton btn = new JButton(gridName);
            btn.setFont(new Font("Arial", Font.PLAIN, 16));
            btn.setPreferredSize(new Dimension(400, 50));
            
            // Colorer les boutons selon la difficulté
            if (gridName.contains("Facile")) {
                btn.setBackground(new Color(144, 238, 144)); // Vert clair
            } else if (gridName.contains("Moyen")) {
                btn.setBackground(new Color(255, 255, 153)); // Jaune
            } else if (gridName.contains("Difficile")) {
                btn.setBackground(new Color(255, 200, 150)); // Orange
            } else if (gridName.contains("Très Difficile")) {
                btn.setBackground(new Color(255, 153, 153)); // Rouge clair
            }
            
            btn.addActionListener(e -> {
                dispose();
                SwingUtilities.invokeLater(() -> {
                    SokobanGUI gui = new SokobanGUI(GRIDS.get(gridName));
                    gui.setVisible(true);
                });
            });
            
            buttonPanel.add(btn);
        }
        
        JLabel infoLabel = new JLabel(
            "<html><center>🎮 Utilisez les boutons de navigation pour voir la solution animée<br>" +
            "⏱️ Les grilles difficiles peuvent prendre quelques minutes</center></html>"
        );
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        infoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        infoLabel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        add(titleLabel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
        add(infoLabel, BorderLayout.SOUTH);
        
        pack();
        setLocationRelativeTo(null);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SokobanGUIWithSelector selector = new SokobanGUIWithSelector();
            selector.setVisible(true);
        });
    }
}