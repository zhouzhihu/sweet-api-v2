package com.egrand.sweetapi.starter.poi.test;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class Test1 {
    public static void main(String[] args) throws IOException {
        XWPFDocument doc = new XWPFDocument(new FileInputStream("c:\\Document.docx"));
        List<XWPFParagraph> paragraphs = doc.getParagraphs();
        for (XWPFParagraph paragraph : paragraphs) {
            if (paragraph.getText().contains("Abc")) {
                XWPFTable table = doc.createTable(2, 1);
                XWPFParagraph newParagraph = doc.createParagraph();
                XWPFRun run = newParagraph.createRun();
                run.addBreak();
                break;
            }
        }
        doc.write(new FileOutputStream("c:\\Document1.docx"));
    }
}
