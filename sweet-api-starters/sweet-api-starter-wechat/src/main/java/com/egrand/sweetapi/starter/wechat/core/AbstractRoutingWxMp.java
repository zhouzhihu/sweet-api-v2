package com.egrand.sweetapi.starter.wechat.core;

import me.chanjar.weixin.mp.api.WxMpService;

public abstract class AbstractRoutingWxMp implements WxMpServiceFactory {

    /**
     * 子类实现决定最终WxMpService
     * @return
     */
    protected abstract WxMpService determineWxMp();

    @Override
    public WxMpService getWxMpService() {
        return determineWxMp();
    }
}
