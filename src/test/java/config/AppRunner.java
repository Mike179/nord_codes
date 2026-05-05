package config;

public class AppRunner {

    private static Process process;

    public static void start() throws Exception {
        process = new ProcessBuilder(
                "java",
                "-Dsecret=qazWSXedc",
                "-Dmock=" + TestConfig.MOCK_URL + "/",
                "-jar",
                "internal-0.0.1-SNAPSHOT.jar"
        ).start();
    }

    public static void stop() {
        if (process != null && process.isAlive()) {
            process.destroy();
        }
    }
}