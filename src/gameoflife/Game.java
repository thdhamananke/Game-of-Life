package gameoflife;

import neighborhood.*;
import rule.*;
import java.util.*;


public class Game {
    private Grid grid;
    private Generator generator;
    private Neighborhood neighborhood;
    private Rules rules;

    /**
     * Constructeur du jeu.
     * 
     * @param rows Nombre de lignes de la grille
     * @param cols Nombre de colonnes de la grille
     */
    public Game(int rows, int cols) {
        this.neighborhood = new MooreNeighborhood(); // Default neighborhood
        this.grid = new Grid(rows, cols, this.neighborhood);
        this.generator = new Generator();
        this.rules = ConwayRule.conwayRule(); // Default rules
    }   

    /**
     * Récupère les règles actuelles du jeu.
     * 
     * @return Les règles en cours d'utilisation
     */
    public Rules getRules() {
       return rules;
    }

    /**
     * Définit le type de voisinage à utiliser.
     * 
     * @param neighborhood Le nouveau type de voisinage
     */
    public void setNeighborhood(Neighborhood neighborhood) {
        this.neighborhood = neighborhood;
        this.grid.setNeighborhood(neighborhood);
        this.generator.setNeighborhood(neighborhood);
    }

    /**
     * Récupère le type de voisinage actuel.
     * 
     * @return Le voisinage en cours d'utilisation
     */
    public Neighborhood getNeighborhood() {
        return this.neighborhood;
    }

    /**
     * Définit les règles du jeu.
     * 
     * @param rules Les nouvelles règles à appliquer
     */
    public void setRules(Rules rules) {
        this.rules = rules;
        generator = new Generator();
        generator.setNeighborhood(this.neighborhood);
    }

    /**
     * Récupère le générateur de nouvelles générations.
     * 
     * @return Le générateur associé à ce jeu
     */
    public Generator getGenerator() {
        return generator;
    }

    /**
     * Initialise la grille manuellement via l'entrée utilisateur.
     */
    public void initializeGridManually() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Initialisation manuelle de la grille :");
        for (int i = 0; i < grid.getRows(); i++) {
            for (int j = 0; j < grid.getCols(); j++) {
                System.out.print("Cellule [" + i + "," + j + "] vivante ? (y/n): ");
                String input = scanner.nextLine();
                grid.setCelluleState(new Position(i, j), input.equalsIgnoreCase("y"));
            }
        }
    }

    /**
     * Lance une itération du jeu (passe à la génération suivante).
     */
    public void start() {
       generator.nextGeneration(grid);

    }

    /**
     * Calcule et retourne l'état de la prochaine génération.
     * 
     * @return Un tableau 2D représentant l'état futur des cellules
     */
   public boolean[][] getnextGridState() {
       Grid nextgrid =generator.createNextGrid(grid);
       boolean[][] gridState = new boolean[nextgrid.getRows()][nextgrid.getCols()];
       for (int i = 0; i < nextgrid.getRows(); i++) {
           for (int j = 0; j < nextgrid.getCols(); j++) {
               Position pos = new Position(i, j);
               Cellule cell = nextgrid.getCellules().get(pos);
               gridState[i][j] = cell != null && cell.isAlive();
           }
       }
       return gridState;
   }

    /**
     * Convertit l'état actuel de la grille en tableau booléen.
     * 
     * @return Un tableau 2D où true représente une cellule vivante
     */
    public boolean[][] getGridState() {
        boolean[][] gridState = new boolean[grid.getRows()][grid.getCols()];
        for (int i = 0; i < grid.getRows(); i++) {
            for (int j = 0; j < grid.getCols(); j++) {
                Position pos = new Position(i, j);
                Cellule cell = grid.getCellules().get(pos);
                gridState[i][j] = cell != null && cell.isAlive();
            }
        }
        boolean cell = true;
        gridState[1][1] = cell ;
        return gridState;
    }
    
    /**
     * Initialise la grille à partir d'un tableau booléen.
     * 
     * @param gridState Le tableau 2D représentant les états initiaux des cellules
     */
    public void initializeGrid(boolean[][] gridState) {
        for (int i = 0; i < gridState.length; i++) {
            for (int j = 0; j < gridState[i].length; j++) {
                Position pos = new Position(i, j);
                grid.setCelluleState(pos, gridState[i][j]);
            }
        }
    }

    /**
     * Modifie la taille de la grille.
     * 
     * @param rows Nouveau nombre de lignes
     * @param cols Nouveau nombre de colonnes
     */
    public void setGridSize(int rows, int cols) {
        this.grid = new Grid(rows, cols, this.neighborhood);
    }

    /**
     * Récupère la grille actuelle.
     * 
     * @return La grille du jeu
     */
    public Grid getGrid() {
        return grid;
    }

    /**
     * Remplace la grille actuelle par une nouvelle.
     * 
     * @param newgrid La nouvelle grille à utiliser
     */
    public void setGrid(Grid newgrid) {
        this.grid =newgrid;
    }
}
