package apps;

import java.util.Scanner;

/**
 * Classe principale du programme du Jeu de la Vie.
 * <p>
 * Cette classe contient le point d'entrée principal (main) qui :
 * <ul>
 *   <li>Récupère les paramètres initiaux auprès de l'utilisateur</li>
 *   <li>Configure le mode de simulation</li>
 *   <li>Lance l'exécution du jeu</li>
 * </ul>
 */
public class Main {

    /**
     * Point d'entrée principal du programme.
     * <p>
     * Le programme suit ces étapes :
     * <ol>
     *   <li>Demande à l'utilisateur la taille de la grille (lignes/colonnes)</li>
     *   <li>Propose le choix entre mode Classique et HashLife</li>
     *   <li>Configure le jeu avec les paramètres saisis</li>
     *   <li>Lance la simulation</li>
     * </ol>
     * 
     * @param args Arguments de la ligne de commande (non utilisés dans cette application)
     * 
     * @see GameSetup
     */
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            int rows = 0;
            int cols = 0;

            // Demander le nombre de lignes
            System.out.println("Entrez le nombre de lignes de la grille : ");
            while (!scanner.hasNextInt()) {
                System.out.println("Veuillez entrer un entier valide pour les lignes : ");
                scanner.next();
            }
            rows = scanner.nextInt();

            // Demander le nombre de colonnes
            System.out.println("Entrez le nombre de colonnes de la grille : ");
            while (!scanner.hasNextInt()) {
                System.out.println("Veuillez entrer un entier valide pour les colonnes : ");
                scanner.next();
            }
            cols = scanner.nextInt();
            scanner.nextLine();

            // Demander le mode de simulation avec options numériques
            System.out.println("Choisissez le mode de simulation :");
            System.out.println("1. Classique");
            System.out.println("2. HashLife");
            System.out.println("Entrez le numéro du mode souhaité : ");
            while (!scanner.hasNextInt()) {
                System.out.println("Veuillez entrez un numéro valide : ");
                scanner.next();
            }
            int modeChoice = scanner.nextInt();
            scanner.nextLine();

            // Configurer et lancer le jeu en fonction du mode choisi
            GameSetup gameSetup = new GameSetup(rows, cols);
            
            if (modeChoice == 2) {
                System.out.println("Lancement de la simulation HashLife...");
                gameSetup.setUseHashLife(true); 
            } else if (modeChoice == 1) {
                System.out.println("Lancement de la simulation Classique...");
                gameSetup.setUseHashLife(false); 
            } else {
                System.out.println("Vous avez choisi "+ modeChoice + ". Lancement en mode Classique par défaut.");
                gameSetup.setUseHashLife(false);
            }
            
            gameSetup.configureGame(); // Configurer le jeu (règles, voisinage ..)
            gameSetup.startGame();
        }

    }
}