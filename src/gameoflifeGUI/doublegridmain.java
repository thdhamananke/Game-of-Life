package gameoflifeGUI;

import javax.swing.*;
import java.awt.*;

/**
 * Fenêtre principale pour le mode deux grilles du Jeu de la Vie.
 * Cette classe gère l'affichage et la synchronisation de deux grilles de jeu côte à côte.
 */

public class doublegridmain extends JFrame {

    private MainWindow mainWindow1;
    private MainWindow mainWindow2;
    private ButtonPanel buttonPanel;

    /**
     * Constructeur pour une fenêtre avec une seule grille.
     * Crée une fenêtre maximisée avec une instance unique de MainWindow.
     */

    public doublegridmain() {
        setTitle("Simulateur du Jeu de la Vie – Automate cellulaire (Game of Life)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Initialize two instances of MainWindow
        mainWindow1 = new MainWindow();
        add(mainWindow1);
        pack();
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    /**
     * Constructeur pour une fenêtre avec deux grilles synchronisées.
     * 
     * @param bool Si true, active le mode deux grilles avec synchronisation
     */

    public doublegridmain(boolean bool) {
        setTitle("Simulateur du Jeu de la Vie – Automate cellulaire (Game of Life)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
    
        mainWindow1 = new MainWindow();
        mainWindow2 = new MainWindow();
    
        mainWindow1.removeButtonPanel();
        mainWindow2.removeButtonPanel();
        
        mainWindow1.showSecondGrid();
        mainWindow2.showSecondGrid();

        mainWindow2.getControlPanel().setPreferredSize(new Dimension(mainWindow2.getGridPanel().getWidth(), 220));
        mainWindow1.getControlPanel().setPreferredSize(new Dimension(mainWindow1.getGridPanel().getWidth(), 220));
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, mainWindow1, mainWindow2);
        splitPane.setResizeWeight(0.5); 
        add(splitPane, BorderLayout.CENTER);
       
        buttonPanel = new ButtonPanel(
            mainWindow1.getGridPanel(), 
            mainWindow1.getControlPanel(),
            mainWindow2.getGridPanel(),
            mainWindow2.getControlPanel()
        );
        mainWindow1.setButtonPanel(buttonPanel); 
        mainWindow2.setButtonPanel(buttonPanel); 

        add(buttonPanel, BorderLayout.SOUTH);
        setupGridSynchronization() ;
        pack();
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    /**
     * Configure la synchronisation entre les deux grilles.
     * Les modifications sur une grille sont automatiquement répliquées sur l'autre.
     */

    private void setupGridSynchronization() {
        mainWindow1.getGridPanel().addGridChangeListener(newState -> {
            SwingUtilities.invokeLater(() -> {
                if (!mainWindow2.getGridPanel().isSyncing()) {
                    mainWindow2.getGridPanel().setSyncing(true);
                    mainWindow2.getGridPanel().updateGrid(newState);
                    mainWindow2.getGridPanel().setSyncing(false);
                }
            });
        });

        mainWindow1.getControlPanel().gethashlife().addActionListener(e -> mainWindow1.updateMode());
        mainWindow1.getControlPanel().getclassic().addActionListener(e -> mainWindow1.updateMode());

        mainWindow2.getGridPanel().addGridChangeListener(newState -> {
            SwingUtilities.invokeLater(() -> {
                if (!mainWindow1.getGridPanel().isSyncing()) {
                    mainWindow1.getGridPanel().setSyncing(true);
                    mainWindow1.getGridPanel().updateGrid(newState);
                    mainWindow1.getGridPanel().setSyncing(false);
                }
            });
        });
        mainWindow2.getControlPanel().gethashlife().addActionListener(e -> mainWindow2.updateMode());
        mainWindow2.getControlPanel().getclassic().addActionListener(e -> mainWindow2.updateMode());
    }
    
    /**
     * Récupère la première fenêtre principale (grille de gauche).
     * 
     * @return La première instance de MainWindow
     */
    public MainWindow getMainWindow1 (){
        return mainWindow1;
    }

    /**
     * Récupère la deuxième fenêtre principale (grille de droite).
     * 
     * @return La deuxième instance de MainWindow
     */
    public MainWindow getMainWindow2 (){
        return mainWindow2;
    }
}

