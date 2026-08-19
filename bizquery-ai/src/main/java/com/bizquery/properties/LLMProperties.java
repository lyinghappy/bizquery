package com.bizquery.properties;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LLMProperties {
    /**
     * API地址
     *
     * 例如：
     * https://api.openai.com/v1
     *
     * http://localhost:11434/v1
     */
    private String endpoint;


    /**
     * API Key
     */
    private String apiKey;


    /**
     * 模型名称
     */
    private String model;


    /**
     * 温度
     */
    private Double temperature = 0.1;


    /**
     * 最大token
     */
    private Integer maxTokens = 2048;

    /**
     * 是否验证SSL证书
     *
     * 默认开启
     */
    private boolean verifySsl = true;
}
