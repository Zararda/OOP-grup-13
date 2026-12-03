package group13.ui;

import group13.model.User;

/** Every menu screen implements this so MainMenu can start any of them the same way. */
public interface Menu {

    /**
     * Shows the menu and loops until the user goes back (0).
     *
     * @param user the logged-in user
     */
    void run(User user);
}
