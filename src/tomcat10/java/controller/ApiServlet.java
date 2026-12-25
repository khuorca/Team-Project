package controller;
import dto.ApiResult;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/api")
public class ApiServlet extends HttpServlet {
    @Override protected void service(HttpServletRequest req,HttpServletResponse res) throws IOException {
        req.setCharacterEncoding("UTF-8");
        res.setContentType("application/json;charset=UTF-8");
        res.setHeader("Cache-Control","no-store");
        HttpSession session=req.getSession();
        boolean post="POST".equals(req.getMethod());
        if(!post && !"GET".equals(req.getMethod())) { res.sendError(405); return; }
        Object token=session.getAttribute("csrf");
        if(post && (token==null || !token.equals(req.getHeader("X-CSRF")))) {
            res.setStatus(403);
            res.getWriter().write("{\"error\":\"세션이 만료되었습니다. 새로고침해 주세요.\"}");
            return;
        }
        Map<String,String> fields=new HashMap<>();
        req.getParameterMap().forEach((k,v)->fields.put(k,v[0]));
        Integer user=(Integer)session.getAttribute("user");
        ApiResult result=Api.call(user==null?0:user,post,fields);
        if(result.status==200 && post) {
            if("logout".equals(fields.get("action"))) {
                session.invalidate();
            } else {
                if(!Objects.equals(user,result.uid)) req.changeSessionId();
                session.setAttribute("user",result.uid);
            }
        }
        res.setStatus(result.status);
        res.getWriter().write(result.json);
    }
}
