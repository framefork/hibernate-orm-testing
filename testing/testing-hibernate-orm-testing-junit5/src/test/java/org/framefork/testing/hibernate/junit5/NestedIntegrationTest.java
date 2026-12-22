package org.framefork.testing.hibernate.junit5;

import org.framefork.testing.hibernate.AbstractPostgreSQLIntegrationTest;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.RepeatedTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The base class builds the session factory before the {@code @BeforeEach} methods of the test class, and once per test of a {@code @Nested} class.
 */
final class NestedIntegrationTest extends AbstractPostgreSQLIntegrationTest
{

    private static SessionFactory previousFactory;

    @Override
    protected Class<?>[] entities()
    {
        return new Class<?>[]{Book.class};
    }

    @BeforeEach
    void persistBook()
    {
        doInJPA(em -> {
            em.persist(new Book("Dune"));
        });
    }

    @Nested
    final class InNestedClass
    {

        @BeforeEach
        void persistAnotherBook()
        {
            doInJPA(em -> {
                em.persist(new Book("Solaris"));
            });
        }

        @RepeatedTest(2)
        void everyTestGetsItsOwnFactoryAndSchema()
        {
            var titles = doInJPA(em -> {
                return em.createQuery("SELECT b.title FROM Book b ORDER BY b.id", String.class).getResultList();
            });
            assertThat(titles).containsExactly("Dune", "Solaris");

            assertThat(sessionFactory().isOpen()).isTrue();
            if (previousFactory != null) {
                assertThat(previousFactory.isClosed()).isTrue();
                assertThat(sessionFactory()).isNotSameAs(previousFactory);
            }
            previousFactory = sessionFactory();
        }

    }

}
