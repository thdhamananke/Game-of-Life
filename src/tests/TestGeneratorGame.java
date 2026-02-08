package tests;

import gameoflife.*;
import neighborhood.*;
import rule.*;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestGeneratorGame {
    private Generator generator;
    private Grid grid;
    private Game game;

    @Before
    public void testConstructor() {
        generator = new Generator();
        grid = new Grid(5, 5, new MooreNeighborhood());
        game = new Game(5, 5);
    }

    @Test
    public void testGeneratorCount() {
        assertEquals("Le compteur doit être initialisé à 0", 0, generator.getGeneratorCount());
    }

    @Test
    public void testNextGeneration() {
        grid.setCelluleState(new Position(2, 2), true);
        generator.nextGeneration(grid);
        assertTrue("Le compteur de génération doit être > 0", generator.getGeneratorCount() > 0);
    }

    @Test
    public void testGetPeriod() {
        grid.setCelluleState(new Position(0, 0), true);
        generator.nextGeneration(grid);
        assertEquals("Période inconnue doit être -1", -1, generator.getPeriod());
    }

    @Test
    public void testMaxGeneration() {
        generator.nextGeneration(grid);
        assertTrue("Le nombre maximal de générations ne doit pas dépasser 5000.", generator.getGeneratorCount() <= 5000);

        Grid gridMargolus = new Grid(5, 5, new MargolusNeighborhood());
        generator.nextGeneration(gridMargolus);
        assertTrue("Le nombre maximal de générations ne doit pas dépasser 5000.", generator.getGeneratorCount() <= 5000);

        Grid gridVon = new Grid(5, 5, new VonNeumannNeighborhood());
        generator.nextGeneration(gridVon);
        assertTrue("Le nombre maximal de générations ne doit pas dépasser 5000.", generator.getGeneratorCount() <= 5000);
    }

    // ========================
    // TESTS DE LA CLASSE GAME
    // ========================

    @Test
    public void testSetNeighborhood() {
        Neighborhood moore = new MooreNeighborhood();
        Neighborhood margolus = new MargolusNeighborhood();
        Neighborhood vonNeumann = new VonNeumannNeighborhood();

        game.setNeighborhood(moore);
        assertEquals("Le voisinage doit être Moore", moore, game.getNeighborhood());

        game.setNeighborhood(margolus);
        assertEquals("Le voisinage doit être Margolus", margolus, game.getNeighborhood());

        game.setNeighborhood(vonNeumann);
        assertEquals("Le voisinage doit être Von Neumann", vonNeumann, game.getNeighborhood());
    }

    @Test
    public void testSetAndGetRules() {
        
        assertNull(generator.getRules()); // Vérifier que rules est null initialement
        Rules conway = ConwayRule.conwayRule();
        generator.setRules(conway);
        assertEquals(conway, generator.getRules());
        assertEquals(0, generator.getGeneratorCount());
    }

    @Test
    public void testCountAliveCells() {
        grid.setCelluleState(new Position(1, 1), true);
        grid.setCelluleState(new Position(2, 2), true);
        grid.setCelluleState(new Position(3, 3), true);
        assertEquals("Il doit y avoir 3 cellules vivantes", 3, game.getGenerator().countAliveCells(grid));
    }
}
