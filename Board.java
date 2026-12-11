import java.util.Arrays;
import java.util.Objects;

record Board(Cell[][] cells) {
    int height() { return cells.length; }
    int width() { return cells[0].length; }
    
    // public Cell[][] cells() { return this.cells; }

    public Cell at(int row, int col) {
        return cells[row][col];
    }

    public Cell at(Position p) {
        return cells[p.row()][p.col()];
    }

    Board move(Move mv)  {
        Cell[][] newCells = new Cell[this.height()][this.width()];
        for (int r=0; r<this.height(); r++) {
            for (int c=0; c<this.width(); c++) {
                newCells[r][c] = this.cells[r][c];
            }
        }
        Cell c1 = this.cells[mv.p1().row()][mv.p1().col()];
        Cell c2 = this.cells[mv.p2().row()][mv.p2().col()];

        if ((c1 instanceof Number) && (c2 instanceof Number)) {
            // if the values are not equal, throw exception
            if (((Number)c1).value() != ((Number)c2).value()) { throw new IllegalArgumentException("Cannot merge numbers of unequal value: " + ((Number)c1).value() + "!=" + ((Number)c2).value()); }
            newCells[mv.p1().row()][mv.p1().col()] = new Number(2*((Number)c1).value());
            newCells[mv.p2().row()][mv.p2().col()] = new Empty();
        } else if ((c1 instanceof Multiplier) && (c2 instanceof Number)) {
            newCells[mv.p1().row()][mv.p1().col()] = new Number(((Multiplier)c1).multiplier() * ((Number)c2).value());
            newCells[mv.p2().row()][mv.p2().col()] = new Empty();
        } else { throw new IllegalArgumentException("Incompatible types"); }
        return new Board(newCells);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Board)) return false;

        Board other = (Board) o;
        return Arrays.deepEquals(this.cells, other.cells);
    }

    @Override
    public int hashCode() {
        return Objects.hash(Arrays.deepHashCode(this.cells));
    }
    public static void main(String args[]) {
        Cell[][] cells = {
            {new Empty(), new Number(1)},
            {new Number(2), new Multiplier(2)}
        };

        Board board = new Board(cells);
        
        Move move = new Move(new Position(1, 1), new Position(0, 1));
        Board newBoard = board.move(move);
        
        Renderer renderer = new Renderer();
        ImageIO_.save(renderer.render(board), "board.png");
        ImageIO_.save(renderer.render(newBoard), "newboard.png");
    }
}

