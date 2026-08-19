package com.bizquery.planner;


import com.bizquery.model.QueryJoin;
import com.bizquery.model.Sort;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;


/**
 * 查询执行计划
 *
 * QueryPlan represents
 * executable query structure.
 */
@Data
@Builder
public class QueryPlan {


    private String table;


    private List<String> selectFields;


    private List<String> groupFields;


    private List<QueryJoin> joins;


    private List<QueryCondition> conditions;


    private List<QuerySort> sorts;


    private Integer limit;


    private Integer offset;


    private Map<String,Object> parameters;


}
