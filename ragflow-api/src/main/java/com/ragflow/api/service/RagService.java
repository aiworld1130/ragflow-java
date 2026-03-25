package com.ragflow.api.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class RagService {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    @Value("${ragflow.top-k:5}")
    private int topK;

    @Value("${spring.ai.openai.chat.options.model:}")
    private String model;

    public RagService(VectorStore vectorStore, ChatClient chatClient) {
        this.vectorStore = vectorStore;
        this.chatClient = chatClient;
    }

    public RagAnswer answerWithReference(List<String> datasetIds, String question) {
        List<Document> hits = retrieve(datasetIds, question);

        StringBuilder context = new StringBuilder();
        List<ReferenceChunk> referenceChunks = new ArrayList<>();
        for (Document d : hits) {
            String chunkText = d.getText();
            Map<String, Object> md = d.getMetadata();
            String chunkId = asString(md.get("chunk_id"));
            String docId = asString(md.get("doc_id"));
            String docName = asString(md.get("document_name"));

            if (chunkText != null && !chunkText.isBlank()) {
                context.append("[").append(chunkId).append("] ").append(chunkText).append("\n\n");
                referenceChunks.add(new ReferenceChunk(chunkId, docId, docName, chunkText));
            }
        }

        String prompt = """
                Use the following context to answer the user's question. If the context is insufficient, say you don't know.
                
                Context:
                %s
                
                Question:
                %s
                """.formatted(context, question);

        String answer = chatClient.prompt().user(prompt).call().content();
        return new RagAnswer(model == null || model.isBlank() ? "model" : model, answer, referenceChunks);
    }

    private List<Document> retrieve(List<String> datasetIds, String query) {
        String filterExpression;
        if (datasetIds == null || datasetIds.isEmpty()) {
            filterExpression = null;
        } else if (datasetIds.size() == 1) {
            filterExpression = "dataset_id == '" + datasetIds.get(0) + "'";
        } else {
            // Milvus boolean expression supports IN for metadata filters.
            String joined = datasetIds.stream()
                    .map(id -> "'" + id + "'")
                    .reduce((a, b) -> a + "," + b)
                    .orElse("");
            filterExpression = "dataset_id in [" + joined + "]";
        }

        SearchRequest.Builder builder = SearchRequest.builder()
                .query(query)
                .topK(topK);
        if (filterExpression != null) {
            builder.filterExpression(filterExpression);
        }
        return vectorStore.similaritySearch(builder.build());
    }

    private String asString(Object v) {
        return v == null ? "" : String.valueOf(v);
    }

    public record ReferenceChunk(String chunkId, String documentId, String documentName, String content) {
    }

    public record RagAnswer(String model, String answer, List<ReferenceChunk> referenceChunks) {
    }
}

