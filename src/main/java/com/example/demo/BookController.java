package com.example.demo;

import com.example.demo.db.Book;
import com.example.demo.db.BookRepository;
import com.example.demo.google.GoogleBook;
import com.example.demo.google.GoogleBookService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;

@RestController
public class BookController {
    private final BookRepository bookRepository;
    private final GoogleBookService googleBookService;

    @Autowired
    public BookController(BookRepository bookRepository, GoogleBookService googleBookService) {
        this.bookRepository = bookRepository;
        this.googleBookService = googleBookService;
    }

    @GetMapping("/books")
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @GetMapping("/google")
    public GoogleBook searchGoogleBooks(@RequestParam("q") String query,
                                        @RequestParam(value = "maxResults", required = false) Integer maxResults,
                                        @RequestParam(value = "startIndex", required = false) Integer startIndex) {
        return googleBookService.searchBooks(query, maxResults, startIndex);
    }
    public ResponseEntity<Book> addBookFromGoogle(@PathVariable String googleId){
        try {
            GoogleBook googleBook = googleBookService.getBookByID(googleId);
            if(googleBook==null || googleBook.items()==null || googleBook.items().isEmpty()){
                return ResponseEntity.badRequest().build();


            }

            GoogleBook.Item item = googleBook.items().get(0);
            if(item.volumeInfo()==null){
                return ResponseEntity.badRequest().build();
            }
            String id = item.id();
            String title = item.volumeInfo().title();
            String author = (item.volumeInfo().authors() != null && !item.volumeInfo().authors().isEmpty())
                    ? item.volumeInfo().authors().get(0):null;

            Integer pageCount = item.volumeInfo().pageCount();
            Book book = new Book(id,title,author,pageCount);
            Book saved = bookRepository.save(book);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        }
        catch (Exception e){
            return ResponseEntity.badRequest().build();
        }
    }























}
