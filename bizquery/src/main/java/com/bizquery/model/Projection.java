package com.bizquery.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Projection {
    /**
     * projection名称
     * 例如:
     * baseInfo
     */
    private String name;


    /**
     * 查询字段
     */
    private List<String> fields;


    /**
     * 默认排序
     */
    private List<String> orderBys;


    /**
     * 是否需要group
     */
    private boolean aggregate;

}
