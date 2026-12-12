package lk.ousl.api.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public class SecretsManagerEnvironmentPostProcessor implements EnvironmentPostProcessor {

	static final String SECRET_ID = "ousldb_credentials";
	static final Region REGION = Region.AP_SOUTHEAST_2;

	@Override
	public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
		if (!environment.getProperty("aws.secretsmanager.enabled", Boolean.class, true)) {
			return;
		}

		try (SecretsManagerClient client = SecretsManagerClient.builder().region(REGION).build()) {
			String secret = client.getSecretValue(request -> request.secretId(SECRET_ID)).secretString();
			environment.getPropertySources().addFirst(new MapPropertySource("aws-secrets", credentialsFrom(secret)));
		}
	}

	static Map<String, Object> credentialsFrom(String secretJson) {
		JsonNode secret = JsonMapper.builder().build().readTree(secretJson);
		String username = firstText(secret, "DB_USER", "username");
		String password = firstText(secret, "DB_PASSWORD", "password");
		if (username == null || password == null) {
			throw new IllegalStateException(
					"Secret " + SECRET_ID + " must contain DB_USER and DB_PASSWORD");
		}

		Map<String, Object> credentials = new HashMap<>();
		credentials.put("DB_USER", username);
		credentials.put("DB_PASSWORD", password);
		return credentials;
	}

	private static String firstText(JsonNode secret, String... fields) {
		for (String field : fields) {
			JsonNode value = secret.get(field);
			if (value != null && value.isString() && !value.asString().isBlank()) {
				return value.asString();
			}
		}
		return null;
	}
}
