package lk.ousl.notification;
 import jakarta.servlet.*; import jakarta.servlet.http.*;
 import org.springframework.beans.factory.annotation.Value; import org.springframework.stereotype.Component;
 import org.springframework.web.filter.OncePerRequestFilter;
 import java.io.IOException; import java.security.MessageDigest; import java.nio.charset.StandardCharsets;
 @Component public class InternalFilter extends OncePerRequestFilter {
 private final byte[] key;
 public InternalFilter(@Value("${INTERNAL_KEY}") String key) {if(key.length()<32) throw new IllegalArgumentException("Internal key too short");this.key=key.getBytes(StandardCharsets.UTF_8);}
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws IOException,ServletException {
 if(req.getRequestURI().startsWith("/api/")){String supplied=req.getHeader("X-Internal-Key");if(supplied==null||!MessageDigest.isEqual(key,supplied.getBytes(StandardCharsets.UTF_8))){res.sendError(401);return;}}
 chain.doFilter(req,res);
 }
 }
