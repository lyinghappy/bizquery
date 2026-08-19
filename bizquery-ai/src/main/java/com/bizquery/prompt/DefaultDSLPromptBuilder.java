package com.bizquery.prompt;

import com.bizquery.context.DatasetDSLContext;
import com.bizquery.context.FieldContext;
import com.bizquery.context.ProjectionContext;
import com.bizquery.enums.Aggregation;
import com.bizquery.enums.FilterOperator;
import com.bizquery.enums.SortDirection;

import java.util.List;

public class DefaultDSLPromptBuilder implements DSLPromptBuilder {

    @Override
    public String build(DatasetDSLContext context, String question){
        StringBuilder sb = new StringBuilder();

        appendRole(sb);

        appendDSLStructure(sb);

        appendDSLRules(sb, context);

        appendDatasetSchema(sb, context);

//        appendRelatedDatasets(sb, context.getRelatedDatasets());

        appendQuestion(sb, question);

        return sb.toString();
    }

    /**
     * 角色
     */
    private void appendRole(StringBuilder sb) {
        sb.append("你是 BizQuery DSL 生成助手。\n" +
                "你的任务是将用户的自然语言查询转换为 BizQuery DSL。\n" +
                "你不是 SQL 生成助手。\n" +
                "不要生成 SQL。\n" +
                "不要解释生成过程。\n");
        sb.append("\n");
    }

    /**
     * DSL结构
     */
    private void appendDSLStructure(StringBuilder sb) {
        sb.append("## BizQuery DSL\n" +
                "DSL结构：\n" +
                "{\n" +
                " \"dataset\": \"\",\n" +
                " \"projections\": [],\n" +
                " \"dimensions\": [],\n" +
                " \"metrics\": [],\n" +
                " \"filters\": [],\n" +
                " \"sorts\": [],\n" +
                " \"limit\": 10,\n" +
                " \"offset\": 0\n" +
                "}");
        sb.append("\n");
    }

    /**
     * DSL语义规则
     */
    private void appendDSLRules(StringBuilder sb, DatasetDSLContext context) {
        sb.append("## DSL字段说明\n" +
                "dataset:" + context.getName() + "\n" +
                        "projection：\n" +
                        "表示查询结果的数据结构。\n" +
                        "必须从当前数据集提供的 Projection 中选择。\n" +
                        "1. Projection 用于查询明细数据时选择结果字段。\n" +
                        "2. 如果用户只进行统计、聚合、分组或数量计算，不需要选择 Projection。\n" +
                        "3. 只有需要返回 Projection 中定义的明细字段时，才选择 Projection。\n" +
                        "4. 不要为了满足 DSL 结构而强制选择 Projection。" +
                        "dimensions：\n" +
                        "表示查询维度。\n" +
                        "用于按照某个业务字段进行分组或组织查询结果。业务字段必须在当前数据集或关联数据集中的可用字段中选择。" +
                        "只有当用户明确要求：\n" +
                        "- 按某字段统计\n" +
                        "- 各某字段分别统计\n" +
                        "- 某字段分组统计\n" +
                        "时，才使用 dimensions。\n" +
                        "如果用户只是询问某个对象的总数量、数量、总数、多少个，则不要生成 dimensions。\n" +
                        "metrics：\n" +
                        "表示统计指标。\n" +
                        "每个 metric 包含 name 和 aggregation。\n" +
                        "name 必须使用当前数据集和关联数据集中的可用字段名称。\n" +
                        "aggregation 表示统计方式，只能从允许的 aggregation 中选择。\n" +
                        "filters：\n" +
                        "表示查询条件。\n" +
                        "每个 filter 包含 field、operator 和 value。\n" +
                        "field 必须使用当前数据集和关联数据集中的可用字段名称。\n" +
                        "sorts：\n" +
                        "表示结果排序。\n" +
                        "每个 sort 包含 field 和 direction。\n" +
                        "limit：\n" +
                        "表示最多返回多少条结果。\n");

        appendAggregationRules(sb);
        appendOperatorRules(sb);
        appendSortRules(sb);
    }


