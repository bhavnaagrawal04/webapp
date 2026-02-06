package com.example.demo.dto;

public class QueryRequest {

    private String finalQuery;

    public QueryRequest(String finalQuery) {
        this.finalQuery = finalQuery;
    }

    public String getFinalQuery() {
        return finalQuery;
    }
}
