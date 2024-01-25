package com.egrand.sweetapi.starter.poi.plugin;

import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.exception.RenderException;
import com.deepoove.poi.policy.RenderPolicy;
import com.deepoove.poi.template.ElementTemplate;
import com.deepoove.poi.template.run.RunTemplate;
import com.egrand.sweetapi.starter.poi.model.XWPFRunContext;
import org.apache.poi.xwpf.usermodel.XWPFRun;

import java.util.function.Function;

/**
 * 空渲染，由回调函数来进行填充
 */
public class BlankRenderPolicy implements RenderPolicy {
    /**
     * 回调函数
     */
    private Function<XWPFRunContext, Object> callback;

    @Override
    public void render(ElementTemplate eleTemplate, Object data, XWPFTemplate xwpfTemplate) {
        RunTemplate runTemplate = (RunTemplate) eleTemplate;
        XWPFRun run = runTemplate.getRun();
        try {
            run.setText("", 0);
            if (null != this.callback)
                this.callback.apply(new XWPFRunContext(run));
        } catch (Exception e) {
            throw new RenderException("BlankRenderPolicy for " + eleTemplate + "error: " + e.getMessage(), e);
        }
    }

    public BlankRenderPolicy callback(Function<XWPFRunContext, Object> function) {
        this.callback = function;
        return this;
    }
}
