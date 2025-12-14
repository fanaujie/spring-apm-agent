package com.spring.apm.agent.metric;


import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DbMetricMapper {
    void Insert(List<ApiMetric> metric);
}
