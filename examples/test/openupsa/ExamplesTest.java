package openupsa;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Small checks without external libraries. Run from the repository root. */
public final class ExamplesTest {

    private static final Path DATA = Path.of("examples", "data");

    public static void main(String[] args) throws Exception {
        parsesTheSampleCvn();
        ignoresLabelsInTheMiddleOfALine();
        rejectsACvnWithoutName();
        insertBindsEveryParameter();
        searchNeverJoinsTheValueToTheSql();
        sparqlQueryReachesTheServer();
        sparqlErrorIsReported();
        System.out.println("7 checks passed");
    }

    private static void parsesTheSampleCvn() throws IOException {
        Researcher r = new CvnTextParser().parse(Files.readString(DATA.resolve("cvn-sample.txt")));
        equal(new Researcher("Ana", "Ejemplo Prueba", "ana@example.org",
                "0000-0000-0000-0000", "00000000000", "X-0000-0000"), r);
    }

    private static void ignoresLabelsInTheMiddleOfALine() {
        Researcher r = new CvnTextParser().parse(
                "Cita con Nombre: Otra\r\n  Nombre: Ana\r\nApellidos: Ejemplo\r\nNombre: Segunda");
        equal("Ana", r.firstName());
        equal("", r.orcid());
    }

    private static void rejectsACvnWithoutName() {
        try {
            new CvnTextParser().parse("Apellidos: Ejemplo");
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("A CVN without a name should be rejected");
    }

    private static void insertBindsEveryParameter() throws Exception {
        FakeDatabase db = new FakeDatabase(List.of());
        new ResearcherRepository(db.connection())
                .save(new Researcher("Ana", "Ejemplo", "ana@example.org", "o", "s", "r"));
        int columns = db.sql.substring(db.sql.indexOf('('), db.sql.indexOf(')')).split(",").length;
        long placeholders = db.sql.chars().filter(c -> c == '?').count();
        equal((long) columns, placeholders);
        equal(List.of("Ana", "Ejemplo", "ana@example.org", "o", "s", "r"),
                new ArrayList<>(db.bound.values()));
    }

    private static void searchNeverJoinsTheValueToTheSql() throws Exception {
        String hostile = "x' OR '1'='1";
        FakeDatabase db = new FakeDatabase(List.of(List.of("Ana", hostile, "", "", "", "")));
        List<Researcher> found = new ResearcherRepository(db.connection()).findByLastName(hostile);
        equal(ResearcherRepository.FIND_BY_LAST_NAME, db.sql);
        equal(Map.of(1, hostile), db.bound);
        equal("Ana", found.get(0).firstName());
    }

    private static void sparqlQueryReachesTheServer() throws Exception {
        String query = Files.readString(DATA.resolve("projects.rq"));
        String[] received = new String[1];
        HttpServer server = server(200, "{\"results\":{}}", received);
        try {
            equal("{\"results\":{}}", new SparqlClient(address(server)).select(query));
            equal("query=" + query, URLDecoder.decode(received[0], StandardCharsets.UTF_8));
        } finally {
            server.stop(0);
        }
    }

    private static void sparqlErrorIsReported() throws Exception {
        HttpServer server = server(500, "error", new String[1]);
        try {
            new SparqlClient(address(server)).select("SELECT * WHERE { ?s ?p ?o }");
        } catch (IOException expected) {
            return;
        } finally {
            server.stop(0);
        }
        throw new AssertionError("An HTTP 500 should be reported");
    }

    private static HttpServer server(int status, String body, String[] received) throws IOException {
        HttpServer server = HttpServer.create(
                new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/sparql", exchange -> {
            received[0] = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start();
        return server;
    }

    private static URI address(HttpServer server) {
        return URI.create("http://" + server.getAddress().getAddress().getHostAddress()
                + ":" + server.getAddress().getPort() + "/sparql");
    }

    private static void equal(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("Expected <" + expected + "> but got <" + actual + ">");
        }
    }

    /** Records the SQL and bound values. It does not check SQL syntax like a real database would. */
    private static final class FakeDatabase {
        private final Iterator<List<String>> rows;
        private List<String> current;
        String sql;
        final Map<Integer, Object> bound = new TreeMap<>();

        FakeDatabase(List<List<String>> rows) {
            this.rows = rows.iterator();
        }

        Connection connection() {
            return fake(Connection.class, (name, a) -> {
                sql = (String) a[0];
                return fake(PreparedStatement.class, this::statement);
            });
        }

        private Object statement(String name, Object[] a) {
            return switch (name) {
                case "setString" -> {
                    bound.put((Integer) a[0], a[1]);
                    yield null;
                }
                case "executeUpdate" -> 1;
                case "executeQuery" -> fake(ResultSet.class, this::result);
                case "close" -> null;
                default -> throw new UnsupportedOperationException(name);
            };
        }

        private Object result(String name, Object[] a) {
            return switch (name) {
                case "next" -> {
                    boolean more = rows.hasNext();
                    current = more ? rows.next() : null;
                    yield more;
                }
                case "getString" -> current.get((Integer) a[0] - 1);
                case "close" -> null;
                default -> throw new UnsupportedOperationException(name);
            };
        }

        private interface Call {
            Object run(String name, Object[] args);
        }

        private static <T> T fake(Class<T> type, Call call) {
            return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                    (proxy, method, args) -> call.run(method.getName(), args)));
        }
    }
}
