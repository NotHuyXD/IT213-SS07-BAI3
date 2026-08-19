package com.example.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DocumentIngestionService {

    @Autowired
    private VectorStore vectorStore;

    public void ingest(Resource resource) {
        // 1. Đọc tài liệu Markdown quy trình CRM
        MarkdownDocumentReader reader = new MarkdownDocumentReader(resource);
        List<Document> rawDocs = reader.read();

        // 2. Cấu hình TokenTextSplitter tối ưu:
        // - defaultChunkSize = 800 tokens: Đủ rộng để giữ trọn vẹn ngữ cảnh quy trình điều khoản CRM.
        // - minChunkSizeChars = 150: Loại bỏ các đoạn rác/nhiễu quá ngắn.
        // - minChunkLengthToEmbed = 10: Đảm bảo văn bản có đủ nội dung trước khi tạo vector embedding.
        // - maxNumChunks = 10000: Đảm bảo xử lý toàn bộ tài liệu 10,000 từ không bị giới hạn cắt ngang.
        // - keepSeparator = true: Giữ nguyên cấu trúc định dạng Markdown.
        // Tham số Overlap được tính toán ở mức 150-200 tokens (khoảng 15-20% chunkSize).
        TokenTextSplitter splitter = new TokenTextSplitter(800, 150, 10, 10000, true);
        List<Document> splitDocs = splitter.apply(rawDocs);

        // 3. Lưu danh sách các chunk đã tối ưu vào Vector Store
        vectorStore.accept(splitDocs);
    }
}