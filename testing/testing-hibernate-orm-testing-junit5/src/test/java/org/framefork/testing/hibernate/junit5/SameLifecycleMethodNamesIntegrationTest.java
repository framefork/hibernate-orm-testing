package org.framefork.testing.hibernate.junit5;

import org.framefork.testing.hibernate.AbstractPostgreSQLIntegrationTest;
import org.framefork.testing.hibernate.database.PostgreSQLTestDatabase;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

/**
 * A test class can declare its own {@code buildSessionFactory()} and {@code closeSessionFactory()}, and the base class still builds and closes its factory.
 * Before 5.11, JUnit skips a package-private lifecycle method of a superclass when a subclass in another package has a method of the same name.
 */
final class SameLifecycleMethodNamesIntegrationTest extends AbstractPostgreSQLIntegrationTest
{

    private static final List<SessionFactory> FACTORIES = new ArrayList<>();

    @Override
    protected Class<?>[] entities()
    {
        return new Class<?>[]{Book.class};
    }

    @BeforeEach
    void buildSessionFactory()
    {
        FACTORIES.add(sessionFactory());
    }

    @AfterEach
    void closeSessionFactory()
    {
        assertThat(FACTORIES).allMatch(SessionFactory::isOpen);
    }

    @Test
    void sessionFactoryExistsDuringTheTest() throws SQLException
    {
        assertThat(sessionFactory().isOpen()).isTrue();
        assertThat(bookTableExists()).isTrue();
    }

    @AfterAll
    static void sessionFactoryIsClosedAndSchemaDroppedAfterTheTest() throws SQLException
    {
        var tableExists = bookTableExists();
        assertSoftly(softly -> {
            softly.assertThat(FACTORIES).as("session factories").allMatch(SessionFactory::isClosed);
            softly.assertThat(tableExists).as("the table still exists").isFalse();
        });
    }

    private static boolean bookTableExists() throws SQLException
    {
        try (var connection = PostgreSQLTestDatabase.shared().dataSource().getConnection();
             var statement = connection.prepareStatement("SELECT to_regclass(?) IS NOT NULL")) {
            statement.setString(1, Book.TABLE_NAME);
            try (var result = statement.executeQuery()) {
                result.next();
                return result.getBoolean(1);
            }
        }
    }

}
