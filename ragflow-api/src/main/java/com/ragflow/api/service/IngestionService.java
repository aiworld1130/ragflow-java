package com.ragflow.api.service;

import com.ragflow.api.common.IdUtil;
import org.apache.tika.Tika;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class IngestionService {

    private final VectorStore vectorStore;
    private final Tika tika = new Tika();

    @Value("${ragflow.ingest.chunk-size-chars:2000}")
    private int chunkSizeChars;

    @Value("${ragflow.ingest.chunk-overlap-chars:200}")
    private int chunkOverlapChars;

    public IngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public List<Map<String, Object>> ingest(String datasetId, List<MultipartFile> files) {
        List<Map<String, Object>> result = new ArrayList<>();

        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                continue;
            }

            String docId = IdUtil.newId();
            String filename = file.getOriginalFilename() == null ? "unknown" : file.getOriginalFilename();
            String suffix = suffixOf(filename);
            String text;
            try {
                text = tika.parseToString(file.getInputStream());
            } catch (Exception e) {
                throw new IllegalArgumentException("Parse file failed: " + filename);
            }

            List<String> chunks = chunk(text);
            List<Document> docsToInsert = new ArrayList<>(chunks.size());
            for (int i = 0; i < chunks.size(); i++) {
                String chunkText = chunks.get(i);
                String chunkId = docId + "_" + i;
                Map<String, Object> metadata = new HashMap<>();
                metadata.put("dataset_id", datasetId);
                metadata.put("doc_id", docId);
                metadata.put("chunk_id", chunkId);
                metadata.put("chunk_index", i);
                metadata.put("document_name", filename);
                metadata.put("suffix", suffix);
                docsToInsert.add(new Document(chunkText, metadata));
            }

            if (!docsToInsert.isEmpty()) {
                vectorStore.add(docsToInsert);
            }

            Map<String, Object> docMeta = new HashMap<>();
            docMeta.put("id", docId);
            docMeta.put("dataset_id", datasetId);
            docMeta.put("name", filename);
            docMeta.put("location", filename);
            docMeta.put("type", "doc");
            docMeta.put("chunk_method", "naive");
            docMeta.put("suffix", suffix);
            docMeta.put("size", file.getSize());
            docMeta.put("run", "DONE");
            docMeta.put("chunk_count", chunks.size());
            result.add(docMeta);
        }

        return result;
    }

    private List<String> chunk(String text) {
        if (text == null) {
            return List.of();
        }
        String normalized = text.replace("\r\n", "\n").replace('\r', '\n').trim();
        if (normalized.isBlank()) {
            return List.of();
        }

        int step = Math.max(1, chunkSizeChars - chunkOverlapChars);
        List<String> chunks = new ArrayList<>();
        for (int start = 0; start < normalized.length(); start += step) {
            int end = Math.min(normalized.length(), start + chunkSizeChars);
            String part = normalized.substring(start, end).trim();
            if (!part.isBlank()) {
                chunks.add(part);
            }
            if (end >= normalized.length()) {
                break;
            }
        }
        return chunks;
    }

    private String suffixOf(String filename) {
        int idx = filename.lastIndexOf('.');
        if (idx < 0 || idx == filename.length() - 1) {
            return "";
        }
        return filename.substring(idx + 1);
    }
}

