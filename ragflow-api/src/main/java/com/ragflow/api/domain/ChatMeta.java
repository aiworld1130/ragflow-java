package com.ragflow.api.domain;

import java.util.List;

public class ChatMeta {
    private String id;
    private String name;
    private List<String> datasetIds;

    public ChatMeta() {
    }

    public ChatMeta(String id, String name, List<String> datasetIds) {
        this.id = id;
        this.name = name;
        this.datasetIds = datasetIds;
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

    public List<String> getDatasetIds() {
        return datasetIds;
    }

    public void setDatasetIds(List<String> datasetIds) {
        this.datasetIds = datasetIds;
    }
}

