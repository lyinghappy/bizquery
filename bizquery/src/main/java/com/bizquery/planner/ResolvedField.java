package com.bizquery.planner;

import com.bizquery.metadata.DatasetMetadata;
import com.bizquery.metadata.FieldMetadata;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ResolvedField {

    /**
     * DSL中的业务字段名
     */
    private String name;

    /**
     * 字段所属数据集
     */
    private DatasetMetadata dataset;

    /**
     * 字段元数据
     */
    private FieldMetadata field;

    /**
     * SQL字段表达式
     * 例如：park.area
     */
    private String expression;
}