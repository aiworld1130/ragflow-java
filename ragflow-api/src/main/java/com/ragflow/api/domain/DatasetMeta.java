package com.ragflow.api.domain;

public class DatasetMeta {
    private String id;
    private String name;
    private String embeddingModel; // 兼容原接口字段（本阶段不做动态切换）

    public DatasetMeta() {
    }

    public DatasetMeta(String id, String name, String embeddingModel) {
        this.id = id;
        this.name = name;
        this.embeddingModel = embeddingModel;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmbeddingModel() {
        return embeddingModel;
    }

    public void setEmbeddingModel(String embeddingModel) {
        this.embeddingModel = embeddingModel;
    }
}

