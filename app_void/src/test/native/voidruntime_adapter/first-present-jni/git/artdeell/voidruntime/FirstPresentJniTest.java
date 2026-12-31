package git.artdeell.voidruntime;

public final class FirstPresentJniTest {
    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void main(String[] args) {
        FakeActivity first = new FakeActivity();
        long firstGeneration = VoidRuntimeBridge.beginGameSession(first);
        require(firstGeneration > 0, "first game session was not registered");

        VoidRuntimeBridge.notifyFromWorker();
        require(first.callbackCount() == 1, "first successful presentation was not delivered");
        require(first.lastGeneration() == firstGeneration, "first callback carried the wrong generation");

        VoidRuntimeBridge.notifyFromWorker();
        require(first.callbackCount() == 1, "first presentation callback was delivered more than once");

        FakeActivity second = new FakeActivity();
        long secondGeneration = VoidRuntimeBridge.beginGameSession(second);
        require(secondGeneration > firstGeneration, "session generations did not increase");

        /* A late teardown from the old Activity must not clear the new session. */
        VoidRuntimeBridge.endGameSession(firstGeneration);
        VoidRuntimeBridge.notifyFromWorker();
        require(second.callbackCount() == 1, "new session did not receive its first presentation");
        require(second.lastGeneration() == secondGeneration, "new callback carried a stale generation");
        require(first.callbackCount() == 1, "old session received an extra callback");

        VoidRuntimeBridge.endGameSession(secondGeneration);
        VoidRuntimeBridge.notifyFromWorker();
        require(second.callbackCount() == 1, "callback fired after matching session teardown");

        System.out.println("VOID first-presentation JNI session, one-shot and worker-attach tests passed");
    }
}
