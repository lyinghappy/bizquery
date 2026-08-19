package com.bizquery.builder;


import com.bizquery.executor.SQLStatement;
import com.bizquery.model.QueryJoin;
import com.bizquery.planner.QueryCondition;
import com.bizquery.planner.QueryPlan;
import com.bizquery.planner.QuerySort;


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
        sql.append(String.join(", ", selectFields));


        /*
         * FROM
         */
        sql.append(" FROM ");
        sql.append(plan.getTable());


        /*
         * JOIN
         */
        if (plan.getJoins() != null && !plan.getJoins().isEmpty()) {
            for (QueryJoin join : plan.getJoins()) {
                sql.append(" ").append(join.getJoinType())
                        .append(" JOIN ")
                        .append(join.getTargetObject());

                sql.append(" ON ")
                        .append(join.getSourceField())
                        .append(" = ")
                        .append(join.getTargetField());
            }
        }

        /*
         * WHERE
         */
        if (plan.getConditions() != null && !plan.getConditions().isEmpty()) {
            List<String> queryConditionSQLs = new ArrayList<>();

            for (QueryCondition condition : plan.getConditions()) {
                queryConditionSQLs.add(buildQueryConditionSQL(condition));
            }

            sql.append(" WHERE ")
                    .append(String.join(" AND ", queryConditionSQLs));
        }



        /*
         * GROUP BY
         */
        if(plan.getGroupFields()!=null && !plan.getGroupFields().isEmpty()){
            sql.append(" GROUP BY ");

            sql.append(String.join(", ", plan.getGroupFields()));
        }


        /*
         * ORDER BY
         */
        if (plan.getSorts() != null
                && !plan.getSorts().isEmpty()) {

            sql.append(" ORDER BY ");
            List<String> sortSQLs = new ArrayList<>();
            for (QuerySort sort : plan.getSorts()) {
                String sortSQL = sort.getExpression() + " " + sort.getOrder().name();
                sortSQLs.add(sortSQL);
            }
            sql.append(String.join(", ", sortSQLs));
        }


        /*
         * LIMIT
         */
        if (plan.getLimit() != null) {
            sql.append(" LIMIT ");
            sql.append(plan.getLimit());
        }


        /*
         * OFFSET
         */
        if (plan.getOffset() != null) {
            sql.append(" OFFSET ");
            sql.append(plan.getOffset());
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
        return condition.getColumn() + " " + condition.getOperator() + " " +  "#{filters." + condition.getName() + "}";
    }
}