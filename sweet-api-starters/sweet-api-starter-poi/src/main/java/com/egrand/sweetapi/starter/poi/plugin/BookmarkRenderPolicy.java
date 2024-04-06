package com.egrand.sweetapi.starter.poi.plugin;

import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.policy.RenderPolicy;
import com.deepoove.poi.template.ElementTemplate;
import com.deepoove.poi.template.run.RunTemplate;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.xmlbeans.XmlException;
import org.apache.xmlbeans.XmlOptions;
import org.apache.xmlbeans.XmlToken;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTP;

/**
 * 书签插件
 */
public class BookmarkRenderPolicy implements RenderPolicy {
    @Override
    public void render(ElementTemplate eleTemplate, Object data, XWPFTemplate template) {
        RunTemplate runTemplate = (RunTemplate) eleTemplate;
        XWPFRun run = runTemplate.getRun();
        XWPFParagraph paragraph = run.getParagraph();
        run.setText("", 0);
        // 创建包含书签标记的自定义XML
        String bookmarkStartXml = "<w:bookmarkStart xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:id=\"0\" w:name=\"" + (String) data + "\"/>";
        String bookmarkEndXml = "<w:bookmarkEnd xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\" w:id=\"0\"/>";

        // 将自定义XML插入到段落的CTP对象中
        CTP ctp = paragraph.getCTP();
        try {
            ctp.addNewBookmarkStart().set(XmlToken.Factory.parse(bookmarkStartXml, new XmlOptions().setLoadReplaceDocumentElement(null)));
            ctp.addNewBookmarkEnd().set(XmlToken.Factory.parse(bookmarkEndXml, new XmlOptions().setLoadReplaceDocumentElement(null)));
        } catch (XmlException e) {
            throw new RuntimeException(e);
        }
    }
}
