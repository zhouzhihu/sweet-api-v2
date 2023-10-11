package com.egrand.sweetapi.starter.wechat.core;

import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;
import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.bean.result.WxMediaUploadResult;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.impl.WxCpMessageServiceImpl;
import me.chanjar.weixin.cp.bean.WxCpOauth2UserInfo;
import me.chanjar.weixin.cp.bean.article.NewArticle;
import me.chanjar.weixin.cp.bean.message.WxCpMessage;
import me.chanjar.weixin.cp.bean.message.WxCpMessageSendResult;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.WxMpUserService;
import me.chanjar.weixin.mp.api.impl.WxMpKefuServiceImpl;
import me.chanjar.weixin.mp.api.impl.WxMpMassMessageServiceImpl;
import me.chanjar.weixin.mp.api.impl.WxMpTemplateMsgServiceImpl;
import me.chanjar.weixin.mp.api.impl.WxMpUserServiceImpl;
import me.chanjar.weixin.mp.bean.WxMpMassNews;
import me.chanjar.weixin.mp.bean.WxMpMassOpenIdsMessage;
import me.chanjar.weixin.mp.bean.WxMpMassVideo;
import me.chanjar.weixin.mp.bean.kefu.WxMpKefuMessage;
import me.chanjar.weixin.mp.bean.material.WxMpNewsArticle;
import me.chanjar.weixin.mp.bean.result.WxMpMassSendResult;
import me.chanjar.weixin.mp.bean.result.WxMpMassUploadResult;
import me.chanjar.weixin.mp.bean.result.WxMpUser;
import me.chanjar.weixin.mp.bean.result.WxMpUserList;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateData;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.lang.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * WxCpTemplate
 */
public class WxMpTemplate {

    @Nullable
    private WxMpServiceFactory wxMpServiceFactory;

    /**
     * 发送模板消息
     * @param openId 接收者openid
     * @param templateId 模板ID
     * @param url 模板跳转链接（海外账号没有跳转能力）
     * @param data 模板数据
     * @return
     * @throws WxErrorException
     */
    public String sendTemplateMessage(String openId, String templateId, String url, List<WxMpTemplateData> data) throws WxErrorException {
        WxMpService wxMpService = wxMpServiceFactory.getWxMpService();
        WxMpTemplateMsgServiceImpl templateMessageService = new WxMpTemplateMsgServiceImpl(wxMpService);
        WxMpTemplateMessage templateMessage = WxMpTemplateMessage.builder()
                .toUser(openId)
                .templateId(templateId)
                .url(url)
                .data(data)
                .build();
        return templateMessageService.sendTemplateMsg(templateMessage);
    }

    /**
     * 发送文本消息(群发消息)
     * @param openIdList openid列表，最多支持10,000个
     * @param content 文本消息内容
     * @return
     * @throws WxErrorException
     */
    public WxMpMassSendResult sendTextMessage(List<String> openIdList, String content) throws WxErrorException {
        WxMpService wxMpService = wxMpServiceFactory.getWxMpService();
        WxMpMassMessageServiceImpl massMessageService = new WxMpMassMessageServiceImpl(wxMpService);
        // 文本消息
        WxMpMassOpenIdsMessage massMessage = new WxMpMassOpenIdsMessage();
        massMessage.setMsgType(WxConsts.MassMsgType.TEXT);
        massMessage.setContent(content);
        massMessage.getToUsers().addAll(openIdList);
        return massMessageService.massOpenIdsMessageSend(massMessage);
    }

    /**
     * 发送图片消息(群发消息)
     * @param openIdList openid列表，最多支持10,000个
     * @param mediaId 媒体ID
     * @return
     * @throws WxErrorException
     */
    public WxMpMassSendResult sendImageMessage(List<String> openIdList, String mediaId) throws WxErrorException {
        WxMpService wxMpService = wxMpServiceFactory.getWxMpService();
        WxMpMassMessageServiceImpl massMessageService = new WxMpMassMessageServiceImpl(wxMpService);
        // 图片消息
        WxMpMassOpenIdsMessage massMessage = new WxMpMassOpenIdsMessage();
        massMessage.setMsgType(WxConsts.MassMsgType.IMAGE);
        massMessage.setMediaId(mediaId);
        massMessage.getToUsers().addAll(openIdList);
        return massMessageService.massOpenIdsMessageSend(massMessage);
    }

