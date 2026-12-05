package com.codurance.training.tasks.infrastructure;

import com.codurance.training.tasks.domain.view.ByProjectView;
import com.codurance.training.tasks.domain.view.View;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ViewCatalog {
    private final Map<String, View> views = new LinkedHashMap<>();

    public ViewCatalog() {
        views.put("project", new ByProjectView());
    }

    public View findOrNull(String name) {
        return views.get(name);
    }
}
