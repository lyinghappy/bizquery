package com.bizquery.autoconfigure;

import com.bizquery.properties.LLMProperties;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;


import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


@Data
@ConfigurationProperties(prefix = "bizquery")
public class BizQueryProperties {

    /**
     * 开放的数据集
     *
     * 对应数据库表
     */
    private List<DatasetProperties> datasets = new ArrayList<>();

    private LLMProperties ai = new LLMProperties();

    public List<String> getDatasetNames() {
        return datasets.stream()
                .map(DatasetProperties::getName)
                .collect(Collectors.toList());
    }

}