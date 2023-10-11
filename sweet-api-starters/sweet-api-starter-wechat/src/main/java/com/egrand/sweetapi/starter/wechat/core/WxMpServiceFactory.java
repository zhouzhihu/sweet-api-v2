package com.egrand.sweetapi.starter.wechat.core;

import me.chanjar.weixin.mp.api.WxMpService;

public interface WxMpServiceFactory {
    /**
     * 获取WxMpService
     * @return
     */
    WxMpService getWxMpService();
}
