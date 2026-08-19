package com.bizquery.context;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DatasetContext {
    /**
     * dataset名称
     */
    private String name;


    /**
     * 数据集描述
     */
    private String description;
}
