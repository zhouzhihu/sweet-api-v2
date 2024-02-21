package com.egrand.sweetapi.starter.poi.test;

import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.config.Configure;
import com.egrand.sweetapi.starter.poi.plugin.*;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Test {
    public static void main(String[] args) throws IOException {
//        try {
//            long start = System.currentTimeMillis();
//
//            ShanhyDocxBookmarkService bookmarkService = new ShanhyDocxBookmarkService();
//
//            // 读取 docx 文件中的所有书签（基于解析xmlDom文档读取）
////          List<Node> bookmarkNodeList = bookmarkService.getBookmarksFromDocx(new XWPFDocument(Files.newInputStream(Paths.get("D:\\Desktop\\docx\\模板_Password_Removed.docx"))));
////          bookmarkNodeList.forEach(bookmarkNode -> {
////              NamedNodeMap attrs = bookmarkNode.getAttributes();
////              System.out.println("书签id=" + attrs.getNamedItem(ShanhyDocxBookmarkService.BOOKMARK_ID_ATTR_ID).getNodeValue() + ", 书签name=" + attrs.getNamedItem(ShanhyDocxBookmarkService.BOOKMARK_ID_ATTR_NAME).getNodeValue() + "");
////          });
//
//            // 替换 docx 文件中的 bookmark 内容
//            Map<String, Object> dataMap = new HashMap<>();
////          dataMap.put("strong", "单红宇");
////          dataMap.put("footnotes", "李小雨");
////          dataMap.put("替换的书签", new ShanhyXWPFDocument(Files.newInputStream(Paths.get("D:\\Desktop\\docx\\content_table2.docx"))));
////          dataMap.put("Hello", new ShanhyXWPFDocument(Files.newInputStream(Paths.get("D:\\Desktop\\docx\\content_table2.docx"))));
////          dataMap.put("替换的书签", new ShanhyXWPFDocument(Files.newInputStream(Paths.get("D:\\Desktop\\docx\\content_table2.docx"))));
//            ShanhyXWPFDocument mergeContentDocx = new ShanhyXWPFDocument(Files.newInputStream(Paths.get("c:\\1.docx")));
//            //mergeContentDocx.getTables().forEach(tbl -> { tbl.setWidthType(TableWidthType.PCT); tbl.setWidth("100%"); });
//            dataMap.put("atm", mergeContentDocx);
//            dataMap.put("name", "单红宇");
//            dataMap.put("money", "127.01万元");
//            dataMap.put("table", 1);
////          dataMap.put("测试docx书签", "内容内容内容");
////          bookmarkService.replaceDocxBookmarks(new ShanhyXWPFDocument(Files.newInputStream(Paths.get("D:\\Desktop\\docx\\template.docx"))), Files.newOutputStream(Paths.get("D:\\Desktop\\docx\\out-2.docx")), dataMap);
//            bookmarkService.replaceDocxBookmarks(new ShanhyXWPFDocument(Files.newInputStream(Paths.get("c:\\tpl.docx"))), Files.newOutputStream(Paths.get("c:\\out-2.docx")), dataMap);
//
//            System.out.println("耗时=" + (System.currentTimeMillis() - start) + "ms");
//        } catch (IOException e) {
//            e.printStackTrace();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
        Map<String, Object> dataMap = new HashMap<>();

        // 普通字段
        dataMap.put("name", "测试");
        dataMap.put("money", "121.1万元");

        // 普通表格循环
        List<Map<String, Object>> jdapList = new ArrayList<>();
        Map<String, Object> jdapMap = new HashMap<>();
        jdapMap.put("yjnr", "研究1\n研究2\n122112323");
        jdapMap.put("yjwcsj", "2021年2月 至 2021年3月");
        jdapList.add(jdapMap);
        jdapMap = new HashMap<>();
        jdapMap.put("yjnr", "研究2");
        jdapMap.put("yjwcsj", "2021年4月 至 2021年6月");
        jdapList.add(jdapMap);
        jdapMap = new HashMap<>();
        jdapMap.put("yjnr", "研究3");
        jdapMap.put("yjwcsj", "2022年4月 至 2023年6月");
        jdapList.add(jdapMap);
        dataMap.put("jdap", jdapList);

        // 不带头的表格循环
        List<Map<String, Object>> jszbList = new ArrayList<>();

        Map<String, Object> jszbMap = new HashMap<>();
        jszbMap.put("name", "测试1");
        jszbList.add(jszbMap);

        jszbMap = new HashMap<>();
        jszbMap.put("name", "测试2");
        jszbList.add(jszbMap);

        jszbMap = new HashMap<>();
        jszbMap.put("name", "测试3");
        jszbList.add(jszbMap);

        dataMap.put("jszb", jszbList);

        // 单列相同元素行合并（不带头模板）
        List<Map<String, Object>> khzbList = new ArrayList<>();

        Map<String, Object> khzbMap = new HashMap<>();
        khzbMap.put("name", "经济指标");
        khzbMap.put("content", "经济指标1");
        khzbList.add(khzbMap);

        khzbMap = new HashMap<>();
        khzbMap.put("name", "经济指标");
        khzbMap.put("content", "经济指标2");
        khzbList.add(khzbMap);

        khzbMap = new HashMap<>();
        khzbMap.put("name", "经济指标");
        khzbMap.put("content", "经济指标3");
        khzbList.add(khzbMap);

        khzbMap = new HashMap<>();
        khzbMap.put("name", "其他指标");
        khzbMap.put("content", "其他指标1");
        khzbList.add(khzbMap);

        khzbMap = new HashMap<>();
        khzbMap.put("name", "其他指标");
        khzbMap.put("content", "其他指标2");
        khzbList.add(khzbMap);

        khzbMap = new HashMap<>();
        khzbMap.put("name", "另外指标");
        khzbMap.put("content", "另外指标1");
        khzbList.add(khzbMap);

        khzbMap = new HashMap<>();
        khzbMap.put("name", "另外指标");
        khzbMap.put("content", "另外指标2");
        khzbList.add(khzbMap);

        khzbMap = new HashMap<>();
        khzbMap.put("name", "另外指标");
        khzbMap.put("content", "另外指标3");
        khzbList.add(khzbMap);

        khzbMap = new HashMap<>();
        khzbMap.put("name", "另外指标1");
        khzbMap.put("content", "另外指标11");
        khzbList.add(khzbMap);

        khzbMap = new HashMap<>();
        khzbMap.put("name", "另外指标1");
        khzbMap.put("content", "另外指标12");
        khzbList.add(khzbMap);

        khzbMap = new HashMap<>();
        khzbMap.put("name", "另外指标1");
        khzbMap.put("content", "另外指标13");
        khzbList.add(khzbMap);
        dataMap.put("khzb", khzbList);

        // 单列相同元素行合并（带头模板）
        List<Map<String, String>> yqcgList = new ArrayList<>();
        Map<String, String> yqcgMap = new HashMap<>();
        yqcgMap.put("cglx", "a");
        yqcgMap.put("cgmc", "b");
        yqcgList.add(yqcgMap);

        yqcgMap = new HashMap<>();
        yqcgMap.put("cglx", "a");
        yqcgMap.put("cgmc", "c");
        yqcgList.add(yqcgMap);
        dataMap.put("yqcg", yqcgList);

        // 复选框
        dataMap.put("a", "□值1");
        dataMap.put("b", "☑值2");

        // 项目类别
        List<String> xmlbList = new ArrayList<>();
        xmlbList.add("产品二次开发");
        xmlbList.add("新适应症");
        dataMap.put("xmlb", xmlbList);

        // 项目类别-其他
        List<String> xmlbqtList = new ArrayList<>();
        xmlbqtList.add("其他");
        dataMap.put("xmlbqtms", "测试");
        dataMap.put("xmlbqt", xmlbqtList);

        // 项目所产生新产品的类别
        List<String> xcplbList = new ArrayList<>();
        xcplbList.add("药品");
        xcplbList.add("中药饮片");
        dataMap.put("xcplb", xcplbList);
        dataMap.put("zcb", "11");

        // 删除表格行
        dataMap.put("ndzcys", String.valueOf(khzbList.size()));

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
                "<p>&nbsp;</p>\n" +
                "<p>&nbsp;</p>\n" +
                "<p>&nbsp;</p>\n" +
                "<p>&nbsp;</p>\n" +
                "<p>&nbsp;</p>\n" +
                "<p>&nbsp;</p>\n" +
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
        dataMap.put("html", html);

        String resource = "c:\\lxjys.docx";
        //给需要单独处理的表格绑定处理策略
        LoopRowTableRenderPolicy policy = new LoopRowTableRenderPolicy();
        Configure config = Configure.builder().useDefaultEL(true)
                // 表格循环行（带头模板）
                .bind("jdap", new LoopRowTableRenderPolicy())
                // 表格循环行（不带头模板）
                .bind("jszb", new LoopRowTableRenderPolicy(true))
                // 表格循环行、单列相同元素行合并（不带头模板）
                .bind("khzb", new LoopRowTableMergeRowRenderPolicy(true, "name", 1))
                // 表格循环行、单列相同元素行合并（带头模板）
                .bind("yqcg", new LoopRowTableMergeRowRenderPolicy(false, "cglx", 1))
                // 项目类别
                .bind("xmlb", new LoopCheckBoxRenderPolicy())
                // 项目类别-其他
                .bind("xmlbqt", new LoopCheckBoxRenderPolicy())
                // 项目所产生新产品的类别
                .bind("xcplb", new LoopCheckBoxRenderPolicy())
                // html渲染
                .bind("html", new HtmlRenderPolicy())
                // 删除表格行渲染
                .bind("ndzcys", new RemoveRowTableRenderPolicy())
                .build();
        XWPFTemplate template = XWPFTemplate.compile(resource, config).render(dataMap);
        template.write(new FileOutputStream("c:\\lxjys-out.docx"));

    }
}
