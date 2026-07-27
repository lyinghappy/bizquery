package com.bizquery.autoconfigure;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;


import java.util.ArrayList;
import java.util.List;


@Data
@ConfigurationProperties(prefix = "bizquery")
public class BizQueryProperties {

    /**
     * 开放的数据集
     *
     * 对应数据库表
     */
    private List<String> datasets = new ArrayList<>();

}