package it.pagopa.interop.suite.contract.mock.producer_dashboard;

import java.lang.reflect.Method;

public final class DashboardContractFields {
    private DashboardContractFields() { }

    public static boolean declares(Class<?> type, String field) {
        return setter(type, field) != null;
    }

    public static void setIfDeclared(Object model, String field, Object value) {
        Method method = setter(model.getClass(), field);
        if (method == null) return;
        try {
            Object converted = value;
            if (value instanceof Number n && (method.getParameterTypes()[0] == Long.class
                    || method.getParameterTypes()[0] == long.class)) converted = n.longValue();
            method.invoke(model, converted);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot populate BFF property " + field, e);
        }
    }

    private static Method setter(Class<?> type, String field) {
        String name = "set" + Character.toUpperCase(field.charAt(0)) + field.substring(1);
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == 1) return method;
        }
        return null;
    }
}
