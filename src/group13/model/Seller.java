package group13.model;

/** A Customer whose seller application the Admin approved. */
public class Seller extends Customer {

    /**
     * @param id       database id
     * @param username login name
     * @param name     first name
     * @param surname  last name
     */
    public Seller(int id, String username, String name, String surname) {
        super(id, username, name, surname);
    }

    @Override
    public String getRoleName() { return "Seller"; }
}
