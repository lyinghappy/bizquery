package com.bizquery.router;

import com.bizquery.aiclient.LLMClient;
import com.bizquery.context.DSLContextBuilder;
import com.bizquery.context.DatasetContextBuilder;
import com.bizquery.context.DatasetDSLContext;
import com.bizquery.metadata.DatasetMetadata;
import com.bizquery.metadata.registry.MetadataRegistry;
import com.bizquery.model.DatasetResponse;
import com.bizquery.model.QueryRequest;
import com.bizquery.prompt.DSLPromptBuilder;
import com.bizquery.prompt.DatasetPromptBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;

public class DefaultDSLGenerator implements DSLGenerator {
    private final DSLPromptBuilder promptBuilder;

    private final LLMClient llmClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public DefaultDSLGenerator(DSLPromptBuilder promptBuilder, LLMClient llmClient){
        this.promptBuilder = promptBuilder;
        this.llmClient = llmClient;
    }

    @Override
    public QueryRequest generateDSL(MetadataRegistry metadataRegistry, String datasetName,String question) {
        DatasetDSLContext datasetDSLContext = DSLContextBuilder.builder().build().build(metadataRegistry,datasetName);
        String prompt = promptBuilder.build(datasetDSLContext, question);
        String result = llmClient.chat(prompt);
        return parseDSL(result);
    }

    private QueryRequest parseDSL(String json){
        // Jackson解析JSON字符串为DatasetResponse对象
        try {
            QueryRequest dslResponse = objectMapper.readValue(json, QueryRequest.class);
            return dslResponse;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
