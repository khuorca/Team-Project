package controller;
import dto.ApiResult;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

@jakarta.servlet.annotation.MultipartConfig(maxFileSize=5242880,maxRequestSize=5373952)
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
        byte[] file=null;
        try {
            req.getParameterMap().forEach((k,v)->fields.put(k,v[0]));
            if(post && req.getContentType()!=null && req.getContentType().startsWith("multipart/form-data")) {
                Part part=req.getPart("file");
                if(part!=null && part.getSubmittedFileName()!=null && !part.getSubmittedFileName().isBlank()) {
                    fields.put("filename",part.getSubmittedFileName());
                    try(java.io.InputStream in=part.getInputStream()) { file=in.readAllBytes(); }
                }
            }
        } catch(jakarta.servlet.ServletException | IllegalStateException ex) {
            res.setStatus(413);
            res.getWriter().write("{\"error\":\"첨부 파일은 최대 5MB입니다. 파일을 확인하세요.\"}");
            return;
        }
        Integer user=(Integer)session.getAttribute("user");
        ApiResult result=Api.call(user==null?0:user,post,fields,file);
        if(result.file!=null && result.status==200) {
            res.setContentType("application/octet-stream");
            res.setHeader("Content-Disposition","attachment");
            res.setHeader("X-Content-Type-Options","nosniff");
            res.setContentLength(result.file.length);
            res.getOutputStream().write(result.file);
            return;
        }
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
