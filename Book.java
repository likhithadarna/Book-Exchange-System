
package com.bookexchange;

public class Book {

    private int ownerId;
    private String title;
    private String author;
    private String category;
    private String bookCondition;

    public Book(int ownerId, String title, String author,
                String category, String bookCondition) {

        this.ownerId = ownerId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.bookCondition = bookCondition;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getCategory() {
        return category;
    }

    public String getBookCondition() {
        return bookCondition;
    }
}
