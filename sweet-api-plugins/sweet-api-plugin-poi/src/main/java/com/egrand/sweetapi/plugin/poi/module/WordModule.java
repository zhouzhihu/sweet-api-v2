package com.egrand.sweetapi.plugin.poi.module;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.hutool.system.OsInfo;
import cn.hutool.system.SystemUtil;
import com.aspose.words.Document;
import com.aspose.words.FontSettings;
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
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.*;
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
    private Map<String, List<String>> atmFileMap = new LinkedHashMap<>();

    /**
     * 模板文件
     */
    private File templateFile;

    /**
     * 生成文件路径
     */
    private String buildFilePath;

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

    public WordModule build(String buildFilePath) throws Exception {
        this.buildFilePath = buildFilePath;
        if (!FileUtil.exist(this.buildFilePath)) {
            this.template = XWPFTemplate.compile(this.templateFile, this.configureBuilder.build()).render(data);
            this.toFile();
        }
        return this;
    }

    public WordModule build(String buildFilePath, String waterText) throws Exception {
        this.buildFilePath = buildFilePath;
        if (!FileUtil.exist(this.buildFilePath)) {
            this.template = XWPFTemplate.compile(this.templateFile, this.configureBuilder.build()).render(data);
            WatermarkUtil.addWaterMark(this.template.getXWPFDocument(), waterText);
            this.toFile();
        }
        return this;
    }

    public WordModule buildGramer(String prefix, String suffix) {
        this.configureBuilder.buildGramer(prefix, suffix);
        return this;
    }

    public String toPdf() throws IOException {
        File file = FileUtil.file(this.buildFilePath);
        String fileName = file.getName();
        fileName = fileName.substring(0, fileName.lastIndexOf("."));
        String pdfFilePath = file.getParentFile().getPath() + File.separator + fileName + ".pdf";
        FileOutputStream os = new FileOutputStream(new File(pdfFilePath));
        try {
            Document doc = new Document(this.buildFilePath);
            OsInfo osInfo = SystemUtil.getOsInfo();
            if(osInfo.isLinux()) {
                FontSettings fontSettings = new FontSettings();
                ClassPathResource classPathResource = new ClassPathResource("fonts");
                fontSettings.setFontsFolder(classPathResource.getFile().getPath(), true);
                doc.setFontSettings(fontSettings);
            }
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
        return pdfFilePath;
    }

    public ResponseEntity<?> download(String fileName) throws IOException {
        InputStream is = FileUtil.getInputStream(this.buildFilePath);
        //创建字节数组
        byte[] buffer = new byte[is.available()];
        //将流读到字节数组中
        is.read(buffer);
        is.close();
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header("filename", URLEncoder.encode(fileName + ".docx", "UTF-8"))
                .header(HttpHeaders.LAST_MODIFIED, new SimpleDateFormat("EEE, d MMM yyyy hh:mm:ss Z", Locale.ENGLISH).format(new Date()) + " GMT")
                .header(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "Authorization,filename")
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + URLEncoder.encode(fileName + ".docx", "UTF-8"))
                .body(buffer);
    }

    public ResponseEntity<?> download(String filePath, String fileName) throws IOException {
        InputStream is = FileUtil.getInputStream(filePath);
        //创建字节数组
        byte[] buffer = new byte[is.available()];
        //将流读到字节数组中
        is.read(buffer);
        is.close();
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
     * 表格循环行策略，多行表格复用渲染
     * @param tagName 标签名称
     * @param onSameLine false:带头模板/true:不带头模板
     * @return
     */
    public WordModule bindLoopMultipleRowTableRenderPolicy(String tagName, boolean onSameLine) {
        this.configureBuilder.bind(tagName, new LoopMultipleRowTableRenderPolicy(onSameLine));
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
            Map<String, Object> dataModel = (Map<String, Object>) data;
            for (String tagName : tagNames) {
                if (dataModel.containsKey(tagName)) {
                    String filePath = this.getTmpFile("docx");
                    if (dataModel.get(tagName) != null) {
                        AsposeUtil.html2Word((String) dataModel.get(tagName), filePath);
                        atmFileMap.put(tagName, ListUtil.toList(filePath));
                    }
                }
            }
        }
        return this;
    }

    public WordModule bindAtmRenderPolicy(String... tagNames) throws IOException {
        if (tagNames != null) {
            for (String tagName : tagNames) {
                if (((Map<String, Object>)data).containsKey(tagName)) {
                    List<String> atmList = (List<String>) ((Map<String, Object>)data).get(tagName);
                    atmList.forEach(atm -> atmFileMap.put(tagName, atmList));
                }
            }
        }
        return this;
    }

    public WordModule bindBookmarkRenderPolicy(String... tagNames) throws IOException {
        if (tagNames != null) {
            for (String tagName : tagNames) {
                this.configureBuilder.bind(tagName, new BookmarkRenderPolicy());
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

    /**
     * 折线图表策略，渲染折线图表数据，按顺序绑定
     *
     * @param tagNames 标签名称
     * @return
     */
    public WordModule bindLineChartRenderPolicy(String... tagNames) {
        if (tagNames != null) {
            for (int i = 0; i < tagNames.length; i++) {
                this.configureBuilder.bind(tagNames[i], new LineChartRenderPolicy(i));
            }
        }
        return this;
    }

    /**
     * 使用SpringEL表达式
     * @return
     */
    public WordModule useSpringEl() {
        this.configureBuilder.useSpringEL();
        return this;
    }

    @Override
    public String getType() {
        return "word";
    }

    private void toFile() throws IOException {
        this.template.writeAndClose(new FileOutputStream(this.buildFilePath));
        if (atmFileMap.size() != 0) {
            atmFileMap.forEach((tagName, filePathList) -> {
                try {
                    for (String filePath : filePathList) {
                        if (JSONUtil.isJsonArray(filePath)) {
                            JSONArray jsonArray = JSONUtil.parseArray(filePath);
                            if (jsonArray.size() > 0) {
                                for (Object json : jsonArray) {
                                    if (json == null) {
                                        continue;
                                    }
                                    JSONObject atmInfo = (JSONObject) json;
                                    if (StrUtil.isNotEmpty(atmInfo.getStr("title"))) {
                                        AsposeUtil.insertText(this.buildFilePath, atmInfo.getStr("title"), true, tagName, atmInfo.getStr("bookmark"));
                                    }
                                    String[] rowArray = atmInfo.getStr("filePath", "").split(";");
                                    Double[] scaleArray = Convert.convert(Double[].class, StrUtil.splitTrim(atmInfo.getStr("scale", ""), ";"));
                                    int index = 0;
                                    for (String row : rowArray) {
                                        double scale = 100;
                                        if (scaleArray.length > index) {
                                            scale = scaleArray[index] == null ? scale : scaleArray[index].doubleValue();
                                        }
                                        insertDocument(tagName, row, scale);
                                        index++;
                                    }
                                }
                            }
                        } else {
                            insertDocument(tagName, filePath, 100);
                        }
                    }
                } catch (Exception e) {
                    System.out.println("合并错误" + e.getMessage());
                } finally {
                    // 删除临时文件
//                    if (FileUtil.exist(filePath))
//                        FileUtil.del(filePath);
                }
            });
        }
    }

    private String getTmpFile(String type) throws IOException {
        LocalFileService localFileService = this.localFileServiceFactory.getService(FILE_SERVICE_TYPE_LOCAL);
        return localFileService.getTmpFilePath("noName" + System.currentTimeMillis() + "." + type);
    }

    private void insertDocument(String tagName, String filePath, double scale) throws Exception {
        String extName = FileUtil.extName(filePath);
        extName = extName == null ? "" : extName.toLowerCase();
        if (ListUtil.toList("png", "jpg", "jpeg", "gif", "bmp", "tif", "tiff").contains(extName)) {
            AsposeUtil.insertImage(this.buildFilePath, filePath, tagName, scale);
        } else {
            AsposeUtil.insertDocument(this.buildFilePath, filePath, tagName);
        }
    }

}
