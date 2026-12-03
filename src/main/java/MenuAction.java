/**
 * Strategy for one menu option (Replace Conditional with Polymorphism).
 *
 * Each numbered option in a menu is a MenuAction object, looked up by its
 * number, instead of a case in a switch statement. Adding an option means
 * adding one entry, not editing several switches.
 */
@FunctionalInterface
public interface MenuAction {

    /**
     * Runs the option.
     *
     * @return true to show the account type menu again, false to leave it
     */
    boolean run();
}
