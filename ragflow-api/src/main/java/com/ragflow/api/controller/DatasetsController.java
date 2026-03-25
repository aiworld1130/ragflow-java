package com.ragflow.api.controller;

import com.ragflow.api.common.ApiKeyAuth;
import com.ragflow.api.common.ApiResponse;
import com.ragflow.api.domain.DatasetMeta;
import com.ragflow.api.service.DatasetService;
import com.ragflow.api.service.IngestionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/datasets")
public class DatasetsController {

    private final ApiKeyAuth apiKeyAuth;
    private final DatasetService datasetService;
    private final IngestionService ingestionService;

    public DatasetsController(ApiKeyAuth apiKeyAuth, DatasetService datasetService, IngestionService ingestionService) {
        this.apiKeyAuth = apiKeyAuth;
        this.datasetService = datasetService;
        this.ingestionService = ingestionService;
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> createDataset(@RequestBody CreateDatasetRequest req, HttpServletRequest request) {
        apiKeyAuth.validate(request);

        if (req == null || req.name == null || req.name.isBlank()) {
            throw new IllegalArgumentException("name is required");
        }

        DatasetMeta meta = datasetService.create(req.name.trim(), req.embedding_model);
        return ApiResponse.ok(Map.of(
                "id", meta.getId(),
                "name", meta.getName()
        ));
    }

    @PostMapping(value = "/{dataset_id}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<List<Map<String, Object>>> uploadDocuments(@PathVariable("dataset_id") String datasetId,
                                                                     @RequestParam(value = "file", required = false) List<MultipartFile> files,
                                                                     HttpServletRequest request) {
        apiKeyAuth.validate(request);
        datasetService.getOrThrow(datasetId);

        if (files == null || files.isEmpty()) {
            throw new IllegalArgumentException("No file part!");
        }

        List<Map<String, Object>> docs = ingestionService.ingest(datasetId, files);
        return ApiResponse.ok(docs);
    }

    public static class CreateDatasetRequest {
        public String name;
        public String embedding_model;
    }
}

