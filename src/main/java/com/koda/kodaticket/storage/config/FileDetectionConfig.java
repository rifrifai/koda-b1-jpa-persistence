package com.koda.kodaticket.storage.config;

import org.apache.tika.Tika;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Profile;

@Configuration(proxyBeanMethods = false)
public class FileDetectionConfig {
    private static final Logger log = LoggerFactory.getLogger(FileDetectionConfig.class);

    @Bean
    @Lazy
    public Tika tika(){
        log.info("Initializing Apache Tika Bean");
        return new Tika();
    }

    @Bean
    @Lazy
    public Tika taka(){
        log.info("Initializing Taka Bean");
        return new Tika();
    }

    @Bean
    @Profile("dev")
    @DependsOn("tika") // DependsOn digunakan utk meng init bean berikut terlebih dahulu
    public ApplicationRunner tikaDemoRunner(ObjectProvider<Tika> provider){
        return args -> {
            if (args.containsOption("demo-tika")){
                provider.getObject();
                log.info("Apache Tika Bean requested");
            }
        };
    }
}
