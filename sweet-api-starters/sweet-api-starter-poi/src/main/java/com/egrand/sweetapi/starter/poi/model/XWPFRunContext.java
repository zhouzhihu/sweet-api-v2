package com.egrand.sweetapi.starter.poi.model;

import org.apache.poi.xwpf.usermodel.XWPFRun;

/**
 * 运行时上下文
 */
public class XWPFRunContext {

    private XWPFRun run;

    public XWPFRunContext(XWPFRun run) {
        this.run = run;
    }

    public XWPFRun getRun() {
        return run;
    }

    public void setRun(XWPFRun run) {
        this.run = run;
    }
}
