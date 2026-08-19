package com.bizquery.prompt;

import com.bizquery.context.DatasetDSLContext;

public interface DSLPromptBuilder {
    String build(DatasetDSLContext context, String question);
}
