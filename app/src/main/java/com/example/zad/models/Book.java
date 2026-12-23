package com.example.zad.models;
public class Book {
    private String bookId;
    private String title;
    private String courseCode;
    private String condition;
    private String description;
    private double price;
    private boolean isFree;
    private String coverImageUrl;
    private String sellerId;
    private String sellerEmail;
    private String sellerPhone;
    private long createdAt;

    public Book() {
    }

    public Book(String bookId, String title, String courseCode, String condition,
                String description, double price, boolean isFree, String coverImageUrl,
                String sellerId, String sellerEmail, String sellerPhone, long createdAt) {
        this.bookId = bookId;
        this.title = title;
        this.courseCode = courseCode;
        this.condition = condition;
        this.description = description;
        this.price = price;
        this.isFree = isFree;
        this.coverImageUrl = coverImageUrl;
        this.sellerId = sellerId;
        this.sellerEmail = sellerEmail;
        this.sellerPhone = sellerPhone;
        this.createdAt = createdAt;
    }

    public String getBookId() { return bookId; }
    public void setBookId(String bookId) { this.bookId = bookId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public boolean isFree() { return isFree; }
    public void setFree(boolean free) { isFree = free; }

    public String getCoverImageUrl() { return coverImageUrl; }
    public void setCoverImageUrl(String coverImageUrl) { this.coverImageUrl = coverImageUrl; }

    public String getSellerId() { return sellerId; }
    public void setSellerId(String sellerId) { this.sellerId = sellerId; }

    public String getSellerEmail() { return sellerEmail; }
    public void setSellerEmail(String sellerEmail) { this.sellerEmail = sellerEmail; }

    public String getSellerPhone() { return sellerPhone; }
    public void setSellerPhone(String sellerPhone) { this.sellerPhone = sellerPhone; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}