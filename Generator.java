import java.util.HashSet;
import java.util.Set;
import java.util.Random;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

class Generator {
    boolean validPosition(Position p, Board board) {
        return p.row() >= 0 && p.row() < board.height() && p.col() >= 0 && p.col() < board.width();
    }
    
    List<Position> getNeighbors(Position p, Board board) { // remember to return the array in random order
        int[][] dirs = {
            {1, 0},
            {0, 1},
            {-1, 0},
            {0, -1}
        };
            
        List<Position> res = new ArrayList<>();
        for (int[] dir : dirs) {
            Position newPos = new Position(p.row() + dir[0], p.col() + dir[1]);
            if (validPosition(newPos, board)) { res.add(newPos); }
        }

        Collections.shuffle(res);

        // System.out.println("getNeighbors[" + p +  "]: " + res);

        return res;
    }

    GeneratedBoard generate(int n, int startingNum) {
        Cell[][] cells = new Cell[n][n];
        for (int i=0; i<n; i++) {
            for (int j=0; j<n; j++) {
                cells[i][j] = new Empty();
            }
        }

        Set<Position> frontier = new HashSet<>();
        // randomly pick starting block
        Random rand = new Random();
        int sr = rand.nextInt(n);
        int sc = rand.nextInt(n);
        cells[sr][sc] = new Number(startingNum);
        for (Position neighbor : getNeighbors(new Position(sr, sc), new Board(cells))) {
            frontier.add(neighbor);
        }
        
        List<Move> movelog = new ArrayList<>();
        List<Position> list = new ArrayList<>();
        while (frontier.size() > 0) {
            // choose a random position from the frontier
            list = new ArrayList<>(frontier);

            // System.out.println("frontier: " + list);

            Position pos = list.get(rand.nextInt(list.size()));
            
            // choose a compatible neighbor of the new node (number with value > 1)
            for (Position neighbor : getNeighbors(pos, new Board(cells))) {
                Cell candidate = cells[neighbor.row()][neighbor.col()];
                if (candidate instanceof Number && ((Number)candidate).value() > 1) { // valid neighbor found -> split the number
                    int val = ((Number)candidate).value();
                    cells[pos.row()][pos.col()] = new Number(val / 2);
                    cells[neighbor.row()][neighbor.col()] = new Number(val / 2);
                    movelog.add(new Move(neighbor, pos));
                    
                    if (val / 2 > 1) {
                        for (Position newPos : getNeighbors(pos, new Board(cells))) {
                            // System.out.println(cells[newPos.row()][newPos.col()].getClass());
                            if (cells[newPos.row()][newPos.col()] instanceof Empty) { frontier.add(newPos); }
                        }
                    }
                    break;
                }
            }

            // remove this position from the frontier
            frontier.remove(pos);
        }
        boolean valid = true;
        for (int i=0; i<n; i++) {
            for (int j=0; j<n; j++) {
                if (cells[i][j] instanceof Empty) valid = false;
            }
        }
        if (!valid) {
            return generate(n, startingNum);
        } else {
            return new GeneratedBoard(new Board(cells), new Solution(movelog.reversed()));
        }

    }

    public static void main(String args[]) {
        Generator gen = new Generator();
        GeneratedBoard result = gen.generate(3, 128);
        
        Renderer renderer = new Renderer();
        ImageIO_.save(renderer.render(result.board()), "random.png");
        System.out.println("length: " + result.solution().length());

        for (Move move:result.solution().moves()) {
            System.out.println(move);
        }
    }
}
