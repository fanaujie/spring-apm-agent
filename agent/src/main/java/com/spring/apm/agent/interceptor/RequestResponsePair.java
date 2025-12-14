package com.spring.apm.agent.interceptor;

import java.lang.reflect.Method;

public class RequestResponsePair {
    private final Object request;
    private final Object response;
    private final Class<?> requestClass;
    private final Class<?> responseClass;

    public RequestResponsePair(Object request, Object response) {
        this.request = request;
        this.response = response;
        this.requestClass = request.getClass();
        this.responseClass = response.getClass();
    }

    public boolean isValidHttpPair() {
        return isHttpServletRequest() && isHttpServletResponse();
    }

    private boolean isHttpServletRequest() {
        return hasInterface(requestClass, "javax.servlet.http.HttpServletRequest");
    }

    private boolean isHttpServletResponse() {
        return hasInterface(responseClass, "javax.servlet.http.HttpServletResponse");
    }

    private boolean hasInterface(Class<?> clazz, String interfaceName) {
        for (Class<?> iface : clazz.getInterfaces()) {
            if (iface.getName().equals(interfaceName)) {
                return true;
            }
        }
        return false;
    }

    public String getRequestURI() throws Exception {
        Method m = requestClass.getMethod("getRequestURI");
        m.setAccessible(true);
        return (String) m.invoke(request);
    }

    public String getRequestMethod() throws Exception {
        Method m = requestClass.getMethod("getMethod");
        m.setAccessible(true);
        return (String) m.invoke(request);
    }

    public int getStatus() throws Exception {
        Method m = responseClass.getMethod("getStatus");
        m.setAccessible(true);
        return (int) m.invoke(response);
    }
}
