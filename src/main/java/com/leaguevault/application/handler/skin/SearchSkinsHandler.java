package com.leaguevault.application.handler.skin;

import com.leaguevault.application.bus.QueryHandler;
import com.leaguevault.application.query.skin.SearchSkinsQuery;
import com.leaguevault.domain.model.SkinPage;
import com.leaguevault.domain.repository.SkinRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class SearchSkinsHandler implements QueryHandler<SearchSkinsQuery, SkinPage> {

    private final SkinRepository skinRepository;

    @Override
    @Transactional(readOnly = true)
    public SkinPage handle(SearchSkinsQuery query) {
        int size = Math.min(query.size(), 50); // max 50 pro Seite
        return skinRepository.search(query.search(), query.page(), size);
    }
}
