package vn.vnpt;

import com.zaxxer.hikari.HikariConfig;
import vn.vnpt.Utils.BSSCrypto;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

public class TmsContextInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext>{
    @Override
    public void initialize(ConfigurableApplicationContext ctx) {
        ctx.addBeanFactoryPostProcessor(beanFactory -> {
            beanFactory.registerSingleton("customHikariConfig", new BeanPostProcessor() {
                @Override
                public Object postProcessBeforeInitialization(Object bean, String beanName) {
                    if (bean instanceof HikariConfig) {
                        HikariConfig config = (HikariConfig) bean;
                        String key = ctx.getEnvironment().getProperty("spring.datasource.crypto_key");
                        config.setUsername(BSSCrypto.decrypt(config.getUsername(), key));
                        config.setPassword(BSSCrypto.decrypt(config.getPassword(), key));
                    }
                    return bean;
                }
            });
        });
    }
}
