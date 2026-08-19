package com.bizquery.planner;


import lombok.Builder;
import lombok.Data;


/**
 * 查询条件
 */
@Data
@Builder
public class QueryCondition {
    /**
     * 业务名称
     */
   private String name;


    /**
     * 数据库字段
     * Example:
     * town_name
     */
    private String column;



    /**
     * 操作符
     * Example:
     * =
     */
    private String operator;

}
