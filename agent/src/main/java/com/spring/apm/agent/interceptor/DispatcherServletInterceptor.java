package com.spring.apm.agent.interceptor;

import com.spring.apm.agent.metric.ApiMetric;
import com.spring.apm.agent.metric.MetricController;
import net.bytebuddy.implementation.bind.annotation.AllArguments;
import net.bytebuddy.implementation.bind.annotation.Origin;
import net.bytebuddy.implementation.bind.annotation.SuperCall;

import java.lang.reflect.Method;
import java.util.concurrent.Callable;

public class DispatcherServletInterceptor {

    private final MetricController metricController;

    public DispatcherServletInterceptor(MetricController metricController) {
        this.metricController = metricController;
    }

    public Object intercept(
            @Origin Method method, @SuperCall Callable<?> callable, @AllArguments Object[] args)
            throws Exception {

        long startTime = System.currentTimeMillis();
        Object result = callable.call();
        RequestResponsePair pair = new RequestResponsePair(args[0], args[1]);
        metricController.RecordMetric(new ApiMetric(
                pair.getRequestURI(),
                pair.getRequestMethod(),
                System.currentTimeMillis(),
                pair.getStatus(),
                System.currentTimeMillis() - startTime
        ));
        return result;
    }
}
