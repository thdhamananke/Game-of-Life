package gameoflifeGUI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import gameoflife.*;
import rule.*;
import pattern.*;

public class ButtonPanel extends JPanel {
    private boolean state;

     /**
     * Constructeur pour un panneau de boutons avec une seule grille.
     * 
     * @param gridPanel La grille principale à contrôler
     * @param controlPanel Le panneau de contrôle associé
     */
    public ButtonPanel(GridPanel gridPanel, ControlPanel controlPanel) {
        setBackground(new Color(0x1E1E1E));

        add(createButton("EXPLANATION", e -> new Aide()));
        add(createButton("CONTROLS", e -> toggleControlPanel(controlPanel)));
        add(createButton("START", e -> startGame(gridPanel, controlPanel)));
        add(createButton("CLEAR", e -> clearGrid(gridPanel)));
        add(createButton("STOP", e -> toggleGameState()));
        add(createButton("+", e -> {
            doublegridmain newDoubleWindow = new doublegridmain(true);
            newDoubleWindow.setVisible(true);
            doublegridmain mainWindow = (doublegridmain) SwingUtilities.getWindowAncestor((Component)e.getSource());
            mainWindow.dispose();  
        }));
    }

    /**
     * Constructeur pour un panneau de boutons avec deux grilles (mode double).
     * 
     * @param gridPanel La première grille à contrôler
     * @param controlPanel Le panneau de contrôle de la première grille
     * @param secondgridPanel La deuxième grille à contrôler
     * @param secondcontrolPanel Le panneau de contrôle de la deuxième grille
     */

    public ButtonPanel(GridPanel gridPanel, ControlPanel controlPanel ,GridPanel secondgridPanel, ControlPanel secondcontrolPanel) {
        System.out.println("second button panel constructer");
        setBackground(new Color(0x1E1E1E));

        add(createButton("EXPLANATION", e -> new Aide()));
        add(createButton("CONTROLS", e -> toggleControlPanel(controlPanel,secondcontrolPanel )));
        add(createButton("START", e -> {
            System.out.println("avant start 2 grille");
            startGame(gridPanel, controlPanel,secondgridPanel, secondcontrolPanel);
        }));

        add(createButton("CLEAR", e -> {
            clearGrid(gridPanel);
            clearGrid(secondgridPanel);
        }));
        add(createButton("STOP", e -> toggleGameStatetwogridsmode()));
    
       add(createButton("+", e -> {
        doublegridmain newDoubleWindow = new doublegridmain();
        newDoubleWindow.setVisible(true);
        doublegridmain mainWindow = (doublegridmain) SwingUtilities.getWindowAncestor((Component)e.getSource());
        mainWindow.dispose();  
    }));
    }

     /**
    * Crée un bouton personnalisé avec un style visuel spécifique.
    * Cette méthode a été créée principalement pour éviter la redondance
    * lors de la création de chaque bouton.
    * 
    * @param text Le texte à afficher sur le bouton
    * @param actionListener L'action à exécuter lors du clic
    * @return Un JButton personnalisé
    */