    /**
     * 发送语音消息(群发消息)
     * @param openIdList openid列表，最多支持10,000个
     * @param mediaId 媒体ID
     * @return
     * @throws WxErrorException
     */
    public WxMpMassSendResult sendVoiceMessage(List<String> openIdList, String mediaId) throws WxErrorException {
        WxMpService wxMpService = wxMpServiceFactory.getWxMpService();
        WxMpMassMessageServiceImpl massMessageService = new WxMpMassMessageServiceImpl(wxMpService);
        // 语音消息
        WxMpMassOpenIdsMessage massMessage = new WxMpMassOpenIdsMessage();
        massMessage.setMsgType(WxConsts.MassMsgType.VOICE);
        massMessage.setMediaId(mediaId);
        massMessage.getToUsers().addAll(openIdList);
        return massMessageService.massOpenIdsMessageSend(massMessage);
    }

    /**
     * 发送视频消息(群发消息)
     * @param openIdList openid列表，最多支持10,000个
     * @param mediaId 媒体ID
     * @return
     * @throws WxErrorException
     */
    public WxMpMassSendResult sendVideoMessage(List<String> openIdList, String mediaId) throws WxErrorException {
        WxMpService wxMpService = wxMpServiceFactory.getWxMpService();
        WxMpMassMessageServiceImpl massMessageService = new WxMpMassMessageServiceImpl(wxMpService);
        // 视频消息
        WxMpMassOpenIdsMessage massMessage = new WxMpMassOpenIdsMessage();
        massMessage.setMsgType(WxConsts.MassMsgType.MPVIDEO);
        massMessage.setMediaId(mediaId);
        massMessage.getToUsers().addAll(openIdList);
        return massMessageService.massOpenIdsMessageSend(massMessage);
    }

    /**
     * 发送图文消息(群发消息)
     * @param openIdList openid列表，最多支持10,000个
     * @param articleList 图文列表
     * @return
     * @throws WxErrorException
     */
    public WxMpMassSendResult sendNewsMessage(List<String> openIdList, List<Map<String, String>> articleList) throws WxErrorException {
        WxMpService wxMpService = wxMpServiceFactory.getWxMpService();
        WxMpMassMessageServiceImpl massMessageService = new WxMpMassMessageServiceImpl(wxMpService);
        // 图文消息
        WxMpMassNews news = new WxMpMassNews();
        articleList.forEach(map -> {
            WxMpNewsArticle article = new WxMpNewsArticle();
            article.setTitle(map.getOrDefault("title", ""));
            article.setContent(map.getOrDefault("content", ""));
            article.setThumbMediaId(map.getOrDefault("thumbMediaId", ""));
            article.setUrl(map.getOrDefault("url", ""));
            article.setAuthor(map.getOrDefault("author", ""));
            article.setContentSourceUrl(map.getOrDefault("contentSourceUrl", ""));
            article.setDigest(map.getOrDefault("digest", ""));
            news.addArticle(article);
        });

        WxMpMassUploadResult massUploadResult = wxMpService.getMassMessageService().massNewsUpload(news);
        WxMpMassOpenIdsMessage massMessage = new WxMpMassOpenIdsMessage();
        massMessage.setMsgType(WxConsts.MassMsgType.MPNEWS);
        massMessage.setMediaId(massUploadResult.getMediaId());
        massMessage.getToUsers().addAll(openIdList);
        return massMessageService.massOpenIdsMessageSend(massMessage);
    }

    /**
     * 上传文件
     * @param mediaType 媒体类型
     * @param fileType 文件类型
     * @param inputStream 文件流
     * @return
     * @throws WxErrorException
     */
    public WxMediaUploadResult upload(String mediaType, String fileType, InputStream inputStream) throws WxErrorException {
        WxMpService wxMpService = wxMpServiceFactory.getWxMpService();
        return wxMpService.getMaterialService().mediaUpload(mediaType, fileType, inputStream);
    }

