package sumdu.edu.ua.persistence.jdbc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;

public final class DbInit {

    private static final Logger log = LoggerFactory.getLogger(DbInit.class);

    private DbInit() {
    }

    public static void init() {
        run("schema.sql");
        if (isEmpty()) {
            run("data.sql");
            log.info("Added sample books");
        }
    }

    private static boolean isEmpty() {
        try (var c = Db.get(); var st = c.createStatement(); var rs = st.executeQuery("select count(*) from books")) {
            return rs.next() && rs.getLong(1) == 0;
        } catch (Exception e) {
            throw new RuntimeException("Can not check books table", e);
        }
    }

    private static void run(String file) {
        try (var c = Db.get(); var st = c.createStatement();
             var in = DbInit.class.getClassLoader().getResourceAsStream(file)) {
            if (in == null) {
                throw new IllegalStateException(file + " not found");
            }
            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            for (String cmd : sql.split(";")) {
                if (!cmd.isBlank()) {
                    st.execute(cmd);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Can not run " + file, e);
        }
    }
}
