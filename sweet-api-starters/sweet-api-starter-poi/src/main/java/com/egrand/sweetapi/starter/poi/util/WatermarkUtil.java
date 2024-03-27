package com.egrand.sweetapi.starter.poi.util;

import com.microsoft.schemas.office.office.CTLock;
import com.microsoft.schemas.vml.*;
import org.apache.poi.ooxml.POIXMLDocumentPart.RelationPart;
import org.apache.poi.xwpf.usermodel.*;
import org.openxmlformats.schemas.officeDocument.x2006.sharedTypes.STTrueFalse;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * 添加水印
 */
public class WatermarkUtil {

    public static void addWaterMark(XWPFDocument doc, String watermark) throws Exception {
        List<XWPFHeader> headerList = new ArrayList<>(doc.getHeaderList());

        // 1 获取章节对象CTSectPr
        List<CTSectPr> ctSectPrs = new ArrayList<>();
        // 1.1 body章节
        CTSectPr bodySectPr = doc.getDocument().getBody().getSectPr();
        ctSectPrs.add(bodySectPr);
        // 1.2 段落章节
        List<XWPFParagraph> paragraphs = doc.getParagraphs();
        for (XWPFParagraph xwpfParagraph : paragraphs) {
            CTPPr ctpPr = xwpfParagraph.getCTPPr();
            CTSectPr sectPr = ctpPr.getSectPr();
            if (sectPr == null) {
                continue;
            }
            ctSectPrs.add(sectPr);
        }

        // 2 补全章节中缺少的header
        for (CTSectPr sectPr : ctSectPrs) {
            int sizeOfHeaderReferenceArray = sectPr.sizeOfHeaderReferenceArray();
            if (sizeOfHeaderReferenceArray > 0) {
                continue;
            }
            XWPFHeader header = createHeader(doc);
            headerList.add(header);
            CTHdrFtrRef headerReference = sectPr.addNewHeaderReference();
            headerReference.setId(doc.getRelationId(header));
            headerReference.setType(STHdrFtr.DEFAULT);
        }

        // 3 设置水印
        String customText = watermark;
        customText = customText + repeatString(" ", 6);
        customText = repeatString(customText, 4);
        for (int i = 0; i < headerList.size(); i++) {
            int zindex = -251645952 + i;

            XWPFHeader xwpfHeader = headerList.get(i);
            int styleTop = 220;
            for (int j = 0; j < 4; j++) {
                XWPFParagraph paragraph = xwpfHeader.createParagraph();
                XWPFRun run = paragraph.createRun();
                CTR ctr = run.getCTR();
                CTPicture pict = ctr.addNewPict();

                CTGroup group = CTGroup.Factory.newInstance();
                CTShape shape = group.addNewShape();
                shape.setId("PowerPlusWaterMarkObject" + (i + 1));
                shape.setSpid("_x0000_s206" + +(i + 1));
                shape.setSpt(new Float("136"));
                shape.setType("#_x0000_t136");
                shape.setStyle(getShapeStyle(customText, styleTop * j, "-15", zindex));
                shape.setFillcolor("#dcdcdc");
                shape.setFilled(STTrueFalse.T);
                shape.setCoordsize("21600,21600");
                shape.setAdj("10800");

                CTFill fill = shape.addNewFill();
                fill.setOn(STTrueFalse.T);
                fill.setOpacity("32768f");
                fill.setFocussize("0,0");

                CTStroke stroke = shape.addNewStroke();
                stroke.setOn(STTrueFalse.F);

                CTLock lock = shape.addNewLock();
                lock.setExt(STExt.EDIT);
                lock.setAspectratio(STTrueFalse.T);

                CTTextPath textPath = shape.addNewTextpath();
                textPath.setOn(STTrueFalse.T);
                textPath.setFitpath(STTrueFalse.T);
                textPath.setTrim(STTrueFalse.T);
                textPath.setXscale(STTrueFalse.F);
                textPath.setString(customText);
                textPath.setStyle("font-family:宋体;font-size:30pt;v-same-letter-heights:f;v-text-align:center;");

                pict.set(group);
            }
        }
    }

    private static XWPFHeader createHeader(XWPFDocument doc) {
        int index = 1;
        for (RelationPart rp : doc.getRelationParts()) {
            if (rp.getRelationship().getRelationshipType().equals(XWPFRelation.HEADER.getRelation())) {
                index++;
            }
        }

        XWPFHeader header = (XWPFHeader) doc.createRelationship(XWPFRelation.HEADER, XWPFFactory.getInstance(), index);
        header.setXWPFDocument(doc);
        return header;
    }

    /**
     * 构建Shape的样式参数
     *
     * @param wotermark 水印文本
     * @return
     */
    private static String getShapeStyle(String wotermark, Integer styleTop, String styleRotation, int zIndex) {
        StringBuilder sb = new StringBuilder();
        sb.append("position: ").append("absolute"); // 文本path绘制的定位方式
        sb.append(";width: ").append(wotermark.length() * 30).append("pt"); // 计算文本占用的长度（文本总个数*单字长度）
        sb.append(";height: ").append(40).append("pt"); // 字体高度
        sb.append(";z-index: ").append(zIndex);
        sb.append(";mso-wrap-edited: ").append("f");
        sb.append(";margin-top: ").append(styleTop - 10).append("pt");
        sb.append(";mso-position-horizontal-relative: ").append("page");
        sb.append(";mso-position-vertical-relative: ").append("page");
        sb.append(";mso-position-vertical: ").append("left");
        sb.append(";mso-position-horizontal: ").append("left");
        sb.append(";rotation: ").append(styleRotation);
        return sb.toString();
    }

    /**
     * 将指定的字符串重复repeats次.
     *
     * @param pattern 字符串
     * @param repeats 重复次数
     * @return 生成的字符串
     */
    private static String repeatString(String pattern, int repeats) {
        StringBuilder buffer = new StringBuilder(pattern.length() * repeats);
        Stream.generate(() -> pattern).limit(repeats).forEach(buffer::append);
        return new String(buffer);
    }
}
