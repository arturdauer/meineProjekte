package de.dauer.migration.renten.common.liquibase;

import de.dauer.migration.renten.antrag.business.exception.AntragException;
import liquibase.Liquibase;
import liquibase.integration.spring.Customizer;
import liquibase.integration.spring.SpringLiquibase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.sql.*;

/**
 * Liquibase Konfiguration für die ZPS und Camunda Datenbanken.
 */
@Configuration
@Slf4j
public class LiquibaseConfig {

    private static final String CAMUNDA_CHANGELOG =
            "classpath:org/camunda/bpm/engine/db/liquibase/camunda-changelog.xml";

    @Value("${spring.liquibase.enabled:false}")
    private boolean liquibaseEnabled;

    @Value("${spring.datasource.business.default-schema}")
    private String zpsDbSchema;

    @Value("${spring.liquibase.change-log}")
    private String zpsChangeLog;

    @Value("${spring.datasource.camunda.default-schema:#{null}}")
    private String camundaTablePrefix;

    /*
     * Liquibase Update für die ZPS Datenbank. Sobald man mehrere Liquibase Konfigs hat, müssen alle über Beans
     * implementiert werden.
     */
    @Bean
    public SpringLiquibase zpsLiquibase(final DataSource dataSource) {
        log.info("Liquibase Update ZPS ({}) wird ausgeführt", zpsDbSchema);

        // hier benötigen wir keine Hacks

        final SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(dataSource);
        liquibase.setLiquibaseSchema(zpsDbSchema);
        liquibase.setDefaultSchema(zpsDbSchema);
        liquibase.setChangeLog(zpsChangeLog);
        liquibase.setShouldRun(liquibaseEnabled);
        return liquibase;
    }

    @Bean
    public SpringLiquibase camundaLiquibase(@Qualifier("camundaBpmDataSource") final DataSource dataSource) {
        final String camundaDbSchema = getCamundaSchema();
        log.info("Liquibase Update Camunda ({}) wird ausgeführt", camundaDbSchema);

        final DataSource wrappedDataSource = new CamundaSchemaDataSourceDelegate(dataSource, camundaDbSchema);

        final SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(wrappedDataSource);
        liquibase.setLiquibaseSchema(camundaDbSchema);
        liquibase.setDefaultSchema(camundaDbSchema); // wird vom Customizer benötigt
        liquibase.setChangeLog(CAMUNDA_CHANGELOG);
//        liquibase.setCustomizer(new CamundaLiquibaseMigrator(wrappedDataSource));
        liquibase.setShouldRun(liquibaseEnabled);

        return liquibase;
    }

    private String getCamundaSchema() {
        if (camundaTablePrefix == null || camundaTablePrefix.isBlank()) {
            return null;
        }
        if (camundaTablePrefix.endsWith(".")) {
            return camundaTablePrefix.substring(0, camundaTablePrefix.length() - 1).toUpperCase();
        }
        return camundaTablePrefix.toUpperCase();
    }

    /**
     * Wrapper für eine {@link DataSource}, die jeder {@link Connection} das übergebene camundaSchema zuweist.
     *
     * <p>
     * Hintergrund: <br> Die Camunda-Liquibase-Changesets sind ohne Schema-Angabe und es gibt keine Möglichkeit dieses
     * zu setzen. Daher werden die Updates immer auf das Current-Schema ausgeführt (bei DB2 per default das User
     * Schema). Liquibase hat eigentlich das Property 'defaultSchema', was aber nicht funktioniert. Keine Ahnung warum,
     * aber es ist so. Es gibt dazu auch Tickets im liquibase github, aber behoben wurde das Problem noch nicht (das
     * Problem besteht wohl schon länger). Deswegen der Umweg über dieses DataSource-Delegate, das vorbei an Liquibase
     * auf jeder zurückgegebenen {@link Connection} das übergebene Camunda Schema setzt.
     * </p>
     * <p>
     * Die zurückgegebenen {@link Connection} Objekte über {@link #getConnection()}  und
     * {@link #getConnection(String, String)} sind immer Delegates vom Typ {@link AutoReorgConnectionDelegate}
     * </p>
     *
     * @implNote Diese Klasse sollte nur für die Camunda Liquibase Updates verwendet werden
     */
    private static class CamundaSchemaDataSourceDelegate extends DataSourceDelegate {

        private final String camundaSchema;

        public CamundaSchemaDataSourceDelegate(final DataSource delegate, final String camundaSchema) {
            super(delegate);
            this.camundaSchema = camundaSchema;
        }

