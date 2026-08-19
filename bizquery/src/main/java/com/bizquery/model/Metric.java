package com.bizquery.model;

import com.bizquery.enums.Aggregation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Metric {

    private String name;

    private Aggregation aggregation;
}
