package org.framefork.testing.hibernate.junit5;

import jakarta.persistence.EntityManager;
import org.framefork.testing.hibernate.AbstractPostgreSQLIntegrationTest;
import org.framefork.testing.hibernate.database.DatabaseKind;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;

import java.util.Properties;
import java.util.function.Consumer;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;

final class PostgreSQLIntegrationTestTest extends AbstractPostgreSQLIntegrationTest implements EntityRoundTripContract
{

    @Override
    protected Class<?>[] entities()
    {
        return new Class<?>[]{Book.class};
    }

    @Override
    protected void additionalProperties(final Properties properties)
    {
        properties.setProperty(BATCH_SIZE_SETTING, BATCH_SIZE);
    }

    @Override
    public <T> T returning(final Function<EntityManager, T> work)
    {
        return doInJPA(work);
    }

    @Override
    public void consuming(final Consumer<EntityManager> work)
    {
        doInJPA(work);
    }

    @Override
    public SessionFactory factory()
    {
        return sessionFactory();
    }

    @Override
    public DatabaseKind expectedKind()
    {
        return DatabaseKind.POSTGRESQL;
    }

    @Test
    void doInJPAAcceptsReturningAndVoidBlockLambdas()
    {
        var id = doInJPA(em -> {
            var book = new Book("Neuromancer");
            em.persist(book);
            return book.getId();
        });

        doInJPA(em -> {
            assertThat(em.find(Book.class, id).getTitle()).isEqualTo("Neuromancer");
        });
    }

}
