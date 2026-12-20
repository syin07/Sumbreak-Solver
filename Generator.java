import java.util.HashSet;
import java.util.Set;
import java.util.Random;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

class Generator {
    List<Position> getNeighbors(Position p, Board board, Random rand) { // remember to return the array in random order
        int[][] dirs = {
            {1, 0},
            {0, 1},
            {-1, 0},
            {0, -1}
        };
            
        List<Position> res = new ArrayList<>();
        for (int[] dir : dirs) {
            Position newPos = new Position(p.row() + dir[0], p.col() + dir[1]);
            if (board.validPosition(newPos)) { res.add(newPos); }
        }

        Collections.shuffle(res, rand);

        // System.out.println("getNeighbors[" + p +  "]: " + res);

        return res;
    }

    GeneratedBoard generate(int n, int startingNum, long seed) {
        Cell[][] cells = new Cell[n][n];
        for (int i=0; i<n; i++) {
            for (int j=0; j<n; j++) {
                cells[i][j] = new Empty();
            }
        }

        Set<Position> frontier = new HashSet<>();
        // randomly pick starting block
        Random rand = new Random(seed);
        int sr = rand.nextInt(n);
        int sc = rand.nextInt(n);
        cells[sr][sc] = new Number(startingNum);
        for (Position neighbor : getNeighbors(new Position(sr, sc), new Board(cells), rand)) {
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
            for (Position neighbor : getNeighbors(pos, new Board(cells), rand)) {
                Cell candidate = cells[neighbor.row()][neighbor.col()];
                if (candidate instanceof Number && ((Number)candidate).value() > 1) { // valid neighbor found -> split the number
                    int val = ((Number)candidate).value();
                    cells[pos.row()][pos.col()] = new Number(val / 2);
                    cells[neighbor.row()][neighbor.col()] = new Number(val / 2);
                    movelog.add(new Move(neighbor, pos));
                    
                    if (val / 2 > 1) {
                        for (Position newPos : getNeighbors(pos, new Board(cells), rand)) {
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
            return generate(n, startingNum, rand.nextInt(1000));
        } else {
            return new GeneratedBoard(new Board(cells), new Solution(movelog.reversed()));
        }

    }

    public static void main(String[] args) {
        Generator generator = new Generator();
        Renderer renderer = new Renderer();
            
        Pict[] frames = new Pict[10];
        for (int i=0; i<10; i++) {
            Board board = generator.generate(4, 128, i).board();
            frames[i] = renderer.render(board);
        }

        ImageIO_.save(frames, 1000, "seedtest.gif");
    }
}
