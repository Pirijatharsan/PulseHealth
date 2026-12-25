package lk.ousl.notification;
 import org.springframework.stereotype.Component; import org.springframework.beans.factory.annotation.Value;
 import org.springframework.web.client.RestClient; import org.springframework.http.client.SimpleClientHttpRequestFactory;
 @Component public class Peer {
 private final RestClient client; private final String key;
 public Peer(@Value("${INTERNAL_KEY}") String key){this.key=key;var f=new SimpleClientHttpRequestFactory();f.setConnectTimeout(2000);f.setReadTimeout(3000);client=RestClient.builder().requestFactory(f).build();}
 public void post(String url,Object body){client.post().uri(url).header("X-Internal-Key",key).contentType(org.springframework.http.MediaType.APPLICATION_JSON).body(body).retrieve().toBodilessEntity();}
 public void get(String url){client.get().uri(url).header("X-Internal-Key",key).retrieve().toBodilessEntity();}
 }
