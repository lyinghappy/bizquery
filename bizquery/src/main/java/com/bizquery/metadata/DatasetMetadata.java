package com.bizquery.metadata;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
@AllArgsConstructor
@Builder
public class DatasetMetadata {

    /**
     * dataset名称
     * park
     */
    private String name;

    /**
     * 数据表
     */
    private String table;

    /**
     * dataset描述信息
     */
    private String description;

    /**
     * 字段定义
     * key = field
     */
    @Builder.Default
    private Map<String,FieldMetadata> fields = new LinkedHashMap<>();

    @Builder.Default
    private Map<String,ProjectionMetadata> projections = new LinkedHashMap<>();

    @Builder.Default
    private Map<String,RelationMetadata> relations = new LinkedHashMap<>();

    public String getColumn(String businessName){
        FieldMetadata field = fields.get(businessName);
        if(field==null){
            throw new RuntimeException("Field not found:" + businessName);
        }
        return field.getColumn();
    }

    public ProjectionMetadata getProjection(String name){
        return projections.get(name);
    }

    public RelationMetadata getRelation(String name){
        return relations.get(name);
    }
}
