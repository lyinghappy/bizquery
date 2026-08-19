package com.bizquery.router;

import com.bizquery.aiclient.LLMClient;
import com.bizquery.context.DatasetContext;
import com.bizquery.context.DatasetContextBuilder;
import com.bizquery.metadata.DatasetMetadata;
import com.bizquery.model.DatasetResponse;
import com.bizquery.prompt.DatasetPromptBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

public class DefaultDatasetRouter implements DatasetRouter {
    private final DatasetPromptBuilder promptBuilder;

    private final LLMClient llmClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public DefaultDatasetRouter(DatasetPromptBuilder promptBuilder, LLMClient llmClient){
        this.promptBuilder = promptBuilder;
        this.llmClient = llmClient;
    }

    @Override
    public String route(List<DatasetMetadata> datasets, String question){
        List<DatasetContext> datasetContexts = DatasetContextBuilder.builder().
                build().build(datasets);

        String prompt = promptBuilder.build(datasetContexts, question);
        String result = llmClient.chat(prompt);
        return parseDataset(result);
    }

    private String parseDataset(String json){
        // Jackson解析JSON字符串为DatasetResponse对象
        try {
            DatasetResponse datasetResponse = objectMapper.readValue(json, DatasetResponse.class);
            return datasetResponse.getDataset();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
