package com.egrand.sweetapi.starter.wechat;

import com.egrand.sweetapi.starter.wechat.config.WxMpProperties;
import com.egrand.sweetapi.starter.wechat.core.AbstractRoutingWxMp;
import com.egrand.sweetapi.starter.wechat.toolkit.DynamicWxMpContextHolder;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.impl.WxMpServiceImpl;
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 核心动态WxMp组件
 */
@Slf4j
public class DynamicRoutingWxMp extends AbstractRoutingWxMp implements InitializingBean, DisposableBean {

    /**
     * 所有WxMp服务
     */
    private final Map<String, WxMpService> mpServiceMap = new LinkedHashMap<>();

    /**
     * WxMp配置
     */
    private final Map<String, WxMpProperties.AppConfig> wxMpConfig;

    public DynamicRoutingWxMp(Map<String, WxMpProperties.AppConfig> wxMpConfig) {
        this.wxMpConfig = wxMpConfig;
    }

    /**
     * 获取当前WxMpService
     * @return
     */
    public WxMpService determineWxMp() {
        return getWxMp(DynamicWxMpContextHolder.peek());
    }

    /**
     * 获取所有WxMp服务
     * @return
     */
    public Map<String, WxMpService> listAll() {
        return this.mpServiceMap;
    }

    /**
     * 获取WxMpService
     *
     * @param mp WxMp名称
     * @return WxMpService
     */
    public WxMpService getWxMp(String mp) {
        if (StringUtils.isEmpty(mp)) {
            return determinePrimaryWxMp(mp);
        } else if (mpServiceMap.containsKey(mp)) {
            log.info("WxMp数据源：{}", mp);
            return mpServiceMap.get(mp);
        }
        return determinePrimaryWxMp(mp);
    }

    /**
     * 添加WxMp
     *
     * @param mp                WxMp名称
     * @param wxMpProperties    WxMp属性
     */
    public synchronized void addWxMp(String mp, WxMpProperties.AppConfig wxMpProperties) {
        if (!mpServiceMap.containsKey(mp)) {
            WxMpDefaultConfigImpl config = new WxMpDefaultConfigImpl();
            config.setAppId(wxMpProperties.getAppId());
            config.setSecret(wxMpProperties.getSecret());
            config.setToken(wxMpProperties.getToken());
            config.setAesKey(wxMpProperties.getAesKey());
            WxMpServiceImpl service = new WxMpServiceImpl();
            service.setWxMpConfigStorage(config);
            mpServiceMap.put(mp, service);
            log.info("dynamic-wxmp - load a wxmp named [{}] success", mp);
        } else {
            log.warn("dynamic-wxmp - load a wxmp named [{}] failed, because it already exist", mp);
        }
    }

    /**
     * 删除WxMp
     *
     * @param mp WxMp名称
     */
    public synchronized void removeWxMp(String mp) {
        if (!StringUtils.hasText(mp)) {
            throw new RuntimeException("remove parameter could not be empty");
        }
        if (mpServiceMap.containsKey(mp)) {
            mpServiceMap.remove(mp);
            log.info("dynamic-wxmp - remove the wxmp named [{}] success", mp);
        } else {
            log.warn("dynamic-wxmp - could not find a wxmp named [{}]", mp);
        }
    }

    @Override
    public void destroy() throws Exception {
        mpServiceMap.clear();
        if (null != wxMpConfig && wxMpConfig.size() != 0)
            wxMpConfig.clear();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        if (null == wxMpConfig || wxMpConfig.size() == 0)
            return;
        for (Map.Entry<String, WxMpProperties.AppConfig> wxMpItem : wxMpConfig.entrySet()) {
            addWxMp(wxMpItem.getKey(), wxMpItem.getValue());
        }
    }

    private WxMpService determinePrimaryWxMp(String mp) {
        if (StringUtils.isEmpty(mp))
            log.info("WxMp数据源未指定，切换至默认default数据源");
        else
            log.info("WxMp数据源：[{}]不存在，切换至默认default数据源", mp);
        if (!mpServiceMap.containsKey(WxMpProperties.DEFAULT))
            throw new RuntimeException("未配置默认[default]的数据源！");
        return mpServiceMap.get(WxMpProperties.DEFAULT);
    }
}
