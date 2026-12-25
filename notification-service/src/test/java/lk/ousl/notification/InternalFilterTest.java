package lk.ousl.notification;
 import org.junit.jupiter.api.Test; import org.springframework.mock.web.*;
 import static org.junit.jupiter.api.Assertions.*;
 class InternalFilterTest {
 private final String key="local-test-key-32-characters-only";
 @Test void rejectsMissingKey() throws Exception {var req=new MockHttpServletRequest("GET","/api/test");var res=new MockHttpServletResponse();new InternalFilter(key).doFilter(req,res,new MockFilterChain());assertEquals(401,res.getStatus());}
 @Test void acceptsCorrectKey() throws Exception {var req=new MockHttpServletRequest("GET","/api/test");req.addHeader("X-Internal-Key",key);var chain=new MockFilterChain();new InternalFilter(key).doFilter(req,new MockHttpServletResponse(),chain);assertNotNull(chain.getRequest());}
 }
