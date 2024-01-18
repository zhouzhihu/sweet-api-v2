package com.egrand.sweetapi.starter.poi.plugin;

import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.exception.RenderException;
import com.deepoove.poi.policy.RenderPolicy;
import com.deepoove.poi.template.ElementTemplate;
import com.deepoove.poi.template.run.RunTemplate;
import com.deepoove.poi.xwpf.NiceXWPFDocument;
import com.egrand.sweetapi.starter.poi.util.WordUtil;
import org.apache.poi.xwpf.usermodel.*;

import java.util.Collections;

public class HtmlRenderPolicy implements RenderPolicy {

    @Override
    public void render(ElementTemplate eleTemplate, Object data, XWPFTemplate xwpfTemplate) {
        RunTemplate runTemplate = (RunTemplate) eleTemplate;
        XWPFRun run = runTemplate.getRun();
        try {
            run.setText("", 0);
            //NiceXWPFDocument document = new NiceXWPFDocument();
            WordUtil.dealHtmlContent(run.getParagraph(), xwpfTemplate.getXWPFDocument(), (String) data);
            run.addBreak();
            //xwpfTemplate.getXWPFDocument().merge(Collections.singletonList(document).iterator(), run);
        } catch (Exception e) {
            throw new RenderException("HtmlRenderPolicy for " + eleTemplate + "error: " + e.getMessage(), e);
        }
    }
}
