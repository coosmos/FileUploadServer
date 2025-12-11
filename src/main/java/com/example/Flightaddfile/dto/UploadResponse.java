package com.example.Flightaddfile.dto;

import java.util.ArrayList;
import java.util.List;

public class UploadResponse {

    private int total;
    private int saved;
    private int skippedDuplicates;
    private List<ErrorDetail> errors;

    public UploadResponse() {
        this.errors = new ArrayList<>();
    }

    public UploadResponse(int total, int saved, int skippedDuplicates, List<ErrorDetail> errors) {
        this.total = total;
        this.saved = saved;
        this.skippedDuplicates = skippedDuplicates;
        this.errors = errors != null ? errors : new ArrayList<>();
    }
    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getSaved() {
        return saved;
    }

    public void setSaved(int saved) {
        this.saved = saved;
    }

    public int getSkippedDuplicates() {
        return skippedDuplicates;
    }

    public void setSkippedDuplicates(int skippedDuplicates) {
        this.skippedDuplicates = skippedDuplicates;
    }

    public List<ErrorDetail> getErrors() {
        return errors;
    }

    public void setErrors(List<ErrorDetail> errors) {
        this.errors = errors;
    }
}