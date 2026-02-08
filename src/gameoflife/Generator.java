package gameoflife;

import neighborhood.*;
import rule.*;
import java.util.*;

public class Generator {
    private Rules rules;
    private int nbrGeneration = 0;
    private Neighborhood neighborhood;
    private static final Integer MAX_GENERATION = Integer.MAX_VALUE;


    private List<Grid> history = new ArrayList<>();

    /**
     * Constructeur par défaut.
     * Initialise avec les règles de Conway et le voisinage de Moore.
     */
    public Generator() {
        //par defaut Conway et Moore
        neighborhood = new MooreNeighborhood();
        this.rules = null; // ConwayRule.conwayRule()
    }

    /**
     * Définit les règles à utiliser pour le calcul des générations.
     * 
     * @param rules Les règles à appliquer
     */
    public void setRules(Rules rules) {
        this.rules = rules;
    }

     /**
     * Récupère les règles actuellement utilisées.
     * 
     * @return Les règles en cours d'utilisation
     */
    public Rules getRules() {
        return this.rules;
    }

    /**
     * Récupère le type de voisinage utilisé.
     * 
     * @return Le voisinage actuel
     */
    public Neighborhood getNeighborhood() {
        return this.neighborhood;
    }

    /**
     * Récupère le nombre de générations calculées.
     * 
     * @return Le compteur de générations
     */
    public int getGeneratorCount() {
        return this.nbrGeneration;
    }

    /**
     * Calcule et retourne la prochaine génération.
     * 
     * @param grid La grille actuelle
     * @return La nouvelle génération de la grille
     */
    public Grid nextGeneration(Grid grid) {
        System.out.println("Génération " + this.nbrGeneration + ": \n  Population :"+countAliveCells(grid) );
        grid.display();
        Grid nextGrid = createNextGrid(grid);
        grid.copyFrom(nextGrid);
        nbrGeneration++;
        return nextGrid;
    }

    /**
     * Crée une nouvelle grille représentant la génération suivante.
     * 
     * @param grid La grille actuelle
     * @return La nouvelle grille générée
     */
    public Grid createNextGrid(Grid grid) {
        int row = grid.getRows();
        int col = grid.getCols();

        Grid nextGrid = new Grid(row, col, neighborhood);
        for (int i = 0; i < row; i++) {
            for (int j = 0; j < col; j++) {

                Position position = new Position(i, j);
                Cellule currentCell = grid.getCellules().get(position);

                List<Cellule> neighbors = neighborhood.getNeighbors(grid, position);
                int aliveNeighbors = (int) neighbors.stream().filter(Cellule::isAlive).count();

                Rules currentRules = (rules != null) ? rules : ConwayRule.conwayRule(); // Utiliser les règles de Conway si rules est null
                boolean nextState = currentRules.apply(currentCell, aliveNeighbors);

                nextGrid.setCelluleState(position, nextState);
            }
        }
        return nextGrid;
    }

     /**
     * Détermine la période d'un motif répétitif dans l'historique.
     * 
     * @return La période du motif, ou -1 si aucun motif répétitif n'est détecté
     */
    public int getPeriod() {
        if (history.size() < 2) {
            return -1;
        }

        Grid currentState = history.get(history.size() - 1);
        for (int period = 1; period < history.size(); period++) {
            if (history.size() % period == 0) {
                boolean cycleFound = true;
                for (int i = 0; i < history.size() - period; i++) {
                    if (!history.get(i).equals(history.get(i + period))) {
                        cycleFound = false;
                        break;
                    }
                }
                if (cycleFound && history.get(history.size() - period).equals(currentState)) {
                    return period;
                }
            }
        }
        return -1;
    }

    /**
     * Exécute une étape de simulation et retourne l'état résultant.
     * 
     * @param grid La grille de départ
     * @return Un code indiquant le résultat :
     *         0 = simulation continue
     *         1 = grille vide
     *         2 = oscillation détectée
     *         3 = grille stable
     *         4 = nombre maximal de générations atteint
     */
    public int runSimulation(Grid grid) {
        if (rules == null) {
            rules = ConwayRule.conwayRule();
        }

        if (nbrGeneration >= MAX_GENERATION) {
            System.out.println("Nombre maximal de générations atteint. Simulation arrêtée.");
            return 4; // Maximum generations reached
        }

        Grid nextGrid = nextGeneration(grid);

        if (nextGrid.isAllDead()) {
            return 1; // Grid is empty
        }

        if (history.contains(nextGrid)) {
            return 2; //  Oscillation detected
        }

        history.add(nextGrid); // Add nextGrid to history instead of grid

        if (nbrGeneration >= 2 && history.get(history.size() - 2).equals(nextGrid)) {
            return 3; // Grid is stable
        }

        grid.copyFrom(nextGrid);
        return 0; // Continue simulation
    }

    /**
     * Définit le type de voisinage à utiliser.
     * 
     * @param neighborhood Le nouveau voisinage à utiliser
     */
    public void setNeighborhood(Neighborhood neighborhood) {
        this.neighborhood = neighborhood;
    }

   /**
     * Compte le nombre de cellules vivantes dans une grille.
     * 
     * @param grid La grille à analyser
     * @return Le nombre de cellules vivantes
     */
    public int countAliveCells(Grid grid) {
        int count = 0;
        for(int i = 0; i < grid.getRows(); i++) {
            for(int j = 0; j < grid.getCols(); j++) {
                Position position = new Position(i, j);
                if(grid.getCellules().get(position).isAlive()) {
                    count++;
                }
            }
        }
        return count;
    }

}
