package com.egrand.sweetapi.plugin.poi.util;

import cn.hutool.core.io.FileUtil;
import com.deepoove.poi.XWPFTemplate;
import com.egrand.sweetapi.core.Module;
import com.egrand.sweetapi.starter.poi.util.AsposeUtil;
import com.egrand.sweetapi.starter.poi.util.WatermarkUtil;
import org.pf4j.Extension;
import org.pf4j.ExtensionPoint;
import java.io.File;
import java.io.FileOutputStream;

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
        String waterFilePath = file.getParentFile().getParent() +  File.separator + destFileName;
        XWPFTemplate template = XWPFTemplate.compile(filePath);
        WatermarkUtil.addWaterMark(template.getXWPFDocument(), water);
        template.writeAndClose(new FileOutputStream(waterFilePath));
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
     * 在指定书签位置插入文档，未指定书签则插入到目标文档的最后面
     * @param desPath 目标文档路径
     * @param srcPath 源文档路径
     * @param bookmark 书签
     * @throws Exception
     */
    public void insertDocument(String desPath, String srcPath, String bookmark) throws Exception {
        AsposeUtil.insertDocument(desPath, srcPath, bookmark);
    }
}
