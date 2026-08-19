package com.bizquery.autoconfigure;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * SQL查询所返回的数据形状
 */
@Data
public class ProjectionProperties {
    /**
     * 名称
     */
    private String name;

    /**
     * 别名（用于自然语言的解析）
     */
    private String description;

    /**
     * 返回的字段列表
     */
    private List<String> fields = new ArrayList<>();


    /**
     * 返回的分组字段列表
     */
    private List<String> orderBys = new ArrayList<>();

}
