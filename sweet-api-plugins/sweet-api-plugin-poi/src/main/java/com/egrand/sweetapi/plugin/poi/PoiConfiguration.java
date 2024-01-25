package com.egrand.sweetapi.plugin.poi;

import com.egrand.sweetapi.core.LocalFileServiceFactory;
import com.egrand.sweetapi.plugin.poi.module.WordModule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PoiConfiguration {

    @Autowired
    private LocalFileServiceFactory localFileServiceFactory;

    @Bean
    @ConditionalOnMissingBean
    public WordModule wordModule() {
        return new WordModule(this.localFileServiceFactory);
    }
}
