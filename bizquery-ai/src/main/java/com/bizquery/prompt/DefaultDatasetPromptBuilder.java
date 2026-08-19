package com.bizquery.prompt;

import com.bizquery.context.DatasetContext;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class DefaultDatasetPromptBuilder implements DatasetPromptBuilder {
    @Override
    public String build(List<DatasetContext> datasets, String question) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("你是BizQuery数据集选择助手。" +
                        "根据用户问题选择最合适的数据集。" +
                        "要求：" +
                        "1. 只能选择提供的数据集" +
                        "2. 不生成SQL" +
                        "3. 不解释原因" +
                        "4. 只返回JSON" +
                        "返回格式：" +
                        "{" +
                        "  \"dataset\":\"xxx\"" +
                        "}" +
                        "可选数据集：");


        for(DatasetContext dataset:datasets){
            prompt.append("\n数据集：").append(dataset.getName()).append("\n");
            prompt.append("描述：").append(dataset.getDescription()).append("\n");
        }

        prompt.append("\n用户问题：\n");
        prompt.append(question);

        return prompt.toString();

    }
}
