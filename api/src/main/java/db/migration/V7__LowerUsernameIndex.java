package db.migration;

import java.sql.Statement;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V7__LowerUsernameIndex extends BaseJavaMigration {

    @Override
    public void migrate(Context context) throws Exception {
        String databaseProductName = context.getConnection()
                .getMetaData()
                .getDatabaseProductName();

        if (!"PostgreSQL".equalsIgnoreCase(databaseProductName)) {
            return;
        }

        try (Statement statement = context.getConnection().createStatement()) {
            statement.execute("DROP INDEX IF EXISTS uk_user_account_username");
            statement.execute(
                    "CREATE UNIQUE INDEX uk_user_account_username "
                            + "ON user_account (LOWER(username))");
        }
    }
}
