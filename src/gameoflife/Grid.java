package gameoflife;

import neighborhood.*;
import java.util.*;


public class Grid {
    private Map<Position, Cellule> cellules;
    private int rows;
    private int cols;
    private Neighborhood neighborhood;
    private Generator generator;

    /**
     * Constructeur de la grille.
     * 
     * @param rows Le nombre de lignes de la grille
     * @param cols Le nombre de colonnes de la grille
     * @param neighborhood Le type de voisinage à utiliser
     */
    public Grid(int rows, int cols, Neighborhood neighborhood) {
        this.rows = rows;
        this.cols = cols;
        this.cellules = new HashMap<>();
        this.neighborhood = neighborhood;
        this.generator = new Generator();
        initializeGrid();
    }

    /**
     * Initialise la grille avec toutes les cellules mortes par défaut.
     */
    public final void initializeGrid() {
        cellules.clear();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                Position pos = new Position(i, j);
                cellules.put(pos, new Cellule(pos, false)); // Initialisation des cellules mortes par défaut
            }
        }
    }

    /**
     * Initialise la grille avec des cellules vivantes spécifiques.
     * 
     * @param initialAliveCells Liste des positions des cellules vivantes initiales
     */
    public final void initializeGrid(List<Position> initialAliveCells) {
        initializeGrid();
        for (Position pos : initialAliveCells) {
            cellules.put(pos, new Cellule(pos, true)); // Mets certaines cellules vivantes
        }
    }

    /**
     * Récupère la map des cellules.
     * 
     * @return La map des positions vers les cellules
     */
    public Map<Position, Cellule> getCellules() {
        return cellules;
    }

    /**
     * Récupère le type de voisinage utilisé.
     * 
     * @return L'implémentation de Neighborhood actuelle
     */
    public Neighborhood getNeighborhood() {
        return neighborhood;
    }

    /**
     * Définit le type de voisinage à utiliser.
     * 
     * @param neighborhood Le nouveau type de voisinage
     */
    public void setNeighborhood(Neighborhood neighborhood) {
        this.neighborhood = neighborhood;
    }

    /**
     * Récupère le générateur de la grille.
     * 
     * @return Le générateur associé à cette grille
     */
    public Generator getGenerator() {
        return this.generator;
    }

    /**
     * Calcule la prochaine génération de cellules.
     */
    public void nextGeneration() {
        generator.nextGeneration(this);
    }

    /**
     * Récupère le nombre de lignes de la grille.
     * 
     * @return Le nombre de lignes
     */
    public int getRows() {
        return rows;
    }

    /**
     * Récupère le nombre de colonnes de la grille.
     * 
     * @return Le nombre de colonnes
     */
    public int getCols() {
        return cols;
    }

    /**
     * Vérifie si une position est valide dans la grille.
     * 
     * @param pos La position à vérifier
     * @return true si la position est valide, false sinon
     */
    public boolean isValidPosition(Position pos) {
        return pos.getRow() >= 0 && pos.getRow() < rows && pos.getCol() >= 0 && pos.getCol() < cols;
    }

    /**
     * Modifie l'état d'une cellule à une position donnée.
     * 
     * @param pos La position de la cellule
     * @param alive true pour une cellule vivante, false pour morte
     */
    public void setCelluleState(Position pos, boolean alive) {
        if (!isValidPosition(pos)) return;  // position invalide

        Cellule cell = cellules.get(pos);

        if (cell != null) {
            cell.setAlive(alive);  // Si la cellule existe, on met simplement à jour son état
        } else if (alive) {
            cellules.put(pos, new Cellule(pos, true));  // Si la cellule n'existe pas et qu'elle est vivante, on l'ajoute
        }
    }

    /**
     * Récupère les voisins valides d'une cellule selon des directions données.
     * 
     * @param directions Les directions à vérifier
     * @param pos La position centrale
     * @return Liste des cellules voisines valides
     */
    public List<Cellule> getValidNeighbors(int[][] directions, Position pos) {
        List<Cellule> validNeighbors = new ArrayList<>();
        for (int[] dir : directions) {
            Position neighborPos = new Position(pos.getRow() + dir[0], pos.getCol() + dir[1]);
            if (isValidPosition(neighborPos) && cellules.containsKey(neighborPos)) {
                validNeighbors.add(cellules.get(neighborPos));
            }
        }
        return validNeighbors;
    }

    /**
     * Vérifie si toutes les cellules sont mortes.
     * 
     * @return true si aucune cellule vivante, false sinon
     */
    public boolean isAllDead() {
        for (Cellule cell : cellules.values()) {
            if (cell.isAlive()) {
                return false;
            }
        }
        return true;  // Aucune cellule vivante, la grille est vide
    }

    /**
     * Affiche la grille dans la console.
     */
    public void display() {
        System.out.println("Grille de Jeu de la Vie :");
        System.out.println(toString());
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                Position position = new Position(i, j);
                Cellule cell = cellules.get(position);
                sb.append(cell.isAlive() ? "x" : ".");
            }
            sb.append("\n");
        }
        return sb.toString();
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Grid otherGrid = (Grid) obj;
        return cellules.equals(otherGrid.cellules);
    }

    @Override
    public int hashCode() {
        return Objects.hash(new Position(rows, cols), cellules);
    }

    /**
     * Copie l'état d'une autre grille.
     * 
     * @param other La grille source à copier
     * @throws IllegalArgumentException Si les dimensions ne correspondent pas
     */
    public void copyFrom(Grid other) {
        if (this.getRows() != other.getRows() || this.getCols() != other.getCols()) {
            throw new IllegalArgumentException("Grid dimensions must match");
        }

        for (int i = 0; i < getRows(); i++) {
            for (int j = 0; j < getCols(); j++) {
                Position pos = new Position(i, j);
                Cellule otherCell = other.getCellules().get(pos);
                this.setCelluleState(pos, otherCell != null && otherCell.isAlive());
            }
        }
    }

    /**
     * Vérifie si la grille est vide (toutes cellules mortes).
     * 
     * @return true si la grille est vide, false sinon
     */
    public boolean isEmpty() {
        for (Cellule cell : cellules.values()) {
            if (cell.isAlive()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Convertit la grille en tableau de booléens.
     * 
     * @param grid La grille à convertir
     * @return Un tableau 2D où true représente une cellule vivante
     */
    public boolean[][] convertGridToBooleanArray(Grid grid) {
        boolean[][] result = new boolean[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                Position pos = new Position(i, j);
                Cellule cell = grid.getCellules().get(pos);
                result[i][j] = (cell != null && cell.isAlive());
            }
        }
        return result;
    }

}
