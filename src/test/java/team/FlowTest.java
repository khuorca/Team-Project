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
    @Test void fullDebate() throws Exception {
        try(Connection c=DriverManager.getConnection("jdbc:h2:mem:flow;MODE=Oracle")) {
            for(String name:List.of("01_schema","02_seed"))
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
