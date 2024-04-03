package com.egrand.sweetapi.starter.poi.util;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class PdfboxUtil {

    /**
     * Pdf转为图片
     *
     * @param srcPath 源文件路径
     * @throws Exception
     */
    public static void pdf2png(String srcPath) throws Exception {
        pdf2png(srcPath, null);
    }

    /**
     * Pdf转为图片
     *
     * @param srcPath       源文件路径
     * @param directoryPath 转化后目标文件路径
     * @throws Exception
     */
    public static void pdf2png(String srcPath, String directoryPath) throws Exception {
        File file = new File(srcPath);
        String fileName = file.getName();
        fileName = fileName.substring(0, fileName.lastIndexOf("."));
        // 没有指定目标路径，则默认为源文件同级目录
        if (directoryPath == null || directoryPath.length() == 0) {
            directoryPath = file.getParentFile().getPath();
        }
        PDDocument doc = PDDocument.load(file);
        PDFRenderer renderer = new PDFRenderer(doc);
        int pageCount = doc.getNumberOfPages();
        String[] urls = new String[pageCount];
        for (int i = 0; i < pageCount; i++) {
            // 设置图片转换的分辨率
            BufferedImage image = renderer.renderImage(i, 1.5f);
            // 文件保存的路径
            urls[i] = String.format("%s-%s.png", fileName, (i + 1));
            ImageIO.write(image, "PNG", new File(directoryPath + File.separator + urls[i]));
        }
    }
}
