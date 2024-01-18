package com.egrand.sweetapi.starter.poi.test;

import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.config.Configure;
import com.egrand.sweetapi.starter.poi.plugin.HtmlRenderPolicy;
import com.egrand.sweetapi.starter.poi.plugin.LoopCheckBoxRenderPolicy;
import com.egrand.sweetapi.starter.poi.plugin.LoopRowTableMergeRowRenderPolicy;
import com.egrand.sweetapi.starter.poi.plugin.LoopRowTableRenderPolicy;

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
        jdapMap.put("yjnr", "研究1");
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
        List<Map<String, String>> khzbList = new ArrayList<>();

        Map<String, String> khzbMap = new HashMap<>();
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

        String html = "<p>糠酸莫米松乳膏剂：<br />（1）选择合适的基质，解决主药的溶解、分散、乳化均匀等是拟要解决的技术问题。<br />①制得乳膏的稳定性是必须考察的内容，以保证制剂的质量稳定。<br />②乳膏制备工艺扩大生产可行性是本研究可否用于大量工业生产的关键。<br />（2）选定处方中合理的具有代表性的成分作为质控标准，建立定量、定性鉴别的方法是该乳膏的质量保证，也是本项目拟解决的关键技术之一。</p>\n" +
                "<p><img src=\"http://10.1.10.184:31818/osp/20240116/A91D599D5F3E410B807AA22FB5B66954/12bb76791112b5b2fb436e636647e5f6/a1746b51-c0c7-450a-80ed-48ce09288c1e.jpg\" alt=\"图片\" /></p>\n" +
                "<table style=\"border-collapse: collapse; width: 731px; height: 45px;\" border=\"1\">\n" +
                "<tbody>\n" +
                "<tr>\n" +
                "<td style=\"width: 364px;\">测试</td>\n" +
                "<td style=\"width: 364px;\">测试1</td>\n" +
                "</tr>\n" +
                "<tr>\n" +
                "<td style=\"width: 364px;\">&nbsp;</td>\n" +
                "<td style=\"width: 364px;\">&nbsp;</td>\n" +
                "</tr>\n" +
                "<tr>\n" +
                "<td style=\"width: 364px;\">&nbsp;</td>\n" +
                "<td style=\"width: 364px;\">&nbsp;</td>\n" +
                "</tr>\n" +
                "</tbody>\n" +
                "</table>\n" +
                "<p>糠酸莫米松凝胶剂：<br />（1）凝胶剂基质的制备<br />凝胶剂是由药物和凝胶基质组成的，凝胶基质是药物的载体，对于凝胶剂的质量产生较大的影响，因此，选择好的凝胶基质是很重要的。<br />根据已生产糠酸莫米松凝胶剂厂家的原辅料可知，该产品凝胶基质选择卡波姆，其关键步骤在于pH的调节。<br />（2）选择合适的基质后，药物与基质混合制剂成型亦是拟要解决的技术问题。<br />①制得凝胶剂的稳定性是必须考察的内容，以保证制剂的质量稳定。<br />②凝胶剂制备工艺扩大生产可行性是本研究可否用于大量工业生产的关键。<br />（3）选定处方中合理的具有代表性的成分作为质控标准，建立定量、定性鉴别的方法是该凝胶剂的质量保证。也是本项目拟解决的关键技术之一。</p>";
        dataMap.put("html", html);

        String resource = "c:\\lxjys.docx";
        //给需要单独处理的表格绑定处理策略
        LoopRowTableRenderPolicy policy = new LoopRowTableRenderPolicy();
        Configure config = Configure.builder()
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
                .bind("html", new HtmlRenderPolicy())
                .build();
        XWPFTemplate template = XWPFTemplate.compile(resource, config).render(dataMap);
        template.write(new FileOutputStream("c:\\lxjys-out.docx"));
    }
}
