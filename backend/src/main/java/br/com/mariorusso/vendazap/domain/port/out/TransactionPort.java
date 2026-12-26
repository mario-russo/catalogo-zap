package br.com.mariorusso.vendazap.domain.port.out;

import java.util.function.Supplier;

public interface TransactionPort {
    <T> T runInTransaction(Supplier<T> action);

    default void runInTransaction(Runnable action) {
        runInTransaction(() -> {
            action.run();
            return null;
        });
    }
}
