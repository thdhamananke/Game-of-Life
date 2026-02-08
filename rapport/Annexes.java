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