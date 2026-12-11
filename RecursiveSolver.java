import java.util.List;
import java.util.ArrayList;

class RecursiveSolver implements Solver {
    private Node recurse(Node node) {
        Board board = node.board();
        if (board.isSolved()) {
            return node;
        }

        for (Move move : board.validMoves()) {
            // for each valid move, make a child node and recurse on that node
            Node child = new Node(board.move(move), move, node);
            Node result = recurse(child);
            if (result != null) {
                return result;
            }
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

    public static void main(String args[]) {
        Generator gen = new Generator();
        GeneratedBoard result = gen.generate(4, 256);
        Board board = result.board();

        RecursiveSolver solver = new RecursiveSolver();
        Solution solution = solver.solve(board);
        
        Renderer renderer = new Renderer();
        renderer.saveGif(board, solution, "recursive");
        System.out.println(solution);
    }
}
