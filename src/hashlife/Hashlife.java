package hashlife;

import java.util.HashMap;
import java.util.Map;

import gameoflife.*;

public class Hashlife {
    private Generator generator;

    public Hashlife(Generator generator) {
        this.generator = generator;
    }

    public QuadTreeNode convertToQuadTree(Grid grid) {
        int size = Math.max(grid.getCols(), grid.getRows());

        int power = 1;
        while (power < size) {
            power *= 2;
        }
        size = power;

        int[][] buildGrid = new int[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (i >= grid.getRows() || j >= grid.getCols()) {
                    buildGrid[i][j] = 0;
                } else {
                    Position pos = new Position(i, j);
                    Cellule cell = grid.getCellules().get(pos);
                    buildGrid[i][j] = cell != null && cell.isAlive() ? 1 : 0;
                }
            }
        }
        return this.buildQuadTree(buildGrid, size);
    }

    public Grid cleanBorders(Grid old, int rows, int columns) {
        Grid grid = new Grid(rows, columns, old.getNeighborhood());
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                Position pos = new Position(i, j);
                Cellule oldCell = old.getCellules().get(pos);
                if (oldCell != null) {
                    grid.setCelluleState(pos, oldCell.isAlive());
                } else {
                    grid.setCelluleState(pos, false);
                }
            }
        }
        return grid;
    }

    public QuadTreeNode buildQuadTree(int[][] buildGrid, int size) {
        QuadTreeNode node;
        if (size == 1) {
            node = QuadTreeNode.create(buildGrid[0][0]);
        } else {
            int halfSize = size / 2;
            int[][] nw = new int[halfSize][halfSize];
            int[][] ne = new int[halfSize][halfSize];
            int[][] sw = new int[halfSize][halfSize];
            int[][] se = new int[halfSize][halfSize];
            for (int i = 0; i < halfSize; i++) {
                for (int j = 0; j < halfSize; j++) {
                    nw[i][j] = buildGrid[i][j];
                    ne[i][j] = buildGrid[i][j + halfSize];
                    sw[i][j] = buildGrid[i + halfSize][j];
                    se[i][j] = buildGrid[i + halfSize][j + halfSize];
                }
            }
            QuadTreeNode swNode = buildQuadTree(sw, halfSize);
            QuadTreeNode seNode = buildQuadTree(se, halfSize);
            QuadTreeNode neNode = buildQuadTree(ne, halfSize);
            QuadTreeNode nwNode = buildQuadTree(nw, halfSize);
            node = QuadTreeNode.create(swNode, seNode, neNode, nwNode);
        }
        return node;
    }

    public Grid jumpGenerations(Grid grid, int generations) {
        if (generations == 0) {
            return grid;
        }

        QuadTreeNode node = this.convertToQuadTree(grid);

        int jump = (int) Math.pow(2, node.getLevel() - 2);
        int addedBorders = 0;
        while (generations >= jump * 2) {
            node = node.addBorder();
            jump = (int) Math.pow(2, node.getLevel() - 2);
            addedBorders++;
        }

        if (addedBorders > 0) {
            node = this.computeNextGeneration(node, true);
            for (int i = 0; i < addedBorders - 1; i++) {
                node = node.getCenter();
            }
            QuadTreeNode.clearCache();

            generations = generations - jump;
        }

        for (int i = 0; i < generations; i++) {
            node = node.addBorder();
            node = this.computeNextGeneration(node, false);
        }

        return this.cleanBorders(this.convertToGrid(node), grid.getRows(), grid.getCols());
    }

    public QuadTreeNode computeNextGeneration(QuadTreeNode node, boolean fast) {
        QuadTreeNode resultNode;

        if (node.getPopulation() == 0) {
            return node.getCenter();
        }

        if (node.getLevel() == 2) {
            Grid grid = this.convertToGrid(node);
            Grid nextGrid = this.generator.nextGeneration(grid);
            QuadTreeNode nextNode = this.convertToQuadTree(nextGrid);
            resultNode = nextNode.getCenter();
        } else {
            QuadTreeNode n7 = QuadTreeNode.create(node.getSW().getSW(), node.getSW().getSE(), node.getSW().getNE(), node.getSW().getNW());
            QuadTreeNode n4 = QuadTreeNode.create(node.getSW().getNW(), node.getSW().getNE(), node.getNW().getSE(), node.getNW().getSW());
            QuadTreeNode n1 = QuadTreeNode.create(node.getNW().getSW(), node.getNW().getSE(), node.getNW().getNE(), node.getNW().getNW());

            QuadTreeNode n8 = QuadTreeNode.create(node.getSW().getSE(), node.getSE().getSW(), node.getSE().getNW(), node.getSW().getNE());
            QuadTreeNode n5 = QuadTreeNode.create(node.getSW().getNE(), node.getSE().getNW(), node.getNE().getSW(), node.getNW().getSE());
            QuadTreeNode n2 = QuadTreeNode.create(node.getNW().getSE(), node.getNE().getSW(), node.getNE().getNW(), node.getNW().getNE());

            QuadTreeNode n9 = QuadTreeNode.create(node.getSE().getSW(), node.getSE().getSE(), node.getSE().getNE(), node.getSE().getNW());
            QuadTreeNode n6 = QuadTreeNode.create(node.getSE().getNW(), node.getSE().getNE(), node.getNE().getSE(), node.getNE().getSW());
            QuadTreeNode n3 = QuadTreeNode.create(node.getNE().getSW(), node.getNE().getSE(), node.getNE().getNE(), node.getNE().getNW());

            QuadTreeNode r7 = this.computeNextGeneration(n7, fast);
            QuadTreeNode r8 = this.computeNextGeneration(n8, fast);
            QuadTreeNode r9 = this.computeNextGeneration(n9, fast);
            QuadTreeNode r4 = this.computeNextGeneration(n4, fast);
            QuadTreeNode r5 = this.computeNextGeneration(n5, fast);
            QuadTreeNode r6 = this.computeNextGeneration(n6, fast);
            QuadTreeNode r1 = this.computeNextGeneration(n1, fast);
            QuadTreeNode r2 = this.computeNextGeneration(n2, fast);
            QuadTreeNode r3 = this.computeNextGeneration(n3, fast);

            QuadTreeNode sw, se, nw, ne;
            if (!fast) {
                sw = QuadTreeNode.create(r7, r8, r5, r4).getCenter();
                se = QuadTreeNode.create(r8, r9, r6, r5).getCenter();
                nw = QuadTreeNode.create(r4, r5, r2, r1).getCenter();
                ne = QuadTreeNode.create(r5, r6, r3, r2).getCenter();
            } else {
                sw = this.computeNextGeneration(QuadTreeNode.create(r7, r8, r5, r4), true);
                se = this.computeNextGeneration(QuadTreeNode.create(r8, r9, r6, r5), true);
                nw = this.computeNextGeneration(QuadTreeNode.create(r4, r5, r2, r1), true);
                ne = this.computeNextGeneration(QuadTreeNode.create(r5, r6, r3, r2), true);
            }
            resultNode = QuadTreeNode.create(sw, se, ne, nw);
        }

        return resultNode;
    }

    public Grid convertToGrid(QuadTreeNode root) {
        int size = root.getSize();
        Grid grid = new Grid(size, size, this.generator.getNeighborhood());
        Map<Position, Cellule> cellMap = new HashMap<>(); 

        this.convertToGridRecursive(root, cellMap, 0, 0, size);

        // Mettre à jour la grille avec la Map remplie
        grid.getCellules().clear();
        grid.getCellules().putAll(cellMap);

        return grid;
    }

    private void convertToGridRecursive(QuadTreeNode node, Map<Position, Cellule> cellMap, int x, int y, int size) {
        if (node.getSW() == null) {
            int state = node.getState();
            for (int i = x; i < x + size; i++) {
                for (int j = y; j < y + size; j++) {
                    Position pos = new Position(i, j);
                    cellMap.put(pos, new Cellule(pos, state == 1)); // Convertir 1 en true et 0 en false
                }
            }
        } else {
            int halfSize = size / 2;
            convertToGridRecursive(node.getNW(), cellMap, x, y, halfSize);
            convertToGridRecursive(node.getNE(), cellMap, x, y + halfSize, halfSize);
            convertToGridRecursive(node.getSW(), cellMap, x + halfSize, y, halfSize);
            convertToGridRecursive(node.getSE(), cellMap, x + halfSize, y + halfSize, halfSize);
        }
    }
}