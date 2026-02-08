package tests;

import hashlife.*;
import gameoflife.*;
import neighborhood.*;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestHashlife {
    private Hashlife hashlife;
    private Generator generator;
    private Neighborhood neighborhood;

    @Before
    public void setUp() {
        generator = new Generator();
        hashlife = new Hashlife(generator);
        neighborhood = new MooreNeighborhood();
    }

    // Tests pour QuadTreeNode
    @Test
    public void testQuadTreeNodeCreation() {
        QuadTreeNode node1 = QuadTreeNode.create(1);
        assertNotNull(node1);
        assertEquals(1, node1.getState());
        assertEquals(0, node1.getLevel());

        QuadTreeNode node2 = QuadTreeNode.create(
            QuadTreeNode.create(0),
            QuadTreeNode.create(1),
            QuadTreeNode.create(0),
            QuadTreeNode.create(1)
        );
        assertNotNull(node2);
        assertEquals(1, node2.getLevel());
        assertEquals(2, node2.getPopulation());
    }

    @Test
    public void testQuadTreeNodeEmptyNode() {
        QuadTreeNode emptyNode = QuadTreeNode.emptyNode(3);
        assertNotNull(emptyNode);
        assertEquals(3, emptyNode.getLevel());
        assertEquals(0, emptyNode.getPopulation());
    }

    @Test
    public void testQuadTreeNodeAddBorder() {
        QuadTreeNode node = QuadTreeNode.create(1);
        QuadTreeNode borderedNode = node.addBorder();
        assertNotNull(borderedNode);
        assertEquals(2, borderedNode.getLevel());
    }

    @Test
    public void testQuadTreeNodeEquals() {
        QuadTreeNode node1 = QuadTreeNode.create(1);
        QuadTreeNode node2 = QuadTreeNode.create(1);
        assertEquals(node1, node2);

        QuadTreeNode node3 = QuadTreeNode.create(0);
        assertNotEquals(node1, node3);

        QuadTreeNode composite1 = QuadTreeNode.create(node1, node3, node1, node3);
        QuadTreeNode composite2 = QuadTreeNode.create(node1, node3, node1, node3);
        assertEquals(composite1, composite2);
    }

    @Test
    public void testQuadTreeNodeHashCode() {
        QuadTreeNode node1 = QuadTreeNode.create(1);
        QuadTreeNode node2 = QuadTreeNode.create(1);
        assertEquals(node1.hashCode(), node2.hashCode());

        QuadTreeNode node3 = QuadTreeNode.create(0);
        assertNotEquals(node1.hashCode(), node3.hashCode());

        QuadTreeNode composite1 = QuadTreeNode.create(node1, node3, node1, node3);
        QuadTreeNode composite2 = QuadTreeNode.create(node1, node3, node1, node3);
        assertEquals(composite1.hashCode(), composite2.hashCode());
    }

    // Tests pour Hashlife
    @Test
    public void testConvertToQuadtree() {
        Grid grid = new Grid(4, 4, neighborhood);
        grid.setCelluleState(new Position(1, 1), true);
        QuadTreeNode node = hashlife.convertToQuadTree(grid);
        assertNotNull(node);
        assertEquals(2, node.getLevel());
    }

    @Test
    public void testConvertToGrid() {
        QuadTreeNode node = QuadTreeNode.emptyNode(2);
        Grid grid = hashlife.convertToGrid(node);
        assertNotNull(grid);
        assertEquals(4, grid.getRows());
        assertEquals(4, grid.getCols());
    }

    @Test
    public void testComputeNextGenerationLevel2() {
        Grid grid = new Grid(4, 4, neighborhood);
        grid.setCelluleState(new Position(1, 1), true);
        grid.setCelluleState(new Position(2, 2), true);
        QuadTreeNode node = hashlife.convertToQuadTree(grid);

        QuadTreeNode nextGen = hashlife.computeNextGeneration(node, false);

        assertNotNull(nextGen);
        assertEquals(1, nextGen.getLevel());
    }

    @Test
    public void testComputeNextGenerationLevel3() {
        Grid grid = new Grid(8, 8, neighborhood);
        grid.setCelluleState(new Position(2, 2), true);
        grid.setCelluleState(new Position(3, 3), true);
        QuadTreeNode node = hashlife.convertToQuadTree(grid);

        QuadTreeNode nextGen = hashlife.computeNextGeneration(node, false);

        assertNotNull(nextGen);
        assertEquals(2, nextGen.getLevel());
    }

    @Test
    public void testComputeNextGenerationFastTrue() {
        Grid grid = new Grid(4, 4, neighborhood);
        grid.setCelluleState(new Position(1, 1), true);
        grid.setCelluleState(new Position(2, 2), true);
        QuadTreeNode node = hashlife.convertToQuadTree(grid);

        QuadTreeNode nextGenFast = hashlife.computeNextGeneration(node, true);

        assertNotNull(nextGenFast);
        assertEquals(1, nextGenFast.getLevel());
    }

    @Test
    public void testComputeNextGenerationEmptyNode() {
        QuadTreeNode node = QuadTreeNode.emptyNode(2);
        QuadTreeNode nextGen = hashlife.computeNextGeneration(node, false);

        assertNotNull(nextGen);
        assertEquals(1, nextGen.getLevel());
    }

    @Test
    public void testQuadTreeNodeGetCenter() {
        QuadTreeNode node = QuadTreeNode.create(
                QuadTreeNode.create(1), QuadTreeNode.create(0),
                QuadTreeNode.create(0), QuadTreeNode.create(1)
        );
        QuadTreeNode center = node.getCenter();
        assertNotNull(center);
        // Vérification en fonction du niveau du nœud central
        if (center.getLevel() > 0) {
            assertEquals(0, center.getNW().getState());
            assertEquals(0, center.getNE().getState());
            assertEquals(0, center.getSW().getState());
            assertEquals(0, center.getSE().getState());
        } else {
            assertEquals(0, center.getState()); // si c'est une feuille
        }
        // Vérification du niveau
        assertEquals(node.getLevel() - 1, center.getLevel());
    }

    @Test
    public void testCleanBordersWithContent() {
        Grid grid = new Grid(8, 8, neighborhood);
        grid.setCelluleState(new Position(2, 2), true);
        grid.setCelluleState(new Position(3, 3), true);
        grid.setCelluleState(new Position(6, 6), true);

        Grid result = hashlife.cleanBorders(grid, 4, 4);

        assertNotNull(result);
        assertEquals(4, result.getRows());
        assertEquals(4, result.getCols());
        assertTrue(result.getCellules().containsKey(new Position(2, 2)));
        assertTrue(result.getCellules().containsKey(new Position(3, 3)));
        assertTrue(result.getCellules().get(new Position(2, 2)).isAlive());
        assertTrue(result.getCellules().get(new Position(3, 3)).isAlive());
        assertFalse(result.getCellules().containsKey(new Position(6, 6)));
    }

    @Test
    public void testQuadTreeNodeAddBorderWithContent() {
        QuadTreeNode node = QuadTreeNode.create(
                QuadTreeNode.create(1), QuadTreeNode.create(1),
                QuadTreeNode.create(0), QuadTreeNode.create(0)
        );
        QuadTreeNode borderedNode = node.addBorder();
    
        assertNotNull(borderedNode);
        assertEquals(2, borderedNode.getLevel());
        assertEquals(0, borderedNode.getNW().getSW().getState());
        assertEquals(1, borderedNode.getNW().getSE().getState());
        assertEquals(1, borderedNode.getNE().getSW().getState());
        assertEquals(0, borderedNode.getNE().getSE().getState());
        assertEquals(0, borderedNode.getSW().getNW().getState());
        assertEquals(0, borderedNode.getSW().getNE().getState()); 
        assertEquals(0, borderedNode.getSE().getNW().getState());
        assertEquals(0, borderedNode.getSE().getNE().getState());
    }
    
    @Test
    public void testComputeNextGenerationFastTrueWithBorders() {
        Grid grid = new Grid(10, 10, new MooreNeighborhood()); // 16x16 -> niveau 4
        grid.setCelluleState(new Position(1, 4 ), true); 
        grid.setCelluleState(new Position(1, 3), true);
        grid.setCelluleState(new Position(0, 1), true);
        grid.setCelluleState(new Position(0, 0), true);

        QuadTreeNode node = hashlife.convertToQuadTree(grid);
        QuadTreeNode nextNode = hashlife.computeNextGeneration(node, true);
        Grid nextGrid = hashlife.convertToGrid(nextNode);

        assertNotNull(nextGrid);
    }

}