package ru.makasheva.bookdepository;

import android.content.Context;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BookLab {

    private static BookLab sBookLab;
    private List<Book> mBooks;

    private BookLab(Context context) {
        mBooks = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            Book book = new Book();
            book.setTitle("Книга " + i);
            book.setReaded(i % 2 == 0);
            mBooks.add(book);
        }
    }
    public void addBook(Book book) {
        mBooks.add(book);
    }

    // Шаг 1: Метод getBook(UUID id)
    public Book getBook(UUID id) {
        for (Book book : mBooks) {
            if (book.getId().equals(id)) {
                return book;
            }
        }
        return null;
    }

    // Исправлено: метод называется get() как в задании, но добавлен также getLab() для совместимости
    public static BookLab get(Context context) {
        if (sBookLab == null) {
            sBookLab = new BookLab(context.getApplicationContext());
        }
        return sBookLab;
    }


    // Добавлен метод getLab() для совместимости с вызовами BookLab.getLab(getActivity())
    public static BookLab getLab(Context context) {
        return get(context);
    }

    public List<Book> getBooks() {
        return mBooks;
    }
}