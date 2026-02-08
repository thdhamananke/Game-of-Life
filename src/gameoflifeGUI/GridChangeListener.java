package gameoflifeGUI;

/**
 * Interface permettant d'écouter les changements d'état d'une grille du Jeu de la Vie.
 * Les classes implémentant cette interface sont notifiées lorsque la grille est modifiée.
 */
public interface GridChangeListener {

    /**
     * Méthode appelée lorsque l'état de la grille change.
     * 
     * @param newState Le nouvel état de la grille sous forme de tableau 2D,
     *                où true représente une cellule vivante et false une cellule morte
     */
    void gridChanged(boolean[][] newState);
}