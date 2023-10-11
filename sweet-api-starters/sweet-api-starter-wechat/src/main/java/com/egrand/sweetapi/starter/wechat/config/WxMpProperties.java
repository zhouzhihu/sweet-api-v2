package com.egrand.sweetapi.starter.wechat.config;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Map;

@Data
@ConfigurationProperties(prefix = WxMpProperties.PREFIX)
public class WxMpProperties {

    public static final String PREFIX = "spring.wechat.mp";

    /**
     * 默认连接必须配置，配置 key 为 default
     */
    public static final String DEFAULT = "default";

    /**
     * 是否启用多Redis配置
     */
    private boolean enableMulti = false;

    /**
     * 多Redis配置
     */
    private Map<String, AppConfig> multi;

    @Getter
    @Setter
    public static class AppConfig {
        /**
         * 设置微信公众号的appid
         */
        private String appId;

        /**
         * 设置微信公众号的app secret
         */
        private String secret;

        /**
         * 设置微信公众号的token
         */
        private String token;

        /**
         * 设置微信公众号的EncodingAESKey
         */
        private String aesKey;
    }
}
