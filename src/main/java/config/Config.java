package config;

public record Config(
        String botTokenApi
) {
    public Config {
        if (botTokenApi == null || botTokenApi.isBlank()) {
            throw new IllegalArgumentException("Токен не задан");
        }
    }
}
