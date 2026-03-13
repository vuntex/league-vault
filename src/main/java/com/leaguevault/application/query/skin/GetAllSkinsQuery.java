package com.leaguevault.application.query.skin;

import com.leaguevault.application.bus.Query;
import com.leaguevault.domain.model.Skin;

import java.util.List;

public record GetAllSkinsQuery() implements Query<List<Skin>> {}
