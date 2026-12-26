package service;

import dao.Store;

import java.security.*;
import java.sql.*;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class Actions {
    private final Store db;
    private final int uid;
    private final Map<String,String> data;
    private final byte[] file;

    public Actions(Store db,int uid,Map<String,String> data) {
        this(db,uid,data,null);
    }

    public Actions(Store db,int uid,Map<String,String> data,byte[] file) {
        this.file=file;
        this.db=db;
        this.uid=uid;
        this.data=data;
    }

    private void check(boolean ok,String msg) {
        if(!ok) throw new IllegalArgumentException(msg);
    }
    private String field(String key,int max) {
        String s=data.getOrDefault(key,"").strip();
        check(!s.isEmpty() && s.length()<=max,"입력값과 글자 수를 확인하세요.");
        return s;
    }
    private int num(String key) {
        String s=field(key,9);
        check(s.matches("[0-9]+"),"번호를 확인하세요.");
        return Integer.parseInt(s);
    }
    private int side() {
        int n=num("side");
        check(n==1 || n==2,"찬반을 선택하세요.");
        return n;
    }
    private String title() { return field("title",120); }
    private String body() { return field("body",1300); }

    private void attach(int post,int document) throws SQLException {
        check(file!=null && file.length>0 && file.length<=5*1024*1024,"5MB 이하의 비어 있지 않은 파일을 선택하세요.");
        String name=field("filename",180);
        check(name.matches("(?i)[^\\\\/:*?\"<>|\\p{Cntrl}]+\\.(pdf|txt|csv|png|jpg|jpeg|docx|pptx|xlsx|hwp|hwpx)"),
            "파일 이름 또는 자료 형식을 확인하세요.");
        db.addVersion(post,document,uid,name,file);
    }
    private void admin() throws SQLException {
        check(db.number("SELECT is_admin FROM members WHERE id=?",uid)==1,"운영자만 가능합니다.");
    }
    private byte[] hash(String pw,byte[] salt) throws GeneralSecurityException {
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(new PBEKeySpec(pw.toCharArray(),salt,600000,256)).getEncoded();
    }
    private int account(boolean signup) throws Exception {
        String login=field("login",32).toLowerCase(Locale.ROOT);
        String pw=data.getOrDefault("password","");
        boolean demoLogin=!signup && login.equals("admin") && Boolean.getBoolean("future.demo")
            && Boolean.getBoolean("future.local") && System.getenv("DB_URL")==null;
        check(login.matches("[a-z0-9_]{3,32}") && pw.length()>=(demoLogin?4:8) && pw.length()<=128 && !pw.isBlank(),
            "아이디는 영문·숫자·밑줄 3~32자, 비밀번호는 8~128자입니다.");
        if(signup) {
            check(pw.equals(data.get("confirm")),"비밀번호가 일치하지 않습니다.");
            byte[] salt=new byte[16];
            new SecureRandom().nextBytes(salt);
            Base64.Encoder enc=Base64.getEncoder();
            int id=db.next();
            db.run("INSERT INTO members(id,login_id,nickname,pass_hash) VALUES(?,?,?,?)",
                id,login,field("nickname",24),enc.encodeToString(salt)+":"+enc.encodeToString(hash(pw,salt)));
            if(Boolean.getBoolean("future.local") && System.getenv("DB_URL")==null) {
                db.one("SELECT id FROM members WHERE id=1 FOR UPDATE");
                if(db.number("SELECT COUNT(*) FROM members WHERE pass_hash<>'disabled' AND id<>?",id)==0)
                    db.run("UPDATE members SET is_admin=1 WHERE id=?",id);
            }
            return id;
        }
        for(Map<String,Object> row:db.rows("SELECT id,pass_hash FROM members WHERE login_id=?",login)) {
            String[] pair=row.get("pass_hash").toString().split(":");
            Base64.Decoder dec=Base64.getDecoder();
            if(pair.length==2 && MessageDigest.isEqual(dec.decode(pair[1]),hash(pw,dec.decode(pair[0]))))
                return (int)row.get("id");
        }
        throw new IllegalArgumentException("아이디 또는 비밀번호가 올바르지 않습니다.");
    }

    // 호출자가 한 요청을 한 트랜잭션으로 묶고 커밋 또는 롤백한다.
    public int execute(String action) throws Exception {
        if("logout".equals(action)) return 0;
        if("login".equals(action) || "signup".equals(action)) return account("signup".equals(action));
        check(uid>0,"로그인이 필요합니다.");
        switch(action) {
            case "profile":
                db.run("UPDATE members SET nickname=? WHERE id=?",field("nickname",24),uid);
                break;
            case "prediction":
                admin();
                int year=num("year");
                check(year>=1000 && year<=9999,"연도를 네 자리로 입력하세요.");
                if(num("pid")==0)
                    db.run("INSERT INTO predictions(id,title,category,target_year,body) VALUES(?,?,?,?,?)",db.next(),title(),field("category",30),year,body());
                else check(db.run("UPDATE predictions SET title=?,category=?,target_year=?,body=? WHERE id=?",title(),field("category",30),year,body(),num("pid"))==1,"삭제된 예측입니다.");
                break;
            case "deletePrediction":
                admin();
                db.run("DELETE FROM predictions WHERE id=?",num("pid"));
                break;
            case "vote":
                int pid=num("pid");
                db.one("SELECT id FROM predictions WHERE id=? FOR UPDATE",pid);
                if(db.run("UPDATE prediction_votes SET choice=? WHERE pid=? AND member_id=?",side(),pid,uid)==0)
                    db.run("INSERT INTO prediction_votes VALUES(?,?,?)",pid,uid,side());
                break;
            case "request":
                int id=db.next();
                db.run("INSERT INTO debates(id,pid,author,title,body) VALUES(?,?,?,?,?)",id,num("pid"),uid,title(),body());
                db.run("INSERT INTO teams VALUES(?,?,?,'leader')",id,uid,side());
                break;
            default: debate(action,num("did"));
        }
        return uid;
    }

    private void debate(String action,int did) throws SQLException {
        String state=(String)db.one("SELECT state FROM debates WHERE id=? FOR UPDATE",did).get("state");
        if("approve".equals(action) || "reject".equals(action)) {
            admin();
            check(state.equals("pending"),"이미 처리된 신청입니다.");
            db.run("UPDATE debates SET state=? WHERE id=?",action.equals("approve")?"open":"rejected",did);
            return;
        }
        if(action.equals("deleteDebate")) {
            admin();
            db.run("DELETE FROM debates WHERE id=?",did);
            return;
        }
        boolean open=state.equals("open");
        check(open || state.equals("closed"),"공개된 토론이 아닙니다.");
        switch(action) {
            case "like":
                if(db.run("DELETE FROM likes_debate WHERE did=? AND member_id=?",did,uid)==0)
                    db.run("INSERT INTO likes_debate VALUES(?,?)",did,uid);
                return;
            case "remark":
                Integer round=data.containsKey("round")?num("round"):null;
                Integer team=round==null?null:side();
                db.run("INSERT INTO remarks(id,did,author,body,round_no,side_no) VALUES(?,?,?,?,?,?)",db.next(),did,uid,body(),round,team);
                return;
            case "removeRemark":
                if(db.number("SELECT author FROM remarks WHERE id=? AND did=?",num("rid"),did)!=uid) admin();
                db.run("DELETE FROM remarks WHERE id=? AND did=?",num("rid"),did);
                return;
            case "removePost":
                admin();
                check(db.run("DELETE FROM posts WHERE id=? AND aid IN (SELECT a.id FROM agendas a "+
                    "JOIN teams t ON t.did=a.did AND t.side_no=a.side_no WHERE a.did=? AND t.member_id=? "+
                    "AND t.grade IN ('leader','member') AND a.state IN ('open','archived'))",num("post"),did,uid)==1,
                    "소속 팀의 게시글만 관리할 수 있습니다.");
                return;
        }
        check(open,"종료된 토론입니다.");
        int side=side();
        switch(action) {
            case "poll":
                if(db.run("UPDATE debate_votes SET choice=? WHERE did=? AND member_id=?",side,did,uid)==0)
                    db.run("INSERT INTO debate_votes VALUES(?,?,?)",did,uid,side);
                return;
            case "assign":
                admin();
                int target=num("target");
                db.one("SELECT id FROM members WHERE id=? AND pass_hash<>'disabled'",target);
                check(db.number("SELECT COUNT(*) FROM teams WHERE did=? AND member_id=? AND side_no<>?",did,target,side)==0,"상대 팀에 속해 있습니다.");
                db.run("UPDATE teams SET grade='member' WHERE did=? AND side_no=? AND grade='leader'",did,side);
                if(db.run("UPDATE teams SET grade='leader' WHERE did=? AND member_id=?",did,target)==0)
                    db.run("INSERT INTO teams VALUES(?,?,?,'leader')",did,target,side);
                return;
            case "join":
                boolean first=db.number("SELECT COUNT(*) FROM teams WHERE did=? AND side_no=? AND grade='leader'",did,side)==0;
                db.run("INSERT INTO teams VALUES(?,?,?,?)",did,uid,side,first?"leader":"waiting");
                return;
        }
        String grade=(String)db.one("SELECT grade FROM teams WHERE did=? AND member_id=? AND side_no=?",did,uid,side).get("grade");
        boolean leader=grade.equals("leader");
        check(leader || grade.equals("member"),"팀장의 승인이 필요합니다.");
        switch(action) {
            case "agenda":
                int agenda=db.next();
                String goal=data.getOrDefault("goal","").strip();
                check(goal.length()<=500,"회의 목표는 500자까지 입력할 수 있습니다.");
                Integer quote=null;
                if(!data.getOrDefault("quote","").isBlank()) {
                    quote=num("quote");
                    db.one("SELECT did FROM speeches WHERE did=? AND side_no=? AND round_no=?",did,3-side,quote);
                }
                db.run("INSERT INTO agendas VALUES(?,?,?,?,?,?)",agenda,did,side,uid,title(),leader?"open":"pending");
                if(quote!=null || !goal.isEmpty())
                    db.run("INSERT INTO agenda_plans(aid,goal,did,round_no,side_no) VALUES(?,?,?,?,?)",
                        agenda,goal,quote==null?null:did,quote,quote==null?null:3-side);
                return;
            case "createPoll":
            case "choose":
            case "closePoll":
            case "upload":
            case "post":
            case "reply":
                int aid=num("aid");
                db.one("SELECT id FROM agendas WHERE id=? AND did=? AND side_no=? AND state='open'",aid,did,side);
                if(action.equals("createPoll")) {
                    db.run("INSERT INTO team_polls(id,aid,author,question) VALUES(?,?,?,?)",db.next(),aid,uid,field("question",120));
                } else if(action.equals("choose") || action.equals("closePoll")) {
                    int poll=num("poll");
                    int author=db.number("SELECT author FROM team_polls WHERE id=? AND aid=? AND closed=0",poll,aid);
                    if(action.equals("closePoll")) {
                        check(leader || author==uid,"작성자 또는 팀장만 마감할 수 있습니다.");
                        db.run("UPDATE team_polls SET closed=1 WHERE id=?",poll);
                    } else {
                        int choice=num("choice");
                        check(choice==1 || choice==2,"찬성 또는 반대를 선택하세요.");
                        if(db.run("UPDATE team_choices SET choice=? WHERE poll_id=? AND member_id=?",choice,poll,uid)==0)
                            db.run("INSERT INTO team_choices VALUES(?,?,?)",poll,uid,choice);
                    }
                } else if(action.equals("post")) {
                    int post=db.next();
                    db.run("INSERT INTO posts(id,aid,author,title,body) VALUES(?,?,?,?,?)",post,aid,uid,title(),body());
                    if(file!=null) attach(post,0);
                } else {
                    db.one("SELECT id FROM posts WHERE id=? AND aid=?",num("post"),aid);
                    if(action.equals("upload")) attach(num("post"),num("document"));
                    else db.run("INSERT INTO replies(id,post_id,author,body) VALUES(?,?,?,?)",db.next(),num("post"),uid,body());
                }
                return;
        }
        check(leader,"팀장만 가능합니다.");
        switch(action) {
            case "accept":
            case "deny":
                String sql=action.equals("accept")?"UPDATE teams SET grade='member'":"DELETE FROM teams";
                check(db.run(sql+" WHERE did=? AND side_no=? AND member_id=? AND grade='waiting'",did,side,num("target"))==1,"처리된 신청입니다.");
                break;
            case "openAgenda":
            case "archive":
                boolean approve=action.equals("openAgenda");
                check(db.run("UPDATE agendas SET state=? WHERE id=? AND did=? AND side_no=? AND state=?",
                    approve?"open":"archived",num("aid"),did,side,approve?"pending":"open")==1,"안건 상태를 확인하세요.");
                break;
            case "pin":
                check(db.run("UPDATE posts SET pinned=1-pinned WHERE id=? AND aid IN (SELECT id FROM agendas WHERE did=? AND side_no=? AND state='open')",
                    num("post"),did,side)==1,"게시글을 확인하세요.");
                break;
            case "speak":
                int count=db.number("SELECT COUNT(*) FROM speeches WHERE did=?",did);
                int round=Math.min(count+1,5);
                check(round==num("round") && (round==5 || count%2+1==side),"현재 발언 순서를 확인하세요.");
                db.run("INSERT INTO speeches(did,round_no,side_no,author,body) VALUES(?,?,?,?,?)",did,round,side,uid,body());
                if(count==5) db.run("UPDATE debates SET state='closed' WHERE id=?",did);
                break;
            default: throw new IllegalArgumentException("지원하지 않는 작업입니다.");
        }
    }
}
