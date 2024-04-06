package com.egrand.sweetapi.plugin.poi.util;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import cn.hutool.system.OsInfo;
import cn.hutool.system.SystemUtil;
import com.aspose.words.Document;
import com.aspose.words.FontSettings;
import com.aspose.words.SaveFormat;
import com.deepoove.poi.XWPFTemplate;
import com.egrand.sweetapi.core.Module;
import com.egrand.sweetapi.starter.poi.model.BookmarkText;
import com.egrand.sweetapi.starter.poi.util.AsposeUtil;
import com.egrand.sweetapi.starter.poi.util.PdfboxUtil;
import com.egrand.sweetapi.starter.poi.util.WatermarkUtil;
import org.pf4j.Extension;
import org.pf4j.ExtensionPoint;
import org.springframework.core.io.ClassPathResource;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Map;

@Module("wordUtil")
@Extension
public class WordUtil implements ExtensionPoint {

    /**
     * 在同目录下生成带水印的文件，新文件名为原来文件名增加"-water"
     * @param filePath 需要生成的水印文件
     * @param destFileName 目标文件名
     * @param water 水印文字
     * @throws Exception
     */
    public void addWaterMark(String filePath, String destFileName, String water) throws Exception {
        File file = FileUtil.file(filePath);
        String waterFilePath = file.getParentFile().getPath() +  File.separator + destFileName;
        XWPFTemplate template = XWPFTemplate.compile(filePath);
        WatermarkUtil.addWaterMark(template.getXWPFDocument(), water);
        template.writeAndClose(new FileOutputStream(waterFilePath));
    }

    /**
     * 在同目录下生成带水印的文件，新文件名为原来文件名增加"-water"
     * @param filePath 需要生成的水印文件
     * @param destFileName 目标文件名
     * @param water 水印文字
     * @throws Exception
     */
    public void addMoreWatermarkText(String filePath, String destFileName, String water) throws Exception {
        File file = FileUtil.file(filePath);
        String waterFilePath = file.getParentFile().getPath() +  File.separator + destFileName;
        Document document = new Document(filePath);
        WatermarkUtil.addMoreWatermarkText(document, water);
        document.save(waterFilePath);
    }

    /**
     * html转word
     * @param html html字符串
     * @param filePath 保存的路径
     * @throws Exception
     */
    public void html2Word(String html, String filePath) throws Exception {
        AsposeUtil.html2Word(html, filePath);
    }

    /**
     * pdf转为Word
     * @param filePath pdf路径
     * @throws Exception
     */
    public String pdf2Word(String filePath) throws Exception {
        File file = FileUtil.file(filePath);
        String fileName = file.getName();
        fileName = fileName.substring(0, fileName.lastIndexOf("."));
        String docxFilePath = file.getParentFile().getPath() + File.separator + fileName + ".docx";
        this.pdf2Word(filePath, docxFilePath);
        return docxFilePath;
    }

    /**
     * pdf转为Word
     * @param srcPath pdf路径
     * @param destPath 转化后word路径
     * @throws Exception
     */
    public void pdf2Word(String srcPath, String destPath) throws Exception {
        AsposeUtil.pdf2Word(srcPath, destPath);
    }

    /**
     * Pdf转为图片
     * @param filePath pdf路径
     * @throws Exception
     */
    public void pdf2png(String filePath) throws Exception {
        PdfboxUtil.pdf2png(filePath);
    }

    /**
     * 获取书签所在页码
     * @param mainDocPath 源文档路径
     * @param bookmarks 书签
     * @return
     * @throws Exception
     */
    public Map<String, Integer> getPageNumber(String mainDocPath, String... bookmarks) throws Exception {
        return AsposeUtil.getBookmarkPageNumber(mainDocPath, ListUtil.toList(bookmarks));
    }

    /**
     * pdf转为图片
     * @param srcPath pdf路径
     * @param directoryPath 转化后目标文件路径
     * @throws Exception
     */
    public void pdf2png(String srcPath, String directoryPath) throws Exception {
        PdfboxUtil.pdf2png(srcPath, directoryPath);
    }

    /**
     * word转pdf
     * @param filePath word路径
     * @return
     * @throws IOException
     */
    public String word2Pdf(String filePath) throws IOException {
        File file = FileUtil.file(filePath);
        String fileName = file.getName();
        fileName = fileName.substring(0, fileName.lastIndexOf("."));
        String pdfFilePath = file.getParentFile().getPath() + File.separator + fileName + ".pdf";
        FileOutputStream os = new FileOutputStream(new File(pdfFilePath));
        try {
            Document doc = new Document(filePath);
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

    /**
     * 在指定书签位置插入文档，未指定书签则插入到目标文档的最后面
     * @param desPath 目标文档路径
     * @param srcPath 源文档路径
     * @param bookmark 书签
     * @throws Exception
     */
    public void insertDocument(String desPath, String srcPath, String bookmark) throws Exception {
        AsposeUtil.insertDocument(desPath, srcPath, bookmark);
    }

    /**
     * 向书签后插入文本
     * @param srcPath 主文档
     * @param bookmarkTexts 书签插入文本集合
     */
    public void insertBookmarkText(String srcPath, JSONArray bookmarkTexts) throws Exception {
        AsposeUtil.insertBookmarkText(srcPath, JSONUtil.toList(bookmarkTexts, BookmarkText.class));
    }

    /**
     * 清理书签
     */
    public void clearBookmark(String srcPath, String... bookmarks) throws Exception {
        AsposeUtil.clearBookmark(srcPath, bookmarks != null ? ListUtil.toList(bookmarks) : null);
    }

    /**
     * 清理页眉、页脚
     */
    public void clearHeaderFooter(String srcPath, boolean clearHeader, boolean clearFooter) throws Exception {
        AsposeUtil.clearHeaderFooter(srcPath, clearHeader, clearFooter);
    }
}
