package hr.java.salesforecast.recordlogger;

import hr.java.salesforecast.enums.AccountType;

import java.io.*;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

/**
 * Služi kao klasa pomoću koja zabilježava sve promjene koje su se dogodile u aplikaciji te ih zabilježava
 * u binarnu datoteku.
 */

public class ChangeRecordLogger implements Serializable {
    private String objectChanged;
    private String fieldChanged;
    private String oldValue;
    private String newValue;
    private AccountType accountType;
    private LocalDateTime timeOfChange;

    public ChangeRecordLogger () {}

    public ChangeRecordLogger(String objectChanged, String fieldChanged, String oldValue, String newValue,
                              AccountType accountType, LocalDateTime timeOfChange) {
        this.objectChanged = objectChanged;
        this.fieldChanged = fieldChanged;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.accountType = accountType;
        this.timeOfChange = timeOfChange;
    }

    public String getObjectChanged() {
        return objectChanged;
    }

    public void setObjectChanged(String objectChanged) {
        this.objectChanged = objectChanged;
    }

    public String getFieldChanged() {
        return fieldChanged;
    }

    public void setFieldChanged(String fieldChanged) {
        this.fieldChanged = fieldChanged;
    }

    public String getOldValue() {
        return oldValue;
    }

    public void setOldValue(String oldValue) {
        this.oldValue = oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }

    public LocalDateTime getTimeOfChange() {
        return timeOfChange;
    }

    public void setTimeOfChange(LocalDateTime timeOfChange) {
        this.timeOfChange = timeOfChange;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ChangeRecordLogger that = (ChangeRecordLogger) o;
        return Objects.equals(objectChanged, that.objectChanged) && Objects.equals(fieldChanged, that.fieldChanged) && Objects.equals(oldValue, that.oldValue) && Objects.equals(newValue, that.newValue) && accountType == that.accountType && Objects.equals(timeOfChange, that.timeOfChange);
    }

    @Override
    public int hashCode() {
        return Objects.hash(objectChanged, fieldChanged, oldValue, newValue, accountType, timeOfChange);
    }

    /**
     * Popunjuje podatke o promjeni koja se dogodila
     * @param objectChanged Objekt koji se mijenja
     * @param fieldChanged Polje unutar objekta koje se mijenja
     * @param oldValue Stara vrijednost polja
     * @param newValue Nova vrijednost polja
     * @param accountType Vrsta korisničkog računa koja je napravila promjenu
     * @param timeOfChange Vrijeme izvršenje promjene
     */

    public void setData(String objectChanged, String fieldChanged, String oldValue, String newValue,
                              AccountType accountType, LocalDateTime timeOfChange) {
        this.objectChanged = objectChanged;
        this.fieldChanged = fieldChanged;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.accountType = accountType;
        this.timeOfChange = timeOfChange;
    }

    /**
     * Provjerava da li se dogodila promjena tijekom mijenjanja objekta.
     * @return Vraća <Code>true</Code> ako se dogodila i <Code>false</Code> ako se nije dogodila promjena.
     */

    public boolean hasData() {
        return Optional.ofNullable(objectChanged).isPresent();
    }
}
