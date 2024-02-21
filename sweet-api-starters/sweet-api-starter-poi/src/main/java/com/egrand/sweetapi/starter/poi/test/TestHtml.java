package com.egrand.sweetapi.starter.poi.test;


import com.aspose.words.Document;
import com.aspose.words.DocumentBuilder;
import com.aspose.words.SaveFormat;
//import org.apache.commons.codec.Charsets;
//import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
//import org.docx4j.openpackaging.parts.WordprocessingML.AltChunkType;
//import org.docx4j.openpackaging.parts.WordprocessingML.MainDocumentPart;
//import org.jsoup.nodes.Document;

import java.io.File;

public class TestHtml {
    public static void main(String[] args) throws Exception {

        String html = "<table style=\"border-collapse: collapse; width: 441.3000pt; margin-left: 5.5000pt; border: none;\">\n" +
                "<tbody>\n" +
                "<tr style=\"height: 31.4500pt;\">\n" +
                "<td style=\"width: 441.3000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border: 1.0000pt solid #000000;\" colspan=\"5\" width=\"588\">\n" +
                "<p>备&nbsp;注（详细说明大额资金支出预算明细）</p>\n" +
                "<p>1.设备费：90 万元</p>\n" +
                "</td>\n" +
                "</tr>\n" +
                "<tr style=\"height: 15.9500pt;\">\n" +
                "<td style=\"width: 98.1000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" colspan=\"2\" width=\"130\">\n" +
                "<p>&nbsp;项目</p>\n" +
                "</td>\n" +
                "<td style=\"width: 126.1000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border: 1.0000pt solid #000000;\" width=\"168\">\n" +
                "<p>费用（万元）</p>\n" +
                "</td>\n" +
                "<td style=\"width: 198.0500pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border: 1.0000pt solid #000000;\" width=\"264\">\n" +
                "<p>备注</p>\n" +
                "</td>\n" +
                "<td style=\"width: 19.0500pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: none;\" rowspan=\"3\" width=\"25\">\n" +
                "<p>&nbsp;</p>\n" +
                "</td>\n" +
                "</tr>\n" +
                "<tr style=\"height: 31.6500pt;\">\n" +
                "<td style=\"width: 5.9000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"7\">\n" +
                "<p>&nbsp;</p>\n" +
                "</td>\n" +
                "<td style=\"width: 92.2000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: none; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"122\">\n" +
                "<p>合成、分析仪器</p>\n" +
                "</td>\n" +
                "<td style=\"width: 126.1000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"168\">\n" +
                "<p>60</p>\n" +
                "</td>\n" +
                "<td style=\"width: 198.0500pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border: 1.0000pt solid #000000;\" width=\"264\">\n" +
                "<p>1&nbsp;台赛默飞&nbsp;U3000&nbsp;高效液相， 50&nbsp;万/台；&nbsp;旋蒸、加热器、搅拌、玻璃仪器等&nbsp;10&nbsp;万</p>\n" +
                "</td>\n" +
                "</tr>\n" +
                "<tr style=\"height: 32.2500pt;\">\n" +
                "<td style=\"width: 5.9000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"7\">\n" +
                "<p>&nbsp;</p>\n" +
                "</td>\n" +
                "<td style=\"width: 92.2000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: none; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"122\">\n" +
                "<p>小试放大器材</p>\n" +
                "</td>\n" +
                "<td style=\"width: 126.1000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"168\">\n" +
                "<p>30</p>\n" +
                "</td>\n" +
                "<td style=\"width: 198.0500pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"264\">\n" +
                "<p>小试放大反应釜&nbsp;8&nbsp;万，低温恒温系统 12&nbsp;万，高温浓缩系统&nbsp;10&nbsp;万。</p>\n" +
                "</td>\n" +
                "</tr>\n" +
                "<tr style=\"height: 47.0000pt;\">\n" +
                "<td style=\"width: 441.3000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" colspan=\"5\" width=\"588\">\n" +
                "<p>&nbsp;</p>\n" +
                "<p>2.材料费：&nbsp;80&nbsp;万元</p>\n" +
                "<p>主要为原料药和制剂的小试、中试原料试剂，&nbsp;参比、杂质对照品、包材等的费用。</p>\n" +
                "</td>\n" +
                "</tr>\n" +
                "<tr style=\"height: 15.8000pt;\">\n" +
                "<td style=\"width: 98.1000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" colspan=\"2\" width=\"130\">\n" +
                "<p>&nbsp;项目</p>\n" +
                "</td>\n" +
                "<td style=\"width: 126.1000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border: 1.0000pt solid #000000;\" width=\"168\">\n" +
                "<p>费用（万元）</p>\n" +
                "</td>\n" +
                "<td style=\"width: 198.0500pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border: 1.0000pt solid #000000;\" width=\"264\">\n" +
                "<p>备注</p>\n" +
                "</td>\n" +
                "<td style=\"width: 19.0500pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: none;\" rowspan=\"6\" width=\"25\">\n" +
                "<p>&nbsp;</p>\n" +
                "</td>\n" +
                "</tr>\n" +
                "<tr style=\"height: 31.5500pt;\">\n" +
                "<td style=\"width: 5.9000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"7\">\n" +
                "<p>&nbsp;</p>\n" +
                "</td>\n" +
                "<td style=\"width: 92.2000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: none; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"122\">\n" +
                "<p>小试</p>\n" +
                "</td>\n" +
                "<td style=\"width: 126.1000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"168\">\n" +
                "<p>2</p>\n" +
                "</td>\n" +
                "<td style=\"width: 198.0500pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border: 1.0000pt solid #000000;\" width=\"264\">\n" +
                "<p>起始物料各 3~5kg，加上溶剂总成本约 2&nbsp;万</p>\n" +
                "</td>\n" +
                "</tr>\n" +
                "<tr style=\"height: 31.4000pt;\">\n" +
                "<td style=\"width: 5.9000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"7\">\n" +
                "<p>&nbsp;</p>\n" +
                "</td>\n" +
                "<td style=\"width: 92.2000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: none; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"122\">\n" +
                "<p>中试，及生产验证</p>\n" +
                "</td>\n" +
                "<td style=\"width: 126.1000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"168\">\n" +
                "<p>40</p>\n" +
                "</td>\n" +
                "<td style=\"width: 198.0500pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"264\">\n" +
                "<p>中试、验证批， 设计&nbsp;6&nbsp;批中试， 5&nbsp;批验证&nbsp;批，&nbsp;约&nbsp;40&nbsp;万</p>\n" +
                "</td>\n" +
                "</tr>\n" +
                "<tr style=\"height: 31.4000pt;\">\n" +
                "<td style=\"width: 5.9000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"7\">\n" +
                "<p>&nbsp;</p>\n" +
                "</td>\n" +
                "<td style=\"width: 92.2000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: none; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"122\">\n" +
                "<p>质量研究耗材</p>\n" +
                "</td>\n" +
                "<td style=\"width: 126.1000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"168\">\n" +
                "<p>30</p>\n" +
                "</td>\n" +
                "<td style=\"width: 198.0500pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"264\">\n" +
                "<p>购买色谱柱&nbsp;10&nbsp;根，气相色谱柱&nbsp;3&nbsp;根，分析&nbsp;用试剂、耗材， 标准品等，总计&nbsp;30&nbsp;万；</p>\n" +
                "</td>\n" +
                "</tr>\n" +
                "<tr style=\"height: 18.2000pt;\">\n" +
                "<td style=\"width: 5.9000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"7\">\n" +
                "<p>&nbsp;</p>\n" +
                "</td>\n" +
                "<td style=\"width: 92.2000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: none; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"122\">\n" +
                "<p>杂质对照品</p>\n" +
                "</td>\n" +
                "<td style=\"width: 126.1000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"168\">\n" +
                "<p>8</p>\n" +
                "</td>\n" +
                "<td style=\"width: 198.0500pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"264\">\n" +
                "<p>对照品杂质约&nbsp;8&nbsp;万</p>\n" +
                "</td>\n" +
                "</tr>\n" +
                "<tr style=\"height: 18.9500pt;\">\n" +
                "<td style=\"width: 5.9000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"7\">\n" +
                "<p>&nbsp;</p>\n" +
                "</td>\n" +
                "<td style=\"width: 92.2000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: none; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"122\">\n" +
                "<p>合计</p>\n" +
                "</td>\n" +
                "<td style=\"width: 126.1000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"168\">\n" +
                "<p>80</p>\n" +
                "</td>\n" +
                "<td style=\"width: 198.0500pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"264\">\n" +
                "<p>&nbsp;</p>\n" +
                "</td>\n" +
                "</tr>\n" +
                "</tbody>\n" +
                "</table>\n" +
                "<table style=\"border-collapse: collapse; width: 441.3000pt; margin-left: 5.5000pt; border: none;\">\n" +
                "<tbody>\n" +
                "<tr style=\"height: 286.7500pt;\">\n" +
                "<td style=\"width: 441.3000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border: 1.0000pt solid #000000;\" width=\"588\">\n" +
                "<p>&nbsp;</p>\n" +
                "<p>3.技术转让费&nbsp;：200 万</p>\n" +
                "<p>&nbsp;</p>\n" +
                "<table style=\"border-collapse: collapse; width: 403.9500pt; margin-left: 5.4500pt; border: none;\">\n" +
                "<tbody>\n" +
                "<tr style=\"height: 16.0000pt;\">\n" +
                "<td style=\"width: 305.3500pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border: 1.0000pt solid #000000;\" colspan=\"2\" width=\"407\">\n" +
                "<p>项目</p>\n" +
                "</td>\n" +
                "<td style=\"width: 98.6000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border: 1.0000pt solid #000000;\" width=\"131\">\n" +
                "<p>费用（万）</p>\n" +
                "</td>\n" +
                "</tr>\n" +
                "<tr style=\"height: 23.5500pt;\">\n" +
                "<td style=\"width: 42.7000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"56\">\n" +
                "<p>1</p>\n" +
                "</td>\n" +
                "<td style=\"width: 262.6500pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"350\">\n" +
                "<p>小试工艺</p>\n" +
                "</td>\n" +
                "<td style=\"width: 98.6000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border: 1.0000pt solid #000000;\" width=\"131\">\n" +
                "<p>40</p>\n" +
                "</td>\n" +
                "</tr>\n" +
                "<tr style=\"height: 15.9000pt;\">\n" +
                "<td style=\"width: 42.7000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"56\">\n" +
                "<p>2</p>\n" +
                "</td>\n" +
                "<td style=\"width: 262.6500pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"350\">\n" +
                "<p>中试工艺</p>\n" +
                "</td>\n" +
                "<td style=\"width: 98.6000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"131\">\n" +
                "<p>80</p>\n" +
                "</td>\n" +
                "</tr>\n" +
                "<tr style=\"height: 15.8000pt;\">\n" +
                "<td style=\"width: 42.7000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"56\">\n" +
                "<p>3</p>\n" +
                "</td>\n" +
                "<td style=\"width: 262.6500pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"350\">\n" +
                "<p>生产验证</p>\n" +
                "</td>\n" +
                "<td style=\"width: 98.6000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"131\">\n" +
                "<p>80</p>\n" +
                "</td>\n" +
                "</tr>\n" +
                "<tr style=\"height: 16.0000pt;\">\n" +
                "<td style=\"width: 42.7000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"56\">\n" +
                "<p>总计</p>\n" +
                "</td>\n" +
                "<td style=\"width: 361.2500pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" colspan=\"2\" width=\"481\">\n" +
                "<p>约&nbsp;200.00&nbsp;&nbsp;万</p>\n" +
                "</td>\n" +
                "</tr>\n" +
                "</tbody>\n" +
                "</table>\n" +
                "<p>&nbsp;</p>\n" +
                "<p>4、委外研究费：&nbsp;100&nbsp;万</p>\n" +
                "<p>&nbsp;</p>\n" +
                "<table style=\"border-collapse: collapse; width: 404.4500pt; margin-left: 5.4500pt; border: none;\">\n" +
                "<tbody>\n" +
                "<tr style=\"height: 16.0000pt;\">\n" +
                "<td style=\"width: 319.1500pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border: 1.0000pt solid #000000;\" colspan=\"2\" width=\"425\">\n" +
                "<p>项目</p>\n" +
                "</td>\n" +
                "<td style=\"width: 85.3000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border: 1.0000pt solid #000000;\" width=\"113\">\n" +
                "<p>费用（万）</p>\n" +
                "</td>\n" +
                "</tr>\n" +
                "<tr style=\"height: 23.5500pt;\">\n" +
                "<td style=\"width: 42.9000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"57\">\n" +
                "<p>1</p>\n" +
                "</td>\n" +
                "<td style=\"width: 276.2500pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"368\">\n" +
                "<p>起始物料， 中间体， 成品分析方法开发</p>\n" +
                "</td>\n" +
                "<td style=\"width: 85.3000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border: 1.0000pt solid #000000;\" width=\"113\">\n" +
                "<p>60</p>\n" +
                "</td>\n" +
                "</tr>\n" +
                "<tr style=\"height: 15.9000pt;\">\n" +
                "<td style=\"width: 42.9000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"57\">\n" +
                "<p>2</p>\n" +
                "</td>\n" +
                "<td style=\"width: 276.2500pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"368\">\n" +
                "<p>杂质合成、杂质（基毒等）研究、标准品标定等</p>\n" +
                "</td>\n" +
                "<td style=\"width: 85.3000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"113\">\n" +
                "<p>40</p>\n" +
                "</td>\n" +
                "</tr>\n" +
                "<tr style=\"height: 16.0000pt;\">\n" +
                "<td style=\"width: 42.9000pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" width=\"57\">\n" +
                "<p>总计</p>\n" +
                "</td>\n" +
                "<td style=\"width: 361.5500pt; padding: 0.0000pt 0.0000pt 0.0000pt 0.0000pt; border-left: 1.0000pt solid #000000; border-right: 1.0000pt solid #000000; border-top: none; border-bottom: 1.0000pt solid #000000;\" colspan=\"2\" width=\"482\">\n" +
                "<p>约&nbsp;100.00&nbsp;&nbsp;万</p>\n" +
                "</td>\n" +
                "</tr>\n" +
                "</tbody>\n" +
                "</table>\n" +
                "</td>\n" +
                "</tr>\n" +
                "</tbody>\n" +
                "</table>";

        Document nodes = new Document();
        DocumentBuilder builder = new DocumentBuilder(nodes);
        builder.insertHtml(html);
        //文件名称的命名
        String fileName = "c:\\test-html.docx";
        nodes.save(fileName, SaveFormat.DOCX);

//        Document document = org.jsoup.Jsoup.parse(html);
//        document.head().prepend("<meta charset=\"utf-8\"/>");
//        String normalizedHtmlContent = document.html();
//        WordprocessingMLPackage aPackage = WordprocessingMLPackage.load(new File("c:\\test-html.docx"));
//        MainDocumentPart mainDocumentPart = aPackage.getMainDocumentPart();
//        mainDocumentPart.addAltChunk(AltChunkType.Html, normalizedHtmlContent.getBytes(Charsets.UTF_8));
//        aPackage.save(new File("c:\\test-html.docx"));
    }
}
