
package gameoflifeGUI;

import neighborhood.*;
import gameoflife.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;


/**
 * This class provides user controls.
 * Provides controls for speed, neighborhood type, and custom rules.
 * Create and manage UI components (combo boxes, checkboxes, text fields, buttons).
 */
public class ControlPanel extends JPanel {

    private JComboBox<String> speedComboBox;
    private JCheckBox mooreCheckBox;
    private JCheckBox vonNeumannCheckBox;
    private JCheckBox margolusCheckBox;
    private JSpinner rowsSpinner;
    private JSpinner colsSpinner;
    private JButton applyGridSizeButton;
    private JButton applyPatternButton ;
    private JComboBox<String> patternComboBox;
    private JTextField ruleTextField;
    private JButton setRuleButton;
    private JLabel ruleFormatLabel;
    private JCheckBox hashlife;
    private JCheckBox classic;

     /**
     * Construit un panneau de contrôle associé à une grille spécifique.
     * Initialise tous les composants d'interface utilisateur et les organise.
     * 
     * @param gridPanel La grille que ce panneau contrôlera
     */
    public ControlPanel(GridPanel gridPanel) {
        setBackground(new Color(0x1E1E1E));
        setBorder(new EmptyBorder(10, 10, 10, 10)); 
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        // Speed selection
        add(createLabel("Speed:"));
        speedComboBox = createComboBox(new String[]{"Slow", "Normal", "Fast"}, e -> updateTimerDelay());
        speedComboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(speedComboBox);
        add(Box.createRigidArea(new Dimension(0, 10)));

        add(createLabel("Neighborhood:"));
        ButtonGroup neighborhoodGroup = new ButtonGroup();
        mooreCheckBox = createCheckBox("Moore", neighborhoodGroup, true);
        vonNeumannCheckBox = createCheckBox("Von Neumann", neighborhoodGroup, false);
        margolusCheckBox = createCheckBox("Margolus", neighborhoodGroup, false);
        mooreCheckBox.setAlignmentX(Component.LEFT_ALIGNMENT); 
        vonNeumannCheckBox.setAlignmentX(Component.LEFT_ALIGNMENT); 
        margolusCheckBox.setAlignmentX(Component.LEFT_ALIGNMENT); 
        add(mooreCheckBox);
        add(vonNeumannCheckBox);
        add(margolusCheckBox);
        add(Box.createRigidArea(new Dimension(0, 20)));

        add(createLabel("Grid Size:"));
        add(Box.createRigidArea(new Dimension(0, 5)));
        JPanel spinnerPanel = createSpinnerPanel();
        spinnerPanel.setAlignmentX(Component.LEFT_ALIGNMENT); 
        add(spinnerPanel);
        applyGridSizeButton = createButton("Apply Grid Size", e -> applyGridSize(gridPanel));
        applyGridSizeButton.setAlignmentX(Component.LEFT_ALIGNMENT); 
        add(Box.createRigidArea(new Dimension(0, 5)));
        add(applyGridSizeButton);
        add(Box.createRigidArea(new Dimension(0, 20)));

        add(createLabel("Pattern:"));
        add(Box.createRigidArea(new Dimension(0, 5)));
        patternComboBox = createComboBox(new String[]{"Glider", "Grenade", "Toad", "Pulsar", "Random", "2025", "Eden", "L2-INFO"}, null);
        patternComboBox.setAlignmentX(Component.LEFT_ALIGNMENT); 
        add(patternComboBox);
        applyPatternButton = createButton("Apply Pattern", e -> applyPattern(gridPanel));
        applyPatternButton.setAlignmentX(Component.LEFT_ALIGNMENT); 
        add(Box.createRigidArea(new Dimension(0, 5)));
        add(applyPatternButton);
        add(Box.createRigidArea(new Dimension(0, 20)));

        
        add(createLabel("Custom Rule:"));
        ruleFormatLabel = new JLabel("<html>Rule type must respect the format ex B-2,1/S-4,5<br>For more details, press Explanation</html>");
        ruleFormatLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        ruleFormatLabel.setAlignmentX(Component.LEFT_ALIGNMENT); 
        ruleFormatLabel.setForeground(Color.WHITE);
        add(ruleFormatLabel);
        add(Box.createRigidArea(new Dimension(0, 5)));
        ruleTextField = createTextField();
        ruleTextField.setText("CONWAY rule");
        ruleTextField.setAlignmentX(Component.LEFT_ALIGNMENT); 
        add(ruleTextField);

        add(Box.createRigidArea(new Dimension(0, 5)));
        setRuleButton = createButton("Set Rule", e -> setCustomRule());
        setRuleButton.setAlignmentX(Component.LEFT_ALIGNMENT); 
        add(setRuleButton);

        add(Box.createRigidArea(new Dimension(0, 20)));
        ButtonGroup modeGroup = new ButtonGroup();
        classic = createCheckBox("Mode Classic", modeGroup, true);  
        hashlife = createCheckBox("Mode HashLife", modeGroup, false);
        classic.setAlignmentX(Component.LEFT_ALIGNMENT);
        hashlife.setAlignmentX(Component.LEFT_ALIGNMENT); 
        
        add(classic);
        add(hashlife);

    }

