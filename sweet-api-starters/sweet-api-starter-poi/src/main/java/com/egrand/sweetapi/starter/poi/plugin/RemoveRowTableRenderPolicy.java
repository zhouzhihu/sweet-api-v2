package com.egrand.sweetapi.starter.poi.plugin;

import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.exception.RenderException;
import com.deepoove.poi.policy.RenderPolicy;
import com.deepoove.poi.template.ElementTemplate;
import com.deepoove.poi.template.run.RunTemplate;
import com.deepoove.poi.util.TableTools;
import org.apache.poi.xwpf.usermodel.*;

import java.util.List;

public class RemoveRowTableRenderPolicy implements RenderPolicy {
    @Override
    public void render(ElementTemplate eleTemplate, Object data, XWPFTemplate xwpfTemplate) {
        RunTemplate runTemplate = (RunTemplate) eleTemplate;
        XWPFRun run = runTemplate.getRun();
        try {
            run.setText("", 0);
            if (!TableTools.isInsideTable(run)) {
                throw new IllegalStateException(
                        "The template tag " + runTemplate.getSource() + " must be inside a table");
            }
            XWPFTableCell tagCell = (XWPFTableCell) ((XWPFParagraph) run.getParent()).getBody();
            XWPFTable table = tagCell.getTableRow().getTable();
            int templateRowIndex = getRowIndex(tagCell.getTableRow());
            int deleteRow = Integer.valueOf((String)data);
            int deleteCount = 0;
            for (int i = 0; i < deleteRow; i++) {
                int pos = (templateRowIndex + i) - deleteCount;
                if (table.removeRow(pos)) {
                    deleteCount ++;
                }
            }
        } catch (Exception e) {
            throw new RenderException("RemoveRowTableRenderPolicy for " + eleTemplate + "error: " + e.getMessage(), e);
        }
    }

    private int getRowIndex(XWPFTableRow row) {
        List<XWPFTableRow> rows = row.getTable().getRows();
        return rows.indexOf(row);
    }
}
