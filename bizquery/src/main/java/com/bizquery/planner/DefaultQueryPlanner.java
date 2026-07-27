package com.bizquery.planner;


import com.bizquery.metadata.DatasetMetadata;
import com.bizquery.metadata.registry.MetadataRegistry;
import com.bizquery.model.Filter;
import com.bizquery.model.Metric;
import com.bizquery.model.QueryRequest;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class DefaultQueryPlanner implements QueryPlanner {
    private final MetadataRegistry metadataRegistry;

    public DefaultQueryPlanner(MetadataRegistry metadataRegistry){
        this.metadataRegistry = metadataRegistry;
    }


    /**
     * 生成查询条件
     */
    private List<QueryCondition> buildConditions(DatasetMetadata metadata, List<Filter> filters){

        List<QueryCondition> conditions = new ArrayList<>();

        if(filters == null || filters.isEmpty()){
            return conditions;
        }

        for(Filter filter : filters){
            // 业务字段
            String field = filter.getField();


            // Metadata映射 name->userName
            String column = metadata.getColumn(field);

            if(column == null){
                throw new RuntimeException("Unknown field: " + field);
            }

            /*
             * 操作符转换
             *
             * eq -> =
             */
            String operator = convertOperator(filter.getOperator());

            QueryCondition condition =
                    QueryCondition.builder()
                            .field(field)
                            .column(column)
                            .operator(operator)
                            .build();


            conditions.add(condition);

        }
        return conditions;
    }


    private Map<String, Object> buildQueryParameters(List<Filter> filters) {
        Map<String, Object> parameters = new HashMap<>();

        if(filters == null || filters.isEmpty()){
            return parameters;
        }

        for (Filter filter : filters) {
            parameters.put(filter.getField(), filter.getValue());
        }
        return parameters;
    }

    private String convertOperator(String operator){
        if(operator == null){
            return "=";
        }

        switch(operator){
            case "eq":
                return "=";
            case "gt":
                return ">";
            case "gte":
                return ">=";
            case "lt":
                return "<";
            case "lte":
                return "<=";
            case "like":
                return "LIKE";
            default:
                throw new RuntimeException("Unsupported operator:" + operator);
        }
    }

    @Override
    public QueryPlan build(QueryRequest request){
        DatasetMetadata metadata =
                this.metadataRegistry.getDataset(
                        request.getDataset()
                );


        List<String> selectFields = new ArrayList<>();
        List<String> groupFields = new ArrayList<>();
        List<QueryCondition> queryConditions = new ArrayList<>();
        Map<String, Object> queryParameters = new HashMap<>();

        // 处理维度
        if(request.getDimensions()!=null){
            request.getDimensions()
                    .forEach(dimension -> {
                        String column = metadata.getColumn(dimension);
                        selectFields.add(column);
                        groupFields.add(column);
                    });
        }


        // 处理指标
        if(request.getMetrics()!=null){
            request.getMetrics()
                    .forEach(metric -> {
                        String column = metadata.getColumn(metric.getName());
                        selectFields.add(metric.getAggregation().toUpperCase()
                                        + "(" + column + ") AS " +
                                        metric.getName()
                        );
                    });
        }

        if (request.getFilters() != null) {
            queryConditions = buildConditions(metadata, request.getFilters());
            queryParameters = buildQueryParameters(request.getFilters());
        }

        return QueryPlan.builder()
                .table(metadata.getTable())
                .selectFields(selectFields)
                .groupFields(groupFields)
                .conditions(queryConditions)
                .parameters(queryParameters)
                .build();
    }

}