    /**
     * 把视频变成可被群发的媒体
     * @param mediaType 媒体类型
     * @param fileType 文件类型
     * @param inputStream 文件流
     * @param title 主题
     * @param description 描述
     * @return
     * @throws WxErrorException
     */
    public WxMpMassUploadResult uploadVideo(String mediaType, String fileType, InputStream inputStream,
                                            String title, String description) throws WxErrorException {
        WxMpService wxMpService = wxMpServiceFactory.getWxMpService();
        WxMediaUploadResult uploadMdeiaRes = wxMpService.getMaterialService().mediaUpload(mediaType, fileType, inputStream);
        WxMpMassVideo video = new WxMpMassVideo();
        video.setTitle(title);
        video.setDescription(description);
        video.setMediaId(uploadMdeiaRes.getMediaId());
        return wxMpService.getMassMessageService().massVideoUpload(video);
    }

    /**
     * 获取用户列表
     * @param nextOpenId 第一个拉取的OPENID，不填默认从头开始拉取
     * @return
     * @throws WxErrorException
     */
    public List<WxMpUser> userInfoList(String nextOpenId) throws WxErrorException {
        WxMpService wxMpService = wxMpServiceFactory.getWxMpService();
        WxMpUserService wxMpUserService = wxMpService.getUserService();
        WxMpUserList wxMpUserList = wxMpUserService.userList(nextOpenId);
        return wxMpUserService.userInfoList(wxMpUserList.getOpenids());
    }

    /**
     * 构造oauth2授权的url连接.
     * @param redirectUri 用户授权完成后的重定向链接，无需urlencode, 方法内会进行encode
     * @return
     * @throws WxErrorException
     */
    public String buildAuthorizationUrl(String redirectUri) {
        WxMpService wxMpService = wxMpServiceFactory.getWxMpService();
        return wxMpService.getOAuth2Service().buildAuthorizationUrl(redirectUri, WxConsts.OAuth2Scope.SNSAPI_USERINFO, null);
    }

    /**
     * 获取access_token
     * @return 获取token信息
     * @throws WxErrorException
     */
    public String getAccessTokenStr() throws WxErrorException {
        WxMpService wxMpService = wxMpServiceFactory.getWxMpService();
        return wxMpService.getAccessToken();
    }

    /**
     * 获取access_token
     * @param code 授权码
     * @return 获取token信息
     * @throws WxErrorException
     */
    public WxOAuth2AccessToken getAccessToken(String code) throws WxErrorException {
        WxMpService wxMpService = wxMpServiceFactory.getWxMpService();
        return wxMpService.getOAuth2Service().getAccessToken(wxMpService.getWxMpConfigStorage().getAppId(),
                wxMpService.getWxMpConfigStorage().getSecret(), code);
    }

    /**
     * 验证access_token
     * @param code 授权码
     * @return 是/否
     * @throws WxErrorException
     */
    public boolean validateAccessToken(String code) throws WxErrorException {
        WxMpService wxMpService = wxMpServiceFactory.getWxMpService();
        return wxMpService.getOAuth2Service().validateAccessToken(this.getAccessToken(code));
    }

    /**
     * 根据code获取用户基本信息
     * @param code 授权码，只能使用一次，5分钟未被使用自动过期。
     * @return 用户基本信息
     * @throws WxErrorException
     */
    public WxOAuth2UserInfo getUserInfo(String code) throws WxErrorException {
        WxMpService wxMpService = wxMpServiceFactory.getWxMpService();
        return wxMpService.getOAuth2Service().getUserInfo(this.getAccessToken(code), null);
    }

    @Nullable
    public WxMpServiceFactory getWxMpServiceFactory() {
        return wxMpServiceFactory;
    }

    public void setWxMpServiceFactory(@Nullable WxMpServiceFactory wxMpServiceFactory) {
        this.wxMpServiceFactory = wxMpServiceFactory;
    }
}
