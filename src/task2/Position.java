package task2;

public record Position(int row, int col) {
    public boolean isNeighbor(Position other) {
        int dr = Math.abs(row - other.row);
        int dc = Math.abs(col - other.col);
        // В одном ряду клетки идут через столбец
        return (dr == 0 && dc == 2) || (dr == 1 && dc == 1);
    }
}
