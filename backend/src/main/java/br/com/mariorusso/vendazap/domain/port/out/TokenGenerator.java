package br.com.mariorusso.vendazap.domain.port.out;

import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.model.User;

public interface TokenGenerator {
    String generateAccessToken(User user, Store store);
}
