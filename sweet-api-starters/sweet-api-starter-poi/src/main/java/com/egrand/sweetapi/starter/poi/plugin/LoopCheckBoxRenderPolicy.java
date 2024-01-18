package com.egrand.sweetapi.starter.poi.plugin;

import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.exception.RenderException;
import com.deepoove.poi.policy.RenderPolicy;
import com.deepoove.poi.template.ElementTemplate;
import com.deepoove.poi.template.run.RunTemplate;
import org.apache.poi.xwpf.usermodel.XWPFRun;

import java.util.List;

public class LoopCheckBoxRenderPolicy implements RenderPolicy {

    @Override
    public void render(ElementTemplate eleTemplate, Object data, XWPFTemplate xwpfTemplate) {
        RunTemplate runTemplate = (RunTemplate) eleTemplate;
        XWPFRun run = runTemplate.getRun();
        try {
            List<String> dataList = (List<String>)data;
            String text = run.getParagraph().getText();
            String tag = run.getText(0);
            int tagPos = text.indexOf(tag);
            if (-1 != tagPos) {
                String tmp = text.substring(tagPos + tag.length());
                boolean isCheck = false;
                for (int i = 0; i < dataList.size(); i++) {
                    if (tmp.startsWith(dataList.get(i))) {
                        isCheck = true;
                    }
                }
                if (isCheck) {
                    run.setText("☑", 0);
                    run.setFontFamily("Wingdings 2");

                } else {
                    run.setText("□", 0);
                    run.setFontFamily("Wingdings 2");
                }
            }
        } catch (Exception e) {
            throw new RenderException("LoopCheckBoxRenderPolicy for " + eleTemplate + "error: " + e.getMessage(), e);
        }
    }
}
