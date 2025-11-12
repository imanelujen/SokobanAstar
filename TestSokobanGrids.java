
import java.util.List;

public class TestSokobanGrids {
    
    public static void main(String[] args) {
        // Grille 8x8 corrigée (3 caisses alignées - SOLVABLE)
        String[] grid8x8_fixed = {
            "■■■■■■■■",
            "■□□□□□□■",
            "■□T□□□□■",
            "■□$@□□□■",
            "■□T□□□□■",
            "■□$□□□□■",
            "■□T□□□□■",
            "■■■■■■■■"
        };
        
        // Grille 10x10 CORRIGÉE (4 caisses - sans deadlocks)
        String[] grid10x10_fixed = {
            "■■■■■■■■■■",
            "■□□□□□□□□■",
            "■□□□□□□□□■",
            "■□$□□□$□□■",
            "■□T□@□T□□■",
            "■□$□□□$□□■",
            "■□T□□□T□□■",
            "■□□□□□□□□■",
            "■□□□□□□□□■",
            "■■■■■■■■■■"
        };
        
        // Grille 10x10 SIMPLE (2 caisses côte à côte)
        String[] grid10x10_simple = {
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
        };
        
        // Grille 9x9 MOYENNE (3 caisses en L)
        String[] grid9x9_medium = {
            "■■■■■■■■■",
            "■□□□□□□□■",
            "■□$□□□□□■",
            "■□T□□□□□■",
            "■□$@□□□□■",
            "■□T$□□□□■",
            "■□□T□□□□■",
            "■□□□□□□□■",
            "■■■■■■■■■"
        };
        
        // Grille 7x7 triangle (déjà testée avec succès)
        String[] grid7x7_triangle = {
            "■■■■■■■",
            "■□T□T□■",
            "■□$□$□■",
            "■□□@□□■",
            "■□□$□□■",
            "■□□T□□■",
            "■■■■■■■"
        };
        
        System.out.println("═══════════════════════════════════════════════");
        System.out.println("   TEST RÉSOLUTION SOKOBAN - GRILLES CORRIGÉES");
        System.out.println("═══════════════════════════════════════════════\n");
        
        // Test 1: Grille 7x7 (validation)
        testGrid("GRILLE 7x7 (3 caisses triangle) ✓", grid7x7_triangle);
        
        // Test 2: Grille 8x8 corrigée
        testGrid("GRILLE 8x8 CORRIGÉE (3 caisses)", grid8x8_fixed);
        
        // Test 3: Grille 9x9 moyenne
        testGrid("GRILLE 9x9 (3 caisses en L)", grid9x9_medium);
        
        // Test 4: Grille 10x10 simple
        testGrid("GRILLE 10x10 SIMPLE (2 caisses)", grid10x10_simple);
        
        // Test 5: Grille 10x10 difficile mais solvable
        System.out.println("\n⚠️  ATTENTION: Grille difficile (4 caisses)");
        System.out.println("    Peut prendre 1-5 minutes...\n");
        testGrid("GRILLE 10x10 DIFFICILE (4 caisses)", grid10x10_fixed);
    }
    
    private static void testGrid(String name, String[] gridLines) {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║  " + name);
        System.out.println("╚════════════════════════════════════════╝");
        
        // Afficher la grille
        System.out.println("\n📋 Configuration:");
        for (String line : gridLines) {
            System.out.println("   " + line);
        }
        System.out.println();
        
        // Résoudre
        SokobanGrid grid = new SokobanGrid(gridLines);
        SokobanAStar solver = new SokobanAStar(grid);
        
        boolean solved = solver.solve();
        
        if (solved) {
            List<String> path = solver.getSolutionPath();
            System.out.println("\n✅ SOLUTION:");
            
            // Afficher les 10 premiers mouvements
            int max = Math.min(10, path.size());
            for (int i = 0; i < max; i++) {
                System.out.printf("   %2d. %s\n", i + 1, path.get(i));
            }
            if (path.size() > 10) {
                System.out.println("   ... (" + (path.size() - 10) + " mouvements supplémentaires)");
            }
            
            // Métriques
            long time = solver.endTime - solver.startTime;
            double seconds = time / 1000.0;
            System.out.println("\n📊 MÉTRIQUES:");
            System.out.printf("   ⏱️  Temps: %.2f secondes\n", seconds);
            System.out.printf("   🔍 Nœuds explorés: %,d\n", solver.nodesExplored);
            System.out.printf("   👣 Mouvements: %d\n", path.size());
            System.out.printf("   💡 Efficacité: %.2f%%\n", 
                (path.size() / (double)solver.nodesExplored) * 100);
        } else {
            System.out.println("\n❌ Échec de la résolution");
            long time = solver.endTime - solver.startTime;
            System.out.printf("   Temps écoulé: %.2f secondes\n", time / 1000.0);
            System.out.printf("   Nœuds explorés: %,d\n", solver.nodesExplored);
        }
        
        System.out.println("\n" + "─".repeat(50));
    }
}