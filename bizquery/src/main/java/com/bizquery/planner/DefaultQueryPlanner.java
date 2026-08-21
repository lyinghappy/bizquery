package com.bizquery.planner;


import com.bizquery.metadata.DatasetMetadata;
import com.bizquery.metadata.ProjectionMetadata;
import com.bizquery.metadata.RelationCondition;
import com.bizquery.metadata.RelationMetadata;
import com.bizquery.metadata.registry.MetadataRegistry;
import com.bizquery.model.*;


import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;


public class DefaultQueryPlanner implements QueryPlanner {
    private final MetadataRegistry metadataRegistry;

    private String fieldFormat = "\"{0}\".\"{1}\" AS \"{2}\"";
    private String fieldFormatNoAS = "\"{0}\".\"{1}\"";
    private String tableFormat = "\"{0}\" \"{1}\"";

    private String spatialOperatorFormat = "{0}({1},{2})";
    private String nonSpatialOperatorFormat = "{0} {1} {2}";

    public DefaultQueryPlanner(MetadataRegistry metadataRegistry){
        this.metadataRegistry = metadataRegistry;
    }


    private ResolvedField resolveField(DatasetMetadata rootDataset, String fieldName) {
        // 1. 当前 Dataset
        if (rootDataset.getFields().containsKey(fieldName)) {
            String column = rootDataset.getColumn(fieldName);
            return ResolvedField.builder()
                    .name(fieldName)
                    .dataset(rootDataset)
                    .field(rootDataset.getFields().get(fieldName))
                    .expression(MessageFormat.format(fieldFormatNoAS, rootDataset.getName(), column))
                    .build();
        }

        // 2. Relation Dataset
        for (RelationMetadata relation : rootDataset.getRelations().values()) {
            DatasetMetadata target = metadataRegistry.getDataset(relation.getTargetDataset());

            if (target == null) {
                continue;
            }

            if (target.getFields().containsKey(fieldName)) {
                String column = target.getColumn(fieldName);

                return ResolvedField.builder()
                        .name(fieldName)
                        .dataset(target)
                        .field(target.getFields().get(fieldName))
                        .expression(MessageFormat.format(fieldFormatNoAS, target.getName(), column))
                        .build();
            }
        }

        throw new IllegalArgumentException("Unknown field: " + fieldName);
    }