        /**
         * Gibt eine {@link Connection} Delegate Objekt vom Typ {@link AutoReorgConnectionDelegate} zurück, die das
         * defaultSchema gesetzt hat.
         *
         * @return connection vom Typ {@link AutoReorgConnectionDelegate}
         * @throws SQLException pass-through vom Delegate
         */
        @Override
        public Connection getConnection() throws SQLException {
            final Connection connection = delegate.getConnection();
            connection.setSchema(camundaSchema);
            return new AutoReorgConnectionDelegate(connection);
        }

        /**
         * Gibt eine {@link Connection} Delegate Objekt vom Typ {@link AutoReorgConnectionDelegate} zurück, die das
         * defaultSchema gesetzt hat.
         *
         * @param username der Benutzername für die Verbindung
         * @param password das Passwort für die Verbindung
         * @return connection vom Typ {@link AutoReorgConnectionDelegate}
         * @throws SQLException pass-through vom Delegate
         */
        @Override
        public Connection getConnection(final String username, final String password) throws SQLException {
            final Connection connection = delegate.getConnection(username, password);
            connection.setSchema(camundaSchema);
            return new AutoReorgConnectionDelegate(connection);
        }
    }

    /**
     * Dieses {@link Connection} Delegate sollte nur für die Camunda Liquibase Updates verwendet werden. Sie prüft nach
     * jedem commit, ob ein REORG notwendig ist und führt dieses durch.
     * <p>
     * Die Camunda Liquibase Changesets liegen als SQL-Skripte vor. Sie führen keine REORGs durch und auch Liquibase
     * macht dies nicht automatisch. Daher muss sichergestellt werden, dass zwischen den Changesets ein REORG
     * stattfindet falls nötig. Alternativen wie bspw. Über {@link liquibase.changelog.visitor.ChangeExecListener} haben
     * nicht funktioniert (endete immer in einem Deadlock). Diese Implementierung ist nicht schön, nicht performant, die
     * REORG Prüfung wird auch öfter aufgerufen als nötig, aber sie funktioniert. Da Camunda Updates nicht häufig
     * vorkommen, sollte das verschmerzbar sein.
     * </p>
     *
     * @implNote Diese Klasse sollte nur für die Camunda Liquibase Updates verwendet werden
     */
    private static class AutoReorgConnectionDelegate extends ConnectionDelegate {
        public AutoReorgConnectionDelegate(final Connection delegate) {
            super(delegate);
        }

        @Override
        public void commit() throws SQLException {
            super.commit();
        }
    }

