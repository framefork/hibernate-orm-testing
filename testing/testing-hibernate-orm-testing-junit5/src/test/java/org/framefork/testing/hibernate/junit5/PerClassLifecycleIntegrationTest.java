package org.framefork.testing.hibernate.junit5;

import org.framefork.testing.hibernate.AbstractPostgreSQLIntegrationTest;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.TestInstance;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * With one test instance for the whole class, the base class still builds and closes a session factory for every test.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
final class PerClassLifecycleIntegrationTest extends AbstractPostgreSQLIntegrationTest
{

    private final List<SessionFactory> factories = new ArrayList<>();

    @Override
    protected Class<?>[] entities()
    {
        return new Class<?>[]{Book.class};
    }

    @RepeatedTest(2)
    void everyTestStartsOnAnEmptySchema()
    {
        factories.add(sessionFactory());

        long books = doInJPA(em -> {
            em.persist(new Book("Dune"));
            return em.createQuery("SELECT COUNT(b) FROM Book b", Long.class).getSingleResult();
        });
        assertThat(books).isEqualTo(1L);
    }

    @AfterAll
    void everyFactoryIsDistinctAndClosed()
    {
        assertThat(factories).hasSize(2).doesNotHaveDuplicates().allMatch(SessionFactory::isClosed);
    }

}
