package com.bizquery.model;

import com.bizquery.enums.SortDirection;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Sort {
    private String field;
    @Builder.Default
    private SortDirection order = SortDirection.ASC;
}
