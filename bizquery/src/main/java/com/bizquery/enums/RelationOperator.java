package com.bizquery.enums;

public enum RelationOperator {
    /**
     * 等于
     */
    EQ("=",false),

    /**
     * 不等于
     */
    NE("<>",false),

    /**
     * 大于
     */
    GT(">",false),

    /**
     * 大于等于
     */
    GE(">=",false),

    /**
     * 小于
     */
    LT("<",false),

    /**
     * 小于等于
     */
    LE("<=",false),

    /**
     * 空间相交
     */
    INTERSECTS("ST_Intersects",true),

    /**
     * 包含
     * source contains target
     */
    CONTAINS("ST_Contains",true),

    /**
     * 被包含
     * source within target
     */
    WITHIN("ST_Within",true),

    /**
     * 空间不相交
     */
    DISJOINT("ST_Disjoint",true),

    /**
     * 空间距离小于指定距离
     */
    DWITHIN("ST_DWithin",true);

    private final String value;
    private final boolean isSpatial;

    public String getValue() {
        return value;
    }

    public boolean isSpatial() {
        return isSpatial;
    }

    RelationOperator(String value,boolean isSpatial) {
        this.value = value;
        this.isSpatial = isSpatial;
    }
}
