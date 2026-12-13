package Business;

/**
 * Shared test fixture. {@link EcoSystem} is a singleton, so calling
 * {@link ConfigureASystem#configure()} twice in one test JVM would add a second
 * copy of the demo network. Every test that needs seeded data uses {@link #get()}.
 * Tests must not attach new networks, enterprises or organizations to this
 * shared system; build detached objects instead.
 *
 * @author Lee Wang
 */
public final class TestEcosystem {

    private static EcoSystem system;

    private TestEcosystem() {
    }

    /**
     * Returns the demo ecosystem, seeding it on first use.
     *
     * @return the seeded EcoSystem shared by all tests in this JVM
     */
    public static synchronized EcoSystem get() {
        if (system == null) {
            system = ConfigureASystem.configure();
        }
        return system;
    }
}
