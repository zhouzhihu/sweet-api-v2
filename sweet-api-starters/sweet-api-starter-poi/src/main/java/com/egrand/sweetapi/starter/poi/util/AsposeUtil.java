package com.egrand.sweetapi.starter.poi.util;

import com.aspose.words.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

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
     * Pdf转为Word
     * @param srcPath 源文件路径
     * @param destPath 转化后目标文件路径
     * @throws Exception
     */
    public static void pdf2Word(String srcPath, String destPath) throws Exception {
        com.aspose.pdf.Document pdfDocument = new com.aspose.pdf.Document(srcPath);
        pdfDocument.save(destPath, com.aspose.pdf.SaveFormat.DocX);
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
     * 向书签后插入文本
     * @param mainDocPath 主文档
     * @param text 拼接的文档
     * @param bookmark 书签
     */
    public static void insertText(String mainDocPath, String text, String bookmark, String signBookmark) throws Exception {
        Document mainDoc = new Document(mainDocPath);
        if (mainDoc != null && text != null && text.length() > 0 && bookmark != null && bookmark.length() > 0) {
            //构建新文档
            DocumentBuilder mainDocBuilder = new DocumentBuilder(mainDoc);
            //获取到书签
            BookmarkCollection bms = mainDoc.getRange().getBookmarks();
            Bookmark bm = bms.get(bookmark);
            if (bm != null) {
                mainDocBuilder.moveToBookmark(bookmark, true, false);
                if (signBookmark != null && signBookmark.length() > 0) {
                    mainDocBuilder.startBookmark(signBookmark);
                    mainDocBuilder.write(text);
                    mainDocBuilder.endBookmark(signBookmark);
                } else {
                    mainDocBuilder.write(text);
                }
                mainDocBuilder.insertParagraph();
                mainDoc.save(mainDocPath, SaveFormat.DOCX);
            }
        }
    }

    /**
     * 向书签后插入文本
     * @param mainDocPath 主文档
     * @param imagePath 图片文件路径
     * @param bookmark 书签
     */
    public static void insertImage(String mainDocPath, String imagePath, String bookmark) throws Exception {
        Document mainDoc = new Document(mainDocPath);
        if (mainDoc != null && imagePath != null && imagePath.length() > 0 && bookmark != null && bookmark.length() > 0) {
            //构建新文档
            DocumentBuilder mainDocBuilder = new DocumentBuilder(mainDoc);
            //获取到书签
            BookmarkCollection bms = mainDoc.getRange().getBookmarks();
            Bookmark bm = bms.get(bookmark);
            File imageFile = new File(imagePath);
            if (bm != null && imageFile.exists()) {
                mainDocBuilder.moveToBookmark(bookmark, true, false);
                boolean inline = bm.getBookmarkStart().getAncestor(Table.class) != null;
                if (inline) {
                    // 获取单元格的宽度和高度
                    double cellWidth = mainDocBuilder.getCellFormat().getWidth();
                    BufferedImage buff = ImageIO.read(imageFile);
                    mainDocBuilder.insertImage(buff, cellWidth, cellWidth / buff.getWidth() * buff.getHeight());
                } else {
                    mainDocBuilder.insertImage(Files.newInputStream(imageFile.toPath()));
                }
                mainDoc.save(mainDocPath, SaveFormat.DOCX);
            }
        }
    }

    /**
     * 获取书签所在页码
     * @throws Exception
     */
    public static Integer getBookmarkPageNumber(String mainDocPath, String bookmark) throws Exception {
        Document mainDoc = new Document(mainDocPath);
        if (mainDoc != null && bookmark != null && bookmark.length() > 0) {
            // 创建布局收集器
            LayoutCollector layoutCollector = new LayoutCollector(mainDoc);
            mainDoc.updatePageLayout();
            // 获取所有的书签
            BookmarkCollection bookmarks = mainDoc.getRange().getBookmarks();
            Bookmark bm = bookmarks.get(bookmark);
            if (bm != null) {
                return layoutCollector.getStartPageIndex(bm.getBookmarkStart());
            }
        }
        return null;
    }

    /**
     * 获取书签所在页码
     * @throws Exception
     */
    public static Map<String, Integer> getBookmarkPageNumber(String mainDocPath, java.util.List<String> bookmarkList) throws Exception {
        Document mainDoc = new Document(mainDocPath);
        Map<String, Integer> bookmarkPageMap = new HashMap<>();
        if (mainDoc != null && bookmarkList != null && bookmarkList.size() > 0) {
            // 创建布局收集器
            LayoutCollector layoutCollector = new LayoutCollector(mainDoc);
            mainDoc.updatePageLayout();
            // 获取所有的书签
            BookmarkCollection bookmarks = mainDoc.getRange().getBookmarks();
            for (String bookmark : bookmarkList) {
                Bookmark bm = bookmarks.get(bookmark);
                if (bm != null) {
                    bookmarkPageMap.put(bookmark, layoutCollector.getStartPageIndex(bm.getBookmarkStart()));
                }
            }
        }
        return bookmarkPageMap;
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
                    boolean inline = bm.getBookmarkStart().getAncestor(Table.class) != null;
                    double cellWidth = mainDocBuilder.getCellFormat().getWidth();
                    //获取到插入的位置
                    Node insertAfterNode = mainDocBuilder.getCurrentParagraph().getPreviousSibling();
                    insertDocument(insertAfterNode, mainDoc, tobeInserted, inline, cellWidth);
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
    private static void insertDocument(Node insertAfterNode, Document mainDoc, Document srcDoc, Boolean inline, double cellWidth)
            throws Exception {
        if (insertAfterNode.getNodeType() != 8 & insertAfterNode.getNodeType() != 5) {
            throw new Exception("The destination node should be either a paragraph or table.");
        } else {
            CompositeNode dstStory = insertAfterNode.getParentNode();

            while (null != srcDoc.getLastSection().getBody().getLastParagraph()
                    && !srcDoc.getLastSection().getBody().getLastParagraph().hasChildNodes()) {
                srcDoc.getLastSection().getBody().getLastParagraph().remove();
            }

            if (inline) {
                // 获取所有的表格,并设置自动调整为“根据窗口调整表格”
                NodeCollection tables = srcDoc.getChildNodes(NodeType.TABLE, true);
                for (Table table : (Iterable<Table>) tables) {
                    table.autoFit(AutoFitBehavior.AUTO_FIT_TO_WINDOW);
                }
                // 处理图片宽高
                NodeCollection shapes = srcDoc.getChildNodes(NodeType.SHAPE, true);
                for (Shape shape : (Iterable<Shape>) shapes) {
                    if(shape.getImageData() != null) {
                        shape.setWidth(cellWidth);
                        shape.setHeight((int) Math.floor(cellWidth / shape.getWidth() * shape.getHeight()) - 10);
                    }
                }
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

            insertDocument(node, dstDoc, srcDoc, false, 0);
        }
    }


}
