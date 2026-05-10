package com.taskflow.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

// Configurações centralizadas via anotações
@Configuration
@EnableJpaAuditing           // Habilita @CreatedDate e @LastModifiedDate
@EnableCaching               // Habilita @Cacheable, @CacheEvict
@EnableScheduling            // Habilita @Scheduled
@EnableTransactionManagement // Habilita @Transactional
public class AppConfig {
    // Configurações declaradas pelas anotações - sem código boilerplate
}
