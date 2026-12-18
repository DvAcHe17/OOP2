package task2;

import java.util.List;
import java.util.function.Predicate;

public final class JumpChain implements MoveRule {
    @Override
    public boolean allows(List<Position> path, Predicate<Position> occupied) {
        if (path.size() < 2) return false;
        Position from = path.getFirst();
        for (int i = 1; i < path.size(); i++) {
            Position to = path.get(i);
            int dr = to.row() - from.row();
            int dc = to.col() - from.col();
            if (dr % 2 != 0 || dc % 2 != 0) return false;

            Position middle = new Position(from.row() + dr / 2, from.col() + dc / 2);
            if (!from.isNeighbor(middle) || !occupied.test(middle)) return false;
            from = to;
        }
        return true;
    }
}
