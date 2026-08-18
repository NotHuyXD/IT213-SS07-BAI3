package com.example.springai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EtlService {

    private final ChatClient chatClient;

    public EtlService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public record Transaction(String date, String merchant, Double amount, String category) {}
    public record FinancialReport(String consumerName, List<Transaction> transactions, Double totalSpent) {}

    public FinancialReport extractFinancialData(String unstructuredText) {
        String promptText = """
                Trích xuất thông tin giao dịch tài chính từ đoạn văn bản thô sau đây.
                Phân loại danh mục cho từng giao dịch (ví dụ: Ăn uống, Di chuyển, Mua sắm).
                Tính tổng số tiền đã chi tiêu.
                
                Văn bản thô:
                {text}
                """;

        return chatClient.prompt()
                .user(userSpec -> userSpec
                        .text(promptText)
                        .param("text", unstructuredText))
                .call()
                .entity(new ParameterizedTypeReference<FinancialReport>() {});
    }
}