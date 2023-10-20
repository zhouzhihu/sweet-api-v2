package com.egrand.sweetapi.plugin.wechat.module;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.egrand.sweetapi.core.*;
import com.egrand.sweetapi.starter.wechat.core.WxMpTemplate;
import com.egrand.sweetapi.starter.wechat.toolkit.DynamicWxMpContextHolder;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;
import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.bean.result.WxMediaUploadResult;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.bean.result.WxMpMassSendResult;
import me.chanjar.weixin.mp.bean.result.WxMpMassUploadResult;
import me.chanjar.weixin.mp.bean.result.WxMpUser;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateData;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class WxMpModule implements ModuleService {

    private LocalFileServiceFactory localFileServiceFactory;

    protected WxMpTemplate wxMpTemplate;

    private TenantService tenantService;

    /**
     * openid列表，最多支持10,000个
     */
    private final List<String> openIdList = new ArrayList<>();

    private String messageType = "text";

    /**
     * 简单消息内容-文本消息
     */
    private String content = "";

    /**
     * 媒体ID-图片消息、语音消息、视频消息
     */
    private String mediaId = "";

    /**
     * 附件媒体ID-视频消息
     */
    private String thumbMediaId = "";

    /**
     * 主题-视频消息
     */
    private String title = "";

    /**
     * 描述-视频消息
     */
    private String description = "";

    /**
     * 图文消息内容
     */
    private List<Map<String, String>> articleList = new ArrayList<>();

    public WxMpModule(){}

    public WxMpModule(WxMpTemplate wxMpTemplate, TenantService tenantService, LocalFileServiceFactory localFileServiceFactory) {
        this.localFileServiceFactory = localFileServiceFactory;
        this.tenantService = tenantService;
        this.wxMpTemplate = wxMpTemplate;
    }

    public BoundWxMpModule mp(String mpKey) {
        return new BoundWxMpModule(wxMpTemplate, mpKey);
    }

    /**
     * 文本消息
     * @return
     */
    public WxMpModule text() {
        this.messageType = "text";
        return this;
    }

    /**
     * 图片消息
     * @return
     */
    public WxMpModule image() {
        this.messageType = "image";
        return this;
    }

    /**
     * 语音消息
     * @return
     */
    public WxMpModule voice() {
        this.messageType = "voice";
        return this;
    }

    /**
     * 视频消息
     * @return
     */
    public WxMpModule video() {
        this.messageType = "video";
        return this;
    }

    /**
     * 图文消息
     * @return
     */
    public WxMpModule news() {
        this.messageType = "news";
        return this;
    }

    /**
     * 设置接收者
     * @param openId
     * @return
     */
    public WxMpModule openId(String ...openId) {
        openIdList.addAll(Arrays.asList(openId));
        return this;
    }

    /**
     * 文本消息内容
     * @param content
     * @return
     */
    public WxMpModule content(String content) {
        this.content = content;
        return this;
    }

    /**
     * 视频消息主题
     * @param title
     * @return
     */
    public WxMpModule title(String title) {
        this.title = title;
        return this;
    }

    /**
     * 视频消息描述
     * @param description
     * @return
     */
    public WxMpModule description(String description) {
        this.description = description;
        return this;
    }

    public WxMpModule article(List<Map<String, String>> articleList) {
        this.articleList = articleList;
        return this;
    }

    /**
     * 上传媒体文件
     * @param multipartFile 文件
     * @param parentId 存放文件夹ID
     * @param key 文件关键字
     * @return
     * @throws IOException
     * @throws WxErrorException
     */
    public WxMpModule uploadMedia(MultipartFile multipartFile, Long parentId, String key) throws IOException, WxErrorException {
        InputStream is = null;
        try {
            LocalFileInfo file = this.localFileServiceFactory.getService(LocalFileService.FILE_SERVICE_TYPE_LOCAL).upload(multipartFile, parentId, key);
            if (null != file && FileUtil.exist(file.getLocalFilePath())) {
                is = FileUtil.getInputStream(file.getLocalFilePath());
                WxMediaUploadResult wxMediaUploadResult = this.wxMpTemplate.upload("", file.getFileType(), is);
                this.mediaId = wxMediaUploadResult.getMediaId();
                this.thumbMediaId = wxMediaUploadResult.getThumbMediaId();
            }
        } finally {
            if(null != is)
                is.close();
        }
        return this;
    }

    /**
     * 上传媒体文件
     * @param key 关键字
     * @return
     * @throws IOException
     * @throws WxErrorException
     */
    public WxMpModule uploadMedia(String key) throws IOException, WxErrorException {
        InputStream is = null;
        try {
            String filePath = this.localFileServiceFactory.getService(LocalFileService.FILE_SERVICE_TYPE_LOCAL).getFilePath(key);
            if (StrUtil.isNotEmpty(filePath) && FileUtil.exist(filePath)) {
                is = FileUtil.getInputStream(filePath);
                WxMediaUploadResult wxMediaUploadResult = this.wxMpTemplate.upload("", filePath.substring(filePath.lastIndexOf(".") + 1), is);
                this.mediaId = wxMediaUploadResult.getMediaId();
                this.thumbMediaId = wxMediaUploadResult.getThumbMediaId();
            }
        } finally {
            if(null != is)
                is.close();
        }
        return this;
    }

    /**
     * 上传视频文件
     * @param multipartFile 文件
     * @param parentId 存放文件夹ID
     * @param key 文件关键字
     * @return
     * @throws IOException
     * @throws WxErrorException
     */
    public WxMpModule uploadVideo(MultipartFile multipartFile, Long parentId, String key) throws IOException, WxErrorException {
        InputStream is = null;
        try {
            LocalFileInfo file = this.localFileServiceFactory.getService(LocalFileService.FILE_SERVICE_TYPE_LOCAL).upload(multipartFile, parentId, key);
            if (null != file && FileUtil.exist(file.getLocalFilePath())) {
                is = FileUtil.getInputStream(file.getLocalFilePath());
                WxMpMassUploadResult wxMediaUploadResult = this.wxMpTemplate.uploadVideo("", file.getFileType(), is, this.title, this.description);
                this.mediaId = wxMediaUploadResult.getMediaId();
            }
        } finally {
            if(null != is)
                is.close();
        }
        return this;
    }

    /**
     * 上传视频文件
     * @param key 关键字
     * @return
     * @throws IOException
     * @throws WxErrorException
     */
    public WxMpModule uploadVideo(String key) throws IOException, WxErrorException {
        InputStream is = null;
        try {
            String filePath = this.localFileServiceFactory.getService(LocalFileService.FILE_SERVICE_TYPE_LOCAL).getFilePath(key);
            if (StrUtil.isNotEmpty(filePath) && FileUtil.exist(filePath)) {
                is = FileUtil.getInputStream(filePath);
                WxMpMassUploadResult wxMediaUploadResult = this.wxMpTemplate.uploadVideo("", filePath.substring(filePath.lastIndexOf(".") + 1), is, this.title, this.description);
                this.mediaId = wxMediaUploadResult.getMediaId();
            }
        } finally {
            if(null != is)
                is.close();
        }
        return this;
    }

    /**
     * 执行群发消息发送
     * @return
     */
    public WxMpMassSendResult sendMassMessage() {
        return this.execute(() -> {
            try {
                if ("text".equalsIgnoreCase(this.messageType)) {
                    return this.wxMpTemplate.sendTextMessage(openIdList, content);
                } else if ("image".equalsIgnoreCase(this.messageType)) {
                    return this.wxMpTemplate.sendImageMessage(openIdList, mediaId);
                } else if ("voice".equalsIgnoreCase(this.messageType)) {
                    return this.wxMpTemplate.sendVoiceMessage(openIdList, mediaId);
                } else if ("video".equalsIgnoreCase(this.messageType)) {
                    return this.wxMpTemplate.sendVideoMessage(openIdList, mediaId);
                } else if ("news".equalsIgnoreCase(this.messageType)) {
                    return this.wxMpTemplate.sendNewsMessage(openIdList, articleList);
                }
            } catch (WxErrorException e) {
                throw new RuntimeException(e.getMessage());
            }
            return null;
        });
    }

    /**
     * 执行模板消息发送
     * @return
     */
    public String sendTemplateMessage(String openId, String templateId, String url, String data) throws WxErrorException {
        return this.wxMpTemplate.sendTemplateMessage(openId, templateId, url, JSONUtil.toList(JSONUtil.parseArray(data), WxMpTemplateData.class));
    }

    /**
     * 获取用户列表
     * @param nextOpenId 第一个拉取的OPENID，不填默认从头开始拉取
     * @return
     * @throws WxErrorException
     */
    public List<WxMpUser> userInfoList(String nextOpenId) throws WxErrorException {
        return this.wxMpTemplate.userInfoList(nextOpenId);
    }

    /**
     * 构造oauth2授权的url连接.
     * @param redirectUri 用户授权完成后的重定向链接，无需urlencode, 方法内会进行encode
     * @return
     */
    public String buildAuthorizationUrl(String redirectUri) {
        return this.wxMpTemplate.buildAuthorizationUrl(redirectUri, WxConsts.OAuth2Scope.SNSAPI_BASE);
    }

    /**
     * 构造oauth2授权的url连接.
     * @param redirectUri 用户授权完成后的重定向链接，无需urlencode, 方法内会进行encode
     * @param scope scope,静默:snsapi_base, 带信息授权:snsapi_userinfo
     * @return
     */
    public String buildAuthorizationUrl(String redirectUri, String scope) {
        return this.wxMpTemplate.buildAuthorizationUrl(redirectUri, scope);
    }

    /**
     * 获取access_token
     * @return
     */
    public String getAccessTokenStr() throws WxErrorException {
        return this.wxMpTemplate.getAccessTokenStr();
    }

    /**
     * 获取access_token
     * @param code 授权码
     * @return
     */
    public WxOAuth2AccessToken getAccessToken(String code) throws WxErrorException {
        return this.wxMpTemplate.getAccessToken(code);
    }

    /**
     * 根据code获取用户基本信息
     * @param code 通过成员授权获取到的code，最大为512字节。每次成员授权带上的code将不一样，code只能使用一次，5分钟未被使用自动过期。
     * @return
     */
    public WxOAuth2UserInfo getUserInfo(String code) throws WxErrorException {
        return this.wxMpTemplate.getUserInfo(code);
    }

    public <T> T execute(Supplier<T> supplier) {
        try {
            String tenant = tenantService.getTenant();
            if (StrUtil.isNotEmpty(tenant)) {
                DynamicWxMpContextHolder.push(tenant);
            }
            return supplier.get();
        } finally {
            DynamicWxMpContextHolder.poll();
        }
    }

    @Override
    public String getType() {
        return "wxmp";
    }
}
