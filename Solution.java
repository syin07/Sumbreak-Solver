import java.util.List;

record Solution(List<Move> moves) {
    public int length() {
        return moves.size();
    }
}
