package org.framefork.testing.hibernate.database;

import org.mariadb.jdbc.MariaDbDataSource;
import org.testcontainers.containers.JdbcDatabaseContainer;
import org.testcontainers.mariadb.MariaDBContainer;
import org.testcontainers.utility.DockerImageName;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MariaDB in a container, with the data directory on tmpfs, because test data never needs to survive a restart.
 */
public final class MariaDBTestDatabase extends ContainerTestDatabase
{

    public static final String DEFAULT_IMAGE = "mariadb:11.8";

    private static final Map<String, MariaDBTestDatabase> INSTANCES = new ConcurrentHashMap<>();

    private final DockerImageName image;

    private MariaDBTestDatabase(final DockerImageName image)
    {
        this.image = image;
    }

    /**
     * Returns the JVM-wide database for {@link #DEFAULT_IMAGE}.
     */
    public static MariaDBTestDatabase shared()
    {
        return shared(DEFAULT_IMAGE);
    }

    /**
     * Returns the JVM-wide database for the given Docker image, for example {@code mariadb:12.3}.
     */
    public static MariaDBTestDatabase shared(final String image)
    {
        return INSTANCES.computeIfAbsent(image, name -> new MariaDBTestDatabase(DockerImageName.parse(name).asCompatibleSubstituteFor("mariadb")));
    }

    @Override
    public DatabaseKind kind()
    {
        return DatabaseKind.MARIADB;
    }

    @Override
    protected JdbcDatabaseContainer<?> createContainer()
    {
        var container = new MariaDBContainer(image);
        container.withDatabaseName("framefork");
        container.withUsername("framefork");
        container.withPassword("framefork");
        container.withTmpFs(Map.of("/var/lib/mysql", "rw"));
        return container;
    }

    @Override
    protected DataSource createDataSource(final JdbcDatabaseContainer<?> container)
    {
        try {
            var dataSource = new MariaDbDataSource(container.getJdbcUrl());
            dataSource.setUser(container.getUsername());
            dataSource.setPassword(container.getPassword());
            return dataSource;

        } catch (SQLException e) {
            throw new IllegalStateException("Could not configure the MariaDB data source for " + container.getJdbcUrl(), e);
        }
    }

    @Override
    public String toString()
    {
        return "MariaDBTestDatabase[" + image + "]";
    }

}
