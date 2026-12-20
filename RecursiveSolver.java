import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

class RecursiveSolver implements Solver {
    public long nodeCount = 0;
    // early pruning counters: how many boards each rule fired on
    public long deadTileCount = 0;
    public long disconnectedCount = 0;
    public long oddGroupCount = 0;
    public long unbalancedGroupCount = 0; // checkerboard version, always >= oddGroupCount
    public long prunedCount = 0; 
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

    static final int[][] DIRS = {
        {1, 0},
        {0, 1},
        {-1, 0},
        {0, -1}
    };

    private boolean inBounds(Board board, int r, int c) {
        return r >= 0 && r < board.height() && c >= 0 && c < board.width();
    }
    
    // if every neighbor is empty or greater than the current tile, it can never be merged
    private boolean hasDeadTile(Board board) {
        for (int r=0; r<board.height(); r++) {
            for (int c=0; c<board.width(); c++) {
                Cell cell = board.at(r, c);
                if (!(cell instanceof Number)) { continue; }
                int val = ((Number)cell).value();

                boolean canEverMerge = false;
                for (int[] dir : DIRS) {
                    int nr = r + dir[0], nc = c + dir[1];
                    if (!inBounds(board, nr, nc)) { continue; }
                    Cell neighbor = board.at(nr, nc);
                    if (neighbor instanceof Empty) { continue; }
                    if (neighbor instanceof Number) {
                        if (((Number)neighbor).value() <= val) { canEverMerge = true; }
                    } else {
                        canEverMerge = true;
                    }
                }
                if (!canEverMerge) { return true; }
            }
        }
        return false;
    }

    // floodfill from (r, c), marking cells in seen and returning how many cells were reached.
    // If onlyValue is -1 it spreads over every non-empty cell,
    // otherwise it only spreads over numbers with exactly that value.
    // colorCount[0] and colorCount[1] count the reached cells of each checkerboard color ((r + c) % 2).
    private int floodFill(Board board, int r, int c, boolean[][] seen, int onlyValue, int[] colorCount) {
        if (!inBounds(board, r, c) || seen[r][c]) { return 0; }
        Cell cell = board.at(r, c);
        if (cell instanceof Empty) { return 0; }
        if (onlyValue != -1) {
            if (!(cell instanceof Number) || ((Number)cell).value() != onlyValue) { return 0; }
        }

        seen[r][c] = true;
        colorCount[(r + c) % 2]++;
        int cnt = 1;
        for (int[] dir : DIRS) {
            cnt += floodFill(board, r + dir[0], c + dir[1], seen, onlyValue, colorCount);
        }
        return cnt;
    }

    // the non-empty cells are split into two or more separate components
    private boolean isDisconnected(Board board) {
        int total = 0;
        int startR = -1, startC = -1;
        for (int r=0; r<board.height(); r++) {
            for (int c=0; c<board.width(); c++) {
                if (!(board.at(r, c) instanceof Empty)) {
                    total++;
                    if (startR == -1) { startR = r; startC = c; }
                }
            }
        }
        if (total == 0) { return false; }

        boolean[][] seen = new boolean[board.height()][board.width()];
        int reached = floodFill(board, startR, startC, seen, -1, new int[2]);
        return reached < total;
    }

    // some group of touching smallest numbers cannot pair up.
    // The smallest numbers can only ever merge with each other (nothing can grow into the smallest value),
    // and only with the ones they touch, so every group has to pair up exactly.
    // Color the board like a checkerboard: touching cells always have different colors, so every
    // merge uses one cell of each color, and a group needs the same number of both colors.
    // Returns {some group has odd size, some group has unequal colors}.
    // Odd size always means unequal colors, so the second one is the stronger check.
    private boolean[] smallestGroupProblems(Board board) {
        boolean[] res = {false, false};

        int smallest = -1;
        for (int r=0; r<board.height(); r++) {
            for (int c=0; c<board.width(); c++) {
                Cell cell = board.at(r, c);
                if (cell instanceof Number) {
                    int val = ((Number)cell).value();
                    if (smallest == -1 || val < smallest) { smallest = val; }
                }
            }
        }
        if (smallest == -1) { return res; }

        boolean[][] seen = new boolean[board.height()][board.width()];
        for (int r=0; r<board.height(); r++) {
            for (int c=0; c<board.width(); c++) {
                if (seen[r][c]) { continue; }
                int[] colorCount = new int[2];
                int size = floodFill(board, r, c, seen, smallest, colorCount);
                if (size % 2 == 1) { res[0] = true; }
                if (colorCount[0] != colorCount[1]) { res[1] = true; }
            }
        }
        return res;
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
        if (this.earlyPruning) {
            // check all three rules (not just the first one that fires) so each counter is independent
            boolean deadTile = hasDeadTile(board);
            boolean disconnected = isDisconnected(board);
            boolean[] groupProblems = smallestGroupProblems(board);
            boolean oddGroup = groupProblems[0];
            boolean unbalancedGroup = groupProblems[1];
            if (deadTile) { this.deadTileCount++; }
            if (disconnected) { this.disconnectedCount++; }
            if (oddGroup) { this.oddGroupCount++; }
            if (unbalancedGroup) { this.unbalancedGroupCount++; }
            if (deadTile || disconnected || unbalancedGroup) {
                this.prunedCount++;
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

    public String pruneStats() {
        return "pruned: " + this.prunedCount
            + " (dead tile: " + this.deadTileCount
            + ", disconnected: " + this.disconnectedCount
            + ", odd smallest group: " + this.oddGroupCount
            + ", unbalanced smallest group: " + this.unbalancedGroupCount + ")";
    }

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
