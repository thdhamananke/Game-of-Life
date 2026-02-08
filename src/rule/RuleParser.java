package rule;

public class RuleParser {

    /**
     * Parse une chaîne de règles et retourne un objet RuleFormat.
     * @param ruleString la chaîne de règles saisie par l'utilisateur
     * @return un objet implémentant RuleFormat qui contient les règles configurées
     * @throws IllegalArgumentException si le format est invalide
     */
    public static RuleFormat parse(String ruleString) {
        if (ruleString == null || ruleString.isEmpty()) {
            throw new IllegalArgumentException("La chaîne de règles est vide.");
        }

        // Expression régulière pour valider le format attendu : B-1,2,3/S-3,4 ou B-/S-1,2
        String regex = "^B-(\\d+(,\\d+)*|)/S-(\\d+(,\\d+)*|)$";

        if (!ruleString.matches(regex)) {
            throw new IllegalArgumentException("Format invalide de la règle : " + ruleString);
        }

        RuleFormat rule = new Rules(new int[]{}, new int[]{});
        rule.configure(ruleString);
        return rule;
    }
}



