package com.bizquery.parser;


import com.bizquery.model.QueryRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


public class JsonDSLParser implements DSLParser {
    private final ObjectMapper mapper;

    public JsonDSLParser() {
        this.mapper = new ObjectMapper();
    }

    @Override
    public QueryRequest parse(
            String dsl){

        try {

            return mapper.readValue(
                    dsl,
                    QueryRequest.class
            );


        } catch(Exception e){

            throw new RuntimeException(
                    "Invalid BizQuery DSL",
                    e
            );

        }
    }

}