    /**
     * Crée et organise les composants pour un affichage en grille.
     * 
     * @param gridPanel La grille associée à ces contrôles
     */
    public void createGridLayoutComponents(GridPanel gridPanel) {
        this.removesizecomponents();
        this.removeAll();
        JPanel Panel = new JPanel(new GridLayout(2, 4, 5, 5));
        Panel.setBackground(new Color(0x1E1E1E));
    
        JPanel speedPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        speedPanel.setBackground(new Color(0x1E1E1E));
        speedPanel.add(createLabel("Speed:"));
        speedPanel.add(speedComboBox);
        Panel.add(speedPanel);
    
        JPanel neighborhoodPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        neighborhoodPanel.setBackground(new Color(0x1E1E1E));
        ButtonGroup neighborhoodGroup = new ButtonGroup();
        neighborhoodGroup.add(mooreCheckBox);
        neighborhoodGroup.add(vonNeumannCheckBox);
        neighborhoodGroup.add(margolusCheckBox);
        neighborhoodPanel.add(mooreCheckBox);
        neighborhoodPanel.add(vonNeumannCheckBox);
        neighborhoodPanel.add(margolusCheckBox);
        Panel.add(neighborhoodPanel);
    
        ButtonGroup modeGroup = new ButtonGroup();
        JPanel mode = new JPanel(); 
        mode.setBackground(this.getBackground());
        classic = createCheckBox("Mode Classic", modeGroup, true);  // sélectionné par défaut 
        hashlife = createCheckBox("Mode HashLife", modeGroup, false);
        mode.add(classic);
        mode.add(hashlife);
        Panel.add(mode);
      
        JPanel size  =  new JPanel(new BorderLayout());
        size.setBackground(this.getBackground());
        size.add(createLabel("Grid Size:"),BorderLayout.NORTH);
        JPanel spinnerPanel = createSpinnerPanel();
        size.add(spinnerPanel, BorderLayout.CENTER);
        applyGridSizeButton = createButton("Apply Grid Size", e -> applyGridSize(gridPanel));
        size.add(applyGridSizeButton,BorderLayout.SOUTH);
        Panel.add(size);
       
        JPanel rulePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        rulePanel.setBackground(new Color(0x1E1E1E));
        rulePanel.add(createLabel("Custom Rule:"));
        rulePanel.add(ruleFormatLabel);
        Panel.add(rulePanel);
    
        JPanel setRulePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        setRulePanel.setBackground(new Color(0x1E1E1E));
        setRulePanel.add(ruleTextField);
        setRulePanel.add(setRuleButton);
        Panel.add(setRulePanel);
       
        JPanel applyPatternPanel = new JPanel(new GridLayout(2, 1));
        applyPatternPanel.setBackground(new Color(0x1E1E1E));
        JPanel patternPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        patternPanel.setBackground(new Color(0x1E1E1E));
        patternPanel.add(createLabel("Pattern:"));
        patternPanel.add(patternComboBox);
        applyPatternPanel.add(patternPanel);
        applyPatternPanel.add(applyPatternButton);
        Panel.add(applyPatternPanel);
       
        this.add(Panel);
        this.revalidate();
        this.repaint();
    }
    
