package com.bizquery.test;

import com.bizquery.demo.BizQueryDemoApplication;
import com.bizquery.executor.SQLStatement;

import com.bizquery.model.Filter;
import com.bizquery.model.Metric;
import com.bizquery.model.QueryRequest;
import com.bizquery.runtime.BizQueryRuntime;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;


@SpringBootTest(classes = BizQueryDemoApplication.class)
public class BizQueryAutoConfigurationTest {
    @Autowired
    private BizQueryRuntime runtime;

    @Test
    public void testMetadataRegistry(){
        QueryRequest request = QueryRequest.builder()
                .dataset("park")
                .dimensions(Arrays.asList("scopeName"))
                .metrics(Arrays.asList(new Metric("totalArea","SUM")))
                .filters(Arrays.asList(new Filter("scopeName","like","信息")))
                .build();


        SQLStatement result = runtime.execute(request);
        System.out.println(result);

    }

}
