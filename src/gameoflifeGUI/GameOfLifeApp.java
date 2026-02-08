
package gameoflifeGUI;
import javax.swing.*;

  /**
    * Classe principale de l'application du Jeu de la Vie
     * Point d'entrée principal de l'application.
     * 
     * @param args Les arguments de la ligne de commande (non utilisés dans cette application)
     */

public class GameOfLifeApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
          doublegridmain MainWindow = new doublegridmain();
          MainWindow.setVisible(true);
        });
    }
}
