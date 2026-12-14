package com.baseltrack.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;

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

    @Test
    void localTargetRequiresExplicitOptInAndStillRejectsWildcardHosts() {
        assertThrows(
                IllegalStateException.class,
                () -> RemoteDevelopmentAccessBootstrap.requireTargetHost("localhost", false));
        assertDoesNotThrow(
                () -> RemoteDevelopmentAccessBootstrap.requireTargetHost("localhost", true));
        assertDoesNotThrow(
                () -> RemoteDevelopmentAccessBootstrap.requireTargetHost("127.0.0.1", true));
        assertThrows(
                IllegalStateException.class,
                () -> RemoteDevelopmentAccessBootstrap.requireTargetHost("0.0.0.0", true));
    }

    @Test
    void applyRequiresExplicitCommandAndExactTarget() {
        DefaultApplicationArguments applyArguments =
                new DefaultApplicationArguments("--remote-development-bootstrap-apply");

        assertDoesNotThrow(() -> RemoteDevelopmentAccessBootstrap.validateApplyCommand(
                false,
                applyArguments,
                "db.example.org:5442/baseltrack_dev",
                "db.example.org:5442/baseltrack_dev"));
        assertThrows(
                IllegalStateException.class,
                () -> RemoteDevelopmentAccessBootstrap.validateApplyCommand(
                        false,
                        new DefaultApplicationArguments(),
                        "db.example.org:5442/baseltrack_dev",
                        "db.example.org:5442/baseltrack_dev"));
        assertThrows(
                IllegalStateException.class,
                () -> RemoteDevelopmentAccessBootstrap.validateApplyCommand(
                        false,
                        applyArguments,
                        "db.example.org:5442/baseltrack_dev",
                        "db.example.org:5432/baseltrack_dev"));
    }

    @Test
    void dryRunDoesNotRequireApplyArguments() {
        assertDoesNotThrow(() -> RemoteDevelopmentAccessBootstrap.validateApplyCommand(
                true, null, "db.example.org:5442/baseltrack_dev", ""));
    }
}
