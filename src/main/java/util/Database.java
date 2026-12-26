package util;

import java.sql.*;

public final class Database {
    private Database() {}
    public static Connection connect() throws Exception {
        String url=System.getenv("DB_URL");
        if(url==null || url.isBlank()) return localConnection();
        Class.forName(url.startsWith("jdbc:h2:")?"org.h2.Driver":"oracle.jdbc.OracleDriver");
        return DriverManager.getConnection(url,config("DB_USER"),config("DB_PASSWORD"));
    }

    // Separate from the WAR so publishing and restarting do not reset user data.
    private static synchronized Connection localConnection() throws Exception {
        Class.forName("org.h2.Driver");
        String url="jdbc:h2:"+System.getProperty("future.data","~/.future-debate/site").replace('\\', '/')+";MODE=Oracle";
        Connection c=DriverManager.getConnection(url,"future","");
        try(Statement st=c.createStatement()) {
            if(!exists(st,"MEMBERS")) {
                st.execute("RUNSCRIPT FROM 'classpath:/01_schema.sql' CHARSET 'UTF-8'");
                st.execute("RUNSCRIPT FROM 'classpath:/02_seed.sql' CHARSET 'UTF-8'");
            }
            if(!exists(st,"FILE_VERSIONS"))
                st.execute("RUNSCRIPT FROM 'classpath:/03_strategy.sql' CHARSET 'UTF-8'");
            if(Boolean.getBoolean("future.demo") && Boolean.getBoolean("future.local") &&
                    url.endsWith("/.local/demo;MODE=Oracle")) {
                try(ResultSet rs=st.executeQuery("SELECT id FROM members WHERE id=2 OR login_id='admin'")) {
                    if(!rs.next()) st.execute("RUNSCRIPT FROM 'classpath:/demo-only.sql' CHARSET 'UTF-8'");
                }
            }
            return c;
        } catch(Exception ex) {
            c.close();
            throw ex;
        }
    }

    private static boolean exists(Statement st,String table) throws SQLException {
        try(ResultSet rs=st.executeQuery("SELECT 1 FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA='PUBLIC' AND TABLE_NAME='"+table+"'")) {
            return rs.next();
        }
    }

    private static String config(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) throw new IllegalStateException(key+" is required");
        return value;
    }

}
