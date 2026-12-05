package com.codurance.training.tasks.infrastructure;

import com.codurance.training.tasks.domain.view.ByDateView;
import com.codurance.training.tasks.domain.view.ByDeadlineView;
import com.codurance.training.tasks.domain.view.ByProjectView;
import com.codurance.training.tasks.domain.view.View;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ViewCatalog {
    private final Map<String, View> views = new LinkedHashMap<>();

    public ViewCatalog() {
        views.put("project", new ByProjectView());
        views.put("date", new ByDateView());
        views.put("deadline", new ByDeadlineView());
    }

    public View findOrNull(String name) {
        return views.get(name);
    }
}
