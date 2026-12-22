package team;

import java.sql.*;
import java.util.*;

public final class Store {
    private final Connection db;
    public Store(Connection db) { this.db = db; }

    public static Connection connect() throws Exception {
        Class.forName("oracle.jdbc.OracleDriver");
        return DriverManager.getConnection(config("DB_URL"),config("DB_USER"),config("DB_PASSWORD"));
    }

    private static String config(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) throw new IllegalStateException(key+" is required");
        return value;
    }

    private PreparedStatement prepare(String sql, Object... args) throws SQLException {
        PreparedStatement ps = db.prepareStatement(sql);
        for (int i=0; i<args.length; i++) ps.setObject(i+1,args[i]);
        return ps;
    }

    int run(String sql,Object... args) throws SQLException {
        try (PreparedStatement ps=prepare(sql,args)) { return ps.executeUpdate(); }
    }

    List<Map<String,Object>> rows(String sql,Object... args) throws SQLException {
        List<Map<String,Object>> result=new ArrayList<>();
        try (PreparedStatement ps=prepare(sql,args); ResultSet rs=ps.executeQuery()) {
            ResultSetMetaData meta=rs.getMetaData();
            while(rs.next()) {
                Map<String,Object> row=new LinkedHashMap<>();
                for(int i=1;i<=meta.getColumnCount();i++) {
                    Object value=rs.getObject(i);
                    if(value instanceof Number) value=((Number)value).intValue();
                    else if(value!=null) value=rs.getString(i);
                    row.put(meta.getColumnLabel(i).toLowerCase(Locale.ROOT),value);
                }
                result.add(row);
            }
        }
        return result;
    }

    Map<String,Object> one(String sql,Object... args) throws SQLException {
        List<Map<String,Object>> list=rows(sql,args);
        if(list.isEmpty()) throw new IllegalArgumentException("대상을 찾을 수 없거나 권한이 없습니다.");
        return list.get(0);
    }

    int number(String sql,Object... args) throws SQLException {
        return (int)one(sql,args).values().iterator().next();
    }

    int next() throws SQLException { return number("SELECT future_seq.NEXTVAL FROM dual"); }

    public Map<String,Object> snapshot(int uid) throws SQLException {
        Map<String,Object> out=new LinkedHashMap<>();
        boolean admin=false;
        if(uid!=0) {
            Map<String,Object> me=one("SELECT id,nickname,is_admin,login_id FROM members WHERE id=?",uid);
            out.put("me",me);
            admin=me.get("is_admin").equals(1);
        }
        out.put("predictions",rows("SELECT p.*, "+
            "(SELECT COUNT(*) FROM prediction_votes v WHERE v.pid=p.id AND choice=1) yes_count,"+
            "(SELECT COUNT(*) FROM prediction_votes v WHERE v.pid=p.id AND choice=2) no_count,"+
            "(SELECT choice FROM prediction_votes v WHERE v.pid=p.id AND member_id=?) mine FROM predictions p ORDER BY p.id DESC",uid));
        out.put("debates",rows("SELECT d.*,m.nickname,"+
            "(SELECT COUNT(*) FROM debate_votes v WHERE v.did=d.id AND choice=1) yes_count,"+
            "(SELECT COUNT(*) FROM debate_votes v WHERE v.did=d.id AND choice=2) no_count,"+
            "(SELECT choice FROM debate_votes v WHERE v.did=d.id AND member_id=?) mine,"+
            "(SELECT COUNT(*) FROM likes_debate l WHERE l.did=d.id) likes,"+
            "(SELECT COUNT(*) FROM likes_debate l WHERE l.did=d.id AND member_id=?) liked "+
            "FROM debates d JOIN members m ON m.id=d.author "+
            "WHERE d.state IN ('open','closed') OR d.author=? OR 1=? ORDER BY d.id DESC",uid,uid,uid,admin?1:0));
        out.put("speeches",rows("SELECT s.*,m.nickname FROM speeches s JOIN members m ON m.id=s.author ORDER BY round_no,side_no"));
        out.put("remarks",rows("SELECT r.*,m.nickname FROM remarks r JOIN members m ON m.id=r.author ORDER BY r.id DESC"));
        // 공개 팀장, 본인 신청, 승인된 같은 팀 명단만 제공
        out.put("teams",rows("SELECT t.*,m.nickname FROM teams t JOIN members m ON m.id=t.member_id JOIN debates d ON d.id=t.did "+
            "WHERE (t.grade='leader' AND (d.state IN ('open','closed') OR 1=?)) OR t.member_id=? OR EXISTS "+
            "(SELECT 1 FROM teams x WHERE x.did=t.did AND x.side_no=t.side_no AND x.member_id=? AND "+
            "(x.grade='leader' OR (x.grade='member' AND t.grade='member')))",admin?1:0,uid,uid));
        String access=" JOIN teams t ON t.did=a.did AND t.side_no=a.side_no JOIN debates d ON d.id=a.did "+
            "WHERE d.state IN ('open','closed') AND t.member_id=? AND t.grade IN ('leader','member') "+
            "AND (a.state<>'pending' OR t.grade='leader' OR a.author=t.member_id)";
        out.put("agendas",rows("SELECT a.*,m.nickname FROM agendas a JOIN members m ON m.id=a.author"+access+" ORDER BY a.id DESC",uid));
        out.put("posts",rows("SELECT p.*,m.nickname FROM posts p JOIN members m ON m.id=p.author JOIN agendas a ON a.id=p.aid"+access+" ORDER BY p.id DESC",uid));
        out.put("replies",rows("SELECT r.*,m.nickname FROM replies r JOIN members m ON m.id=r.author JOIN posts p ON p.id=r.post_id JOIN agendas a ON a.id=p.aid"+access+" ORDER BY r.id",uid));
        if(admin) out.put("users",rows("SELECT id,nickname FROM members WHERE pass_hash<>'disabled' ORDER BY id"));
        return out;
    }
}
