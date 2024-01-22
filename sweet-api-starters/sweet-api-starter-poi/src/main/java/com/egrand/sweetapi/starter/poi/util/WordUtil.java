package com.egrand.sweetapi.starter.poi.util;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.util.IOUtils;
import org.apache.poi.util.Units;
import org.apache.poi.xwpf.model.XWPFHeaderFooterPolicy;
import org.apache.poi.xwpf.usermodel.*;
import org.apache.poi.xwpf.usermodel.XWPFTableCell.XWPFVertAlign;
import org.apache.xmlbeans.XmlCursor;
import org.apache.xmlbeans.XmlException;
import org.apache.xmlbeans.impl.xb.xmlschema.SpaceAttribute;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.select.Elements;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WordUtil {
    //每个字符的单位长度
    private static final int PER_CHART = 100;
    //每一磅的单位长度
    private static final int PER_POUND = 20;
    // 行距(单位：磅)
    private static final double PARA_ROW_SPACE = 28.95;

    // 最大正文图片宽度
    private static final Integer MAX_PAGE_IMG_WIDTH = 300;

    // 最大表格图片宽度
    private static final Integer MAX_TABLE_IMG_WIDTH = 200;
    // 单位 end

    /**
     * 处理HTML
     * @param paragraph
     * @param document
     * @param html
     */
    public static void dealHtmlContent(XWPFParagraph paragraph, XWPFDocument document, String html) {
        // 判断html是否为空
        if (StringUtils.isEmpty(html)) {
            return;
        }
        // 去除特殊字符
        html = dealSpecialCharacters(html);
        // 处理不存在p标签的情况（说明：如果直接复制一句话到另外一个输入框，那么就不会生成p标签）
        List<String> extractResultList = getExtractResultList(html);
        // 删除空行
        deleteBlankParagraph(paragraph);
        // 处理html
        for (String content : extractResultList) {
            Pattern tablePattern = Pattern.compile("<table.*?</table>");
            Pattern imgPattern = Pattern.compile("<img.*?/>");
            Pattern imgWithOutEndPattern = Pattern.compile("<img.*?>");
            Pattern brPattern = Pattern.compile("<br.*? />");

            // 表格(说明：复用采集1.0中处理表格的代码)
            if (tablePattern.matcher(content).find()) {
                // 处理tbody，适配采集1.0中导出表格的代码
                Pattern pattern = Pattern.compile("<tbody.*?</tbody>");
                Matcher matcher = pattern.matcher(content);
                String tbody = null;
                while (matcher.find()) {
                    tbody = matcher.group();
                }
                // 按照采集1.0中要求进行数据封装
                String table = "<table style=\"margin:0 auto; text-align:center\">" + tbody + "</table>";
                table = table.replace("<tbody", "<tbody ").replace("<td", "<td ").replace("<tr", "<tr ").replace("<th", "<th ");
                table = table.replace("<th", "<td").replace("</th", "</td");
                org.jsoup.nodes.Document word = Jsoup.parse(table);
                // 使用采集1.0中处理表格的工具类代码
                XWPFParagraph newParagraph = createP(document, paragraph);
                parseTableElement(word, document, newParagraph);
            }
            // 图片
            else if (imgPattern.matcher(content).find()) {
                XWPFParagraph newParagraph = createP(document, paragraph);
                dealImg(newParagraph, content);
            }
            // 图片没有结束符合
            else if (imgWithOutEndPattern.matcher(content).find()) {
                XWPFParagraph newParagraph = createP(document, paragraph);
                dealImgWithOutEnd(newParagraph, content);
            }
            // 纯文本
            else {
                XWPFParagraph newParagraph = createP(document, paragraph);
                // 设置对齐、缩进
                setPAttr(newParagraph, content);
                // 设置行距
                setPRowSpacing(newParagraph, PARA_ROW_SPACE);
                String text = Jsoup.parse(content).text();
                dealPText(newParagraph, text);
            }
        }
    }

    private static String dealSpecialCharacters(String html) {
        return html.replaceAll("[\r|\n|\b]", "").replaceAll("<br />", "</p><p><br/>");
    }

    private static XWPFParagraph createP(XWPFDocument document, XWPFParagraph paragraph) {
        // 正文1
        XWPFTableCell cell = (XWPFTableCell)paragraph.getBody();
        return cell.addParagraph();
    }

    private static void deleteBlankParagraph(XWPFParagraph paragraph) {
        XWPFTableCell cell = (XWPFTableCell)paragraph.getBody();
        List<XWPFParagraph> paragraphs = cell.getParagraphs();
        for (int i = paragraphs.size() - 1; i >= 0; i--) {
            XWPFParagraph p = paragraphs.get(i);
            if (p.getText().trim().isEmpty()) {
                cell.removeParagraph(i);
            }
        }
    }

    private static void dealPImg(XWPFParagraph paragraph, String src, Integer width) {
        File imgFile = ImageUtil.getImgFile(src);
        try {
            writeImage(paragraph, imgFile.getAbsolutePath(), width);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            FileUtil.deleteParentFile(imgFile);
        }
    }

    private static void dealPText(XWPFParagraph paragraph, String text) {
        XWPFRun firstRun = paragraph.createRun();
        // 设置文本
        firstRun.setText(reverseEscapeChar(text));
    }

    private static void dealPLink(XWPFParagraph paragraph, String html, String href) {
        String name = Jsoup.parse(html).text();
        String id = paragraph
                .getDocument()
                .getPackagePart()
                .addExternalRelationship(href,
                        XWPFRelation.HYPERLINK.getRelation()).getId();
        CTHyperlink cLink = paragraph.getCTP().addNewHyperlink();
        cLink.setId(id);
        // 创建链接文本
        CTText ctText1 = CTText.Factory.newInstance();
        ctText1.setStringValue(name);
        CTR ctr = CTR.Factory.newInstance();
        CTRPr rpr = ctr.addNewRPr();
        //设置超链接样式
        CTColor color = CTColor.Factory.newInstance();
        color.setVal("0000FF");
        rpr.setColorArray(new CTColor[] {color});
        rpr.addNewU().setVal(STUnderline.SINGLE);
        //设置字体
        CTFonts fonts = rpr.addNewRFonts();
        //设置字体大小
        CTHpsMeasure sz = rpr.addNewSz();
        ctr.setTArray(new CTText[] { ctText1 });
        // Insert the linked html into the link
        cLink.setRArray(new CTR[] { ctr });

    }

    private static void dealLink(XWPFParagraph paragraph, String html) {
        List<LinkInfo> linkList=new ArrayList<>();
        Pattern pattern = Pattern.compile("(<a.*?)href=\"(.*?)\".*?>(.*)</a>");
        Matcher matcher=pattern.matcher(html);
        while(matcher.find()) {
            linkList.add(new LinkInfo(matcher.start(), matcher.end(), matcher.group(2), matcher.group(3)));
        }
        if (linkList.size() > 0) {
            for (int i = 0; i < linkList.size(); i++) {
                // 当前
                LinkInfo current = linkList.get(i);

                // 处理头部
                if (i == 0 && current.getStart() > 0) {
                    String text = Jsoup.parse(html.substring(0, current.getStart())).text();
                    dealPText(paragraph, text);
                }

                // 处理自身
                dealPLink(paragraph, current.getHtml(), current.getHref());

                // 处理中间
                if (i > 0 && i < linkList.size() - 1) {
                    // 下一个
                    LinkInfo next = linkList.get(i+1);
                    if (current.getEnd() < next.getStart()) {
                        String text = Jsoup.parse(html.substring(current.getEnd() + 1, next.getStart())).text();
                        dealPText(paragraph, text);
                    }
                }

                // 处理尾部
                if (i == linkList.size() - 1 && current.getEnd() < html.length()) {
                    String text = Jsoup.parse(html.substring(current.getEnd())).text();
                    dealPText(paragraph, text);
                }
            }
        } else {
            // TODO 处理段落
            String text = Jsoup.parse(html).text();
            dealPText(paragraph, text);
        }
    }

    private static void dealImg(XWPFParagraph paragraph, String html) {
        Pattern pattern = Pattern.compile("<p.*?>(.*?)(<img.*?/>)(.*?)</p>");
        Matcher matcher = pattern.matcher(html);
        while (matcher.find()) {
            dealLink(paragraph, matcher.group(1));
            String src = getAttrByImg(matcher.group(2), "src");
            String width = getAttrByImg(matcher.group(2), "width");
            dealPImg(paragraph, src, StringUtils.isEmpty(width) ? null : Integer.valueOf(width));
            dealLink(paragraph, matcher.group(3));
        }
    }

    private static void dealImgWithOutEnd(XWPFParagraph paragraph, String html) {
        Pattern pattern = Pattern.compile("<p.*?>(.*?)(<img.*?>)(.*?)</p>");
        Matcher matcher = pattern.matcher(html);
        while (matcher.find()) {
            dealLink(paragraph, matcher.group(1));
            String src = getAttrByImg(matcher.group(2), "src");
            String width = getAttrByImg(matcher.group(2), "width");
            dealPImg(paragraph, src, StringUtils.isEmpty(width) ? null : Integer.valueOf(width));
            dealLink(paragraph, matcher.group(3));
        }
    }

    private static String getAttrByImg(String html, String attrName) {
        if (html == null) {
            return null;
        }
        org.jsoup.nodes.Document document = Jsoup.parse(html);
        Elements img = document.getElementsByTag("img");
        return img.get(0).attr(attrName);
    }

    /**
     * 将表格、标题、文本抽取出来
     * @author 明快de玄米61
     * @date   2022/9/9 9:45
     * @param  html html代码
     * @return 抽取结果列表
     **/
    private static List<String> getExtractResultList(String html) {
        List<String> result = new ArrayList<>();
        // 抽取表格
        List<TableInfo> tableList=new ArrayList<TableInfo>();
        Pattern pt=Pattern.compile("<table.*?</table>");
        Matcher mt=pt.matcher(html);
        while(mt.find()) {
            tableList.add(new TableInfo(mt.start(), mt.end(), mt.group()));
        }
        if (tableList.size() > 0) {
            for (int i = 0; i < tableList.size(); i++) {
                // 当前
                TableInfo current = tableList.get(i);

                // 处理第一次表格之前的内容
                if (i == 0 && current.getStart() > 0) {
                    dealPAndHLabel(html.substring(0, current.getStart()), result);
                }

                // 处理两个表格相连的情况
                dealTableConnect(result);

                // 处理表格中单元格空白导致转换pdf报错问题
                String currentHtml = dealTableTdBlank(current.getHtml());

                // 处理表格内容
                result.add(currentHtml);

                // 处理表格后面的内容（注意：不处理最后一个表格之后的内容）
                if (i < tableList.size() - 1) {
                    // 下一个
                    TableInfo next = tableList.get(i+1);
                    if (current.getEnd() < next.getStart()) {
                        dealPAndHLabel(html.substring(current.getEnd(), next.getStart()), result);
                    }
                }

                // 处理表格后面的内容（注意：只处理最后一个表格之后的内容）
                if (i == tableList.size() - 1 && current.getEnd() < html.length()) {
                    dealPAndHLabel(html.substring(current.getEnd()), result);
                }
            }
        } else {
            dealPAndHLabel(html, result);
        }
        return result;
    }

    private static String dealImgNotWrapByP(String html) {
        List<LabelInfo> labelInfos = new ArrayList<>();
        String regex = "<p.*?</p>";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(html);
        while (matcher.find()) {
            labelInfos.add(new LabelInfo(matcher.start(), matcher.end(), matcher.group()));
        }
        if (labelInfos.size() > 0) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < labelInfos.size(); i++) {
                // 当前
                LabelInfo current = labelInfos.get(i);

                // 处理第一次表格之前的内容
                if (i == 0 && current.getStart() > 0) {
                    usePWrapImg(sb, html.substring(0, current.getStart()));
                }

                // 处理表格内容
                sb.append(current.getHtml());

                // 处理表格后面的内容（注意：不处理最后一个表格之后的内容）
                if (i < labelInfos.size() - 1) {
                    // 下一个
                    LabelInfo next = labelInfos.get(i + 1);
                    if (current.getEnd() < next.getStart()) {
                        usePWrapImg(sb, html.substring(current.getEnd(), next.getStart()));
                    }
                }

                // 处理表格后面的内容（注意：只处理最后一个表格之后的内容）
                if (i == labelInfos.size() - 1 && current.getEnd() < html.length()) {
                    usePWrapImg(sb, html.substring(current.getEnd()));
                }
            }
            html = sb.toString();
        } else {
            StringBuilder sb = new StringBuilder();
            usePWrapImg(sb, html);
            html = sb.toString();
        }
        return html;
    }

    private static void usePWrapImg(StringBuilder sb, String html) {
        Pattern pattern = Pattern.compile("<img.*?/>");
        String s = pattern.matcher(html).replaceAll("<p style=\"text-align: center;\">$0</p>");
        sb.append(s);
    }

    /**
     * 使用p标签包括其他标签
     * @author 明快de玄米61
     * @date   2022/9/16 1:13
     * @param  html html标签
     * @return 处理之后的html标签
     **/
    private static String usePWrapLabel(String html) {
        boolean empty = StringUtils.isEmpty(Jsoup.parse(html).text());
        if (!empty) {
            return "<p style=\"text-indent: 2em\">" + html + "</p>";
        }
        return null;
    }

    private static String dealTableTdBlank(String html) {
        Pattern pattern = Pattern.compile("(<td.*?>).*?</td>");
        Matcher matcher = pattern.matcher(html);
        Map<String, String> map = new HashMap<>();
        while (matcher.find()) {
            String oldTd = matcher.group();
            if (StringUtils.isEmpty(Jsoup.parse(oldTd).text())) {
                String group1 = matcher.group(1);
                String newTd = oldTd.replaceFirst(group1, group1 + "&nbsp;");
                map.put(oldTd, newTd);
            }
        }
        for (Map.Entry<String, String> entry : map.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            html = html.replaceAll(key, value);
        }
        return html;
    }

    private static void dealTableConnect(List<String> result) {
        if (result.size() > 0) {
            String last = result.get(result.size() - 1);
            boolean matches = last.matches("<table.*?</table>");
            if (matches) {
                result.add("<p></p>");
            }
        }
    }

    /**
     * 处理p标签和h标签
     * @author 明快de玄米61
     * @date   2022/9/9 1:11
     * @param  html html标签
     * @param  result p标签和h标签集合
     * @return
     **/
    private static void dealPAndHLabel(String html, List<String> result) {
        // 处理img标签没有被p标签包裹的情况
        html = dealImgNotWrapByP(html);
        // 处理p标签和h标签
        List<LabelInfo> labelInfos = new ArrayList<>();
        Pattern pattern = Pattern.compile("(<p|<h[1-9]{1}).*?(</p>|</h[1-9]{1}>)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(html);
        while (matcher.find()) {
            labelInfos.add(new LabelInfo(matcher.start(), matcher.end(), matcher.group()));
        }
        if (labelInfos.size() > 0) {
            for (int i = 0; i < labelInfos.size(); i++) {
                // 当前
                LabelInfo current = labelInfos.get(i);

                // 处理第一次之前的内容
                if (i == 0 && current.getStart() > 0) {
                    String s = usePWrapLabel(html.substring(0, current.getStart()));
                    if (s != null) {
                        result.add(s);
                    }
                }

                // 处理内容
                result.add(current.getHtml());

                // 处理后面的内容（注意：不处理最后一个之后的内容）
                if (i < labelInfos.size() - 1) {
                    // 下一个
                    LabelInfo next = labelInfos.get(i + 1);
                    if (current.getEnd() < next.getStart()) {
                        String s = usePWrapLabel(html.substring(current.getEnd(), next.getStart()));
                        if (s != null) {
                            result.add(s);
                        }
                    }
                }

                // 处理后面的内容（注意：只处理最后一个之后的内容）
                if (i == labelInfos.size() - 1 && current.getEnd() < html.length()) {
                    String s = usePWrapLabel(html.substring(current.getEnd()));
                    if (s != null) {
                        result.add(s);
                    }
                }
            }
        } else {
            String s = usePWrapLabel(html);
            if (s != null) {
                result.add(s);
            }
        }
    }

    /**
     * 反转义特殊字符
     * @author 明快de玄米61
     * @date   2022/9/9 1:11
     * @param
     * @return
     **/
    private static String reverseEscapeChar(String text) {
        return text.replaceAll("&nbsp;", " ").replaceAll("&lt;", "<").replaceAll("&gt;", ">").replaceAll("&amp;", "&");
    }

    /**
     * 设置首行缩进
     * @author 明快de玄米61
     * @date   2022/9/9 9:47
     * @param
     * @return
     **/
    private static void setTextIndent(XWPFParagraph paragraph, int num) {
        CTPPr pPr = getPrOfParagraph(paragraph);
        CTInd pInd = pPr.getInd() != null ? pPr.getInd() : pPr.addNewInd();
        pInd.setFirstLineChars(BigInteger.valueOf((long) (num * PER_CHART)));
    }
    private static CTPPr getPrOfParagraph(XWPFParagraph paragraph) {
        CTP ctp = paragraph.getCTP();
        CTPPr pPr = ctp.isSetPPr() ? ctp.getPPr() : ctp.addNewPPr();
        return pPr;
    }

    private static void parseTableElement(Element child, XWPFDocument document, XWPFParagraph paragraph){
        XmlCursor cursor = paragraph.getCTP().newCursor();
        //先将合并的行列补齐，再对补齐后的表格进行数据处理
        child = simplifyTable(child);
        Elements trList = child.select("tr");
        Elements thList=trList.first().select("th");
        Elements tdList = trList.get(0).getElementsByTag("td");
        XWPFTable table;
        Map<String,Boolean>[][] array;
        if(tdList.isEmpty()) {
            table = paragraph.getBody().insertNewTbl(cursor);
            table = new XWPFTable(table.getCTTbl(), paragraph.getBody(), trList.size(), thList.size());
            array = new Map[trList.size()][thList.size()];

        }else{
            table = paragraph.getBody().insertNewTbl(cursor);
            table = new XWPFTable(table.getCTTbl(), paragraph.getBody(), trList.size(), tdList.size());
            array = new Map[trList.size()][tdList.size()];
        }
        //表格属性
        CTTblPr tablePr = table.getCTTbl().addNewTblPr();
        tablePr.addNewJc().setVal(STJcTable.LEFT);

        for (int row = 0; row < trList.size(); row++) {
            Element trElement = trList.get(row);
            Elements tds = trElement.getElementsByTag("td");
            if(tds.isEmpty()) {
                tds=trElement.getElementsByTag("th");
            }

            for(int col = 0; col < tds.size(); col++) {
                Element colElement = tds.get(col);
                String colspan = colElement.attr("colspan");
                String rowspan = colElement.attr("rowspan");
                String style = colElement.attr("style");
                String[] styles = style.split(";");
                Map<String, String> styleMap = new HashMap<>();
                for (int i = 0; i < styles.length; i++) {
                    String styleItem = styles[i];
                    if (styleItem.indexOf(":") != -1) {
                        String key = styleItem.substring(0, styleItem.indexOf(":"));
                        String value = styleItem.substring(styleItem.indexOf(":") + 1).trim();
                        styleMap.put(key, value);
                    }
                }
                if(!StringUtils.isEmpty(colspan)){
                    int colCount = Integer.parseInt(colspan);
                    for(int i=0;i<colCount-1;i++){
                        try {
                            array[row][col+i+1] = new HashMap<String, Boolean>();
                            array[row][col+i+1].put("mergeCol", true);
                        }catch(Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
                if(!StringUtils.isEmpty(rowspan)){
                    int rowCount = Integer.parseInt(rowspan);
                    for(int i=0;i<rowCount-1;i++){
                        array[row+i+1][col] = new HashMap<String, Boolean>();
                        array[row+i+1][col].put("mergeRow", true);
                    }
                }
                XWPFTableCell tableCell = table.getRow(row).getCell(col);
                if (styleMap.containsKey("width")) {
                    String width = styleMap.get("width");
                    if (width.contains("px")) {
                        tableCell.setWidth(String.valueOf(Integer.valueOf(width.substring(0, width.indexOf("px"))).intValue() * 10));
                    } else if (width.contains("pt")) {
                        tableCell.setWidth(String.valueOf((int) Math.ceil(Float.valueOf(width.substring(0, width.indexOf("pt"))).floatValue() * 96 / 72) * 20));
                    } else {
                        tableCell.setWidth(width);
                    }
                } else {
                    tableCell.setWidth("1000");
                }
                if(StringUtils.isEmpty(colspan)){
                    if(col == 0){
                        if(tableCell.getCTTc().getTcPr() == null){
                            tableCell.getCTTc().addNewTcPr().addNewHMerge().setVal(STMerge.RESTART);
                        }else{
                            if(tableCell.getCTTc().getTcPr().getHMerge() == null){
                                tableCell.getCTTc().getTcPr().addNewHMerge().setVal(STMerge.RESTART);
                            }else{
                                tableCell.getCTTc().getTcPr().getHMerge().setVal(STMerge.RESTART);
                            }
                        }
                    }else{
                        if(array[row][col]!=null && array[row][col].get("mergeCol")!=null && array[row][col].get("mergeCol")){
                            if(tableCell.getCTTc().getTcPr() == null){
                                tableCell.getCTTc().addNewTcPr().addNewHMerge().setVal(STMerge.CONTINUE);
                            }else{
                                if(tableCell.getCTTc().getTcPr().getHMerge() == null){
                                    tableCell.getCTTc().getTcPr().addNewHMerge().setVal(STMerge.CONTINUE);
                                }else{
                                    tableCell.getCTTc().getTcPr().getHMerge().setVal(STMerge.CONTINUE);
                                }
                            }
                            continue;
                        }else{
                            if(tableCell.getCTTc().getTcPr() == null){
                                tableCell.getCTTc().addNewTcPr().addNewHMerge().setVal(STMerge.RESTART);
                            }else{
                                if(tableCell.getCTTc().getTcPr().getHMerge() == null){
                                    tableCell.getCTTc().getTcPr().addNewHMerge().setVal(STMerge.RESTART);
                                }else{
                                    tableCell.getCTTc().getTcPr().getHMerge().setVal(STMerge.RESTART);
                                }
                            }
                        }
                    }
                }else{
                    if(tableCell.getCTTc().getTcPr() == null){
                        tableCell.getCTTc().addNewTcPr().addNewHMerge().setVal(STMerge.RESTART);
                    }else{
                        if(tableCell.getCTTc().getTcPr().getHMerge() == null){
                            tableCell.getCTTc().getTcPr().addNewHMerge().setVal(STMerge.RESTART);
                        }else{
                            tableCell.getCTTc().getTcPr().getHMerge().setVal(STMerge.RESTART);
                        }
                    }
                }
                if(StringUtils.isEmpty(rowspan)){
                    if(array[row][col]!=null && array[row][col].get("mergeRow")!=null && array[row][col].get("mergeRow")){
                        if(tableCell.getCTTc().getTcPr() == null){
                            tableCell.getCTTc().addNewTcPr().addNewVMerge().setVal(STMerge.CONTINUE);
                        }else{
                            if(tableCell.getCTTc().getTcPr().getVMerge() == null){
                                tableCell.getCTTc().getTcPr().addNewVMerge().setVal(STMerge.CONTINUE);
                            }else{
                                tableCell.getCTTc().getTcPr().getVMerge().setVal(STMerge.CONTINUE);
                            }
                        }
                        continue;
                    }else{
                        if(tableCell.getCTTc().getTcPr() == null){
                            tableCell.getCTTc().addNewTcPr().addNewVMerge().setVal(STMerge.RESTART);
                        }else{
                            if(tableCell.getCTTc().getTcPr().getVMerge() == null){
                                tableCell.getCTTc().getTcPr().addNewVMerge().setVal(STMerge.RESTART);
                            }else{
                                tableCell.getCTTc().getTcPr().getVMerge().setVal(STMerge.RESTART);
                            }
                        }
                    }
                }else{
                    if(tableCell.getCTTc().getTcPr() == null){
                        tableCell.getCTTc().addNewTcPr().addNewVMerge().setVal(STMerge.RESTART);
                    }else{
                        if(tableCell.getCTTc().getTcPr().getVMerge() == null){
                            tableCell.getCTTc().getTcPr().addNewVMerge().setVal(STMerge.RESTART);
                        }else{
                            tableCell.getCTTc().getTcPr().getVMerge().setVal(STMerge.RESTART);
                        }
                    }
                }
                tableCell.removeParagraph(0);
                tableCell.setVerticalAlignment(XWPFVertAlign.CENTER);
                parseingCell(tableCell,colElement);
            }
        }
    }

    private static void parseingCell(XWPFTableCell tableCell, Element colElement){
        /**
        Elements children = colElement.children();
        if(!children.isEmpty()) {
            for (Element element : children) {
                if(!element.children().isEmpty()) {
                    parseingCell(tableCell,element);
                }else {
                    parseingCellImg(tableCell, element);
                }

            }
        }
         */
        if(colElement.hasText()) {
            parseingCellImg(tableCell, colElement);
        }
    }

    private static Element simplifyTable(Element child) {
        Elements trElements = child.select("tr");
        if (trElements != null) {
            Iterator<Element> eleIterator = trElements.iterator();
            Integer rowNum = 0;
            // 针对于colspan操作
            while (eleIterator.hasNext()) {
                rowNum++;
                Element trElement = eleIterator.next();
                // 去除所有样式
                trElement.removeAttr("class");
                Elements tdElements = trElement.select("td");
                List<Element> tdEleList = covertElements2List(tdElements);
                for (int i = 0; i < tdEleList.size(); i++) {
                    Element curTdElement = tdEleList.get(i);
                    // 去除所有样式
                    curTdElement.removeAttr("class");
                    Element ele = curTdElement.clone();
                    String colspanValStr = curTdElement.attr("colspan");
                    if (!StringUtils.isEmpty(colspanValStr)) {
                        ele.removeAttr("colspan");
                        Integer colspanVal = Integer.parseInt(colspanValStr);
                        for (int k = 0; k < colspanVal - 1; k++) {
                            curTdElement.after(ele.outerHtml());
                        }
                    }
                }
            }
            // 针对于rowspan操作
            List<Element> trEleList = covertElements2List(trElements);
            Element firstTrEle = trElements.first();
            Elements tdElements = firstTrEle.select("td");
            if(tdElements.isEmpty()) {
                tdElements=firstTrEle.select("th");
            }
            Integer tdCount = tdElements.size();
            for (int i = 0; i < tdElements.size(); i++) { // 获取该列下所有单元格
                for (Element trElement : trEleList) {
                    List<Element> tdElementList = covertElements2List(trElement.select("td"));
                    try {
                        tdElementList.get(i);
                    } catch (Exception e) {
                        continue;
                    }
                    Node curTdNode = tdElementList.get(i);
                    Node cNode = curTdNode.clone();
                    String rowspanValStr = curTdNode.attr("rowspan");
                    if (!StringUtils.isEmpty(rowspanValStr)) {
                        cNode.removeAttr("rowspan");
                        Element nextTrElement = trElement.nextElementSibling();
                        Integer rowspanVal = Integer.parseInt(rowspanValStr);
                        for (int j = 0; j < rowspanVal - 1; j++) {
                            Node tempNode = cNode.clone();
                            List<Node> nodeList = new ArrayList<Node>();
                            nodeList.add(tempNode);
                            if (j > 0) {
                                nextTrElement = nextTrElement.nextElementSibling();
                            }
                            Integer indexNum = i ;

                            if (i == 0)
                            {
                                indexNum = 0;
                            }
                            if (indexNum == tdCount) {
                                nextTrElement.appendChild(tempNode);
                            }else {
                                nextTrElement.insertChildren(indexNum, nodeList);
                            }
                        }
                    }
                }
            }
        }
        Element tableEle = child.getElementsByTag("table").first();
        return tableEle;
    }

    private static List<Element> covertElements2List(Elements curElements) {
        List<Element> elementList = new ArrayList<Element>();
        Iterator<Element> eleIterator = curElements.iterator();
        while (eleIterator.hasNext()) {
            Element curlement = eleIterator.next();
            elementList.add(curlement);
        }
        return elementList;
    }

    private static void parseingCellImg(XWPFTableCell tableCell, Element element) {
        if((element.toString().startsWith("<img")||element.toString().startsWith("<p><img"))) {
            String src=element.attr("src");
            int res=getPictureType(src);
            String width=element.attr("width");
            String height=element.attr("height");
            XWPFParagraph paragraph = tableCell.addParagraph();
            paragraph.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun run = paragraph.createRun();
            // add start by 明快de玄米61 time 2022/9/8 reason 图片下载
            File imgFile = null;
            try {
                imgFile = ImageUtil.getImgFile(src);
                FileInputStream iss = new FileInputStream(imgFile);
                BufferedImage image = getImgByFilePath(imgFile.getAbsolutePath());
                if (image == null) {
                    width = StringUtils.isEmpty(width) ? String.valueOf(MAX_TABLE_IMG_WIDTH) : width;
                    height = StringUtils.isEmpty(width) ? String.valueOf(MAX_TABLE_IMG_WIDTH) : width;
                } else {
                    width = StringUtils.isEmpty(width) ? String.valueOf(image.getWidth()) : width;
                    BigDecimal originalWidth = new BigDecimal(image.getWidth());
                    BigDecimal originalHeight = new BigDecimal(image.getHeight());
                    height = StringUtils.isBlank(height) ? originalHeight.multiply(new BigDecimal(width).divide(originalWidth, 10, BigDecimal.ROUND_HALF_UP)).toBigInteger().toString() : height;
                    if (Integer.valueOf(width) >= MAX_TABLE_IMG_WIDTH) {
                        BigDecimal widthBigDecimal = new BigDecimal(width);
                        BigDecimal heightBigDecimal = new BigDecimal(height);
                        BigDecimal divide = new BigDecimal(MAX_TABLE_IMG_WIDTH).divide(widthBigDecimal, 10, BigDecimal.ROUND_HALF_UP);
                        width = widthBigDecimal.multiply(divide).toBigInteger().toString();
                        height = heightBigDecimal.multiply(divide).toBigInteger().toString();
                    }
                }
                // add end by 明快de玄米61 time 2022/9/8 reason 图片下载
                // delete start by 明快de玄米61 time 2022/9/8 reason 本次图片是超链接
//                FileInputStream iss=new FileInputStream(src);
                // delete start by 明快de玄米61 time 2022/9/8 reason 本次图片是超链接
                try {
                    run.addPicture(iss, res, "", Units.toEMU(Double.valueOf(width)), Units.toEMU(Double.valueOf(height)));
//                                        r9.setTextPosition(28);
                    iss.close();
                } catch (NumberFormatException e1) {
                    e1.printStackTrace();
                } catch (InvalidFormatException e1) {
                    e1.printStackTrace();
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                if (imgFile != null) {
                    FileUtil.deleteParentFile(imgFile);
                }
            }
        }
        else {
            XWPFParagraph paragraph = tableCell.addParagraph();
            paragraph.setAlignment(ParagraphAlignment.LEFT);
            XWPFRun run = paragraph.createRun();
            run.setText(reverseEscapeChar(element.text()));
        }
    }

    /**
     * 根据图片路径获取图片
     * @param path
     * @return
     * @throws Exception
     */
    private static BufferedImage getImgByFilePath(String path) {
        try {

            FileInputStream fis = new FileInputStream(path);
            byte[] byteArray = IOUtils.toByteArray(fis);
            ByteArrayInputStream bais = new ByteArrayInputStream(byteArray);
            return  ImageIO.read(bais);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private static int getPictureType(String src){
        String picType = "jpg";
        if(src.contains("png")) {
            picType="png";
        }else if(src.contains("jpg")) {
            picType="jpg";
        }else if(src.contains("jpeg")) {
            picType="jpeg";
        }else if(src.contains("gif")) {
            picType="gif";
        }
        int res = XWPFDocument.PICTURE_TYPE_PICT;
        if(!StringUtils.isEmpty(picType)){
            if(picType.equalsIgnoreCase("png")){
                res = XWPFDocument.PICTURE_TYPE_PNG;
            }else if(picType.equalsIgnoreCase("dib")){
                res = XWPFDocument.PICTURE_TYPE_DIB;
            }else if(picType.equalsIgnoreCase("emf")){
                res = XWPFDocument.PICTURE_TYPE_EMF;
            }else if(picType.equalsIgnoreCase("jpg") || picType.equalsIgnoreCase("jpeg")){
                res = XWPFDocument.PICTURE_TYPE_JPEG;
            }else if(picType.equalsIgnoreCase("wmf")){
                res = XWPFDocument.PICTURE_TYPE_WMF;
            }
        }else {
            res = XWPFDocument.PICTURE_TYPE_JPEG;
        }
        return res;
    }

    private static void createDefaultHeader(XWPFDocument docx, String text) throws IOException, XmlException{
        CTP ctp = CTP.Factory.newInstance();
        XWPFParagraph paragraph = new XWPFParagraph(ctp, docx);
        ctp.addNewR().addNewT().setStringValue(text);
        ctp.addNewR().addNewT().setSpace(SpaceAttribute.Space.PRESERVE);
        CTSectPr sectPr = docx.getDocument().getBody().isSetSectPr() ? docx.getDocument().getBody().getSectPr() : docx.getDocument().getBody().addNewSectPr();
        XWPFHeaderFooterPolicy policy = new XWPFHeaderFooterPolicy(docx, sectPr);
        XWPFHeader header = policy.createHeader(STHdrFtr.DEFAULT, new XWPFParagraph[] { paragraph });
        header.setXWPFDocument(docx);
    }

    /**
     * 向Word中插入图片(仅支持png格式图片, 未完待续...)
     * @param imagePath 图片文件路径
     * @throws Exception
     */
    private static void writeImage(XWPFParagraph paragraph, String imagePath, Integer width) throws Exception {
        XWPFRun run = paragraph.createRun();
        BufferedImage image = getImgByFilePath(imagePath);
        int res=getPictureType(imagePath);
        int height;
        if (image == null) {
            width = width == null ? MAX_PAGE_IMG_WIDTH : width;
            height = width == null ? MAX_PAGE_IMG_WIDTH : width;
        } else {
            width = width == null ? image.getWidth() : width;
            BigDecimal originalWidth = new BigDecimal(image.getWidth());
            BigDecimal originalHeight = new BigDecimal(image.getHeight());
            height = originalHeight.multiply(new BigDecimal(width).divide(originalWidth,10,BigDecimal.ROUND_HALF_UP)).toBigInteger().intValue();
            if (width >= MAX_PAGE_IMG_WIDTH) {
                BigDecimal widthBigDecimal = new BigDecimal(width);
                BigDecimal heightBigDecimal = new BigDecimal(height);
                BigDecimal divide = new BigDecimal(MAX_PAGE_IMG_WIDTH).divide(widthBigDecimal,10,BigDecimal.ROUND_HALF_UP);
                width = widthBigDecimal.multiply(divide).toBigInteger().intValue();
                height = heightBigDecimal.multiply(divide).toBigInteger().intValue();
            }
        }
        run.addPicture(new FileInputStream(imagePath), res, "",
                Units.toEMU(width), Units.toEMU(height));
    }

    private static void setPAttr(XWPFParagraph paragraph, String content) {
        Map<String, String> attrMap = getFirstLabelStyle(content, "p");
        setPStyle(paragraph, attrMap);
    }

    private static Map<String, String> getFirstLabelStyle(String content, String labelName) {
        Pattern pattern = Pattern.compile(String.format("<%s.*?style=\"(.*?)\".*?>", labelName));
        Matcher matcher = pattern.matcher(content);
        String style = null;
        while (matcher.find()) {
            style = matcher.group(1).trim();
        }
        Map<String, String> attrMap = new HashMap<>();
        if (style != null) {
            String[] attrArr = style.split(";");
            for (String attr : attrArr) {
                String[] keyAndValue = attr.split(":");
                try {
                    attrMap.put(keyAndValue[0].trim(), keyAndValue[1].trim());
                }catch (Exception e){
                    continue;
                }
            }
        }
        return attrMap;
    }

    private static void setPStyle(XWPFParagraph paragraph, Map<String, String> attrMap) {
        String align = attrMap.get("text-align");
        String indent = attrMap.get("text-indent");
        // 对齐方式
        if (align != null) {
            switch (align.toLowerCase()) {
                case "left":
                    paragraph.setAlignment(ParagraphAlignment.LEFT);
                    break;
                case "center":
                    paragraph.setAlignment(ParagraphAlignment.CENTER);
                    break;
                case "right":
                    paragraph.setAlignment(ParagraphAlignment.RIGHT);
                    break;
                case "justify":
                    paragraph.setAlignment(ParagraphAlignment.BOTH);
            }
        } else {
            paragraph.setAlignment(ParagraphAlignment.LEFT);
        }
        // 缩进
        if (indent != null) {
            if (indent.contains("em")) {
                setTextIndent(paragraph, Integer.valueOf(indent.replaceAll("em", "")));
            }
        }
    }

    //设置行距
    private static void setPRowSpacing(XWPFParagraph titleParagraph, double rowSpace) {
        CTP ctp = titleParagraph.getCTP();
        CTPPr ppr = ctp.isSetPPr() ? ctp.getPPr() : ctp.addNewPPr();
        CTSpacing spacing = ppr.isSetSpacing() ? ppr.getSpacing() : ppr.addNewSpacing();
        spacing.setAfter(BigInteger.valueOf(0));
        spacing.setBefore(BigInteger.valueOf(0));
        //设置行距类型为 EXACT
        spacing.setLineRule(STLineSpacingRule.EXACT);
        //1磅数是20
        spacing.setLine(BigInteger.valueOf((int) (rowSpace * PER_POUND)));
    }


    static class TableInfo {
        private Integer start;
        private Integer end;
        private String html;

        public TableInfo(Integer start, Integer end, String html) {
            this.start = start;
            this.end = end;
            this.html = html;
        }

        public Integer getStart() {
            return start;
        }

        public void setStart(Integer start) {
            this.start = start;
        }

        public Integer getEnd() {
            return end;
        }

        public void setEnd(Integer end) {
            this.end = end;
        }

        public String getHtml() {
            return html;
        }

        public void setHtml(String html) {
            this.html = html;
        }
    }

    static class LinkInfo {
        private Integer start;
        private Integer end;
        private String href;
        private String html;

        public LinkInfo(Integer start, Integer end, String href, String html) {
            this.start = start;
            this.end = end;
            this.href = href;
            this.html = html;
        }

        public Integer getStart() {
            return start;
        }

        public void setStart(Integer start) {
            this.start = start;
        }

        public Integer getEnd() {
            return end;
        }

        public void setEnd(Integer end) {
            this.end = end;
        }

        public String getHref() {
            return href;
        }

        public void setHref(String href) {
            this.href = href;
        }

        public String getHtml() {
            return html;
        }

        public void setHtml(String html) {
            this.html = html;
        }
    }

    static class LabelInfo {
        public LabelInfo(Integer start, Integer end, String html) {
            this.start = start;
            this.end = end;
            this.html = html;
        }

        private Integer start;
        private Integer end;
        private String html;

        public Integer getStart() {
            return start;
        }

        public void setStart(Integer start) {
            this.start = start;
        }

        public Integer getEnd() {
            return end;
        }

        public void setEnd(Integer end) {
            this.end = end;
        }

        public String getHtml() {
            return html;
        }

        public void setHtml(String html) {
            this.html = html;
        }
    }
}

