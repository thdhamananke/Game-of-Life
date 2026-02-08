package apps;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Classe principale de lancement du Jeu de la Vie.
 * <p>
 * Cette classe gère :
 * <ul>
 *   <li>L'initialisation des paramètres du jeu</li>
 *   <li>La saisie des configurations par l'utilisateur</li>
 *   <li>Le choix du mode de simulation</li>
 *   <li>Le lancement du jeu</li>
 * </ul>
 */

public class Lancer {

    /**
     * Point d'entrée principal de l'application.
     * <p>
     * Méthode exécutée au lancement du programme qui :
     * <ol>
     *   <li>Demande à l'utilisateur la taille de la grille</li>
     *   <li>Propose le choix du mode de simulation</li>
     *   <li>Configure et lance le jeu</li>
     * </ol>
     * 
     * @param args Arguments de ligne de commande (non utilisés)
     */
    public static void main(String[] args) {
        // Créer une JFrame personnalisée
        JFrame frame = new JFrame("Choisissez le mode de jeu GoL");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 300);
        frame.setLayout(new BoxLayout(frame.getContentPane(), BoxLayout.Y_AXIS)); // Utiliser BoxLayout pour aligner verticalement
        frame.setLocationRelativeTo(null);

        // Définir la police pour les boutons
        Font buttonFont = new Font("Arial", Font.PLAIN, 20); 

        // Créer les boutons pour les modes de jeu
        JButton cmdButton = new JButton("Mode console (Ligne de commande)");
        JButton guiButton = new JButton("Interface graphique (GUI)");

        // Appliquer la police aux boutons
        cmdButton.setFont(buttonFont);
        guiButton.setFont(buttonFont);

        // Personnaliser la taille des boutons
        Dimension buttonSize = new Dimension(400, 60); // Largeur et hauteur souhaitées
        cmdButton.setPreferredSize(buttonSize);
        cmdButton.setMaximumSize(buttonSize); 
        cmdButton.setFocusPainted(false);

        guiButton.setPreferredSize(buttonSize);
        guiButton.setMaximumSize(buttonSize); 

        // Aligner les boutons au centre horizontalement
        cmdButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        guiButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Ajouter des ActionListener aux boutons
        cmdButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose(); // Fermer la fenêtre de choix
                Main.main(args);
            }
        });

        guiButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                gameoflifeGUI.GameOfLifeApp.main(args);
            }
        });

        // Ajouter un peu d'espace entre les boutons de 10 px, en haut et en bas
        frame.add(Box.createVerticalGlue());
        frame.add(cmdButton);
        frame.add(Box.createRigidArea(new Dimension(0, 10)));
        frame.add(guiButton);
        frame.add(Box.createVerticalGlue());

        // Rendre la JFrame visible
        frame.setVisible(true);
    }
}