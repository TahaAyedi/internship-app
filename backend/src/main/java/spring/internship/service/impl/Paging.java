package spring.internship.service.impl;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

final class Paging {

    private static final int PAGE_SIZE = 6;

    private Paging() {
    }

    // l'id départage les lignes égales, sinon une ligne peut apparaître sur deux pages
    static PageRequest of(int page, String... sortBy) {
        return PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by(sortBy).and(Sort.by("id")));
    }

    static String keyword(String keyword) {
        return keyword == null ? "" : keyword.trim();
    }
}
