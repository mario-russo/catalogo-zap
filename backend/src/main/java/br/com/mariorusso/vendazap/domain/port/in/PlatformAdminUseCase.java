package br.com.mariorusso.vendazap.domain.port.in;

import br.com.mariorusso.vendazap.domain.model.PlatformOverview;
import br.com.mariorusso.vendazap.domain.model.PlatformStoreSummary;
import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.pagination.PageQuery;
import br.com.mariorusso.vendazap.domain.pagination.PageResult;

import java.util.UUID;

public interface PlatformAdminUseCase {

    PlatformOverview getOverview();

    PageResult<PlatformStoreSummary> listStores(String search, String filter, PageQuery pageQuery);

    Store activatePro(UUID storeId, Integer days);

    Store downgradeToFree(UUID storeId);
}