    private JButton createButton(String text, ActionListener actionListener) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                if (getModel().isPressed()) {
                    g.setColor(new Color(0xC0392B));
                } else if (getModel().isRollover()) {
                    g.setColor(new Color(0xE74C3C));
                } else {
                    g.setColor(new Color(0xFF5733));
                }
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                super.paintComponent(g);
            }
        };
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(actionListener);
        return button;
    }
   
    /**
     * Démarre le jeu sur les deux grilles simultanément.
     * 
     * @param gridPanel1 La première grille de jeu
     * @param controlPanel1 Le panneau de contrôle de la première grille
     * @param gridPanel2 La deuxième grille de jeu
     * @param controlPanel2 Le panneau de contrôle de la deuxième grille
     */

    public void startGame(GridPanel gridPanel1, ControlPanel controlPanel1, 
                     GridPanel gridPanel2, ControlPanel controlPanel2) {
    System.out.println("avantsetState start both grids "+state);
    setState(true);
    System.out.println("apréssetState start both grids "+state);
  
    startGame(gridPanel1, controlPanel1);
    System.out.println("aprésstartgame1 start both grids "+state);
   
    startGame(gridPanel2, controlPanel2);
    System.out.println("aprés startgame 2 start both grids "+state);
    }

             /**
            * Démarre le jeu sur une seule grille.
            * 
            * @param gridPanel La grille de jeu
            * @param controlPanel Le panneau de contrôle associé
            */
        public void startGame(GridPanel gridPanel, ControlPanel controlPanel) {
            System.out.println("avantsetState in start methods "+state);
            setState(true);
            System.out.println("aftersetState in start methods "+state);
            int rows = gridPanel.getRows();
            int cols = gridPanel.getColumns();
            boolean[][] gridState = gridPanel.getGridState();
            
            Component parent = gridPanel;
            while (parent != null && !(parent instanceof MainWindow)) {
                parent = parent.getParent();
            }
            
            MainWindow mainWindow = (MainWindow) parent;
            
            Game game = new Game(rows, cols);
            
          
            game.initializeGrid(gridState);
            
            game.setNeighborhood(controlPanel.getSelectedNeighborhoodType());
            game.getGrid().display();
            
            Rules rules = new Rules(new int[]{}, new int[]{});
            rules.configure(controlPanel.getRuleTextField().getText());
            game.setRules(rules);
            game.getGenerator().setRules(rules);
            
            
            mainWindow.setGame(game);
            mainWindow.startGame();
        }
            
     /**
     * Bascule la visibilité d'un panneau de contrôle.
     * 
     * @param controlPanel Le panneau de contrôle à afficher/masquer
     */

    private void toggleControlPanel(ControlPanel controlPanel) {
        boolean isVisible = controlPanel.isVisible();
        controlPanel.setVisible(!isVisible);
        controlPanel.revalidate();
        controlPanel.repaint();
    }   

    /**
     * Bascule la visibilité de deux panneaux de contrôle simultanément.
     * 
     * @param controlPanel1 Le premier panneau de contrôle
     * @param controlPanel2 Le deuxième panneau de contrôle
     */

    private void toggleControlPanel(ControlPanel controlPanel1,ControlPanel controlPanel2) {
        boolean isVisible = (controlPanel1.isVisible() || controlPanel2.isVisible())  ;
        controlPanel1.setVisible(!isVisible);
        controlPanel1.revalidate();
        controlPanel1.repaint();
        controlPanel2.setVisible(!isVisible);
        controlPanel2.revalidate();
        controlPanel2.repaint();
    }   
    
    /**
     * Bascule l'état du jeu entre "en cours" et "en pause" pour le mode une grille.
     */
    private void toggleGameState() {
        Component parent = this; 
        while (parent != null && !(parent instanceof MainWindow)) {
            parent = parent.getParent();
        }
    
        MainWindow mainWindow = (MainWindow) parent; 
        JButton stopButton = (JButton) getComponent(4); 
        if (stopButton.getText().equals("RESUME")) {
            mainWindow.getTimer().start();
            stopButton.setText("STOP");
        } else {
            mainWindow.getTimer().stop();
            stopButton.setText("RESUME");
        }
    }

    /**
     * Bascule l'état du jeu entre "en cours" et "en pause" pour le mode deux grilles.
     */
    private void toggleGameStatetwogridsmode() {
      
        Component parent = this; 
        while (parent != null && !(parent instanceof doublegridmain)) {
            parent = parent.getParent();
        }
    
        doublegridmain mainWindow = (doublegridmain) parent; 
        JButton stopButton = (JButton) getComponent(4); 
        if (stopButton.getText().equals("RESUME")) {
            mainWindow.getMainWindow1().getTimer().start();
            mainWindow.getMainWindow2().getTimer().start();
            stopButton.setText("STOP");
        } else {
            mainWindow.getMainWindow1().getTimer().stop();
            mainWindow.getMainWindow2().getTimer().stop();
            stopButton.setText("RESUME");
        }
    }

    /**
     * Efface complètement la grille spécifiée.
     * 
     * @param gridPanel La grille à effacer
     */
    private void clearGrid(GridPanel gridPanel) {
        Component parent = gridPanel;
        while (parent != null && !(parent instanceof MainWindow)) {
            parent = parent.getParent();
        }
    
        MainWindow mainWindow = (MainWindow) parent; 
        JButton stopButton = (JButton) getComponent(4);
        stopButton.setText("STOP");
        setState(false);
        mainWindow.setGame(null);
        gridPanel.clearGrid();
    }

    /**
     * Définit l'état du jeu.
     * 
     * @param state true si le jeu est en cours, false sinon
     */
    public void setState(boolean state) {
        this.state = state;
    }

     /**
     * Récupère l'état actuel du jeu.
     * 
     * @return true si le jeu est en cours, false sinon
     */
    public boolean getState() {
        return state;
    }


}