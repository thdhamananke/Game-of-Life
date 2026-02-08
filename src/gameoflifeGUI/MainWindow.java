package gameoflifeGUI;
import gameoflife.*;
import hashlife.Hashlife;

import javax.swing.*;
import java.awt.*;

/**
 * Fenêtre principale de l'application du Jeu de la Vie.
 * Gère l'affichage des différents composants et la logique de simulation.
 */
public class MainWindow extends JPanel {

    private GridPanel gridPanel;
    private ControlPanel controlPanel;
    public ButtonPanel buttonPanel;
    private GenerationPanel generationPanel;
    private Game game;
    private Timer timer;

    /**
     * Constructeur de la fenêtre principale.
     * Initialise les composants et configure les listeners.
     */
    public MainWindow() {
        setLayout(new BorderLayout());
        gridPanel = new GridPanel();
        controlPanel = new ControlPanel(gridPanel);
        buttonPanel = new ButtonPanel(gridPanel, controlPanel);
        generationPanel = new GenerationPanel(gridPanel);
        add(gridPanel, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.WEST);
        add(buttonPanel, BorderLayout.SOUTH);
        add(generationPanel, BorderLayout.NORTH);
    
        modeClassique();
    
        controlPanel.gethashlife().addActionListener(e -> updateMode());
        controlPanel.getclassic().addActionListener(e -> updateMode());
    }
    
    /**
     * Met à jour le mode de simulation entre classique et HashLife.
     */
    public void updateMode() {
        if (timer != null) {
            timer.stop();
        }
        
        if (controlPanel.gethashlife().isSelected()) {
            System.out.println("Passage en mode HashLife");
            modeHashlife();
        } else {
            System.out.println("Passage en mode Classique");
            modeClassique();
        }
    }

    /**
     * Configure l'affichage pour le mode deux grilles.
     */
    public void showSecondGrid() {
        controlPanel.removesizecomponents();
        controlPanel.remove(controlPanel.getColsSpinner());
        controlPanel.remove(controlPanel.getRowsSpinner());
        controlPanel.remove(controlPanel.getapplyGridSizeButton());
        controlPanel.createGridLayoutComponents(gridPanel);
        add(controlPanel, BorderLayout.SOUTH);
        revalidate();
        repaint();
    }

    /**
     * Récupère l'instance du jeu en cours.
     * @return L'instance du jeu
     */
    public Game getGame() {
        return game;
    }

    /**
     * Définit l'instance du jeu à utiliser.
     * @param game L'instance du jeu à définir
     */
    public void setGame(Game game) {
        this.game = game;
    }

    /**
     * Démarre la simulation du jeu.
     */
    public void startGame() {
        if (game != null) {
            timer.start();
        }
    }

    /**
     * Récupère le panneau de contrôle.
     * @return Le panneau de contrôle
     */
    public ControlPanel getControlPanel() {
        return controlPanel;
    }

    /**
     * Définit le panneau de génération.
     * @param generationPanel Le panneau de génération à définir
     */
    public void setGenerationPanel(GenerationPanel generationPanel) {
        this.generationPanel.setcurrentgeneration(game.getGenerator().getGeneratorCount());
        this.generationPanel = generationPanel;
    }

    /**
     * Récupère le panneau de la grille.
     * @return Le panneau de la grille
     */
    public GridPanel getGridPanel() {
        return gridPanel;
    }

    /**
     * Met à jour le délai du timer de simulation.
     * @param delay Le nouveau délai en millisecondes
     */
    public void updateTimerDelay(int delay) {
        if (timer != null) {
            timer.setDelay(delay);
            timer.setInitialDelay(delay);
        }
    }

    /**
     * Supprime le panneau de boutons.
     */
    public void removeButtonPanel() {
        remove(buttonPanel);
        revalidate();
        repaint();
    }

    /**
     * Récupère le panneau de boutons.
     * @return Le panneau de boutons
     */
    public ButtonPanel getButtonPanel(){
            return this.buttonPanel;
    }

    /**
     * Définit le panneau de boutons.
     * @param B Le panneau de boutons à définir
     */
    public void setButtonPanel(ButtonPanel B ){
         this.buttonPanel = B;
    }

    /**
     * Récupère le timer de simulation.
     * @return Le timer de simulation
     */
    public Timer getTimer(){
        return this.timer;
    }
    
    /**
     * Configure le mode de simulation classique.
     */
    public void modeClassique(){
        timer = new Timer(500, e -> {
            if (game != null) {
                int simulationResult = game.getGenerator().runSimulation(game.getGrid());

                switch (simulationResult) {
                    case 1: // Grid is empty
                        JOptionPane.showMessageDialog(
                                this,
                                "La grille est vide. Simulation terminée.",
                                "Fin de simulation",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        timer.stop();
                        break;
                    case 2: // Oscillation detected
                        JOptionPane.showMessageDialog(
                                this,
                                "Une oscillation a été détectée.",
                                "Fin de simulation",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        timer.stop();
                        break;
                    case 3: // Grid is stable
                        JOptionPane.showMessageDialog(
                                this,
                                "La grille est stable après " + game.getGenerator().getGeneratorCount() + " générations.",
                                "Fin de simulation",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        timer.stop();
                        break;
                    case 4: // Maximum generations reached
                        JOptionPane.showMessageDialog(
                                this,
                                "Nombre maximal de générations atteint. Simulation arrêtée.",
                                "Fin de simulation",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        timer.stop();
                        break;
                }

                if(buttonPanel.getState()) {

                        gridPanel.updateGrid(game.getnextGridState());
                        generationPanel.setcurrentgeneration(game.getGenerator().getGeneratorCount());

                }else{
                    game = null;
                    gridPanel.clearGrid();
                }
            }
        });

    }

    /**
     * Configure le mode de simulation HashLife.
    */
    public void modeHashlife(){
        int generationsToJump = 10;
        timer = new Timer(500, e -> {
            if (game != null && buttonPanel.getState()) {
                try {
                    Generator generator = game.getGenerator();
                    Hashlife hashlife = new Hashlife(generator);
                    generator.setRules(game.getRules());
                    
                    Grid newGrid = hashlife.jumpGenerations(game.getGrid(), generationsToJump);
                    
                    if (newGrid == null) {
                        JOptionPane.showMessageDialog(
                            this,
                            "La grille est invalide après le saut de générations.",
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE
                        );
                        timer.stop();
                        //  return;
                    }
                    
                    
                    game.setGrid(newGrid);
                    gridPanel.updateGrid(newGrid.convertGridToBooleanArray(newGrid)); 
                    
                    int newGenerationCount = game.getGenerator().getGeneratorCount() + generationsToJump;
                    generationPanel.setcurrentgeneration(game.getGenerator().getGeneratorCount());
                    generationPanel.setcurrentgeneration(newGenerationCount);
                    
                    
                    if (newGrid.isEmpty()) {
                        JOptionPane.showMessageDialog(
                            this,
                            "La grille est vide. Simulation terminée après " + newGenerationCount + " générations.",
                            "Fin de simulation",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                        timer.stop();
                    }
                    
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(
                        this,
                        "Erreur pendant HashLife: " + ex.getMessage(),
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE
                    );
                    timer.stop();
                }
            }
        });
    }
}