    /**
     * 生成查询条件
     */
    private List<QueryCondition> buildConditions(QueryContext context, List<Filter> filters) {
        List<QueryCondition> conditions = new ArrayList<>();

        if (filters == null || filters.isEmpty()) {
            return conditions;
        }

        for (Filter filter : filters) {
            ResolvedField field = resolveField(context.getRootDataset(), filter.getField());
            context.addField(field);

            QueryCondition condition = QueryCondition.builder()
                            .name(filter.getField())
                            .column(field.getExpression())
                            .operator(filter.getOperator().getValue())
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


    private List<String> resolveProjection(DatasetMetadata dataset,  QueryContext context, String projectionName) {
        ProjectionMetadata projection = context.getRootDataset().getProjection(projectionName);
        if (projection == null) {
            throw new IllegalArgumentException("Projection not found: " + projectionName);
        }

        List<String> columns = new ArrayList<>();
        for (String fieldName : projection.getFields()) {
            ResolvedField field = resolveField(context.getRootDataset(), fieldName);
            context.addField(field);

            String column = MessageFormat.format(fieldFormat, field.getDataset().getName(), field.getField().getColumn(), field.getName()) ;
            if (column == null) {
                throw new IllegalArgumentException("Field not found: " + fieldName + " in projection: " + projectionName);
            }
            columns.add(column);
        }
        return columns;
    }

    private void resolveDimensions(QueryContext context, QueryRequest request, List<String> selectFields, List<String> groupFields) {
        if (request.getDimensions() == null) {
            return;
        }

        for (String dimension : request.getDimensions()) {
            ResolvedField field = resolveField(context.getRootDataset(), dimension);
            context.addField(field);

            selectFields.add(MessageFormat.format(fieldFormat, field.getDataset().getName(), field.getField().getColumn(), field.getName()));
            groupFields.add(field.getExpression());
        }
    }

    private void resolveMetrics(QueryContext context, QueryRequest request, List<String> selectFields) {
        if (request.getMetrics() == null) {
            return;
        }

        for (Metric metric : request.getMetrics()) {

            ResolvedField field = resolveField(context.getRootDataset(), metric.getName());
            context.addField(field);

            selectFields.add(metric.getAggregation() + "(" + field.getExpression() + ") AS " + metric.getName());
        }
    }

    private void resolveJoins(QueryContext context) {
        for (String datasetName : context.getRequiredDatasets()) {
            List<QueryJoin> joins = resolveJoin(context.getRootDataset(), datasetName);
            joins.forEach(join -> context.addJoin(join));
        }
    }


    private DatasetMetadata findDatasetContainingField(DatasetMetadata rootDataset, String fieldName) {

        // 当前 Dataset
        if (rootDataset.getFields().containsKey(fieldName)) {
            return rootDataset;
        }

        // 当前 Dataset 的 Relation
        for (RelationMetadata relation : rootDataset.getRelations().values()) {
            DatasetMetadata target = metadataRegistry.getDataset(relation.getTargetDataset());

            if (target.getFields().containsKey(fieldName)) {
                return target;
            }
        }

        return null;
    }

    private List<QueryJoin> resolveJoin(DatasetMetadata rootDataset, String targetDatasetName) {
        List<QueryJoin> joins = new ArrayList<>();

        for (RelationMetadata relation : rootDataset.getRelations().values()) {
            if (!relation.getTargetDataset().equals(targetDatasetName)) {
                continue;
            }
            DatasetMetadata targetDataset = metadataRegistry.getDataset(targetDatasetName);
            QueryJoin join = buildJoin(rootDataset,targetDataset,relation);
            joins.add(join);
        }

        return joins;
    }

    private QueryJoin buildJoin(DatasetMetadata source,DatasetMetadata target,RelationMetadata relation){
        String conditionSQL;

        if(relation.getExpression() != null && !relation.getExpression().isEmpty()) {
            conditionSQL = relation.getExpression()
                            .replace("{source}", source.getName())
                            .replace("{target}", target.getName());
        }else{
            conditionSQL = relation.getConditions()
                            .stream()
                            .map(condition ->
                                    buildRelationCondition(source, target, condition)
                            )
                            .collect(Collectors.joining(" AND "));
        }

        return QueryJoin.builder()
                .targetObject(target.getTable())
                .joinType(relation.getJoinType())
                .condition(conditionSQL)
                .build();
    }

    private String buildRelationCondition(DatasetMetadata source, DatasetMetadata target, RelationCondition condition){
        String sourceColumn = MessageFormat.format(fieldFormatNoAS,source.getName(),source.getColumn(condition.getSourceField()));
        String targetColumn = MessageFormat.format(fieldFormatNoAS,target.getName(),target.getColumn(condition.getTargetField()));

        if(condition.getOperator().isSpatial()){
            return MessageFormat.format(spatialOperatorFormat,condition.getOperator().getValue(),sourceColumn,targetColumn);
        }else {
            return MessageFormat.format(nonSpatialOperatorFormat,sourceColumn,condition.getOperator().getValue(),targetColumn);
        }
    }

    private List<QuerySort> buildSorts(QueryContext context, QueryRequest request) {
        List<QuerySort> sorts = new ArrayList<>();

        if (request.getSorts() == null) {
            return sorts;
        }

        for (Sort sort : request.getSorts()) {
            String fieldName = sort.getField();
            ResolvedField field = context.getField(fieldName);

            // 如果还没有解析过
            if (field == null) {
                field = resolveField(context.getRootDataset(), fieldName);
                context.addField(field);
            }

            sorts.add(QuerySort.builder()
                            .expression(field.getExpression())
                            .order(sort.getOrder())
                            .build()
            );
        }

        return sorts;
    }

    @Override
    public QueryPlan build(QueryRequest request){
        DatasetMetadata metadata = metadataRegistry.getDataset(request.getDataset());

        if (metadata == null) {
            throw new IllegalArgumentException("Dataset not found: " + request.getDataset());
        }

        // --------------------------------
        // 1. 创建查询上下文
        // --------------------------------

        QueryContext context = new QueryContext(metadata);

        List<String> selectFields = new ArrayList<>();

        List<String> groupFields = new ArrayList<>();

        // --------------------------------
        // 2. Projection
        // --------------------------------

        if (request.getProjections() != null) {
            for (String projection : request.getProjections()) {
                selectFields.addAll(resolveProjection(metadata, context, projection));
            }
        }

        // --------------------------------
        // 3. Dimension
        // --------------------------------

        resolveDimensions(context, request, selectFields, groupFields);

        // --------------------------------
        // 4. Metric
        // --------------------------------

        resolveMetrics(context, request, selectFields);

        // --------------------------------
        // 5. Filter
        // --------------------------------

        List<QueryCondition> conditions = buildConditions(context, request.getFilters());

        Map<String, Object> parameters = buildQueryParameters(request.getFilters());

        // --------------------------------
        // 6. JOIN
        // --------------------------------

        resolveJoins(context);

        // --------------------------------
        // 7. Sort
        // --------------------------------

        List<QuerySort> sorts = buildSorts(
                        context,
                        request
                );

        // --------------------------------
        // 8. QueryPlan
        // --------------------------------

        return QueryPlan.builder()
                .table(MessageFormat.format(tableFormat, metadata.getTable(), metadata.getName()))
                .selectFields(selectFields)
                .groupFields(groupFields)
                .joins(context.getJoins())
                .conditions(conditions)
                .sorts(sorts)
                .limit(request.getLimit())
                .offset(request.getOffset())
                .parameters(parameters)
                .build();
    }

}
