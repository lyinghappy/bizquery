package com.bizquery.builder;


import com.bizquery.executor.SQLStatement;
import com.bizquery.planner.QueryCondition;
import com.bizquery.planner.QueryPlan;
import com.sun.javafx.binding.StringFormatter;


import java.security.Key;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 默认SQL构建器
 */
public class DefaultSQLBuilder implements SQLBuilder {


    @Override
    public SQLStatement build(QueryPlan plan) {

        StringBuilder sql = new StringBuilder();

        /*
         * SELECT
         */
        sql.append("SELECT ");


        List<String> selectFields = plan.getSelectFields();

        sql.append(
                String.join(
                        ", ",
                        selectFields
                )
        );


        /*
         * FROM
         */
        sql.append(
                " FROM "
        );


        sql.append(
                plan.getTable()
        );


        /*
         * WHERE
         */
        if(plan.getConditions()!=null && !plan.getConditions().isEmpty()){
            List<String> queryConditionSQLs = new ArrayList<>();
            for (QueryCondition condition : plan.getConditions()) {
                queryConditionSQLs.add(buildQueryConditionSQL(condition));
            }

            sql.append(" WHERE ");
            sql.append(String.join(" AND ",queryConditionSQLs));
        }


        /*
         * GROUP BY
         */
        if(plan.getGroupFields()!=null && !plan.getGroupFields().isEmpty()){
            sql.append(" GROUP BY ");

            sql.append(String.join(", ", plan.getGroupFields()));
        }

        sql.append(";");

        /*
         * 参数复制
         *
         * 不在这里修改参数
         */

        return SQLStatement.builder()
                .sql(sql.toString())
                .parameters(plan.getParameters())
                .build();
    }


    private String buildQueryConditionSQL(QueryCondition condition) {
        return condition.getColumn() + " " + condition.getOperator() + " " +  "#{filters." + condition.getField() + "}";
    }
}