package de.dauer.migration.renten.common.liquibase;

import javax.sql.DataSource;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.logging.Logger;

/**
 * Diese Klasse ist eine Delegate für {@link DataSource}. Alle Aufrufe werden ungefiltert an das Delegate-Objekt
 * weitergeleitet mit Ausnahme der Methoden {@link #getConnection()} und {@link #getConnection(String, String)}. Diese
 * Methoden geben ein {@link Connection} Objekt vom Typ {@link ConnectionDelegate} zurück,
 */
class DataSourceDelegate implements DataSource {
    protected final DataSource delegate;

    public DataSourceDelegate(final DataSource delegate) {
        this.delegate = delegate;
    }

    @Override
    public Connection getConnection() throws SQLException {
        final Connection connection = delegate.getConnection();
        return new ConnectionDelegate(connection);
    }

    @Override
    public Connection getConnection(final String username, final String password) throws SQLException {
        final Connection connection = delegate.getConnection(username, password);
        return new ConnectionDelegate(connection);
    }

    @Override
    public PrintWriter getLogWriter() throws SQLException {
        return delegate.getLogWriter();
    }

    @Override
    public void setLogWriter(final PrintWriter out) throws SQLException {
        delegate.setLogWriter(out);
    }

    @Override
    public int getLoginTimeout() throws SQLException {
        return delegate.getLoginTimeout();
    }

    @Override
    public void setLoginTimeout(final int seconds) throws SQLException {
        delegate.setLoginTimeout(seconds);
    }

    @Override
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        return delegate.getParentLogger();
    }

    @Override
    public <T> T unwrap(final Class<T> iface) throws SQLException {
        return delegate.unwrap(iface);
    }

    @Override
    public boolean isWrapperFor(final Class<?> iface) throws SQLException {
        return delegate.isWrapperFor(iface);
    }
}
