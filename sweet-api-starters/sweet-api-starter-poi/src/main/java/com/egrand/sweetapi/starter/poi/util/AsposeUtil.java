package com.egrand.sweetapi.starter.poi.util;

import com.aspose.words.*;
import java.util.Iterator;

public class AsposeUtil {

    /**
     * Html转为Word
     * @param html
     * @param filePath
     * @throws Exception
     */
    public static void html2Word(String html, String filePath) throws Exception {
        Document document = new Document();
        DocumentBuilder builder = new DocumentBuilder(document);
        builder.insertHtml(html);
        document.save(filePath, SaveFormat.DOCX);
    }

    /**
     * 向书签后插入文档
     * @param mainDocPath 主文档
     * @param tobeInsertedPath 拼接的文档
     * @param bookmark 书签
     */
    public static void insertDocument(String mainDocPath, String tobeInsertedPath, String bookmark) throws Exception {
        Document mainDoc = new Document(mainDocPath);
        Document tobeInserted = new Document(tobeInsertedPath);
        Document newDoc = insertDocument(mainDoc, tobeInserted, bookmark);
        newDoc.save(mainDocPath, SaveFormat.DOCX);
    }

    /**
     * 向书签后插入文档
     * @param mainDoc 主文档
     * @param tobeInserted 拼接的文档
     * @param bookmark 书签
     */
    private static Document insertDocument(Document mainDoc, Document tobeInserted, String bookmark)
            throws Exception {
        if (mainDoc == null) {
            return null;
        } else if (tobeInserted == null) {
            return mainDoc;
        } else {
            //构建新文档
            DocumentBuilder mainDocBuilder = new DocumentBuilder(mainDoc);
            if (bookmark != null && bookmark.length() > 0) {
                //获取到书签
                BookmarkCollection bms = mainDoc.getRange().getBookmarks();
                Bookmark bm = bms.get(bookmark);
                if (bm != null) {
                    mainDocBuilder.moveToBookmark(bookmark, true, false);
                    mainDocBuilder.writeln();
                    //获取到插入的位置
                    Node insertAfterNode = mainDocBuilder.getCurrentParagraph().getPreviousSibling();
                    insertDocument(insertAfterNode, mainDoc, tobeInserted);
                }
            } else {
                appendDoc(mainDoc, tobeInserted, true);
            }

            return mainDoc;
        }
    }

    /**
     * 指定位置插入文档
     * @param insertAfterNode 插入的位置
     * @param mainDoc 主文档
     * @param srcDoc 源文档
     */
    private static void insertDocument(Node insertAfterNode, Document mainDoc, Document srcDoc)
            throws Exception {
        if (insertAfterNode.getNodeType() != 8 & insertAfterNode.getNodeType() != 5) {
            throw new Exception("The destination node should be either a paragraph or table.");
        } else {
            CompositeNode dstStory = insertAfterNode.getParentNode();

            while (null != srcDoc.getLastSection().getBody().getLastParagraph()
                    && !srcDoc.getLastSection().getBody().getLastParagraph().hasChildNodes()) {
                srcDoc.getLastSection().getBody().getLastParagraph().remove();
            }

            NodeImporter importer = new NodeImporter(srcDoc, mainDoc, 1);
            int sectCount = srcDoc.getSections().getCount();

            for (int sectIndex = 0; sectIndex < sectCount; ++sectIndex) {
                Section srcSection = srcDoc.getSections().get(sectIndex);
                int nodeCount = srcSection.getBody().getChildNodes().getCount();

                for (int nodeIndex = 0; nodeIndex < nodeCount; ++nodeIndex) {
                    Node srcNode = srcSection.getBody().getChildNodes().get(nodeIndex);
                    Node newNode = importer.importNode(srcNode, true);
                    dstStory.insertAfter(newNode, insertAfterNode);
                    insertAfterNode = newNode;
                }
            }

        }
    }

    /**
     * 文档拼接
     * @param dstDoc 目标文档
     * @param srcDoc 源文档
     * @param includeSection
     */
    private static void appendDoc(Document dstDoc, Document srcDoc, boolean includeSection) throws Exception {
        if (includeSection) {
            Iterator<Section> var3 = srcDoc.getSections().iterator();
            while (var3.hasNext()) {
                Section srcSection = (Section) var3.next();
                Node dstNode = dstDoc.importNode(srcSection, true, 0);
                dstDoc.appendChild(dstNode);
            }
        } else {
            Node node = dstDoc.getLastSection().getBody().getLastParagraph();
            if (node == null) {
                node = new Paragraph(srcDoc);
                dstDoc.getLastSection().getBody().appendChild(node);
            }

            if (node.getNodeType() != 8 & node.getNodeType() != 5) {
                throw new Exception("Use appendDoc(dstDoc, srcDoc, true) instead of appendDoc(dstDoc, srcDoc, false)");
            }

            insertDocument(node, dstDoc, srcDoc);
        }
    }


}
