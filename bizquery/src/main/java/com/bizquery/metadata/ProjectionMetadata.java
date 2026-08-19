package com.bizquery.metadata;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProjectionMetadata {
    /**
     * 业务名称
     */
    private String name;

    /**
     * 别名（用于自然语言的解析）
     */
    private String label;

    /**
     * 返回的字段列表
     */
    private List<String> fields = new ArrayList<>();


    /**
     * 返回的分组字段列表
     */
    private List<String> orderBys = new ArrayList<>();

}
