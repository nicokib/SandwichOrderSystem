package be.sos.config;

import java.nio.file.Path;
import java.nio.file.Paths;

public final class AppConfig {

    private final static String pathData  = "src/be/sos/data";

    private final Path pathSandwiches;
    private final Path pathTypeSandwiches;
    private final Path pathCourses;
    private final Path pathSessions;
    private final Path pathPersons;
    private final Path pathOrders;

    private AppConfig(Path pathSandwiches,
                      Path pathTypeSandwiches,
                      Path pathCourses,
                      Path pathSessions,
                      Path pathPersons,
                      Path pathOrders) {
        this.pathSandwiches = pathSandwiches;
        this.pathTypeSandwiches = pathTypeSandwiches;
        this.pathCourses = pathCourses;
        this.pathSessions = pathSessions;
        this.pathPersons = pathPersons;
        this.pathOrders = pathOrders;
    }

    public static AppConfig load() {
        // Peut venir d'un fichier .properties, d'une variable d'env, ou d'une valeur par défaut
        Path pathSandwiches = Paths.get(pathData + "/" + "sandwiches.csv");
        Path pathTypeSandwiches = Paths.get(pathData + "/" + "typeSandwiches.csv");
        Path pathCourses = Paths.get(pathData + "/" + "courses.csv");
        Path pathSessions = Paths.get(pathData + "/" + "sessions.csv");
        Path pathPersons = Paths.get(pathData + "/" + "persons.csv");
        Path pathOrders = Paths.get(pathData + "/" + "orders.ndjson");

        return new AppConfig(pathSandwiches,
                pathTypeSandwiches,
                pathCourses,
                pathSessions,
                pathPersons,
                pathOrders);
    }

    public static String getPathData() {
        return pathData;
    }

    public Path getPathSandwiches() {
        return pathSandwiches;
    }

    public Path getPathTypeSandwiches() {
        return pathTypeSandwiches;
    }

    public Path getPathCourses() {
        return pathCourses;
    }

    public Path getPathSessions() {
        return pathSessions;
    }

    public Path getPathPersons() {
        return pathPersons;
    }

    public Path getPathOrders() {
        return pathOrders;
    }
}