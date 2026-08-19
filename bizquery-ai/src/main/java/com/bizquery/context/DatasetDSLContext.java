package com.bizquery.context;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class DatasetDSLContext {


    /**
     * 数据集名称
     */
    private String name;


    /**
     * 数据集描述
     */
    private String description;


    /**
     * 可用字段
     */
    private List<FieldContext> fields;


    /**
     * 预定义投影
     */
    private List<ProjectionContext> projections;


    /**
     * 关联数据集上下文
     */
    private List<DatasetDSLContext> relatedDatasets;

}
