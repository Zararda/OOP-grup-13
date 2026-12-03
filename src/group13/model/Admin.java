package group13.model;

/** The administrator. Can also do every Customer operation. */
public class Admin extends Customer {

    /**
     * @param id       database id
     * @param username login name
     * @param name     first name
     * @param surname  last name
     */
    public Admin(int id, String username, String name, String surname) {
        super(id, username, name, surname);
    }

    @Override
    public String getRoleName() { return "Admin"; }
}
