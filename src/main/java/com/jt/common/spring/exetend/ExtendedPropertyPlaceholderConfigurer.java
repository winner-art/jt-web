package com.jt.common.spring.exetend;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Properties;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanInitializationException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.config.PropertyPlaceholderConfigurer;

/**
 * 本地 Mock：替代原 jt-common 的同名类。
 * 既负责 ${key} 占位符替换，也负责把 properties 中的值注入到 @PropertyConfig 标注的字段。
 */
public class ExtendedPropertyPlaceholderConfigurer extends PropertyPlaceholderConfigurer
        implements BeanPostProcessor {

    private final Properties properties = new Properties();

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        super.postProcessBeanFactory(beanFactory);
        try {
            this.properties.putAll(mergeProperties());
        } catch (IOException e) {
            throw new BeanInitializationException("加载 properties 失败", e);
        }
    }

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        Class<?> clazz = bean.getClass();
        while (clazz != null && clazz != Object.class) {
            for (Field field : clazz.getDeclaredFields()) {
                PropertyConfig annotation = field.getAnnotation(PropertyConfig.class);
                if (annotation == null) {
                    continue;
                }
                String key = annotation.value().isEmpty() ? field.getName() : annotation.value();
                String value = System.getProperty(key);
                if (value == null) {
                    value = this.properties.getProperty(key);
                }
                if (value == null) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    field.set(bean, convert(value, field.getType()));
                } catch (Exception e) {
                    throw new BeanInitializationException("注入属性失败：" + beanName + "." + field.getName(), e);
                }
            }
            clazz = clazz.getSuperclass();
        }
        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        return bean;
    }

    private Object convert(String value, Class<?> type) {
        if (type == String.class || type == Object.class) {
            return value;
        }
        if (type == Integer.class || type == int.class) {
            return Integer.valueOf(value.trim());
        }
        if (type == Long.class || type == long.class) {
            return Long.valueOf(value.trim());
        }
        if (type == Boolean.class || type == boolean.class) {
            return Boolean.valueOf(value.trim());
        }
        return value;
    }
}
