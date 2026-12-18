package com.airport.common.crud;

import com.airport.common.exception.ResourceNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * Base class for the services of simple resources (terminals, suppliers, warehouses...).
 *
 * It contains the code every resource repeats: list, read one, create, update, delete.
 * A subclass only says HOW to copy a request into an entity (apply) and an entity into
 * a response (toResponse). Business rules go in apply(), beforeDelete() or in extra methods.
 *
 * @param <E> JPA entity
 * @param <Q> request DTO (body of POST and PUT)
 * @param <R> response DTO (JSON sent to Angular)
 */
@Transactional(readOnly = true)
public abstract class CrudService<E, Q, R> {

    protected abstract JpaRepository<E, Long> repository();

    /** Name used in the 404 message: "Terminal 12 introuvable". */
    protected abstract String resourceName();

    protected abstract E newEntity();

    /** Copies the request into the entity and checks the business rules (throw BusinessRuleException). */
    protected abstract void apply(Q request, E entity);

    protected abstract R toResponse(E entity);

    /** Default order of the lists. */
    protected Sort sort() {
        return Sort.by("id");
    }

    /**
     * The list, optionally filtered by query parameters (?statut=OUVERT).
     * The default ignores the filters; a subclass overrides it to use them.
     */
    protected List<E> search(Map<String, String> filters) {
        return repository().findAll(sort());
    }

    public List<R> findAll(Map<String, String> filters) {
        return search(filters).stream().map(this::toResponse).toList();
    }

    public R findById(Long id) {
        return toResponse(findEntity(id));
    }

    public E findEntity(Long id) {
        return repository().findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(resourceName(), id));
    }

    @Transactional
    public R create(Q request) {
        E entity = newEntity();
        apply(request, entity);
        return toResponse(repository().save(entity));
    }

    @Transactional
    public R update(Long id, Q request) {
        E entity = findEntity(id);
        apply(request, entity);
        return toResponse(repository().save(entity));
    }

    /**
     * flush() sends the DELETE immediately: if another table still uses the row,
     * PostgreSQL refuses (foreign key) and GlobalExceptionHandler answers 409.
     */
    @Transactional
    public void delete(Long id) {
        E entity = findEntity(id);
        beforeDelete(entity);
        repository().delete(entity);
        repository().flush();
    }

    /** Hook for a rule like "a paid invoice cannot be deleted". */
    protected void beforeDelete(E entity) {
    }

    /** Loads an entity referenced by a request (terminalId, volId...), or answers 404. */
    protected static <T> T trouver(JpaRepository<T, Long> repository, Long id, String libelle) {
        if (id == null) {
            return null;
        }
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(libelle, id));
    }

    /** Id to exclude from an overlap check: the edited row, or -1 for a new row (no row has id -1). */
    protected static Long exclure(Long id) {
        return id == null ? -1L : id;
    }

    /** Small helper for filters: the value of a query parameter, or null if absent/blank. */
    protected static String filter(Map<String, String> filters, String key) {
        String value = filters == null ? null : filters.get(key);
        return value == null || value.isBlank() ? null : value.trim();
    }

    protected static Long filterLong(Map<String, String> filters, String key) {
        String value = filter(filters, key);
        try {
            return value == null ? null : Long.valueOf(value);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
