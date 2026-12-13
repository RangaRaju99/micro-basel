package com.baseltrack.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class RemoteDevelopmentAccessBootstrapTest {
    @Test
    void parsesSingleHostPostgresUrlAndIgnoresJdbcQueryOptions() {
        RemoteDevelopmentAccessBootstrap.DatabaseTarget target =
                RemoteDevelopmentAccessBootstrap.parseJdbcTarget(
                        "jdbc:postgresql://db.example.org:5442/baseltrack_dev?sslmode=require");

        assertEquals("db.example.org", target.host());
        assertEquals(5442, target.port());
        assertEquals("baseltrack_dev", target.database());
    }

    @Test
    void rejectsMalformedOrMultiHostPostgresUrls() {
        assertThrows(
                IllegalStateException.class,
                () -> RemoteDevelopmentAccessBootstrap.parseJdbcTarget(
                        "jdbc:postgresql://db-a.example.org,db-b.example.org/baseltrack"));
    }

    @Test
    void rejectsLoopbackTargetsForRemoteProvisioning() {
        assertThrows(
                IllegalStateException.class,
                () -> RemoteDevelopmentAccessBootstrap.requireRemoteHost("localhost"));
        assertThrows(
                IllegalStateException.class,
                () -> RemoteDevelopmentAccessBootstrap.requireRemoteHost("127.0.0.1"));
    }
}
