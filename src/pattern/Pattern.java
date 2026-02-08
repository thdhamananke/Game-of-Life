package pattern;

import gameoflife.Grid;
import gameoflife.Position;
import gameoflifeGUI.*;

import java.io.*;
import java.util.*;
import javax.swing.JOptionPane;

public class Pattern {

    public static void initializeGrid(Grid grid, String pattern) throws IOException {
        switch (pattern.toLowerCase()) {
            case "vide":
                initializeEmptyGrid(grid);
                break;
            case "aleatoire":
                initializeRandomGrid(grid);
                break;
            default:
                loadPattern(grid, pattern); // Charger un motif prédéfini
                break;
        }
    }

    private static void initializeEmptyGrid(Grid grid) {
        for (int i = 0; i < grid.getRows(); i++) {
            for (int j = 0; j < grid.getCols(); j++) {
                Position position = new Position(i, j);
                grid.setCelluleState(position, false);
            }
        }
    }

    /**
     * Initialise aléatoirement l'état des cellules dans la grille donnée.
     * 
     * Cette méthode parcourt chaque cellule de la grille et lui attribue un état vivant ou mort de manière aléatoire.
     * L'état vivant ou mort est déterminé par la méthode `nextBoolean()` de la classe `Random`.
     * 
     * @param grid La grille à initialiser. Chaque cellule de cette grille verra son état attribué de manière aléatoire.
    */
    public static void initializeRandomGrid(Grid grid) {
        Random rand = new Random();
        for (int i = 0; i < grid.getRows(); i++) {
            for (int j = 0; j < grid.getCols(); j++) {
                boolean isAlive = rand.nextBoolean();
                Position position = new Position(i, j);
                grid.setCelluleState(position, isAlive);
            }
        }
    }


    public static void loadPattern(Grid grid, String pattern) throws IOException {
        // Accéder au fichier de manière relative depuis resources
        String filePath = "/pattern/" + pattern + ".txt"; // Remarque : préfixe "/" pour accéder au classpath

        // Charger le fichier en utilisant getResourceAsStream pour accéder au classpath
        InputStream inputStream = Pattern.class.getResourceAsStream(filePath);
        
        if (inputStream == null) {
            throw new IOException("Le fichier " + filePath + " n'a pas été trouvé.");
        }

        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));

        // Lire les dimensions du pattern
        int rows = Integer.parseInt(reader.readLine());
        int cols = Integer.parseInt(reader.readLine());

        // Vérification de la taille de la grille par rapport au motif
        if (rows > grid.getRows() || cols > grid.getCols()) {
            JOptionPane.showMessageDialog(
                    null,
                    "La grille est petite pour ce motif.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
            reader.close();
            return; // éviter d'appliquer un motif partiel
        }

        boolean[][] state = new boolean[rows][cols];

        // Application du motif
        for (int i = 0; i < rows; i++) {
            String line = reader.readLine();
            if (line == null) {
                reader.close();
                throw new IOException("Fichier de motif mal formaté : ligne manquante.");
            }
            for (int j = 0; j < cols; j++) {
                boolean isAlive = line.charAt(j) == '1';
                state[i][j] = isAlive;
            }
        }

        // Fermer le fichier
        reader.close();

        // Calculer la position centrale pour appliquer le motif
        int startRow = (grid.getRows() - rows) / 2;
        int startCol = (grid.getCols() - cols) / 2;

        // Update the grid with the new state at the center
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                Position position = new Position(startRow + i, startCol + j);
                grid.setCelluleState(position, state[i][j]);
            }
        }
    }


    public static void initializeGrid(GridPanel gridPanel, String pattern) throws IOException {
        switch (pattern.toLowerCase()) {
            case "vide":
                initializeEmptyGrid(gridPanel);
                break;
            case "random":
                initializeRandomGrid(gridPanel);
                break;
            default:
                loadPattern(gridPanel, pattern); // Charger un motif prédéfini
                break;
        }
    }

    private static void initializeEmptyGrid(GridPanel gridPanel) {
        boolean[][] cellStates = new boolean[gridPanel.getRows()][gridPanel.getColumns()];
        for (int i = 0; i < gridPanel.getRows(); i++) {
            for (int j = 0; j < gridPanel.getColumns(); j++) {
                cellStates[i][j] = false;
            }
        }
        gridPanel.updateGrid(cellStates);
    }

    private static void initializeRandomGrid(GridPanel gridPanel) {
        Random rand = new Random();
        boolean[][] cellStates = new boolean[gridPanel.getRows()][gridPanel.getColumns()];
        for (int i = 0; i < gridPanel.getRows(); i++) {
            for (int j = 0; j < gridPanel.getColumns(); j++) {
                cellStates[i][j] = rand.nextBoolean();
            }
        }
        gridPanel.updateGrid(cellStates);
    }

    public static void loadPattern(GridPanel gridPanel, String pattern) throws IOException {
        // Accéder au fichier de manière relative depuis resources
        String filePath = "/pattern/" + pattern + ".txt"; // Le préfixe "/" est important pour accéder au classpath
        InputStream inputStream = Pattern.class.getResourceAsStream(filePath);
        
        if (inputStream == null) {
            throw new IOException("Le fichier " + filePath + " n'a pas été trouvé.");
        }

        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));

        // Lire les dimensions du pattern
        int rows = Integer.parseInt(reader.readLine());
        int cols = Integer.parseInt(reader.readLine());

        // Vérification de la taille de la grille par rapport au motif
        if (rows > gridPanel.getRows() || cols > gridPanel.getColumns()) {
            JOptionPane.showMessageDialog(
                    null,
                    "La grille est trop petite pour ce motif.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
            reader.close();
            return; // Éviter d'appliquer un motif partiel
        }

        boolean[][] state = new boolean[rows][cols];

        // Application du motif
        for (int i = 0; i < rows; i++) {
            String line = reader.readLine();
            if (line == null) {
                reader.close();
                throw new IOException("Fichier de motif mal formaté : ligne manquante.");
            }
            for (int j = 0; j < cols; j++) {
                boolean isAlive = line.charAt(j) == '1';
                state[i][j] = isAlive;
            }
        }

        // Fermer le fichier
        reader.close();

        // Calculer la position centrale pour appliquer le motif
        int startRow = (gridPanel.getRows() - rows) / 2;
        int startCol = (gridPanel.getColumns() - cols) / 2;

        // Mise à jour de l'état de la grille au centre
        boolean[][] currentState = gridPanel.getGridState();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                currentState[startRow + i][startCol + j] = state[i][j];
            }
        }
        gridPanel.updateGrid(currentState);
    }

}
