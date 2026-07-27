package com.bizquery.runtime;


import com.bizquery.executor.SQLStatement;
import com.bizquery.model.QueryRequest;
import com.bizquery.model.QueryResult;


public interface BizQueryRuntime {


    SQLStatement execute(QueryRequest request);

}
