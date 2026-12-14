import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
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

    public boolean validPosition(Position p) {
        return p.row() >= 0 && p.row() < this.height() && p.col() >= 0 && p.col() < this.width();
    }

    public boolean canMove(Position p1, Position p2) {
        if (!this.validPosition(p1) || !this.validPosition(p2)) { return false; }
        Cell c1 = this.at(p1), c2 = this.at(p2);
        if (c1 instanceof Number && c2 instanceof Number) {
            if (((Number)c1).value() == ((Number)c2).value()) { return true; }
            return false;
        }
        return false;
    }
    
    public boolean isSolved() {
        int cnt = 0;
        for (int i=0; i<this.height(); i++) {
            for (int j=0; j<this.width(); j++) {
                if (this.at(i, j) instanceof Number) cnt++;
            }
        }
        return cnt == 1;
    }
    
    public List<Move> validMoves() {
        List<Move> res = new ArrayList<>();
        for (int i=0; i<this.height(); i++) {
            for (int j=0; j<this.width(); j++) {
                Position pos = new Position(i, j);
                Position right = new Position(i, j+1);
                Position down = new Position(i+1, j);
                if (canMove(pos, right)) {
                    res.add(new Move(pos, right));
                    res.add(new Move(right, pos));
                }
                if (canMove(pos, down)) {
                    res.add(new Move(pos, down));
                    res.add(new Move(down, pos));
                }
            }
        }
        return res;
    }

    public List<Move> smallestMoves() { // TODO
        List<Move> moves = this.validMoves();
        List<Move> res = new ArrayList<>();
        if (moves.size() == 0) { return res; }
        
        int smallest = ((Number)this.at(moves.get(0).p1())).value();
        for (Move move : moves) {
            int num = ((Number)this.at(move.p1())).value();
            if (num < smallest) { smallest = num; }
        }
        for (Move move : moves) {
            if (((Number)this.at(move.p1())).value() == smallest) {
                res.add(move);
            }
        }
        return res;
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
            {new Number(2), new Number(1)},
            {new Number(2), new Number(1)}
        };

        Board board = new Board(cells);
        
        System.out.println(board.validMoves());
        System.out.println();
        System.out.println(board.smallestMoves());
    }
}

