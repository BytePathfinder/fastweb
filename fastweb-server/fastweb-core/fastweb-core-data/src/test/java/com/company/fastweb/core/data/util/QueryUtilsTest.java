package com.company.fastweb.core.data.util;

import com.company.fastweb.core.data.util.QueryUtils;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * QueryUtils 测试类
 *
 * @author FastWeb
 */
class QueryUtilsTest {

    @Test
    void testLambdaQuery() {
        var wrapper = QueryUtils.lambdaQuery();
        assertNotNull(wrapper);
    }

    @Test
    void testQuery() {
        var wrapper = QueryUtils.query();
        assertNotNull(wrapper);
    }

    // 更多测试可以在后续完善...
}