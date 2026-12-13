package openupsa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores and finds researchers. Values are always bound as parameters, never joined to the SQL.
 * The caller supplies the connection, so no credentials live in the code.
 */
public final class ResearcherRepository {

    static final String INSERT =
            "INSERT INTO researcher (first_name, last_name, email, orcid, scopus_id, researcher_id) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    static final String FIND_BY_LAST_NAME =
            "SELECT first_name, last_name, email, orcid, scopus_id, researcher_id "
            + "FROM researcher WHERE last_name = ? ORDER BY first_name";

    private final Connection connection;

    public ResearcherRepository(Connection connection) {
        this.connection = connection;
    }

    public void save(Researcher r) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setString(1, r.firstName());
            statement.setString(2, r.lastName());
            statement.setString(3, r.email());
            statement.setString(4, r.orcid());
            statement.setString(5, r.scopusId());
            statement.setString(6, r.researcherId());
            statement.executeUpdate();
        }
    }

    public List<Researcher> findByLastName(String lastName) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(FIND_BY_LAST_NAME)) {
            statement.setString(1, lastName);
            try (ResultSet rows = statement.executeQuery()) {
                List<Researcher> found = new ArrayList<>();
                while (rows.next()) {
                    found.add(new Researcher(
                            rows.getString(1), rows.getString(2), rows.getString(3),
                            rows.getString(4), rows.getString(5), rows.getString(6)));
                }
                return found;
            }
        }
    }
}
