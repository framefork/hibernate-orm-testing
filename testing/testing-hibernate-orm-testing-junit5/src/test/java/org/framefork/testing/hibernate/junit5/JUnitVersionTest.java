package org.framefork.testing.hibernate.junit5;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Fails when dependency resolution moves this module off the oldest supported JUnit, because its other tests would still pass on a newer one.
 */
final class JUnitVersionTest
{

    @ParameterizedTest
    @CsvSource({
        "org.junit.jupiter.api.Test, 5.10.3",
        "org.junit.jupiter.engine.JupiterTestEngine, 5.10.3",
        "org.junit.platform.engine.TestEngine, 1.10.3",
        "org.junit.platform.launcher.Launcher, 1.10.3",
    })
    void testsRunOnTheOldestSupportedJUnit(final String className, final String expectedVersion) throws ClassNotFoundException
    {
        assertThat(Class.forName(className).getPackage().getImplementationVersion()).isEqualTo(expectedVersion);
    }

}
