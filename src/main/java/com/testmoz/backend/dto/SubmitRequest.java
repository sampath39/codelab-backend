package com.testmoz.backend.dto;

public class SubmitRequest {
    private Long questionId;
    private String language;
    private String code;

    public SubmitRequest() {}

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
}
