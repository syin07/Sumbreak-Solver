import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

class RecursiveSolver implements Solver {
    public long nodeCount = 0;
    boolean mergeSmallest;
    boolean memoize;
    boolean earlyPruning;
    Set<Board> visited = new HashSet<>();

    RecursiveSolver(boolean mergeSmallest, boolean memoize, boolean earlyPruning) {
        this.mergeSmallest = mergeSmallest;
        this.memoize = memoize;
        this.earlyPruning = earlyPruning;
    }

    RecursiveSolver() {
        this(false, false, false);
    }

    private Node recurse(Node node) {
        this.nodeCount++;

        Board board = node.board();
        if (board.isSolved()) {
            return node;
        }
        if (this.memoize) {
            if (this.visited.contains(board)) {
                return null;
            }
        }
        
        List<Move> moves;
        if (this.mergeSmallest) {
            moves = board.smallestMoves();
        } else {
            moves = board.validMoves();
        }
        for (Move move : moves) {
            // for each valid move, make a child node and recurse on that node
            Node child = new Node(board.move(move), move, node);
            Node result = recurse(child);
            if (result != null) {
                return result;
            }
        }
        // if memoize optimization is active
        // keep track of visited boards and 
        if (this.memoize) {
            this.visited.add(board);
        }
        
        return null;
    }
 
    public Solution solve(Board board) {
        List<Move> moves = new ArrayList<>();
        
        Node node = recurse(new Node(board, null, null));

        while (node.parent() != null) {
            moves.add(node.move());
            node = node.parent();
        }
        
        return new Solution(moves.reversed());
    }

    public long nodeCount() { return this.nodeCount; }

    public static void main(String args[]) {
        Generator gen = new Generator();
        GeneratedBoard result = gen.generate(3, 64, 42L);
        Board board = result.board();
        
        for (int i=0; i<5; i++) {
            RecursiveSolver solver = new RecursiveSolver();
            System.out.println(solver.nodeCount());
            Solution solution = solver.solve(board);
            System.out.println(solver.nodeCount());
        }

        
        // Renderer renderer = new Renderer();
        // renderer.saveGif(board, solution, "recursive");
        // System.out.println(solution);
    }
}
