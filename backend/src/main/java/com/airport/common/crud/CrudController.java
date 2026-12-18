package com.airport.common.crud;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;
import java.util.Map;

/**
 * The 5 standard endpoints of a resource. A subclass only adds
 * @RestController and @RequestMapping("/api/...") and gives its service:
 *
 *   GET    /api/x          list (query parameters = filters)
 *   GET    /api/x/{id}     one element
 *   POST   /api/x          create  -> 201
 *   PUT    /api/x/{id}     update
 *   DELETE /api/x/{id}     delete  -> 204
 *
 * Spring reads the real request type (Q) from the subclass, so @Valid checks
 * the annotations of that DTO (@NotBlank, @Positive...).
 */
public abstract class CrudController<Q, R> {

    protected abstract CrudService<?, Q, R> service();

    @GetMapping
    public List<R> findAll(@RequestParam Map<String, String> filters) {
        return service().findAll(filters);
    }

    @GetMapping("/{id}")
    public R findById(@PathVariable Long id) {
        return service().findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public R create(@Valid @RequestBody Q request) {
        return service().create(request);
    }

    @PutMapping("/{id}")
    public R update(@PathVariable Long id, @Valid @RequestBody Q request) {
        return service().update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service().delete(id);
    }
}
