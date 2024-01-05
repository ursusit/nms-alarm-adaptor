package org.bes.cmp.server.utils;

import java.util.concurrent.CountDownLatch;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

@Component
public class SpringContextHolder implements ApplicationContextAware {
    private static ApplicationContext applicationContext;
    private static final CountDownLatch downLatch = new CountDownLatch(1);

    public SpringContextHolder() {
    }

    public void setApplicationContext(ApplicationContext appContext) throws BeansException {
        if (applicationContext == null) {
            applicationContext = appContext;
            downLatch.countDown();
        }

    }

    public static ApplicationContext getApplicationContext() {
        if (applicationContext != null) {
            return applicationContext;
        } else {
            try {
                downLatch.await();
                return applicationContext;
            } catch (Throwable var1) {
                throw new RuntimeException(var1);
            }
        }
    }

    public static <T> T getBean(String name) {
        return (T) getApplicationContext().getBean(name);
    }

    public static <T> T getBean(Class<T> clazz) {
        return getApplicationContext().getBean(clazz);
    }
}
