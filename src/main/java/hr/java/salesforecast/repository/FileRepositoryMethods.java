package hr.java.salesforecast.repository;

import hr.java.salesforecast.model.Entity;

import java.util.List;

/**
 * Definira metoda u radu s datotekama.
 * @param <T> Generička klasa koja označuje da svaka klasa koja implementira sučelje mora nasljeđivati
 *           <Code>Entity</Code>.
 */

public interface FileRepositoryMethods<T extends Entity> {

    /**
     * Čita sve objekte iz datoteka.
     * @return Vraća pročitane objekte.
     */

    List<T> readFileObjects();

    /**
     * Sprema objekt na datoteku.
     * @param entity Objekt koji se sprema.
     */

    void saveObjectToFile(T entity);

}
