package data.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;
import java.util.UUID;
import java.util.logging.Logger;

public class DatabaseUtils {
    // sample.db is the file name of the db
    // Sqlite databases are stored in a single file
    private static final String URL = "jdbc:sqlite:sample.db";
    private static final Logger LOGGER = Logger.getLogger(DatabaseUtils.class.getName());
    private static final String exceptionFormat = "exception in %s, message: %s, code: %s";
    private static Connection connection;

    public static Connection getConnection() {
        if (connection == null) {
            synchronized (DatabaseUtils.class) {
                if (connection == null) {
                    try {
                        connection = DriverManager.getConnection(URL);
                    } catch (SQLException e) {
                        handleSqlException("DatabaseUtils.getConnection", e, LOGGER);
                    }
                }
            }
        }
        return connection;
    }

    public static void handleSqlException(
        String method,
        SQLException e,
        Logger logger
    ) {
        logger.warning(String.format(exceptionFormat, method, e.getMessage(), e.getErrorCode()));
        throw new RuntimeException(e);
    }

    public static void seedDatabase() {
        try (
            Statement statement = getConnection().createStatement()
        ) {
            String sql = Files.readString(Paths.get("data.sql"));
            for (String sqlStatement : sql.split(";")) {
                if (!sqlStatement.trim().isEmpty()) {
                    if (sqlStatement.contains("'%UUID%'")) {
                        var uuid = UUID.randomUUID().toString();
                        var sqlStatementWithUUID = sqlStatement.replace("%UUID%", uuid);
                        statement.execute(sqlStatementWithUUID);
                    } else {
                        statement.execute(sqlStatement);
                    }
                }
            }
        } catch (SQLException e) {
            handleSqlException("DatabaseUtils.seedDatabase", e, LOGGER);
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
