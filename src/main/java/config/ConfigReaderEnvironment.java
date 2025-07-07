package config;

public class ConfigReaderEnvironment implements ConfigReader {
    @Override
    public Config read() {
        String token = System.getenv("BotToken");
        return new Config(token);
    }
}
