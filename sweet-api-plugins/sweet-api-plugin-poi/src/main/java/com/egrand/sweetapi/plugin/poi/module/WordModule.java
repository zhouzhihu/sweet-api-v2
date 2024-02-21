package com.egrand.sweetapi.plugin.poi.module;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.aspose.words.Document;
import com.aspose.words.SaveFormat;
import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.config.Configure;
import com.deepoove.poi.config.ConfigureBuilder;
import com.deepoove.poi.policy.RenderPolicy;
import com.egrand.sweetapi.core.LocalFileService;
import com.egrand.sweetapi.core.LocalFileServiceFactory;
import com.egrand.sweetapi.core.ModuleService;
import com.egrand.sweetapi.starter.poi.model.XWPFRunContext;
import com.egrand.sweetapi.starter.poi.plugin.*;
import com.egrand.sweetapi.starter.poi.util.AsposeUtil;
import com.egrand.sweetapi.starter.poi.util.WatermarkUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import static com.egrand.sweetapi.core.LocalFileService.FILE_SERVICE_TYPE_LOCAL;

public class WordModule implements ModuleService {

    private final LocalFileServiceFactory localFileServiceFactory;

    /**
     * 模板数据
     */
    private Object data;

    /**
     * 附件列表
     */
    private Map<String, String> atmFileMap = new LinkedHashMap<>();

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

    public WordModule data(Map<String, Object> data) {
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

    public WordModule addWater(String waterText) throws Exception {
        WatermarkUtil.addWaterMark(this.template.getXWPFDocument(), waterText);
        return this;
    }

    public ResponseEntity<?> toPdf(String fileName) throws IOException {
        String docFilePath = this.toFile();
        String pdfFilePath = this.getTmpFile("pdf");

        FileOutputStream os = new FileOutputStream(new File(pdfFilePath));
        try {
            Document doc = new Document(docFilePath);
            doc.save(os, SaveFormat.PDF);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (os != null) {
                try {
                    os.flush();
                    os.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        InputStream is = FileUtil.getInputStream(pdfFilePath);
        //创建字节数组
        byte[] buffer = new byte[is.available()];
        //将流读到字节数组中
        is.read(buffer);
        is.close();

        // 删除临时文件
        if (FileUtil.exist(pdfFilePath))
            FileUtil.del(pdfFilePath);
        if (FileUtil.exist(docFilePath))
            FileUtil.del(docFilePath);

        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header("filename", URLEncoder.encode(fileName + ".pdf", "UTF-8"))
                .header(HttpHeaders.LAST_MODIFIED, new SimpleDateFormat("EEE, d MMM yyyy hh:mm:ss Z", Locale.ENGLISH).format(new Date()) + " GMT")
                .header(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "Authorization,filename")
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + URLEncoder.encode(fileName + ".pdf", "UTF-8"))
                .body(buffer);
    }

    public ResponseEntity<?> download(String fileName) throws IOException {
        String tmpFilePath = this.toFile();
        InputStream is = FileUtil.getInputStream(tmpFilePath);
        //创建字节数组
        byte[] buffer = new byte[is.available()];
        //将流读到字节数组中
        is.read(buffer);
        is.close();
        // 删除临时文件
        if (FileUtil.exist(tmpFilePath))
            FileUtil.del(tmpFilePath);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header("filename", URLEncoder.encode(fileName + ".docx", "UTF-8"))
                .header(HttpHeaders.LAST_MODIFIED, new SimpleDateFormat("EEE, d MMM yyyy hh:mm:ss Z", Locale.ENGLISH).format(new Date()) + " GMT")
                .header(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "Authorization,filename")
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + URLEncoder.encode(fileName + ".docx", "UTF-8"))
                .body(buffer);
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
    public WordModule bindHtmlRenderPolicy(String... tagNames) throws Exception {
        if (tagNames != null) {
            for (String tagName : tagNames) {
                if (((Map<String, Object>)data).containsKey(tagName)) {
                    String filePath = this.getTmpFile("docx");
                    AsposeUtil.html2Word((String) ((Map<String, Object>)data).get(tagName), filePath);
                    atmFileMap.put(tagName, filePath);
                }
            }
        }
        return this;
    }

    public WordModule bindAtmRenderPolicy(String... tagNames) throws IOException {
        if (tagNames != null) {
            for (String tagName : tagNames) {
                if (((Map<String, Object>)data).containsKey(tagName)) {
                    atmFileMap.put(tagName, (String) ((Map<String, Object>)data).get(tagName));
                }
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

    private String toFile() throws IOException {
        String tmpFilePath = this.getTmpFile("docx");
        this.template.writeAndClose(new FileOutputStream(tmpFilePath));
        if (atmFileMap.size() != 0) {
            atmFileMap.forEach((tagName, filePath) -> {
                try {
                    AsposeUtil.insertDocument(tmpFilePath, filePath, tagName);
                } catch (Exception e) {
                    System.out.println("合并错误" + e.getMessage());
                } finally {
                    // 删除临时文件
//                    if (FileUtil.exist(filePath))
//                        FileUtil.del(filePath);
                }
            });
        }
        return tmpFilePath;
    }

    private String getTmpFile(String type) throws IOException {
        LocalFileService localFileService = this.localFileServiceFactory.getService(FILE_SERVICE_TYPE_LOCAL);
        return localFileService.getTmpFilePath("noName" + System.currentTimeMillis() + "." + type);
    }

}
