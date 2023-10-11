package com.egrand.sweetapi.plugin.wechat.adapter;

import com.egrand.sweetapi.core.ConnectionBaseInfo;
import lombok.*;
import lombok.experimental.Accessors;

/**
 * WechatPublic连接配置
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = false)
@Builder
public class WechatPublicConnectionInfo extends ConnectionBaseInfo {

    public WechatPublicConnectionInfo(ConnectionBaseInfo connectionBaseInfo) {
        this.setId(connectionBaseInfo.getId());
        this.setName(connectionBaseInfo.getName());
        this.setKey(connectionBaseInfo.getKey());
        this.setType(connectionBaseInfo.getType());
        this.setExtendConfigList(connectionBaseInfo.getExtendConfigList());
        this.setTimeout(connectionBaseInfo.getTimeout());
    }

    /**
     * 设置微信公众号的appid
     */
    private String appId;

    /**
     * 设置微信公众号的app secret
     */
    private String secret;

    /**
     * 应用中的 “接受消息” 部分的 “接收消息服务器配置” 里的Token值
     */
    private String token;

    /**
     * 应用中的 “接受消息” 部分的 “接收消息服务器配置” 里的EncodingAESKey值
     */
    private String aesKey;

}
