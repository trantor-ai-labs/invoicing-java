package com.acme.invoicing.support;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

public final class ListDiagnostics {
    private static final Object UNSAFE = unsafe();
    private static final long ELEMENT_DATA = elementDataOffset();
    private static final Method GET_OBJECT = getObjectMethod();

    private ListDiagnostics() {
    }

    public static int capacityOf(ArrayList<?> list) {
        try {
            Object[] data = (Object[]) GET_OBJECT.invoke(UNSAFE, list, ELEMENT_DATA);
            return data.length;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot probe list capacity", e);
        }
    }

    public static String describe(ArrayList<?> list) {
        return "size=" + list.size() + " capacity=" + capacityOf(list);
    }

    /**
     * {@code ArrayList.elementData} is not open to application code on Java 17.
     * {@code sun.misc.Unsafe} is still exported and opened, and reads the live array length.
     */
    private static Object unsafe() {
        try {
            Class<?> type = Class.forName("sun.misc.Unsafe");
            Field field = type.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            return field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot probe list capacity", e);
        }
    }

    private static long elementDataOffset() {
        try {
            Method offset = UNSAFE.getClass().getMethod("objectFieldOffset", Field.class);
            Field elementData = ArrayList.class.getDeclaredField("elementData");
            return (Long) offset.invoke(UNSAFE, elementData);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot probe list capacity", e);
        }
    }

    private static Method getObjectMethod() {
        try {
            return UNSAFE.getClass().getMethod("getObject", Object.class, long.class);
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException("Cannot probe list capacity", e);
        }
    }
}
