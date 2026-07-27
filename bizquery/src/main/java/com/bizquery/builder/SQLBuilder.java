package com.bizquery.builder;


import com.bizquery.executor.SQLStatement;
import com.bizquery.planner.QueryPlan;


/**
 * SQL构建器
 *
 * QueryPlan -> SQL
 */
public interface SQLBuilder {

    SQLStatement build(QueryPlan plan);

}