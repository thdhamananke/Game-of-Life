package gameoflifeGUI;
import javax.swing.*;
import java.awt.*;

public class GenerationPanel extends JPanel {
    private JLabel generationLabel;
    private int currentgeneration = 0;

    /**
     * Constructeur du panneau de génération.
     * 
     * @param gridPanel La grille associée à ce panneau d'affichage
     */
    public GenerationPanel(GridPanel gridPanel) {
        setBackground(new Color(0x1E1E1E));
        generationLabel = new JLabel("Génération: " + currentgeneration);
        generationLabel.setForeground(Color.WHITE);
        add(generationLabel);

        repaint();
    }

    /**
     * Met à jour le numéro de la génération courante.
     * 
     * @param generationnumber Le nouveau numéro de génération à afficher
     */
    public void setcurrentgeneration(int generationnumber) {
        this.currentgeneration = generationnumber;
        updateGenerationLabel();
    }

    /**
     * Met à jour l'affichage du label avec la génération courante.
     */
    private void updateGenerationLabel() {
        generationLabel.setText("Génération: " + currentgeneration);
        repaint();
    }
}
