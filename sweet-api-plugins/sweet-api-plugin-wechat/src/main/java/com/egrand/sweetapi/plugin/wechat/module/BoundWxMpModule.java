package com.egrand.sweetapi.plugin.wechat.module;

import cn.hutool.core.util.StrUtil;
import com.egrand.sweetapi.starter.wechat.core.WxMpTemplate;
import com.egrand.sweetapi.starter.wechat.toolkit.DynamicWxMpContextHolder;

import java.util.function.Supplier;

public class BoundWxMpModule extends WxMpModule {

    private String mpKey = "";

    public BoundWxMpModule(WxMpTemplate wxMpTemplate, String mpKey) {
        this.wxMpTemplate = wxMpTemplate;
        this.mpKey = mpKey;
    }

    @Override
    public <T> T execute(Supplier<T> supplier) {
        try {
            if (StrUtil.isNotEmpty(mpKey)) {
                DynamicWxMpContextHolder.push(mpKey);
            }
            return supplier.get();
        } finally {
            DynamicWxMpContextHolder.poll();
        }
    }
}
