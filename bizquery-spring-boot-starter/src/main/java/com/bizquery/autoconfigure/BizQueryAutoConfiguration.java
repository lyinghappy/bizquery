package com.bizquery.autoconfigure;


import com.bizquery.aiclient.LLMClient;
import com.bizquery.aiclient.OpenAICompatibleLLMClient;
import com.bizquery.builder.DefaultSQLBuilder;
import com.bizquery.builder.SQLBuilder;
import com.bizquery.context.DSLContextBuilder;
import com.bizquery.loader.JoinMetadataLoader;
import com.bizquery.loader.ProjectionMetadataLoader;
import com.bizquery.metadata.MetadataGenerator;
import com.bizquery.metadata.DatasetMetadata;
import com.bizquery.metadata.ProjectionMetadata;
import com.bizquery.metadata.registry.MetadataRegistry;
import com.bizquery.naming.FieldNamingStrategy;
import com.bizquery.naming.SnakeCaseFieldNamingStrategy;
import com.bizquery.parser.DSLParser;
import com.bizquery.parser.JsonDSLParser;
import com.bizquery.planner.DefaultQueryPlanner;
import com.bizquery.planner.QueryPlanner;
import com.bizquery.prompt.DSLPromptBuilder;
import com.bizquery.prompt.DatasetPromptBuilder;
import com.bizquery.prompt.DefaultDSLPromptBuilder;
import com.bizquery.prompt.DefaultDatasetPromptBuilder;
import com.bizquery.properties.LLMProperties;
import com.bizquery.router.DSLGenerator;
import com.bizquery.router.DatasetRouter;
import com.bizquery.router.DefaultDSLGenerator;
import com.bizquery.router.DefaultDatasetRouter;
import com.bizquery.runtime.BizQueryRuntime;
import com.bizquery.runtime.DefaultBizQueryRuntime;
import com.bizquery.schema.DatabaseObjectSchema;
import com.bizquery.schema.JdbcSchemaDiscoverer;
import com.bizquery.schema.SchemaDiscoverer;

import com.bizquery.service.BizQueryAIService;
import com.bizquery.service.DefaultBizQueryAIService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.postgresql.core.QueryExecutor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.CollectionUtils;


import javax.sql.DataSource;

import java.util.List;
import java.util.stream.Collectors;



@Configuration
@EnableConfigurationProperties(BizQueryProperties.class)
public class BizQueryAutoConfiguration {
    /**
     * 字段命名策略
     * total_area -> totalArea
     */
    @Bean
    @ConditionalOnMissingBean
    public FieldNamingStrategy fieldNamingStrategy(){
        return new SnakeCaseFieldNamingStrategy();
    }


    /**
     * 数据库Schema发现
     */
    @Bean
    @ConditionalOnMissingBean
    public SchemaDiscoverer schemaDiscoverer(DataSource dataSource){
        return new JdbcSchemaDiscoverer(dataSource);
    }


    /**
     * Metadata生成器
     */
    @Bean
    @ConditionalOnMissingBean
    public MetadataGenerator metadataGenerator(FieldNamingStrategy strategy){
        return new MetadataGenerator(strategy);
    }


    @Bean
    @ConditionalOnMissingBean
    public ProjectionMetadataLoader projectionMetadataLoader() {
        return new ProjectionMetadataLoader();
    }

    @Bean
    @ConditionalOnMissingBean
    public JoinMetadataLoader joinMetadataLoader() {
        return new JoinMetadataLoader();
    }

    @Bean
    @ConditionalOnMissingBean
    public MetadataRegistry metadataRegistry(SchemaDiscoverer discoverer,
                                             MetadataGenerator generator,
                                             ProjectionMetadataLoader loader,
                                             JoinMetadataLoader joinMetadataLoader,
                                             BizQueryProperties properties) {
        List<DatasetMetadata> datasets =
                properties.getDatasets()
                        .stream()
                        .map(dataset -> {

                            // 1. 从数据库发现 Schema
                            DatabaseObjectSchema schema = discoverer.discover(dataset.getName());

                            // 2. Runtime负责生成基础 Metadata
                            DatasetMetadata metadata = generator.generate(schema);

                            // 3. Starter负责把配置转换成 Runtime Metadata
                            loader.load(metadata,dataset);

                            // 4. 加载Join Metadata
                            joinMetadataLoader.load(metadata,dataset);

                            return metadata;

                        })
                        .collect(Collectors.toList());

        return new MetadataRegistry(datasets);
    }

    @Bean
    @ConditionalOnMissingBean
    public DSLParser dslParser(){
        return new JsonDSLParser();
    }


    @Bean
    @ConditionalOnMissingBean
    public QueryPlanner queryPlanner(MetadataRegistry registry){
        return new DefaultQueryPlanner(registry);
    }

    @Bean
    @ConditionalOnMissingBean
    public LLMClient llmClient(BizQueryProperties properties){
        return new OpenAICompatibleLLMClient(properties.getAi());
    }

    @Bean
    @ConditionalOnMissingBean
    public DatasetPromptBuilder datasetPromptBuilder(){
        return new DefaultDatasetPromptBuilder();
    }

    @Bean
    @ConditionalOnMissingBean
    public DSLPromptBuilder dslPromptBuilder(){
        return new DefaultDSLPromptBuilder();
    }

    @Bean
    @ConditionalOnMissingBean
    public DatasetRouter datasetRouter(DatasetPromptBuilder promptBuilder,
                                      LLMClient llmClient){
        return new DefaultDatasetRouter(promptBuilder, llmClient);
    }

    @Bean
    @ConditionalOnMissingBean
    public DSLGenerator dslGenerator(DSLPromptBuilder promptBuilder,
                                      LLMClient llmClient){
        return new DefaultDSLGenerator(promptBuilder, llmClient);
    }

    @Bean
    @ConditionalOnMissingBean
    public SQLBuilder sqlBuilder(){
        return new DefaultSQLBuilder();
    }

    @Bean
    @ConditionalOnMissingBean
    public BizQueryRuntime bizQueryRuntime(
            DSLParser parser,
            QueryPlanner planner,
            SQLBuilder sqlBuilder){
        return new DefaultBizQueryRuntime(
                parser,
                planner,
                sqlBuilder
        );
    }

    @Bean
    @ConditionalOnMissingBean
    public BizQueryAIService bizQueryAIService(MetadataRegistry metadataRegistry,
                                               DatasetRouter datasetRouter,
                                               DSLGenerator dslGenerator) {
        return new DefaultBizQueryAIService(datasetRouter, dslGenerator, metadataRegistry);
    }
}