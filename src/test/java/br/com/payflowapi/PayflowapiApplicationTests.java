package br.com.payflowapi;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(ConfiguracaoTestcontainers.class)
@SpringBootTest
class PayflowapiApplicationTests {

	@Test
	void contextLoads() {
	}

}
