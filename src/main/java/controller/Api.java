package controller;

import dao.Store;
import service.Actions;
import dto.ApiResult;
import util.Database;

import com.google.gson.Gson;
import java.sql.*;
import java.util.*;
import java.util.logging.*;

final class Api {
    private static final Gson GSON=new Gson();

    static ApiResult call(int uid,boolean post,Map<String,String> fields,byte[] file) {
        ApiResult result=new ApiResult();
        try(Connection c=Database.connect()) {
            c.setAutoCommit(false);
            Store store=new Store(c);
            try {
                if(post) {
                    result.uid=new Actions(store,uid,fields,file).execute(fields.getOrDefault("action",""));
                    result.json="{}";
                } else if(fields.containsKey("download")) {
                    String id=fields.get("download");
                    if(!id.matches("[0-9]{1,9}")) throw new IllegalArgumentException("파일 번호를 확인하세요.");
                    result.file=store.download(uid,Integer.parseInt(id));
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

}
