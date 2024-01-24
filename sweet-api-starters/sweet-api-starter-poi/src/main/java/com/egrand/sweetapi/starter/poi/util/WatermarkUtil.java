package com.egrand.sweetapi.starter.poi.util;

import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ooxml.POIXMLDocumentPart.RelationPart;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFFactory;
import org.apache.poi.xwpf.usermodel.XWPFHeader;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRelation;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.openxmlformats.schemas.officeDocument.x2006.sharedTypes.STTrueFalse;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTHdrFtrRef;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPicture;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTR;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STHdrFtr;

import com.microsoft.schemas.office.office.CTLock;
import com.microsoft.schemas.vml.CTFill;
import com.microsoft.schemas.vml.CTGroup;
import com.microsoft.schemas.vml.CTShape;
import com.microsoft.schemas.vml.CTStroke;
import com.microsoft.schemas.vml.CTTextPath;
import com.microsoft.schemas.vml.STExt;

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
        for (int i = 0; i < headerList.size(); i++) {
            int zindex = -251645952 + i;

            XWPFHeader xwpfHeader = headerList.get(i);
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
            shape.setStyle("position:absolute;left:0pt;height:89.55pt;width:496.05pt;mso-position-horizontal:center;mso-position-horizontal-relative:margin;mso-position-vertical:center;mso-position-vertical-relative:margin;rotation:-2949120f;z-index:" + zindex + ";mso-width-relative:page;mso-height-relative:page;");
            shape.setFillcolor("#C0C0C0");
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
            textPath.setString(watermark);
            textPath.setStyle("font-family:宋体;font-size:89pt;v-same-letter-heights:f;v-text-align:center;");

            pict.set(group);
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
}
