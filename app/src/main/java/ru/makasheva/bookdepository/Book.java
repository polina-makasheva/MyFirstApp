package ru.makasheva.bookdepository;

import java.util.Date;
import java.util.UUID;

public class Book {
    private UUID mId;
    private String mTitle;
    private Date mDate;
    private boolean mReaded;

    // DAY 13: Добавлен конструктор с параметром UUID
    public Book() {
        this(UUID.randomUUID());
    }

    // DAY 13: Новый конструктор для восстановления из БД
    public Book(UUID id) {
        mId = id;
        mDate = new Date();
        mTitle = "";
    }

    public UUID getId() {
        return mId;
    }

    public String getTitle() {
        return mTitle;
    }

    public void setTitle(String title) {
        mTitle = title;
    }

    public Date getDate() {
        return mDate;
    }

    public void setDate(Date date) {
        mDate = date;
    }

    public boolean isReaded() {
        return mReaded;
    }

    public void setReaded(boolean readed) {
        mReaded = readed;
    }
}