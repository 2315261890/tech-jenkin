package cn.bugstack.xfg.dev.tech;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitter;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

@SpringBootApplication
@RestController()
@RequestMapping("/api/")
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class);
    }

    /**
     * http://localhost:8091/api/test
     * http://117.72.37.243:8091/api/test
     */
    @RequestMapping(value = "/test", method = RequestMethod.GET)
    public ResponseBodyEmitter test(HttpServletResponse response) {
        response.setContentType("text/event-stream");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-cache");

        ResponseBodyEmitter emitter = new ResponseBodyEmitter();

        String[] words = new String[]{"嗨，臭宝。\r\n", "恭喜💐 ", "你的", " Jenkins ", "部", "署", "测", "试", "成", "功", "了啦🌶！","\r\nBy 小傅哥 https://bugstack.cn"};
        new Thread(() -> {
            for (String word : words) {
                try {
                    emitter.send(word);
                    Thread.sleep(250);
                } catch (IOException | InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }).start();

        return emitter;
    }


    /**
     * http://localhost:8091/api/test3
     * http://117.72.37.243:8091/api/test2
     */
    @RequestMapping(value = "/test2", method = RequestMethod.GET)
    public ResponseBodyEmitter test2(HttpServletResponse response) {
        response.setContentType("text/event-stream");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-cache");

        ResponseBodyEmitter emitter = new ResponseBodyEmitter();

        String[] words = new String[]{"嗨，cwb。\r\n", "恭喜💐 ", "你的", " Jenkins ", "部", "署", "测", "试", "成", "功", "了啦🌶！","\r\n"};
        for (String word : words) {
            try {
                emitter.send(word);
                Thread.sleep(250);
            } catch (IOException | InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        return emitter;
    }



    /**
     * 压测用：让 CPU load 飙高
     * http://localhost:8091/api/test3?seconds=60&threads=8
     * http://117.72.37.243:8091/api/test3?seconds=60&threads=8
     *
     * @param seconds 持续压测时间（秒），默认 60
     * @param threads 压测线程数，默认 8
     */
    @RequestMapping(value = "/test3", method = RequestMethod.GET)
    public String test3(HttpServletResponse response,
                        @RequestParam(value = "seconds", defaultValue = "60") int seconds,
                        @RequestParam(value = "threads", defaultValue = "8") int threads) {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-cache");

        final long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(seconds);
        for (int i = 0; i < threads; i++) {
            Thread t = new Thread(() -> {
                double x = 0;
                // 死循环做浮点运算，一直压到时间截止
                while (System.nanoTime() < deadline) {
                    x += Math.sqrt(x + 1);
                    x += Math.sin(x) * Math.cos(x);
                    if (x > 1_000_000 || x != x) {
                        x = 0;
                    }
                }
            }, "cpu-burner-" + i);
            t.setDaemon(true); // 不阻塞 JVM 退出
            t.start();
        }

        return "{\"code\":200,\"msg\":\"cpu load test started\",\"seconds\":" + seconds + ",\"threads\":" + threads + "}";
    }
}
