package br.com.mariorusso.vendazap.domain.port.out;

import br.com.mariorusso.vendazap.domain.vo.Email;

public interface PlatformAdminPolicy {
    boolean isSuperAdmin(Email email);
}
