package br.com.mariorusso.vendazap.domain.pagination;

import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;

public record PageQuery(int page, int size) {

    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    public PageQuery {
        if (page < 0) {
            throw new InvalidDomainValueException("Número da página não pode ser negativo.");
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new InvalidDomainValueException("Tamanho da página deve estar entre 1 e " + MAX_SIZE + ".");
        }
    }

    public static PageQuery of(Integer page, Integer size) {
        int safePage = page == null ? 0 : page;
        int safeSize = size == null ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        return new PageQuery(safePage, safeSize);
    }

    public int offset() {
        return page * size;
    }
}
