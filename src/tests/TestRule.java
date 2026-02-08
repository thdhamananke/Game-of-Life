package tests;

import gameoflife.*;
import neighborhood.*;
import rule.*;

import java.util.*;

import org.junit.*;
import static org.junit.Assert.*;

public class TestRule { // Nom de la classe corrigé

    @Test
    public void testConwayRule() {
        Rules rules = ConwayRule.conwayRule();
        assertNotNull("L'objet rules ne doit pas être vide", rules);
        assertArrayEquals("Les conditions de naissance sont incorrect", new int[] {3}, rules.getNaissance());
        assertArrayEquals("Les conditions de survie sont incorrect", new int[] {2, 3}, rules.getSurvie());
    }

    @Test
    public void testApply() {
        Rules rules = new Rules(new int[]{3}, new int[]{2, 3}); // Naissance avec 3 voisins, survie avec 2 ou 3 voisins

        // Cellule vivante
        Cellule aliveCell = new Cellule(new Position(1, 1), true);
        assertTrue("La cellule devrait survivre avec 3 voisins", rules.apply(aliveCell, 3));
        assertTrue("La cellule devrait survivre avec 2 voisins", rules.apply(aliveCell, 2));
        assertFalse("La cellule devrait mourir avec 1 voisin", rules.apply(aliveCell, 1));
        assertFalse("La cellule devrait mourir avec 4 voisins", rules.apply(aliveCell, 4));

        // Cellule morte
        Cellule deadCell = new Cellule(new Position(2, 2), false);
        assertTrue("La cellule morte devrait naître avec 3 voisins", rules.apply(deadCell, 3));
        assertFalse("La cellule morte ne devrait pas naître avec 2 voisins", rules.apply(deadCell, 2));
        assertFalse("La cellule morte ne devrait pas naître avec 4 voisins", rules.apply(deadCell, 4));
    }


    @Test
    public void testConfigureEmptyConditions() {
        Rules rules = new Rules(new int[]{}, new int[]{});
        rules.configure("B-/S-2,3");
        assertArrayEquals("Les conditions de naissance vides devraient être un tableau vide", new int[]{}, rules.getNaissance());
        assertArrayEquals("Les conditions de survie devraient être correctement configurées", new int[]{2, 3}, rules.getSurvie());

        rules.configure("B-3/S-");
        assertArrayEquals("Les conditions de naissance devraient être correctement configurées", new int[]{3}, rules.getNaissance());
        assertArrayEquals("Les conditions de survie vides devraient être un tableau vide", new int[]{}, rules.getSurvie());
    }

    @Test
    public void testConfigureWithSpaces() {
        Rules rules = new Rules(new int[]{}, new int[]{});
        rules.configure("B- 3 / S- 2 , 3 ");
        assertArrayEquals("Les espaces doivent être ignorés dans la naissance", new int[]{3}, rules.getNaissance());
        assertArrayEquals("Les espaces doivent être ignorés dans la survie", new int[]{2, 3}, rules.getSurvie());
    }

    @Test
    public void testParseRules() {
        // Cas valide
        RuleFormat rule = RuleParser.parse("B-3/S-2,3");
        assertTrue("L'objet retourné doit être une instance de Rules.", rule instanceof Rules);
        assertArrayEquals("Échec sur B-3 lors du parsing", new int[]{3}, ((Rules)rule).getNaissance());
        assertArrayEquals("Échec sur S-2,3 lors du parsing", new int[]{2, 3}, ((Rules) rule).getSurvie());

        // Cas invalides - Vérification de l'exception
        assertThrows("Une règle mal formatée. Manque de /", IllegalArgumentException.class, () -> {
            RuleParser.parse("B3/S2,3"); // Manque le tiret
        });

        assertThrows("Une règle mal formatée. Manque de /", IllegalArgumentException.class, () -> {
            RuleParser.parse("B-3S-2,3"); // Manque le / séparateur
        });

        assertThrows("Une règle mal formatée. Manque de /", IllegalArgumentException.class, () -> {
            RuleParser.parse(""); // Chaîne vide, manque le /
        });

        assertThrows("Une règle mal formatée. Manque de /", IllegalArgumentException.class, () -> {
            RuleParser.parse("B-3/S-a,b"); // Valeur non numérique
        });

        assertThrows("Une règle mal formatée. Manque de /", IllegalArgumentException.class, () -> {
            RuleParser.parse("B- 3S-2,3"); // Espace incorrect
        });
    }

    @Test
    public void testApplyAfterConfigure() {
        Rules rules = new Rules(new int[]{}, new int[]{});
        rules.configure("B-4/S-1,5");
        Cellule aliveCell = new Cellule(new Position(0, 0), true);
        Cellule deadCell = new Cellule(new Position(1, 0), false);
        assertTrue("Devrait survivre avec 1 voisin après configuration", rules.apply(aliveCell, 1));
        assertFalse("Ne devrait pas survivre avec 2 voisins après configuration", rules.apply(aliveCell, 2));
        assertTrue("Devrait survivre avec 5 voisins après configuration", rules.apply(aliveCell, 5));
        assertFalse("Ne devrait pas naître avec 2 voisins après configuration", rules.apply(deadCell, 2));
        assertTrue("Devrait naître avec 4 voisins après configuration", rules.apply(deadCell, 4));
    }

    @Test
    public void testConfigureWithDuplicates() {
        Rules rules = new Rules(new int[]{}, new int[]{});
        rules.configure("B-3,3/S-2,3,3");
        // Le comportement actuel de parserNombres conserve les doublons.
        assertArrayEquals("Les doublons dans la naissance devraient être conservés", new int[]{3, 3}, rules.getNaissance());
        assertArrayEquals("Les doublons dans la survie devraient être conservés", new int[]{2, 3, 3}, rules.getSurvie());
    }
}