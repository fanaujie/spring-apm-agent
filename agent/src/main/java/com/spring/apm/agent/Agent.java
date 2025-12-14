package com.spring.apm.agent;

import com.spring.apm.agent.interceptor.DispatcherServletInterceptor;
import com.spring.apm.agent.metric.DbMetricController;
import net.bytebuddy.agent.builder.AgentBuilder;
import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.dynamic.DynamicType;
import net.bytebuddy.implementation.MethodDelegation;
import net.bytebuddy.matcher.ElementMatchers;
import net.bytebuddy.utility.JavaModule;

import java.lang.instrument.Instrumentation;
import java.security.ProtectionDomain;


public class Agent {
    public static void premain(String arguments, Instrumentation inst) {
        new AgentBuilder.Default()
                .type(ElementMatchers.named("org.springframework.web.servlet.DispatcherServlet"))
                .transform(
                        new AgentBuilder.Transformer() {
                            @Override
                            public DynamicType.Builder<?> transform(
                                    DynamicType.Builder<?> builder,
                                    TypeDescription typeDescription,
                                    ClassLoader classLoader,
                                    JavaModule javaModule,
                                    ProtectionDomain protectionDomain) {
                                return builder.method(ElementMatchers.named("doDispatch"))
                                        .intercept(
                                                MethodDelegation.to(
                                                        new DispatcherServletInterceptor(new DbMetricController())));
                            }
                        })
                .installOn(inst);
    }
}
