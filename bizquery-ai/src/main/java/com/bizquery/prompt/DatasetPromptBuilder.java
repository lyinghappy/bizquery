package com.bizquery.prompt;

import com.bizquery.context.DatasetContext;

import java.util.List;

public interface DatasetPromptBuilder {
    String build(List<DatasetContext> datasets, String question);
}
