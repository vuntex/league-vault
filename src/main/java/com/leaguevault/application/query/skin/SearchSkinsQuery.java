package com.leaguevault.application.query.skin;

import com.leaguevault.application.bus.Query;
import com.leaguevault.domain.model.SkinPage;

public record SearchSkinsQuery(
        String search,      // null oder leer = kein Filter
        int page,
        int size
) implements Query<SkinPage> {}
