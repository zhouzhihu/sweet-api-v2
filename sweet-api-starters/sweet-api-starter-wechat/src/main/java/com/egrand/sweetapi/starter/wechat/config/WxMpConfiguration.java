package com.egrand.sweetapi.starter.wechat.config;

import com.egrand.sweetapi.starter.wechat.DynamicRoutingWxMp;
import com.egrand.sweetapi.starter.wechat.core.WxMpTemplate;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@AllArgsConstructor
@EnableConfigurationProperties(WxMpProperties.class)
@ConditionalOnProperty(prefix = WxMpProperties.PREFIX, name = "enableMulti", havingValue = "true", matchIfMissing = true)
public class WxMpConfiguration {

    private final WxMpProperties properties;

    @Bean
    @ConditionalOnMissingBean
    public DynamicRoutingWxMp dynamicRoutingWxMp() {
        DynamicRoutingWxMp dynamicRoutingRedis = new DynamicRoutingWxMp(properties.getMulti());
        return dynamicRoutingRedis;
    }

    @Bean
    @ConditionalOnMissingBean
    public WxMpTemplate wxMpTemplate(DynamicRoutingWxMp dynamicRoutingWxMp) {
        WxMpTemplate wxMpTemplate = new WxMpTemplate();
        wxMpTemplate.setWxMpServiceFactory(dynamicRoutingWxMp);
        return wxMpTemplate;
    }
}
