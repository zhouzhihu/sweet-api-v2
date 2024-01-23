package com.egrand.sweetapi.starter.poi.test;

import com.aspose.words.*;

public class TestWater {
    public static void main(String[] args) {
        //这个加水印文字方法可用
        try {
            Document document = new Document( "c:\\lxjys-out.docx" );

            WordWatermarkUtil.insertWatermarkText(document, "我的水印");
            //文件输出路径
            document.save( "c:\\lxjys-out-water.docx" );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
