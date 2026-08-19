package com.bizquery.service;

import com.bizquery.executor.SQLStatement;
import com.bizquery.model.QueryRequest;

public interface BizQueryAIService {
    QueryRequest generateDSL(String question);

    SQLStatement buildSQL(QueryRequest queryRequest);
}
