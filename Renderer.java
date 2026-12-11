class Renderer {
    static final int TEXT_SIZE = 50;
    static final int BLOB_RADIUS = 40;
    static final int BLOCK_SIZE = 100;
    
    Pict renderCell(int row, int col, Board board) {
        Cell cell = board.at(row, col);
        return switch(cell) {
            case Empty e -> new Rect(BLOCK_SIZE, BLOCK_SIZE, "white");
            case Number n -> new Text(String.valueOf(n.value()), TEXT_SIZE, "black").overlay(new Circle(BLOB_RADIUS, "green")).overlay(new Rect(BLOCK_SIZE, BLOCK_SIZE, "white"));
            case Multiplier n -> new Text(String.valueOf(n.multiplier()), TEXT_SIZE, "black").overlay(new Rect(2*BLOB_RADIUS, 2*BLOB_RADIUS, "orange").overlay(new Rect(BLOCK_SIZE, BLOCK_SIZE, "white")));
        };
    }

    Pict render(Board board) {
        Pict res = new Rect(0, 0, "transparent");
        
        int height = board.height();
        int width = board.width();

        for (int r=0; r<height; r++) {
            Pict row = new Rect(0, 0, "transparent");
            for (int c=0; c<width; c++) {
                row = row.beside(this.renderCell(r, c, board));
            }
            res = res.above(row);
        }
        
        return res;
    }

    public static void main(String args[]) {
        Cell[][] cells = {
            {new Empty(), new Number(1)},
            {new Number(2), new Multiplier(2)}
        };

        Board board = new Board(cells);

        Renderer renderer = new Renderer();

        ImageIO_.save(renderer.render(board), "render.png");
    }
}
