package com.spring.apm.agent.metric;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ApiMetric {
    private String path;
    private String method;
    private long timestamp;
    private int statusCode;
    private long duration;
}
