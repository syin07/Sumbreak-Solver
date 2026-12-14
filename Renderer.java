class Renderer {
    static final int TEXT_SIZE = 40;
    static final int BLOB_RADIUS = 40;
    static final int BLOCK_SIZE = 100;
    
    static double log2(double x) {
        return Math.log(x) / Math.log(2.0);
    }

    static int scaled(double value, double maxVal) {
        double res = BLOB_RADIUS * 0.6; // base is 60%
        res += (BLOB_RADIUS * 0.4) * (log2(value) / log2(maxVal));
        return (int) res;
    }
    
    Pict renderCell(int row, int col, Board board, int maxVal) {
        Cell cell = board.at(row, col);
        return switch(cell) {
            case Empty e -> new Rect(BLOCK_SIZE, BLOCK_SIZE, "white");
            case Number n -> new Text(String.valueOf(n.value()), scaled(n.value(), maxVal), "black").overlay(new Circle(scaled(n.value(), maxVal), "green")).overlay(new Rect(BLOCK_SIZE, BLOCK_SIZE, "white"));
            case Multiplier n -> new Text(String.valueOf(n.multiplier()), TEXT_SIZE, "black").overlay(new Rect(2*BLOB_RADIUS, 2*BLOB_RADIUS, "orange").overlay(new Rect(BLOCK_SIZE, BLOCK_SIZE, "white")));
        };
    }

    Pict render(Board board) {
        // check max value
        int maxVal = 0;
        for (int i=0; i<board.height(); i++) {
            for (int j=0; j<board.width(); j++) {
                if (board.at(i, j) instanceof Number) {
                    maxVal = Math.max(maxVal, ((Number)board.at(i, j)).value());
                }
            }
        }

        Pict res = new Rect(0, 0, "transparent");
        
        int height = board.height();
        int width = board.width();

        for (int r=0; r<height; r++) {
            Pict row = new Rect(0, 0, "transparent");
            for (int c=0; c<width; c++) {
                row = row.beside(this.renderCell(r, c, board, maxVal));
            }
            res = res.above(row);
        }
        
        return res;
    }

    void saveGif(Board board, Solution solution, String filename) {
        Pict[] frames = new Pict[solution.length() + 1];
        frames[0] = render(board);
        int ind = 1;
        for (Move move : solution.moves()) {
            board = board.move(move);
            frames[ind] = render(board);
            ind++;
        }
        ImageIO_.save(frames, 250, filename + ".gif");
        System.out.println("Gif of solution was saved successfully as " + filename + ".gif");
    }

    public static void main(String args[]) {
        Generator gen = new Generator();
        GeneratedBoard generated = gen.generate(5, 1024, 42L);
        Board board = generated.board();
        Solution solution = generated.solution();

        Renderer renderer = new Renderer();
        renderer.saveGif(board, solution, "solution");
    }
}
