package com.leaguevault.application.handler.skin;

import com.leaguevault.application.bus.QueryHandler;
import com.leaguevault.application.query.skin.GetAllSkinsQuery;
import com.leaguevault.domain.model.Skin;
import com.leaguevault.domain.repository.SkinRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetAllSkinsHandler implements QueryHandler<GetAllSkinsQuery, List<Skin>> {

    private final SkinRepository skinRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Skin> handle(GetAllSkinsQuery query) {
        return skinRepository.findAll();
    }
}
