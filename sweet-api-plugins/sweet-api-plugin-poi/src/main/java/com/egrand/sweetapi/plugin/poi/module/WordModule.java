package com.egrand.sweetapi.plugin.poi.module;

import cn.hutool.core.util.StrUtil;
import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.config.Configure;
import com.deepoove.poi.config.ConfigureBuilder;
import com.deepoove.poi.policy.RenderPolicy;
import com.egrand.sweetapi.core.LocalFileServiceFactory;
import com.egrand.sweetapi.core.ModuleService;
import com.egrand.sweetapi.starter.poi.model.XWPFRunContext;
import com.egrand.sweetapi.starter.poi.plugin.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.function.Function;

public class WordModule implements ModuleService {

    private final LocalFileServiceFactory localFileServiceFactory;

    /**
     * 模板数据
     */
    private Object data = new LinkedHashMap<>();

    /**
     * 模板文件
     */
    private File templateFile;

    /**
     * XWPF模板
     */
    private XWPFTemplate template;

    /**
     * 配置
     */
    private ConfigureBuilder configureBuilder;

    public WordModule(LocalFileServiceFactory localFileServiceFactory) {
        this.localFileServiceFactory = localFileServiceFactory;
        configureBuilder = Configure.builder();
    }

    /**
     * 创建一个新的实例
     * @return
     */
    public WordModule builder() {
        return new WordModule(this.localFileServiceFactory);
    }

    /**
     * 指定模板文件路径
     * @param tplPath 模板文件路径
     * @return
     * @throws IOException
     */
    public WordModule tpl(String tplPath) throws IOException {
        if (StrUtil.isNotEmpty(tplPath) && new java.io.File(tplPath).exists()) {
            this.templateFile = new File(tplPath);
        } else {
            throw new IOException("未找到[" + tplPath + "]路径的文件！");
        }
        return this;
    }

    public WordModule data(Object data) {
        this.data = data;
        return this;
    }

    public WordModule build() {
        this.template = XWPFTemplate.compile(this.templateFile, this.configureBuilder.build()).render(data);
        return this;
    }

    public void save() throws IOException {
        this.template.writeAndClose(new FileOutputStream("/var/local/data/merge/lxjys-out.docx"));
    }

    public ResponseEntity<?> download(String fileName) throws IOException {
        return ResponseEntity.ok()
                .header("filename", URLEncoder.encode(fileName, "UTF-8"))
                .header(HttpHeaders.LAST_MODIFIED, new SimpleDateFormat("EEE, d MMM yyyy hh:mm:ss Z", Locale.ENGLISH).format(new Date()) + " GMT")
                .header(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "Authorization,filename")
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + URLEncoder.encode(fileName, "UTF-8"))
                .body((StreamingResponseBody) outputStream -> this.template.write(outputStream));
    }

    /**
     * 绑定策略
     * @param tagName 标签名称
     * @param policy 策略对象
     * @return
     */
    public WordModule bind(String tagName, RenderPolicy policy) {
        this.configureBuilder.bind(tagName, policy);
        return this;
    }

    /**
     * 绑定空策略，由回调函数进行渲染
     * @param tagName 标签名称
     * @param callback 回调函数
     * @return
     */
    public WordModule bindBlankRenderPolicy(String tagName, Function<XWPFRunContext, Object> callback) {
        this.configureBuilder.bind(tagName, new BlankRenderPolicy().callback(callback));
        return this;
    }

    /**
     * 带头表格循环行策略
     * @param tagNames 标签名称
     * @return
     */
    public WordModule bindLoopRowTableRenderPolicy(String... tagNames) {
        if (tagNames != null) {
            for (String tagName : tagNames) {
                this.configureBuilder.bind(tagName, new LoopRowTableRenderPolicy());
            }
        }
        return this;
    }

    /**
     * 不带头表格循环行策略
     * @param tagNames 标签名称
     * @return
     */
    public WordModule bindLoopRowTableNoHeaderRenderPolicy(String... tagNames) {
        if (tagNames != null) {
            for (String tagName : tagNames) {
                this.configureBuilder.bind(tagName, new LoopRowTableRenderPolicy(true));
            }
        }
        return this;
    }

    /**
     * 表格循环行策略
     * @param tagName 标签名称
     * @param onSameLine false:带头模板/true:不带头模板
     * @param mergeField 合并字段
     * @param mergeCol 合并字段列序号(从1开始)
     * @return
     */
    public WordModule bindLoopRowTableMergeRowRenderPolicy(String tagName, boolean onSameLine,
                                                           String mergeField, int mergeCol) {
        this.configureBuilder.bind(tagName, new LoopRowTableMergeRowRenderPolicy(onSameLine, mergeField, mergeCol));
        return this;
    }

    /**
     * 表格循环行策略，带回调函数
     * @param tagName 标签名称
     * @param onSameLine false:带头模板/true:不带头模板
     * @param mergeField 合并字段
     * @param mergeCol 合并字段列序号(从1开始)
     * @param callback 回调函数
     * @return
     */
    public WordModule bindLoopRowTableMergeRowRenderPolicy(String tagName, boolean onSameLine,
                                                           String mergeField, int mergeCol,
                                                           Function<XWPFRunContext, Object> callback) {
        this.configureBuilder.bind(tagName, new LoopRowTableMergeRowRenderPolicy(onSameLine, mergeField, mergeCol).callback(callback));
        return this;
    }

    /**
     * 复选框生成策略，根据标签值对比标签位置处后面的文本，决定时生成复选框还是选中复选框
     * @param tagNames 标签名称
     * @return
     */
    public WordModule bindLoopCheckBoxRenderPolicy(String... tagNames) {
        if (tagNames != null) {
            for (String tagName : tagNames) {
                this.configureBuilder.bind(tagName, new LoopCheckBoxRenderPolicy());
            }
        }
        return this;
    }

    /**
     * HTML转换策略，将html富文本转换为word片段内容
     * @param tagNames 标签名称
     * @return
     */
    public WordModule bindHtmlRenderPolicy(String... tagNames) {
        if (tagNames != null) {
            for (String tagName : tagNames) {
                this.configureBuilder.bind(tagName, new HtmlRenderPolicy());
            }
        }
        return this;
    }

    /**
     * 表格行删除策略，从标签所在行位置删除指定标签值的行数
     * @param tagNames 标签名称
     * @return
     */
    public WordModule bindRemoveRowTableRenderPolicy(String... tagNames) {
        if (tagNames != null) {
            for (String tagName : tagNames) {
                this.configureBuilder.bind(tagName, new RemoveRowTableRenderPolicy());
            }
        }
        return this;
    }

    @Override
    public String getType() {
        return "word";
    }

}