    /**
     * Crée un label avec le style visuel par défaut de l'application.
     * 
     * @param text Le texte à afficher dans le label
     * @return Un nouveau JLabel configuré
     */
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        return label;
    }

     /**
     * Crée une liste déroulante avec le style visuel par défaut.
     * 
     * @param items Les éléments à afficher dans la liste
     * @param listener Le gestionnaire d'événements pour les sélections
     * @return Un nouveau JComboBox configuré
     */
    private JComboBox<String> createComboBox(String[] items, java.awt.event.ActionListener listener) {
        JComboBox<String> comboBox = new JComboBox<>(items);
        comboBox.setBackground(new Color(0x2C2C2C));
        comboBox.setForeground(Color.WHITE);
        comboBox.setMaximumSize(new Dimension(150, 30));
        if (listener != null) {
            comboBox.addActionListener(listener);
        }
        return comboBox;
    }

    /**
     * Crée une case à cocher avec le style visuel par défaut.
     * 
     * @param text Le texte à afficher à côté de la case
     * @param group Le groupe de boutons auquel l'associer
     * @param selected L'état initial de sélection
     * @return Un nouveau JCheckBox configuré
     */
    private JCheckBox createCheckBox(String text, ButtonGroup group, boolean selected) {
        JCheckBox checkBox = new JCheckBox(text);
        checkBox.setForeground(Color.WHITE);
        checkBox.setBackground(new Color(0x1E1E1E));
        checkBox.setFont(new Font("Arial", Font.PLAIN, 14));
        checkBox.setFocusPainted(false);
        checkBox.setSelected(selected); 
        group.add(checkBox); 
        return checkBox;
    }

    /**
     * Crée le panneau contenant les sélecteurs de taille de grille.
     * 
     * @return Un JPanel contenant les spinners de configuration
     */
    private JPanel createSpinnerPanel() {
       JPanel panel = new JPanel(new GridLayout(2,2));
        panel.setBackground(new Color(0x1E1E1E));
        panel.setPreferredSize(new Dimension(220, 60));
        panel.setMaximumSize(new Dimension(220, 60));
        panel.setMinimumSize(new Dimension(220, 60));

        rowsSpinner = createSpinner(20, 10, 200);
        colsSpinner = createSpinner(20, 10, 200);

        panel.add(createLabel("Rows:"));
        panel.add(createLabel("Columns:"));
        panel.add(rowsSpinner);
        panel.add(colsSpinner);

        return panel;
    }

    /**
     * Crée un sélecteur numérique avec des valeurs bornées.
     * 
     * @param value La valeur initiale
     * @param min La valeur minimale autorisée
     * @param max La valeur maximale autorisée
     * @return Un nouveau JSpinner configuré
     */
    private JSpinner createSpinner(int value, int min, int max) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(value, min, max, 1));
        spinner.setFont(new Font("Arial", Font.PLAIN, 12));
        spinner.setPreferredSize(new Dimension(50, 35));
        return spinner;
    }

    /**
     * Crée un bouton avec le style visuel personnalisé de l'application.
     * 
     * @param text Le texte du bouton
     * @param listener Le gestionnaire d'événements pour les clics
     * @return Un nouveau JButton configuré
     */
    private JButton createButton(String text, java.awt.event.ActionListener listener) {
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
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBorder(new EmptyBorder(5, 10, 5, 10));
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(listener);
        return button;
    }

    /**
     * Crée un champ de texte avec le style visuel par défaut.
     * 
     * @return Un nouveau JTextField configuré
     */
    private JTextField createTextField() {
        JTextField textField = new JTextField();
        textField.setMaximumSize(new Dimension(150, 30));
        textField.setBackground(new Color(0x2C2C2C));
        textField.setForeground(Color.WHITE);
        textField.setFont(new Font("Arial", Font.PLAIN, 12));
        return textField;
    }

    /**
     * Applique la nouvelle taille de grille spécifiée par l'utilisateur.
     * 
     * @param gridPanel La grille dont la taille doit être modifiée
     */
    private void applyGridSize(GridPanel gridPanel) {
        int rows = (int) rowsSpinner.getValue();
        int cols = (int) colsSpinner.getValue();
        
        gridPanel.setGridSize(rows, cols);
    
        Component parent = gridPanel;
        while (parent != null && !(parent instanceof MainWindow)) {
            parent = parent.getParent();
        }
        
        MainWindow mainWindow = (MainWindow) parent; 
        
        Game game = mainWindow.getGame();
        if (game != null) {
            game.setGridSize(rows, cols);
        }
    }

    /**
     * Met à jour la vitesse de simulation en fonction de la sélection utilisateur.
     */
    private void updateTimerDelay() {
        String selectedSpeed = (String) speedComboBox.getSelectedItem();
        int delay = getDelayFromSpeed(selectedSpeed);
        
        Component parent = this;
        while (parent != null && !(parent instanceof MainWindow)) {
            parent = parent.getParent();
        }
        
        MainWindow mainWindow = (MainWindow) parent; 

        mainWindow.updateTimerDelay(delay);
    }

    /**
     * Applique le motif sélectionné à la grille.
     * 
     * @param gridPanel La grille à laquelle appliquer le motif
     */
    private void applyPattern(GridPanel gridPanel) {
        String pattern = (String) patternComboBox.getSelectedItem();
        gridPanel.applyPattern(pattern);
    }

    /**
     * Définit les règles personnalisées à partir du texte saisi.
     */
    private void setCustomRule() {
        String customRule = ruleTextField.getText();
       
    }
      
    /**
     * Récupère le type de voisinage actuellement sélectionné.
     * 
     * @return L'implémentation de Neighborhood correspondante
     */
    public Neighborhood getSelectedNeighborhoodType() {
        if (vonNeumannCheckBox.isSelected()) {
            return new VonNeumannNeighborhood();
        } else if (margolusCheckBox.isSelected()) {
            return new MargolusNeighborhood();
        } else {
            return new MooreNeighborhood();
        }
    }

    /**
     * Convertit la vitesse sélectionnée en intervalle de temps.
     * 
     * @param speed Le libellé de vitesse ("Slow", "Normal", "Fast")
     * @return Le délai en millisecondes
     */
    private int getDelayFromSpeed(String speed) {
        switch (speed) {
            case "Slow":
                return 1000;
            case "Normal":
                return 500;
            case "Fast":
                return 100;
            default:
                return 500;
        }
    }
   
    /**
     * Récupère le spinner pour le nombre de lignes.
     * @return Le composant JSpinner des lignes
     */
    public JSpinner getRowsSpinner() {
        return this.rowsSpinner;
    }

    /**
    * Récupère le spinner permettant de modifier le nombre de colonnes de la grille.
    * 
    * @return Le composant JSpinner pour les colonnes
    */
    public JSpinner getColsSpinner() {
        return this.colsSpinner;
    }

    /**
    * Récupère la liste déroulante des motifs prédéfinis disponibles.
    * 
    * @return Le JComboBox contenant les motifs disponibles
    */
    public JComboBox<String> getPatternComboBox() {
        return this.patternComboBox;
    }

    /**
    * Récupère le champ texte permettant de saisir des règles personnalisées.
    * 
    * @return Le JTextField pour les règles personnalisées
    */
    public JTextField getRuleTextField() {
        return this.ruleTextField;
    }

    /**
    * Récupère le bouton d'application de la nouvelle taille de grille.
    * 
    * @return Le JButton pour appliquer la taille de grille
    */
    public JButton getapplyGridSizeButton(){
        return this.applyGridSizeButton;
    }

    /**
    * Supprime les composants de sélection de taille de grille.
    * <p>
    * Cette méthode est utilisée lors du changement de mode d'affichage.
    * Elle retire les spinners pour les lignes et colonnes et met à jour l'affichage.
    */
    public void removesizecomponents() {
        System.out.println("Removing components...");
    
        if (rowsSpinner != null) {
            System.out.println("Removing rowsSpinner");
            this.remove(rowsSpinner);
        } else {
            System.out.println("rowsSpinner is null");
        }
    
        if (colsSpinner != null) {
            System.out.println("Removing colsSpinner");
            this.remove(colsSpinner);
        } else {
            System.out.println("colsSpinner is null");
        }
    
        this.revalidate(); 
        this.repaint();   
    }

    /**
    * Détermine si le mode HashLife est sélectionné.
    * 
    * @return true si le mode HashLife est activé, false pour le mode classique
    */
    public boolean getSelectedModeType() {
        return hashlife.isSelected(); 
    }

    /**
    * Récupère la case à cocher du mode HashLife.
    *   
    * @return Le JCheckBox du mode HashLife
    */
    public JCheckBox gethashlife(){
        return this.hashlife;
    }

    /**
    * Récupère la case à cocher du mode classique.
    * 
    * @return Le JCheckBox du mode classique
    */
    public JCheckBox getclassic(){
        return this.classic;
    }

    /**
    * Définit la case à cocher du mode HashLife.
    * 
    * @param newhashlife La nouvelle JCheckBox pour le mode HashLife
    */
    public void sethashlife(JCheckBox  newhashlife){
        this.hashlife = newhashlife;
    }

    /**
    * Définit la case à cocher du mode classique.
    * 
    * @param newclassic La nouvelle JCheckBox pour le mode classique
    */
    public void setclassic(JCheckBox  newclassic){
        this.classic = newclassic;
    }
   
}