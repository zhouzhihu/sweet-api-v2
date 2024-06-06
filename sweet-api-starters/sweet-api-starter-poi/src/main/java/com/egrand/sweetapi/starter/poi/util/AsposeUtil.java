package com.egrand.sweetapi.starter.poi.util;

import cn.hutool.core.io.resource.ClassPathResource;
import cn.hutool.system.OsInfo;
import cn.hutool.system.SystemUtil;
import com.aspose.words.AutoFitBehavior;
import com.aspose.words.Bookmark;
import com.aspose.words.BookmarkCollection;
import com.aspose.words.CompositeNode;
import com.aspose.words.Document;
import com.aspose.words.DocumentBuilder;
import com.aspose.words.FontSettings;
import com.aspose.words.HeaderFooter;
import com.aspose.words.LayoutCollector;
import com.aspose.words.Node;
import com.aspose.words.NodeCollection;
import com.aspose.words.NodeImporter;
import com.aspose.words.NodeType;
import com.aspose.words.PageSetup;
import com.aspose.words.Paragraph;
import com.aspose.words.ParagraphFormat;
import com.aspose.words.SaveFormat;
import com.aspose.words.Section;
import com.aspose.words.Shape;
import com.aspose.words.Table;
import com.egrand.sweetapi.starter.poi.model.BookmarkText;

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
    public static void insertText(String mainDocPath, String text, boolean insertBlank, String bookmark, String signBookmark) throws Exception {
        Document mainDoc = new Document(mainDocPath);
        if (mainDoc != null && text != null && text.length() > 0 && bookmark != null && bookmark.length() > 0) {
            //构建新文档
            DocumentBuilder mainDocBuilder = new DocumentBuilder(mainDoc);
            //获取到书签
            BookmarkCollection bms = mainDoc.getRange().getBookmarks();
            Bookmark bm = bms.get(bookmark);
            if (bm != null) {
                mainDocBuilder.moveToBookmark(bookmark, true, false);
                if (insertBlank) {
                    mainDocBuilder.insertParagraph();
                }
                if (signBookmark != null && signBookmark.length() > 0) {
                    mainDocBuilder.startBookmark(signBookmark);
                    mainDocBuilder.write(text);
                    mainDocBuilder.endBookmark(signBookmark);
                } else {
                    mainDocBuilder.write(text);
                }
                if (insertBlank) {
                    mainDocBuilder.insertParagraph();
                }
                mainDoc.save(mainDocPath, SaveFormat.DOCX);
            }
        }
    }

    /**
     * 向书签后插入文本
     * @param mainDocPath 主文档
     * @param bookmarkTexts 书签插入文本集合
     */
    public static void insertBookmarkText(String mainDocPath, java.util.List<BookmarkText> bookmarkTexts) throws Exception {
        Document mainDoc = new Document(mainDocPath);
        if (mainDoc != null && bookmarkTexts != null && bookmarkTexts.size() > 0) {
            //构建新文档
            DocumentBuilder mainDocBuilder = new DocumentBuilder(mainDoc);
            //获取到书签
            BookmarkCollection bms = mainDoc.getRange().getBookmarks();
            for (BookmarkText bookmarkText : bookmarkTexts) {
                String bookmark = bookmarkText.getBookmark();
                Bookmark bm = bms.get(bookmark);
                if (bm != null) {
                    mainDocBuilder.moveToBookmark(bookmark, true, false);
                    mainDocBuilder.write(bookmarkText.getText());
                }
            }
            mainDoc.save(mainDocPath, SaveFormat.DOCX);
        }
    }

    /**
     * 向书签后插入文本
     * @param mainDocPath 主文档
     * @param imagePath 图片文件路径
     * @param bookmark 书签
     * @param scale 图片的缩放比例，例如：50 表示图片宽度缩放到原来的 50%，高度自动按比例调整
     */
    public static void insertImage(String mainDocPath, String imagePath, String bookmark, double scale) throws Exception {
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
                    if (scale >= 100) {
                        mainDocBuilder.insertImage(Files.newInputStream(imageFile.toPath()));
                    } else {
                        // 获取当前页面的宽度
                        PageSetup pageSetup = mainDocBuilder.getPageSetup();
                        double pageWidth = pageSetup.getPageWidth() - (pageSetup.getLeftMargin() + pageSetup.getRightMargin());
                        BufferedImage buff = ImageIO.read(imageFile);
                        mainDocBuilder.insertImage(buff, pageWidth * (scale / 100), pageWidth * (scale / 100) / buff.getWidth() * buff.getHeight());
                    }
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
            /**
             * Unix环境中的问题可能会发生，因为源文档中使用的字体在处理文档的环境中不可用。计算节点Aspose的页码。
             * 单词需要建立文档布局。在构建文档布局时，如果Aspe.Words找不到文档中使用的字体，请使用fonts are substituted。
             * 这可能导致布局差异，因为替换字体可能具有不同的字体度量。反过来，这可能导致LayoutCollector检测到不正确的页码。
             */
            OsInfo osInfo = SystemUtil.getOsInfo();
            if(osInfo.isLinux()) {
                FontSettings fontSettings = new FontSettings();
                ClassPathResource classPathResource = new ClassPathResource("fonts");
                fontSettings.setFontsFolder(classPathResource.getFile().getPath(), true);
                mainDoc.setFontSettings(fontSettings);
            }
            // 创建布局收集器
            LayoutCollector layoutCollector = new LayoutCollector(mainDoc);
            mainDoc.updatePageLayout();
            // 遍历所有段落并设置孤行控制、允许标点溢出边界，做此步骤是为了计算更精准
            for (Paragraph para : (Iterable<Paragraph>) mainDoc.getChildNodes(NodeType.PARAGRAPH, true)) {
                ParagraphFormat format = para.getParagraphFormat();
                format.setWidowControl(true); // 设置孤行控制
                format.setKeepWithNext(true); // 允许标点溢出边界
            }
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
            /**
             * Unix环境中的问题可能会发生，因为源文档中使用的字体在处理文档的环境中不可用。计算节点Aspose的页码。
             * 单词需要建立文档布局。在构建文档布局时，如果Aspe.Words找不到文档中使用的字体，请使用fonts are substituted。
             * 这可能导致布局差异，因为替换字体可能具有不同的字体度量。反过来，这可能导致LayoutCollector检测到不正确的页码。
             */
            OsInfo osInfo = SystemUtil.getOsInfo();
            if(osInfo.isLinux()) {
                FontSettings fontSettings = new FontSettings();
                ClassPathResource classPathResource = new ClassPathResource("fonts");
                fontSettings.setFontsFolder(classPathResource.getFile().getPath(), true);
                mainDoc.setFontSettings(fontSettings);
            }
            // 创建布局收集器
            LayoutCollector layoutCollector = new LayoutCollector(mainDoc);
            mainDoc.updatePageLayout();
            // 遍历所有段落并设置孤行控制、允许标点溢出边界，做此步骤是为了计算更精准
            for (Paragraph para : (Iterable<Paragraph>) mainDoc.getChildNodes(NodeType.PARAGRAPH, true)) {
                ParagraphFormat format = para.getParagraphFormat();
                format.setWidowControl(true); // 设置孤行控制
                format.setKeepWithNext(true); // 允许标点溢出边界
            }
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
     * 清理书签
     * @param mainDocPath
     * @param bookmarkList
     * @throws Exception
     */
    public static void clearBookmark(String mainDocPath, java.util.List<String> bookmarkList) throws Exception {
        Document mainDoc = new Document(mainDocPath);
        if (mainDoc != null) {
            // 获取所有的书签
            BookmarkCollection bookmarks = mainDoc.getRange().getBookmarks();
            if (bookmarkList == null) {
                for (Bookmark bm : bookmarks) {
                    if (bm != null) {
                        bm.remove();
                    }
                }
            } else {
                for (String bookmark : bookmarkList) {
                    Bookmark bm = bookmarks.get(bookmark);
                    if (bm != null) {
                        bm.remove();
                    }
                }
            }
            mainDoc.save(mainDocPath, SaveFormat.DOCX);
        }
    }

    /**
     * 清理页眉、页脚
     */
    public static void clearHeaderFooter(String mainDocPath, boolean clearHeader, boolean clearFooter) throws Exception {
        Document mainDoc = new Document(mainDocPath);
        if (mainDoc != null) {
            for (Section section : mainDoc.getSections()) {
                for (HeaderFooter headerFooter : section.getHeadersFooters()) {
                    if (clearHeader && headerFooter.isHeader()) {
                        headerFooter.remove();
                    }
                    if (clearFooter && !headerFooter.isHeader()) {
                        headerFooter.remove();
                    }
                }
            }
            mainDoc.save(mainDocPath, SaveFormat.DOCX);
        }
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
                    // mainDocBuilder.writeln();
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
