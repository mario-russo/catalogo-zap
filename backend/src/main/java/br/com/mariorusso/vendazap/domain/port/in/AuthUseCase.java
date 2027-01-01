package br.com.mariorusso.vendazap.domain.port.in;

import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.model.User;

public interface AuthUseCase {

    AuthResult register(RegisterCommand command);

    AuthResult login(LoginCommand command);

    record RegisterCommand(
            String ownerName,
            String email,
            String password,
            String storeName,
            String storeSlug,
            String whatsapp
    ) {}

    record LoginCommand(String email, String password) {}

    record AuthResult(String accessToken, User user, Store store, boolean superAdmin) {}
}
