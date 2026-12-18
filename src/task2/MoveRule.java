package task2;

import java.util.List;
import java.util.function.Predicate;

@FunctionalInterface
public interface MoveRule {
    // Проверяем весь путь, поле доступно только для чтения
    boolean allows(List<Position> path, Predicate<Position> occupied);
}
