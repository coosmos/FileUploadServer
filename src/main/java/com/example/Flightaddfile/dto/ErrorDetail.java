package com.example.Flightaddfile.dto;

public class ErrorDetail {
    private int index;
    private String flightNumber;
    private String message;
    public ErrorDetail() {
    }
    public ErrorDetail(int index, String message) {
        this.index = index;
        this.message = message;
    }
    public ErrorDetail(int index, String flightNumber, String message) {
        this.index = index;
        this.flightNumber = flightNumber;
        this.message = message;
    }

    public int getIndex() {
        return index;
    }
    public void setIndex(int index) {
        this.index = index;
    }
    public String getFlightNumber() {
        return flightNumber;
    }
    public void setFlightNumber(String flightNumber) {
        this.flightNumber = flightNumber;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
}