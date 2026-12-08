package industries.angelic.angellib.compat;

/**
 * Lets chat screens that override GuiChat.keyTyped without calling super, such as Salutation's, still
 * run the HEAD hooks other mods put on it. The screen calls GuiChat.keyTyped between {@link #begin()}
 * and {@link #end()}. AngelLib's own HEAD hook runs after all the others: it calls {@link #reached()}
 * and cancels, so vanilla's key handling never runs. If another hook cancels first, the key was
 * consumed.
 */
public final class ChatKeyPassThrough {

    /** Injector order for the hooks that must run after every other HEAD hook. */
    public static final int LAST = 100_000;

    private static boolean pending;

    private ChatKeyPassThrough() {}

    public static void begin() {
        pending = true;
    }

    public static boolean isPending() {
        return pending;
    }

    public static void reached() {
        pending = false;
    }

    /** Returns true if a hook on GuiChat.keyTyped consumed the key. */
    public static boolean end() {
        boolean consumed = pending;
        pending = false;
        return consumed;
    }
}
