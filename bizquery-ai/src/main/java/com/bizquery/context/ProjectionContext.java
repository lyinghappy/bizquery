package com.bizquery.context;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ProjectionContext {
    /**
     * projection名称
     *
     * baseInformation
     */
    private String name;


    /**
     * 描述
     */
    private String description;


    /**
     * 包含字段
     */
    private List<String> fields;

}
