package group13.model;

/** Base class of every account. Kişi 2 adds email, sellerStatus and the rest. */
public abstract class User {
    private final int id;
    private final String username;
    private String name;
    private String surname;

    /**
     * @param id       database id
     * @param username login name
     * @param name     first name
     * @param surname  last name
     */
    protected User(int id, String username, String name, String surname) {
        this.id = id;
        this.username = username;
        this.name = name;
        this.surname = surname;
    }

    /** @return database id */
    public int getId() { return id; }

    /** @return login name */
    public String getUsername() { return username; }

    /** @return first name */
    public String getName() { return name; }

    /** @param name new first name */
    public void setName(String name) { this.name = name; }

    /** @return last name */
    public String getSurname() { return surname; }

    /** @param surname new last name */
    public void setSurname(String surname) { this.surname = surname; }

    /** @return role label shown in menu headers */
    public abstract String getRoleName();

    @Override
    public String toString() {
        return getRoleName() + ": " + name + " " + surname;
    }
}
