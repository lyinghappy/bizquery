package com.bizquery.executor;


import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;


/**
 * SQL执行语句
 * SQLStatement represents
 * a parameterized SQL statement.
 * Example:
 * SQL:
 * SELECT
 *   town_name,
 *   SUM(total_area)
 * FROM agriculture_park
 * WHERE town_name = ?
 * Parameters:
 * [
 *   "兴庆区"
 * ]
 *
 */
@Data
@Builder
public class SQLStatement {


    /**
     * 参数化SQL
     * Example:
     * SELECT *
     * FROM park
     * WHERE town_name = #{filters.filterKey}
     */
    private String sql;



    /**
     * SQL参数
     *
     */
    private Map<String,Object> parameters;


}
