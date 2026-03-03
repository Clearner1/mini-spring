package com.mini.spring;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

public class MyApplicationContext {
    // 1. A container to store bean instances (singleton by default)
    private Map<String, Object> beanContainer = new HashMap<>();

    public MyApplicationContext(Class<?>... classes) {
        try {
            // 2. Instantiate beans
            for (Class<?> clazz : classes) {
                if (clazz.isAnnotationPresent(MyComponent.class)) {
                    Object bean;
                    // 这里有点疑问
                    Constructor<?>[] constructors = clazz.getDeclaredConstructors();
                    Constructor<?> constructor = constructors[0];

                    if (constructor.getParameterCount() == 0) {
                        bean = constructor.newInstance();
                    } else {
                        Class<?>[] parameterTypes = constructor.getParameterTypes();
                        Object[] paramInstances = new Object[parameterTypes.length];
                        for (int i = 0; i < paramInstances.length; i++) {
                            for (Object containerBean : beanContainer.values()) {
                                if (parameterTypes[i].isAssignableFrom(containerBean.getClass())) {
                                    paramInstances[i] = containerBean;
                                }
                            }
                        }
                        bean = constructor.newInstance(paramInstances);
                    }
                    String beanName = clazz.getSimpleName();
                    beanName = Character.toLowerCase(beanName.charAt(0)) + beanName.substring(1);
                    beanContainer.put(beanName, bean);
                }
            }

            // 3. Inject dependencies (@MyAutowired)
            for (Object bean : beanContainer.values()) {
                // 获取 Class 对象里面所有的声明的字段
                Field[] fields = bean.getClass().getDeclaredFields();
                for (Field field : fields) {
                    if (field.isAnnotationPresent(MyAutowired.class)) {
                        // Find the dependent bean from the container
                        String fieldBeanName = field.getName();
                        Object dependentBean = beanContainer.get(fieldBeanName);

                        if (dependentBean != null) {
                            // Inject via reflection (bypass private accessor)
                            field.setAccessible(true);
                            field.set(bean, dependentBean);
                        } else {
                            throw new RuntimeException("找不到 Bean");
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Object getBean(String name) {
        return beanContainer.get(name);
    }
}
