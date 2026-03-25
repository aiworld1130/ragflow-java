package com.ragflow.api.service;

import com.ragflow.api.common.IdUtil;
import com.ragflow.api.domain.DatasetMeta;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DatasetService {

    private final Map<String, DatasetMeta> datasetById = new ConcurrentHashMap<>();

    public DatasetMeta create(String name, String embeddingModel) {
        String id = IdUtil.newId();
        DatasetMeta meta = new DatasetMeta(id, name, embeddingModel);
        datasetById.put(id, meta);
        return meta;
    }

    public DatasetMeta getOrThrow(String datasetId) {
        DatasetMeta meta = datasetById.get(datasetId);
        if (meta == null) {
            throw new IllegalArgumentException("Invalid Dataset ID");
        }
        return meta;
    }
}

