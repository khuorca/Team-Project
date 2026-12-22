package team;

import com.google.gson.Gson;
import java.sql.*;
import java.util.*;
import java.util.logging.*;

final class Api {
    private static final Gson GSON=new Gson();
    int status=200;
    int uid;
    String json;

    static Api call(int uid,boolean post,Map<String,String> fields) {
        Api result=new Api();
        try(Connection c=Store.connect()) {
            c.setAutoCommit(false);
            Store store=new Store(c);
            try {
                if(post) {
                    result.uid=new Actions(store,uid,fields).execute(fields.getOrDefault("action",""));
                    result.json="{}";
                } else result.json=GSON.toJson(store.snapshot(uid));
                c.commit();
            } catch(Exception e) {
                c.rollback();
                throw e;
            }
        } catch(IllegalArgumentException e) {
            result.error(400,e.getMessage());
        } catch(Exception e) {
            int code=e instanceof SQLException?((SQLException)e).getErrorCode():0;
            if(code==1 || code==23505) result.error(409,"이미 사용 중인 아이디이거나 중복된 요청입니다.");
            else if(code==2291 || code==23506) result.error(409,"관련 항목을 찾을 수 없습니다.");
            else {
                Logger.getLogger("team").log(Level.SEVERE,"Database request failed",e);
                result.error(500,"데이터를 불러오지 못했습니다. 서버의 DB 설정과 SQL 실행 여부를 확인하세요.");
            }
        }
        return result;
    }

    private void error(int status,String message) {
        this.status=status;
        this.json=GSON.toJson(Map.of("error",message));
    }
}
