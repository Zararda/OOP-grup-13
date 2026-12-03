package group13.model;

/** A normal shopper. Seller and Admin extend it because they keep every Customer operation. */
public class Customer extends User {

    /**
     * @param id       database id
     * @param username login name
     * @param name     first name
     * @param surname  last name
     */
    public Customer(int id, String username, String name, String surname) {
        super(id, username, name, surname);
    }

    @Override
    public String getRoleName() { return "Customer"; }
}
