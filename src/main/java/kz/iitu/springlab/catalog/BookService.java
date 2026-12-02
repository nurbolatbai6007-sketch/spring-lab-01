package kz.iitu.springlab.catalog;

import kz.iitu.springlab.web.dto.BookMapper;
import kz.iitu.springlab.web.dto.BookResponse;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@CacheConfig(cacheNames = "books")
public class BookService {

    private final BookRepository repository;
    private final BookMapper mapper;

    public BookService(BookRepository repository, BookMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<Book> findAll(String author) {
        List<Book> all = repository.findAll();
        if (author == null || author.isBlank()) {
            return all;
        }
        return all.stream()
                .filter(b -> b.getAuthor() != null
                        && b.getAuthor().getName() != null
                        && b.getAuthor().getName().toLowerCase().contains(author.toLowerCase()))
                .toList();
    }

    public Book findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
    }

    // Lab 13: the cached read. We cache the DTO (BookResponse), never the entity.
    @Cacheable(key = "#id", unless = "#result == null")
    @Transactional(readOnly = true)
    public BookResponse byId(Long id) {
        return mapper.toResponse(findById(id));
    }

    // create() is used for new books AND for updates (PUT).
    // For an update the book already has an id, so we evict it from the cache.
    @CacheEvict(key = "#book.id", condition = "#book.id != null")
    public Book create(Book book) {
        if (book.getId() == null) {
            boolean exists = repository.findAll().stream()
                    .anyMatch(b -> b.getTitle().equalsIgnoreCase(book.getTitle())
                            && b.getAuthor() != null && book.getAuthor() != null
                            && b.getAuthor().getName() != null && book.getAuthor().getName() != null
                            && b.getAuthor().getName().equalsIgnoreCase(book.getAuthor().getName()));
            if (exists) {
                throw new DuplicateTitleException(book.getTitle());
            }
        }
        return repository.save(book);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @CacheEvict(key = "#id")
    public boolean delete(Long id) {
        if (!repository.existsById(id)) return false;
        repository.deleteById(id);
        return true;
    }

    public BookStats stats() {
        List<Book> all = repository.findAll();
        if (all.isEmpty()) {
            return new BookStats(0, 0, 0);
        }
        int earliest = all.stream().mapToInt(Book::getYear).min().orElse(0);
        int latest   = all.stream().mapToInt(Book::getYear).max().orElse(0);
        return new BookStats(all.size(), earliest, latest);
    }

    public Page<Book> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<Book> findByGenre(Genre genre, Pageable pageable) {
        return repository.findByGenre(genre, pageable);
    }
}