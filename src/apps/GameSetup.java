package apps;

import java.io.IOException;
import java.util.Scanner;
import rule.*;
import neighborhood.*;
import gameoflife.*;
import hashlife.Hashlife;
import pattern.*;

public class GameSetup {
    private Game game;
    private boolean useHashLife = false; // Par défaut, utiliser la simulation classique
    Scanner scanner = new Scanner(System.in);

     /**
     * Constructeur de la configuration du jeu.
     * 
     * @param rows Nombre de lignes de la grille
     * @param cols Nombre de colonnes de la grille
     */
    public GameSetup(int rows, int cols) {
        this.game = new Game(rows, cols);
    }

    /**
     * Configure les paramètres du jeu via des saisies utilisateur.
     * <p>
     * Cette méthode guide l'utilisateur pour :
     * <ol>
     *   <li>Définir les règles du jeu</li>
     *   <li>Choisir le type de voisinage</li>
     *   <li>Initialiser la grille (manuelle, aléatoire ou motif prédéfini)</li>
     * </ol>
     */
    public void configureGame() {
        // Configuration des règles
        Rules rules = new Rules(new int[]{}, new int[]{});
        while (true) {
            System.out.println("Entrez la chaîne de règles (ex: \"B-2,3/S-5,1\") : ");
            String ruleString = scanner.next();

            try {
                rules.configure(ruleString);
                break; // sortie si configuration réussie
            } catch (IllegalArgumentException e) {
                System.out.println("Format invalide : " + e.getMessage());
                System.out.println("Veuillez réessayer.\n");
            }
        }
        game.setRules(rules);

        // Configuration du voisinage
        System.out.println("Choisissez le type de voisinage :");
        System.out.println("1. Moore");
        System.out.println("2. Von Neumann");
        if(!useHashLife) {
            System.out.println("3. Margolus");
        }
        while (!scanner.hasNextInt()) {
            System.out.println("Veuillez entrez un numéro valide : ");
            scanner.next();
        }
        int neighborhoodChoice = scanner.nextInt();
        scanner.nextLine();
        
        switch (neighborhoodChoice) {
            case 1:
                game.setNeighborhood(new MooreNeighborhood());
                break;
            case 2:
                game.setNeighborhood(new VonNeumannNeighborhood());
                break;
            case 3:
                if (!useHashLife) {
                    game.setNeighborhood(new MargolusNeighborhood());
                } else {
                    System.out.println("Le voisinage Margolus n'est pas recommandé pour HashLife. Utilisation de Moore par défaut.");
                    game.setNeighborhood(new MooreNeighborhood());
                }
                break;
            default:
                System.out.println("Choix invalide. Utilisation de Moore par défaut.");
                game.setNeighborhood(new MooreNeighborhood());
        }

        // Initialisation de la grille
        System.out.println("Choisissez comment initialiser la grille :");
        System.out.println("1. Saisie manuelle \n2. Remplissage aléatoire \n3. Choisir un pattern prédéfini");
        System.out.println("Votre choix : ");

        int choice = 0;
        while (choice < 1 || choice > 3) {
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                scanner.nextLine();
                if (choice < 1 || choice > 3) {
                    System.out.println("Choix invalide. Veuillez entrer 1, 2 ou 3.");
                }
            } else {
                System.out.println("Entrée non valide. Veuillez entrer un numéro.");
                scanner.next(); // consomme l'entrée invalide
            }
        }

        switch (choice) {
            case 1:
                game.initializeGridManually();
                break;
            case 2:
                Pattern.initializeRandomGrid(game.getGrid());
                break;
            case 3:
                System.out.println("Entrez le nom du pattern que vous souhaitez :");
                System.out.println("(2025 | Eden | Glider | Grenade | L2-INFO | Pattern | Pulsar | Toad)");
                String pattern = scanner.nextLine().trim();
                try {
                    Pattern.initializeGrid(game.getGrid(), pattern);
                } catch (IOException e) {
                    System.out.println("Erreur lors du chargement du pattern.");
                    System.out.println("Utilisation d'une grille vide par défaut.");
                }
                break;
        }
    }

    
    public void startGame() {
        if (useHashLife) {
            startHashLife();
        } else {
            startClassicSimulation();
        }
    }

    /**
     * Démarre la simulation classique du jeu de la vie.
     */
    public void startClassicSimulation() {
        System.out.println("Appuyez sur Entrée pour démarrer la simulation...");
        scanner.nextLine(); // Attendre l'approbation de l'utilisateur

        int result;
        do {
            result = game.getGenerator().runSimulation(game.getGrid());
            try {
                Thread.sleep(200); 
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        } while (result == 0); // Continuer tant qu'aucune condition d'arrêt n'est détectée


        // Gestion des conditions d'arrêt
        switch (result) {
            case 1:
                System.out.println("Toutes les cellules sont mortes. Simulation terminée.");
                break;
            case 2:
                System.out.println("Oscillation détectée. Simulation terminée.");
                break;
            case 3:
                System.out.println("La grille est stable. Simulation terminée.");
                break;
            case 4:
                System.out.println("Nombre maximal de générations atteint. Simulation arrêtée.");
                break;
        }
        // scanner.close();
    }

    /**
     * Démarre la simulation en utilisant l'algorithme HashLife.
    */    
    public void startHashLife() {
        try {
            Generator generator = new Generator();
            Hashlife hashlife = new Hashlife(generator);

            generator.setRules(game.getRules());

            Grid grid = game.getGrid();
            int generationsToJump = 10;

            System.out.println("Démarrage de la simulation HashLife...");
            for (int i = 0; i < 10; i++) { // Limite à 100 itérations pour le test
                grid = hashlife.jumpGenerations(grid, generationsToJump);
                if (grid == null) {
                    throw new IllegalStateException("La grille retournée est null");
                }
                
                System.out.println("Génération : " + (i * generationsToJump));
                grid.display();

                Thread.sleep(1000);
            }
        } catch (Exception e) {
            System.err.println("Erreur dans startHashLife: " + e.getMessage());
        }
    }

    /**
     * Active ou désactive l'utilisation de HashLife.
     *
     * @param useHashLife true pour utiliser HashLife, false pour la simulation classique.
     */
    public void setUseHashLife(boolean useHashLife) {
        this.useHashLife = useHashLife;
    }
}