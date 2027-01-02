
package com.pulse;

import com.pulse.entity.Event;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.kafka.core.KafkaTemplate;

@SpringBootTest
class PulseIncidentIntelligenceApplicationTests {

	@MockitoBean
	private KafkaTemplate<String, Event> kafkaTemplate;

	@Test
	void contextLoads() {
	}
}
