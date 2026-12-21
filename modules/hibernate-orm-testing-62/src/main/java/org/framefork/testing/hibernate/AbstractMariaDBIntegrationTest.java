package org.framefork.testing.hibernate;

import org.framefork.testing.hibernate.database.MariaDBTestDatabase;
import org.framefork.testing.hibernate.database.TestDatabase;

/**
 * {@link AbstractHibernateIntegrationTest} on the shared {@link MariaDBTestDatabase}.
 */
public abstract class AbstractMariaDBIntegrationTest extends AbstractHibernateIntegrationTest
{

    @Override
    protected TestDatabase database()
    {
        return MariaDBTestDatabase.shared();
    }

}
