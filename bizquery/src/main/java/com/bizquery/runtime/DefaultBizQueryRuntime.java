package com.bizquery.runtime;


import com.bizquery.builder.SQLBuilder;
import com.bizquery.executor.SQLStatement;
import com.bizquery.metadata.DatasetMetadata;
import com.bizquery.metadata.registry.MetadataRegistry;
import com.bizquery.model.QueryRequest;
import com.bizquery.parser.DSLParser;
import com.bizquery.planner.QueryPlan;
import com.bizquery.planner.QueryPlanner;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.postgresql.core.QueryExecutor;


@Data
public class DefaultBizQueryRuntime implements BizQueryRuntime {

    private final DSLParser parser;

    private final QueryPlanner planner;

    private final SQLBuilder sqlBuilder;

    public DefaultBizQueryRuntime(
            DSLParser parser,
            QueryPlanner planner,
            SQLBuilder sqlBuilder){

        this.parser = parser;
        this.planner = planner;
        this.sqlBuilder = sqlBuilder;

    }


    @Override
    public SQLStatement execute(QueryRequest request){

//        /*
//         * 1. DSL解析
//         */
//        QueryRequest request = parser.parse(dsl);


        /*
         * 1. DSL -> QueryPlan
         */
        QueryPlan plan = planner.build(request);


        /*
         * 2. QueryPlan -> SQL
         */
        SQLStatement statement = sqlBuilder.build(plan);


        return statement;
    }

}
