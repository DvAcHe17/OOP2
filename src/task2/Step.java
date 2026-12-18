package task2;

import java.util.List;
import java.util.function.Predicate;

public final class Step implements MoveRule {
    @Override
    public boolean allows(List<Position> path, Predicate<Position> occupied) {
        return path.size() == 2 && path.getFirst().isNeighbor(path.getLast());
    }
}
