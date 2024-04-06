package com.egrand.sweetapi.starter.poi.test;

import com.aspose.words.Document;
import com.egrand.sweetapi.starter.poi.util.WatermarkUtil;

import java.util.stream.Stream;

public class TestHeaderFooter {
    public static void main(String[] args) throws Exception {
        String customText = "平台形式审查V2.0";
        customText = customText + repeatString(" ", 2);
        Document document = new Document("D:\\data\\lxsqcl.docx");
        WatermarkUtil.addMoreWatermarkText(document, customText);
        //文件输出路径
        document.save("d:/data/111.docx");
    }
    private static String repeatString(String pattern, int repeats) {
        StringBuilder buffer = new StringBuilder(pattern.length() * repeats);
        Stream.generate(() -> pattern).limit(repeats).forEach(buffer::append);
        return new String(buffer);
    }
}
