package com.example.magoze_app.model;

public class Chapter {
    private String id;
    private int chapterNumber;
    private String title;
    private double price;

    // Constructor mặc định (Firebase cần)
    public Chapter() {}

    // Constructor đầy đủ
    public Chapter(String id, int chapterNumber, String title, double price) {
        this.id = id;
        this.chapterNumber = chapterNumber;
        this.title = title;
        this.price = price;
    }

    // Getters và Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getChapterNumber() {
        return chapterNumber;
    }

    public void setChapterNumber(int chapterNumber) {
        this.chapterNumber = chapterNumber;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    // toString() để debug dễ dàng
    @Override
    public String toString() {
        return "Chapter{" +
                "id='" + id + '\'' +
                ", chapterNumber=" + chapterNumber +
                ", title='" + title + '\'' +
                ", price=" + price +
                '}';
    }
}
