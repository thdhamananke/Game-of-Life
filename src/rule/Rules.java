package rule;

import gameoflife.*;
import java.util.Arrays;

public class Rules implements RuleFormat {
    private int[] naissance;  // (B-)
    private int[] survie;     // (S-)

    public Rules(int[] naissance, int[] survie) {
        this.naissance = naissance;
        this.survie = survie;
    }

    /**
     * Applique les règles de naissance ou de survie en fonction de l'état de la cellule et du nombre de voisins vivants.
     * 
     * Si la cellule est vivante, la règle de survie est appliquée. Sinon, la règle de naissance est vérifiée.
     * 
     * @param cell La cellule sur laquelle les règles sont appliquées.
     * @param voisinsVivants Le nombre de voisins vivants de la cellule.
     * 
     * @return true si la cellule doit rester vivante ou devenir vivante selon les règles, false sinon.
     */
    @Override
    public boolean apply(Cellule cell, int voisinsVivants) {
        return cell.isAlive() 
            ? contient(survie, voisinsVivants)
            : contient(naissance, voisinsVivants);
    }

    /**
     * Vérifie si la valeur spécifiée existe dans le tableau des conditions (naissance ou survie).
     * 
     * @param conditions Le tableau des conditions de naissance ou de survie.
     * @param valeur La valeur à vérifier dans le tableau des conditions.
     * 
     * @return true si la valeur est présente dans le tableau, false sinon.
     */
    private boolean contient(int[] conditions, int valeur) {
        return Arrays.stream(conditions).anyMatch(v -> v == valeur);
    }

   /**
     * Configure les règles de naissance et de survie en fonction de la chaîne spécifiée.
     * 
     * Cette méthode permet de définir les règles en utilisant une chaîne de caractères au format "B-n1,n2,.../S-n1,n2,...".
     * Si le format est incorrect ou si la chaîne est vide, les règles de Conway sont utilisées par défaut.
     * 
     * @param regles La chaîne de caractères contenant les règles au format "B-n1,n2/S-n1,n2". 
     *               Si vide ou nulle, les règles par défaut sont utilisées.
     * 
     * @throws IllegalArgumentException Si le format des règles est incorrect.
     */
    @Override
    public void configure(String regles) {
        // Par défaut, on n'applique rien
        int[] parsedNaissance;
        int[] parsedSurvie;

        try {
            if (regles == null || regles.isBlank()) {
                // Ne change rien, conserve les règles actuelles (par défaut ou précédentes)
                return;
            }

            regles = regles.replace(" ", "");

            if (!regles.matches("B-\\d*(,\\d*)*/S-\\d*(,\\d*)*")) {
                throw new IllegalArgumentException("Format : B-n1,n2/S-n1,n2");
            }

            String[] parties = regles.split("/");
            parsedNaissance = parserNombres(parties[0].substring(2));
            parsedSurvie = parserNombres(parties[1].substring(2));

            // Si tout est bon, on applique les règles
            this.naissance = parsedNaissance;
            this.survie = parsedSurvie;

        } catch (Exception e) {
            System.err.println("Erreur - " + e.getMessage() + ". Utilisation des règles par défaut.");
            Rules reglesConway = ConwayRule.conwayRule();
            this.naissance = reglesConway.getNaissance();
            this.survie = reglesConway.getSurvie();
        }
    }

    /**
     * Analyse une chaîne de caractères contenant des entiers séparés par des virgules
     * et retourne un tableau d'entiers correspondant.
     *
     * @param input la chaîne de caractères à analyser (ex. "3,4,5").
     *              Si la chaîne est vide, un tableau vide est retourné.
     * @return un tableau d'entiers extraits de la chaîne.
     * @throws NumberFormatException si un élément de la chaîne n'est pas un entier valide.
    */
    private int[] parserNombres(String input) {
        if (input.isEmpty()) {
            return new int[0];
        }
    
        return Arrays.stream(input.split(","))
                     .filter(s -> !s.isEmpty())
                     .mapToInt(Integer::parseInt)
                     .toArray();
    }
    


    public int[] getNaissance() {
        return this.naissance;
    }

    public int[] getSurvie() {
        return this.survie;
    }
}