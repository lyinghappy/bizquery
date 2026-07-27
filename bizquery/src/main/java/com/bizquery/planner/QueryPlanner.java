package com.bizquery.planner;


import com.bizquery.model.QueryRequest;
import com.bizquery.metadata.DatasetMetadata;


public interface QueryPlanner {

    QueryPlan build(QueryRequest request);

}