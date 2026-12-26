package br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence;

import br.com.mariorusso.vendazap.domain.port.out.TransactionPort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.function.Supplier;

@ApplicationScoped
public class QuarkusTransactionAdapter implements TransactionPort {

    @Override
    @Transactional
    public <T> T runInTransaction(Supplier<T> action) {
        return action.get();
    }
}
