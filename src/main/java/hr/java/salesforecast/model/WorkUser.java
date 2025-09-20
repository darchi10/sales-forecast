package hr.java.salesforecast.model;

import hr.java.salesforecast.enums.AccountType;

import java.util.Objects;

/**
 * Predstavlja vrstu korisnika koji radi za određenu tvrtku te ima pristup određenim podatcima za svoju tvrtku.
 */

public class WorkUser extends User{

    private Company<Product> company;

    public WorkUser(Long id, String username, String password, AccountType role, Company<Product> company) {
        super(id, username, password, role);
        this.company = company;
    }

    public WorkUser(String username, String password, AccountType role, Company<Product> company) {
        super(username, password, role);
        this.company = company;
    }

    public WorkUser(String username, String password, AccountType role) {
        super(username, password, role);
    }

    public Company<Product> getCompany() {
        return company;
    }

    public void setCompany(Company<Product> company) {
        this.company = company;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        WorkUser workUser = (WorkUser) o;
        return Objects.equals(company, workUser.company);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), company);
    }
}
