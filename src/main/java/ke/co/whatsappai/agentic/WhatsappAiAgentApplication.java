package ke.co.whatsappai.agentic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class WhatsappAiAgentApplication {

	public static void main(String[] args) {
		ConfigurableApplicationContext ctx = SpringApplication.run(WhatsappAiAgentApplication.class, args);
		System.out.println(">>> CORS bean exists? " + ctx.containsBean("corsConfigurationSource"));
		System.out.println(">>> SecurityFilterChain exists? " + ctx.containsBean("securityFilterChain"));
	}

}
