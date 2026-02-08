package pattern;

import javax.swing.*;
import java.awt.*;
import java.io.*;

public class Aide extends JFrame {

    public Aide() {
        super("Fichier d'aide pour l'usage de l'application");
        initializeUI();
    }

    private void initializeUI() {
         // Charger le contenu du fichier help.txt
        String fileContent = readFile("Aide.txt");
        JTextArea textArea = new JTextArea(fileContent);
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);

        this.getContentPane().add(scrollPane, BorderLayout.CENTER);
        this.setSize(1000, 700);
        this.setLocationRelativeTo(null);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.setVisible(true);
    }

    private String readFile(String filePath) {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(getClass().getResourceAsStream("/" + filePath)))) {
            if (br == null) {
                JOptionPane.showMessageDialog(this, "Le fichier '" + filePath + "' n'a pas été trouvé dans les ressources.", "Erreur", JOptionPane.ERROR_MESSAGE);
                return "";
            }
            String ligne;
            while ((ligne = br.readLine()) != null) {
                sb.append(ligne).append("\n");
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors de la lecture du fichier : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
        return sb.toString();
    }


}