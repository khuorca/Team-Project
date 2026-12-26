package team;
import dao.Store;
import service.Actions;

import org.junit.jupiter.api.Test;
import org.h2.tools.RunScript;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class FlowTest {
    private Store db;
    private int act(int uid,String op,String... params) throws Exception {
        Map<String,String> values=new HashMap<>();
        for(int i=0;i<params.length;i+=2) values.put(params[i],params[i+1]);
        return new Actions(db,uid,values).execute(op);
    }
    private int signup(String name) throws Exception {
        return act(0,"signup","login",name,"nickname",name,"password","test-only","confirm","test-only");
    }
    private int count(int uid,String key) throws Exception {
        return ((List<?>)db.snapshot(uid).get(key)).size();
    }
    @Test void localStartAndRestart(@org.junit.jupiter.api.io.TempDir Path temp) throws Exception {
        org.junit.jupiter.api.Assumptions.assumeTrue(System.getenv("DB_URL")==null);
        String data=System.getProperty("future.data"),local=System.getProperty("future.local");
        try {
            System.setProperty("future.data",temp.resolve(".local/site").toString());
            System.setProperty("future.local","true");
            try(Connection c=util.Database.connect()) {
                c.setAutoCommit(false);
                db=new Store(c);
                assertEquals(2,count(0,"predictions"));
                int admin=act(0,"login","login","admin","password","1234");
                assertEquals(1,db.number("SELECT is_admin FROM members WHERE id=?",admin));
                int first=signup("first");
                assertEquals(0,db.number("SELECT is_admin FROM members WHERE id=?",first));
                assertThrows(IllegalArgumentException.class,()->act(0,"signup","login","short","nickname","short","password","1234","confirm","1234"));
                act(first,"vote","pid","1","side","2");
                act(first,"request","pid","1","title","topic","body","test","side","1");
                assertEquals(3,count(admin,"debates"));
                act(admin,"approve","did",""+db.number("SELECT MAX(id) FROM debates"));
                c.commit();
            }
            try(Connection c=util.Database.connect()) {
                db=new Store(c);
                int second=signup("second");
                assertEquals(0,db.number("SELECT is_admin FROM members WHERE id=?",second));
                assertEquals(3,count(0,"debates"));
                assertEquals(1,db.number("SELECT COUNT(*) FROM prediction_votes"));
            }
        } finally {
            if(data==null) System.clearProperty("future.data"); else System.setProperty("future.data",data);
            if(local==null) System.clearProperty("future.local"); else System.setProperty("future.local",local);
        }
    }
    @Test void privateCollaboration() throws Exception {
        try(Connection c=DriverManager.getConnection("jdbc:h2:mem:collaboration;MODE=Oracle")) {
            for(String name:List.of("01_schema","02_seed","03_strategy"))
                try(var reader=Files.newBufferedReader(Path.of("sql",name+".sql"))) { RunScript.execute(c,reader); }
            db=new Store(c);
            int lead=signup("lead"),other=signup("other"),member=signup("member");
            db.run("UPDATE members SET is_admin=1 WHERE id IN (?,?)",lead,other);
            act(lead,"join","did","1","side","1");
            act(other,"join","did","1","side","2");
            act(lead,"speak","did","1","side","1","round","1","body","입론");
            act(other,"speak","did","1","side","2","round","2","body","반론");
            act(lead,"agenda","did","1","side","1","title","근거","goal","검토","quote","2");
            String aid=""+db.number("SELECT MAX(id) FROM agendas");
            assertEquals("검토",db.one("SELECT goal FROM agenda_plans").get("goal"));
            assertEquals(2,db.number("SELECT side_no FROM agenda_plans"));
            act(lead,"createPoll","did","1","side","1","aid",aid,"question","채택할까요?");
            String poll=""+db.number("SELECT MAX(id) FROM team_polls");
            act(member,"join","did","1","side","1");
            assertEquals(0,count(member,"polls"));
            act(lead,"accept","did","1","side","1","target",""+member);
            for(String choice:List.of("1","2","2"))
                act(member,"choose","did","1","side","1","aid",aid,"poll",poll,"choice",choice);
            assertEquals(1,db.number("SELECT COUNT(*) FROM team_choices WHERE choice=2"));
            act(lead,"closePoll","did","1","side","1","aid",aid,"poll",poll);
            assertThrows(IllegalArgumentException.class,()->act(member,"choose","did","1","side","1","aid",aid,"poll",poll,"choice","1"));
            act(member,"post","did","1","side","1","aid",aid,"title","자료","body","기록");
            String post=""+db.number("SELECT MAX(id) FROM posts");
            Map<String,String> fields=new HashMap<>(Map.of("did","1","side","1","aid",aid,"post",post,"document","0","filename","test.txt"));
            new Actions(db,member,fields,new byte[]{1}).execute("upload");
            int first=db.number("SELECT MAX(id) FROM file_versions");
            fields.put("document",""+first);
            new Actions(db,lead,fields,new byte[]{2}).execute("upload");
            assertArrayEquals(new byte[]{1},db.download(member,first));
            assertArrayEquals(new byte[]{2},db.download(lead,db.number("SELECT MAX(id) FROM file_versions")));
            assertEquals(0,count(other,"files"));
            assertThrows(IllegalArgumentException.class,()->db.download(other,first));
            assertThrows(IllegalArgumentException.class,()->act(other,"removePost","did","1","post",post));
            act(lead,"archive","did","1","side","1","aid",aid);
            assertThrows(IllegalArgumentException.class,()->new Actions(db,lead,fields,new byte[]{3}).execute("upload"));
            act(lead,"removePost","did","1","post",post);
            assertEquals(0,count(member,"files"));
        }
    }

    @Test void fullDebate() throws Exception {
        try(Connection c=DriverManager.getConnection("jdbc:h2:mem:flow;MODE=Oracle")) {
            for(String name:List.of("01_schema","02_seed","03_strategy"))
                try(var reader=Files.newBufferedReader(Path.of("sql",name+".sql"))) { RunScript.execute(c,reader); }
            db=new Store(c);
            assertEquals(2,count(0,"predictions"));
            assertEquals(0,count(0,"remarks"));
            assertEquals(0,count(0,"speeches"));
            assertEquals(0,db.number("SELECT COUNT(*) FROM prediction_votes"));
            assertEquals(0,db.number("SELECT COUNT(*) FROM debate_votes"));
            assertEquals(0,db.number("SELECT COUNT(*) FROM likes_debate"));
            int a=signup("alice"),b=signup("bob"),m=signup("member");
            act(a,"join","did","2","side","1");
            act(b,"join","did","2","side","2");
            assertEquals(2,db.number("SELECT COUNT(*) FROM teams WHERE did=2 AND grade='leader'"));
            assertEquals(a,act(0,"login","login","alice","password","test-only"));
            assertThrows(IllegalArgumentException.class,()->act(0,"vote","pid","1","side","1"));
            act(a,"vote","pid","1","side","1");
            act(a,"vote","pid","1","side","2");
            assertEquals(2,db.number("SELECT choice FROM prediction_votes WHERE pid=1 AND member_id=?",a));
            act(a,"request","pid","1","title","question","body","topic","side","1");
            String d=""+db.number("SELECT MAX(id) FROM debates");
            assertEquals(2,count(0,"debates"));
            assertThrows(IllegalArgumentException.class,()->act(a,"approve","did",d));
            db.run("UPDATE members SET is_admin=1 WHERE id=?",b);
            String[] extra={"pid","0","title","새 주제","category","새 분야","year","2040","body","독서 기록"};
            assertThrows(IllegalArgumentException.class,()->act(m,"prediction",extra));
            act(b,"prediction",extra);
            assertEquals(3,count(0,"predictions"));
            String pid=""+db.number("SELECT MAX(id) FROM predictions");
            act(m,"request","pid",pid,"title","새 토론","body","소개","side","2");
            String added=""+db.number("SELECT MAX(id) FROM debates");
            assertEquals(2,count(0,"debates"));
            act(b,"approve","did",added);
            assertEquals(3,count(0,"debates"));
            act(b,"deletePrediction","pid",pid);
            assertEquals(2,count(0,"debates"));
            act(b,"approve","did",d);
            act(b,"join","did",d,"side","2");
            act(m,"join","did",d,"side","1");
            assertThrows(IllegalArgumentException.class,()->act(m,"agenda","did",d,"side","1","title","test"));
            act(a,"accept","did",d,"side","1","target",""+m);
            act(m,"agenda","did",d,"side","1","title","private");
            String aid=""+db.number("SELECT MAX(id) FROM agendas");
            act(a,"openAgenda","did",d,"side","1","aid",aid);
            act(m,"post","did",d,"side","1","title","private","body","text","aid",aid);
            String post=""+db.number("SELECT MAX(id) FROM posts");
            act(a,"pin","did",d,"side","1","post",post);
            act(a,"reply","did",d,"side","1","aid",aid,"post",post,"body","ok");
            assertEquals(1,count(m,"posts"));
            assertEquals(0,count(b,"posts"));
            assertEquals(0,count(0,"replies"));
            assertThrows(IllegalArgumentException.class,()->act(b,"speak","did",d,"side","2","round","1","body","no"));
            assertThrows(IllegalArgumentException.class,()->act(m,"speak","did",d,"side","1","round","1","body","no"));
            for(int i=1;i<=6;i++) act(i%2==1?a:b,"speak","did",d,"side",i%2==1?"1":"2","round",""+Math.min(i,5),"body","speech");
            assertEquals("closed",db.one("SELECT state FROM debates WHERE id=?",Integer.valueOf(d)).get("state"));
            act(m,"remark","did",d,"round","1","side","1","body","good");
            act(b,"deletePrediction","pid","1");
            assertEquals(0,count(a,"posts"));
            assertEquals(0,count(0,"remarks"));
        }
    }
}