    private void appendAggregationRules(StringBuilder sb) {
        sb.append("允许的 aggregation：\n");
        for (Aggregation aggregation : Aggregation.values()) {
            sb.append("- ")
                    .append(aggregation)
                    .append("\n");
        }

        sb.append("\n");
    }


    private void appendOperatorRules(StringBuilder sb) {
        sb.append("允许的 filter operator：\n");
        for (FilterOperator operator : FilterOperator.values()) {
            sb.append("- ")
                    .append(operator.name())
                    .append("\n");
        }

        sb.append("\n");
    }


    private void appendSortRules(StringBuilder sb) {
        sb.append("允许的 sort direction：\n");
        for (SortDirection direction : SortDirection.values()) {
            sb.append("- ")
                    .append(direction)
                    .append("\n");
        }
        sb.append("\n");
    }


    /**
     * Dataset Schema
     */
    private void appendDatasetSchema(StringBuilder sb, DatasetDSLContext context) {
        sb.append("## 当前数据集\n\n");
        sb.append("名称：")
                .append(context.getName())
                .append("\n");

        if (context.getDescription() != null) {
            sb.append("描述：")
                    .append(context.getDescription())
                    .append("\n");
        }

        sb.append("\n### 可用字段\n");

        for (FieldContext field : context.getFields()) {
            sb.append("- ").append(field.getName());
            if (field.getDescription() != null) {
                sb.append("：").append(field.getDescription());
            }

            if (field.getDataType() != null) {
                sb.append("（")
                        .append(field.getDataType())
                        .append("）");
            }
            sb.append("\n");
        }

        // 可用字段中增加关联数据集的字段
        List<DatasetDSLContext> relatedDatasets = context.getRelatedDatasets();
        if (relatedDatasets != null && !relatedDatasets.isEmpty()) {
            for (DatasetDSLContext dataset : relatedDatasets) {
                dataset.getFields().forEach(field -> {
                    sb.append("- ")
                            .append(field.getName())
                            .append("：")
                            .append(field.getDescription());

                    if (field.getDataType() != null) {
                        sb.append("（")
                                .append(field.getDataType())
                                .append("）");
                    }

                    sb.append("\n");
                });
            }
        }


        sb.append("\n### 可用 Projection\n");
        for (ProjectionContext projection : context.getProjections()) {
            sb.append("- ")
                    .append(projection.getName());
            if (projection.getDescription() != null) {
                sb.append("：")
                        .append(projection.getDescription());
            }
            sb.append("\n");
            if (projection.getFields() != null
                    && !projection.getFields().isEmpty()) {
                sb.append("  包含字段：")
                        .append(String.join(", ", projection.getFields()))
                        .append("\n");
            }
        }
        sb.append("\n");
    }

    private void appendRelatedDatasets(StringBuilder sb, List<DatasetDSLContext> relatedDatasets) {

        if (relatedDatasets == null || relatedDatasets.isEmpty()) {
            return;
        }

        sb.append("\n## 关联数据集\n");

        for (DatasetDSLContext dataset : relatedDatasets) {

            sb.append("\n### ")
                    .append(dataset.getName())
                    .append("\n");

            sb.append("描述：")
                    .append(dataset.getDescription())
                    .append("\n");

            sb.append("可用字段：\n");

            dataset.getFields().forEach(field -> {

                        sb.append("- ")
                                .append(field.getName())
                                .append("：")
                                .append(field.getDescription());

                        if (field.getDataType() != null) {
                            sb.append("（")
                                    .append(field.getDataType())
                                    .append("）");
                        }

                        sb.append("\n");
                    });
        }
    }

    /**
     * 用户问题
     */
    private void appendQuestion(StringBuilder sb, String question) {
        sb.append("## 用户问题\n\n");
        sb.append(question);
        sb.append("\n\n请生成 BizQuery DSL。");
    }
}
