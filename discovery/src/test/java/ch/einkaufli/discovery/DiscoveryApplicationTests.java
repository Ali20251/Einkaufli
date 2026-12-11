package ch.einkaufli.discovery;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Random port so the test does not clash with a running registry on 8761
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DiscoveryApplicationTests {

    @Test
    void contextLoads() {
    }
}