    /**
     * {@link Customizer} für die Migration nach Camunda Liquibase. Dieser Customizer aka Migrator tut nichts, außer
     * eine bestehende (nicht-Liuqibase) Camunda DB nach Liquibase zu migrieren. Er prüft, ob eine Migration
     * erforderlich ist und führt diese durch. Dieser Customizer wird ausgeführt, bevor das eigentliche Liquibase Update
     * gestartet wird.
     * <p>
     * Dieser Migrator unterscheidet dabei 3 Fälle:
     * <ul>
     *   <li>Liquibase bereits initialisiert: Der Migrator tut nichts, das eigentliche Liquibase Update wird
     *   fortgeführt</li>
     *   <li>Liquibase noch nicht initialisiert, keine Camunda Tabellen existent: Dies bedeutet, dass die Umgebung
     *   komplett neu from-scratch aufgebaut wird. Der Migrator tut nichts, das eigentliche Liquibase Update wird
     *   fortgeführt. Camunda wird von Beginn an mit Liquibase hochgezogen</li>
     *   <li>Liquibase noch nicht initialisiert, aber Camunda Tabellen existieren: Dies bedeutet, dass eine
     *   vorhanden Camunda Installation nach Liquibase migriert werden muss. In diesem Fall muss Liquibase
     *   initialisiert werden und das Changelog auf den aktuellen Camunda-Stand synchronisiert werden. Danach wird
     *   das eigentliche Liquibase Update fortgeführt</li>
     * </ul>
     * </p>
     *
     * @deprecated Dieser Customizer kann entfernt werden, sobald auf allen Umgebungen die Migration nach Liquibase
     * stattgefunden hat (Tabellen Databasechangelog und Databasechangeloglock existieren). Ab da kann das Liquibase
     * Update wie gewohnt stattfinden.
     */
//    @Deprecated(forRemoval = true)
//    private static class CamundaLiquibaseMigrator implements Customizer<Liquibase> {
//        // Camunda Tabelle, die die Camunda Versionen tracken
//        private static final String CAMUNDA_TABLENAME_ACT_GE_SCHEMA_LOG = "ACT_GE_SCHEMA_LOG";
//
//        private final DataSource dataSource;
//
//        private CamundaLiquibaseMigrator(final DataSource dataSource) {
//            this.dataSource = dataSource;
//        }
//
//        @Override
//        public void customize(final Liquibase liquibase) {
//            try {
//                if (istLiquibaseMigrationErforderlich(dataSource, liquibase)) {
//                    log.info("Liquibase Migration erforderlich. Starte den Vorgang.");
//
//                    final String tag = ermittleAktuelleCamundaVersion(dataSource);
//                    final String contexts = null;
//
//                    // synchronisiere das Changelog auf den aktuellen Camunda Stand
//                    liquibase.changeLogSync(tag, contexts);
//                    log.info("Liquibase Migration der Camunda-Datenbank auf Camunda Version {} erfolgreich " +
//                                     "durchgeführt.", tag);
//                }
//            } catch (final Exception e) {
//                throw new AntragException(e);
//            }
//        }
//
//        /**
//         * Prüft, ob eine Migration zu Liquibase erforderlich ist:
//         * <br>
//         * Liquibase nicht vorhanden, Camunda vorhanden: Migrations muss durchgeführt werden. Sonst nicht.
//         *
//         * @return true, falls eine Liquibase Migration der Camunda-Datenbank erforderlich ist, false, falls nicht.
//         */
//        private boolean istLiquibaseMigrationErforderlich(final DataSource dataSource, final Liquibase liquibase)
//                throws SQLException {
//
//            try (final Connection connection = dataSource.getConnection();
//                    final PreparedStatement statement = connection.prepareStatement(
//                            "SELECT count(*) FROM syscat.TABLES t WHERE t.TABNAME = ? AND t.TABSCHEMA = ?")) {
//
//                boolean changelogVorhanden = false;
//
//                final String databaseChangeLogTable = liquibase.getDatabase().getDatabaseChangeLogTableName();
//                final String schema = connection.getSchema();
//
//                // prüfe, ob die Liquibase Databasechangelog Tabelle existiert
//                statement.setString(1, databaseChangeLogTable);
//                statement.setString(2, schema);
//                try (final ResultSet changeLogResultSet = statement.executeQuery()) {
//                    if (changeLogResultSet.next()) {
//                        changelogVorhanden = changeLogResultSet.getInt(1) > 0;
//                    }
//                }
//
//                if (changelogVorhanden) {
//                    // keine Migration erforderlich, Liquibase ist bereits initialisiert
//                    return false;
//                }
//
//                boolean camundaActSchemaLogVorhanden = false;
//
//                // prüfe, ob die Camunda Tabelle ACT_GE_SCHEMA_LOG existiert
//                statement.setString(1, CAMUNDA_TABLENAME_ACT_GE_SCHEMA_LOG);
//                statement.setString(2, schema);
//                try (final ResultSet actSchemaResultSet = statement.executeQuery()) {
//                    if (actSchemaResultSet.next()) {
//                        camundaActSchemaLogVorhanden = actSchemaResultSet.getInt(1) > 0;
//                    }
//                }
//
//                // Wenn die Camunda Tabelle bereits existiert, dann ist eine Migration erforderlich.
//                // Wenn die Camunda Tabelle nicht existiert, dann ist keine Migration erforderlich, da Camunda dann
//                // from-scratch mit Liquibase neu hochgezogen wird.
//                return camundaActSchemaLogVorhanden;
//            }
//        }
//
//        private String ermittleAktuelleCamundaVersion(final DataSource dataSource) throws SQLException {
//            try (final Connection connection = dataSource.getConnection();
//                    final Statement statement = connection.createStatement();
//                    // @formatter:off
//                    final ResultSet resultSet = statement.executeQuery(
//                          // language=sql
//                          "SELECT max(t.version_) FROM %s t".formatted(CAMUNDA_TABLENAME_ACT_GE_SCHEMA_LOG)
//                    )
//                    // @formatter:on
//            ) {
//                String aktuelleVersion = null;
//                if (resultSet.next()) {
//                    aktuelleVersion = resultSet.getString(1);
//                }
//                return aktuelleVersion;
//            }
//        }
//    }
}
