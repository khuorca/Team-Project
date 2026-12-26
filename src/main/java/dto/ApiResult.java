package dto;

import com.google.gson.Gson;
import java.util.Map;

public final class ApiResult {
    public int status=200;
    public int uid;
    public String json;
    public byte[] file;

    public void error(int status,String message) {
        this.status=status;
        this.json=new Gson().toJson(Map.of("error",message));
    }
}
