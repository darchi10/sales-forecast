package hr.java.salesforecast.repository;

import hr.java.salesforecast.model.Entity;

import java.util.List;

/**
 * Definira neke metode u radu s bazom podataka.
 * @param <T> Generička klasa koja označuje da svaka klasa koja implementira sučelje mora nasljeđivati
 *           <Code>Entity</Code>.
 */

public interface DatabaseRepositoryMethods <T extends Entity> {

    /**
     * Pronalazi entitet u bazi podataka pomoću njegovog id-a.
     * @param id Pomoću njega se traži entitet.
     * @return Vraća se entitet s navedenim id-om.
     */

    T findById(Long id);

    /**
     * Dohvaća sve objekte iz baze podataka.
     * @return Vraća pronađene objekte.
     */

    List<T> extractAllObjectsFromDatabase();

    /**
     * Sprema entitet na bazu podataka.
     * @param entity Entitet koji se sprema.
     */

    void saveObjectToDatabase(T entity);

}
