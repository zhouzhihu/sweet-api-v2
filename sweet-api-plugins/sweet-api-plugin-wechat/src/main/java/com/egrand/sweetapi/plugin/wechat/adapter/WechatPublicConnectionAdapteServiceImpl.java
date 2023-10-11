package com.egrand.sweetapi.plugin.wechat.adapter;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.egrand.sweetapi.core.ConnectionAdapteService;
import com.egrand.sweetapi.core.ConnectionBaseInfo;
import com.egrand.sweetapi.starter.wechat.DynamicRoutingWxMp;
import com.egrand.sweetapi.starter.wechat.config.WxMpProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * WechatPublic连接转换
 */
@Component
@Slf4j
public class WechatPublicConnectionAdapteServiceImpl implements ConnectionAdapteService {

    @Autowired
    private DynamicRoutingWxMp dynamicRoutingWxMp;

    @Override
    public Boolean initialize(List<ConnectionBaseInfo> connectionBaseInfoList) {
        if (null != connectionBaseInfoList && connectionBaseInfoList.size() != 0) {
            connectionBaseInfoList.forEach(connectionBaseDTO -> this.save(connectionBaseDTO));
        }
        return true;
    }

    @Override
    public Boolean destroy() {
        return true;
    }

    @Override
    public Boolean save(ConnectionBaseInfo connectionBaseInfo) {
        WechatPublicConnectionInfo wechatPublicConnectionDTO = (WechatPublicConnectionInfo) connectionBaseInfo;
        WxMpProperties.AppConfig wxMpProperties = new WxMpProperties.AppConfig();
        wxMpProperties.setAppId(wechatPublicConnectionDTO.getAppId());
        wxMpProperties.setSecret(wechatPublicConnectionDTO.getSecret());
        wxMpProperties.setToken(wechatPublicConnectionDTO.getToken());
        wxMpProperties.setAesKey(wechatPublicConnectionDTO.getAesKey());
        this.dynamicRoutingWxMp.addWxMp(connectionBaseInfo.getKey(), wxMpProperties);
        return true;
    }

    @Override
    public Boolean update(ConnectionBaseInfo connectionBaseInfo, String oldKey) {
        this.delete(oldKey);
        return this.save(connectionBaseInfo);
    }

    @Override
    public Boolean delete(String key) {
        if (this.dynamicRoutingWxMp.listAll().containsKey(key))
            this.dynamicRoutingWxMp.removeWxMp(key);
        return true;
    }

    @Override
    public String encode(ConnectionBaseInfo connectionBaseInfo) {
        WechatPublicConnectionInfo wechatPublicConnectionDTO = (WechatPublicConnectionInfo) connectionBaseInfo;
        JSONObject jsonObject = new JSONObject();
        if (StrUtil.isNotEmpty(wechatPublicConnectionDTO.getAppId())) {
            jsonObject.putOnce("appId", wechatPublicConnectionDTO.getAppId());
        }
        if (StrUtil.isNotEmpty(wechatPublicConnectionDTO.getSecret())) {
            jsonObject.putOnce("secret", wechatPublicConnectionDTO.getSecret());
        }
        if (StrUtil.isNotEmpty(wechatPublicConnectionDTO.getToken())) {
            jsonObject.putOnce("token", wechatPublicConnectionDTO.getToken());
        }
        if (StrUtil.isNotEmpty(wechatPublicConnectionDTO.getAesKey())) {
            jsonObject.putOnce("aesKey", wechatPublicConnectionDTO.getAesKey());
        }
        return JSONUtil.toJsonStr(jsonObject);
    }

    @Override
    public ConnectionBaseInfo decode(String config, ConnectionBaseInfo connectionBaseInfo) {
        WechatPublicConnectionInfo wechatPublicConnectionDTO = new WechatPublicConnectionInfo(connectionBaseInfo);
        if (StrUtil.isNotEmpty(config)) {
            JSONObject jsonObject = JSONUtil.parseObj(config);
            wechatPublicConnectionDTO.setAppId(jsonObject.getStr("appId", ""));
            wechatPublicConnectionDTO.setSecret(jsonObject.getStr("secret", ""));
            wechatPublicConnectionDTO.setToken(jsonObject.getStr("token", ""));
            wechatPublicConnectionDTO.setAesKey(jsonObject.getStr("aesKey", ""));
        }
        return wechatPublicConnectionDTO;
    }

    @Override
    public ConnectionBaseInfo test(String connectionInfo) {
        try {
            // TODO 待完善测试功能
            return JSONUtil.toBean(JSONUtil.parseObj(connectionInfo), WechatPublicConnectionInfo.class);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public String getType() {
        return "WXMP";
    }
}
