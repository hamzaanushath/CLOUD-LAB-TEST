package lk.ousl.api.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentials;
import software.amazon.awssdk.auth.credentials.AwsSessionCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public class SecretsManagerEnvironmentPostProcessor implements EnvironmentPostProcessor {

	static final String AWS_SECRET_ID = "app_aws_credentials";
	static final String DB_SECRET_ID = "ousldb_credentials";
	static final Region REGION = Region.AP_SOUTHEAST_2;

	@Override
	public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
		if (!environment.getProperty("aws.secretsmanager.enabled", Boolean.class, true)) {
			return;
		}

		String awsSecretId = environment.getProperty("APP_AWS_CREDENTIALS_SECRET", AWS_SECRET_ID);
		String dbSecretId = environment.getProperty("DB_CREDENTIALS_SECRET", DB_SECRET_ID);

		try (SecretsManagerClient bootstrap = SecretsManagerClient.builder().region(REGION).build()) {
			AwsCredentials awsCredentials = awsCredentialsFrom(secretValue(bootstrap, awsSecretId));
			try (SecretsManagerClient database = SecretsManagerClient.builder()
					.region(REGION)
					.credentialsProvider(StaticCredentialsProvider.create(awsCredentials))
					.build()) {
				apply(environment, credentialsFrom(secretValue(database, dbSecretId)));
			}
		}
	}

	private static String secretValue(SecretsManagerClient client, String secretId) {
		return client.getSecretValue(request -> request.secretId(secretId)).secretString();
	}

	static AwsCredentials awsCredentialsFrom(String secretJson) {
		JsonNode secret = JsonMapper.builder().build().readTree(secretJson);
		String accessKey = firstText(secret, "AWS_ACCESS_KEY_ID", "accessKeyId");
		String secretKey = firstText(secret, "AWS_SECRET_ACCESS_KEY", "secretAccessKey");
		if (accessKey == null || secretKey == null) {
			throw new IllegalStateException(
					"Secret " + AWS_SECRET_ID + " must contain AWS_ACCESS_KEY_ID and AWS_SECRET_ACCESS_KEY");
		}

		String sessionToken = firstText(secret, "AWS_SESSION_TOKEN", "sessionToken");
		if (sessionToken == null) {
			return AwsBasicCredentials.create(accessKey, secretKey);
		}
		return AwsSessionCredentials.create(accessKey, secretKey, sessionToken);
	}

	static void apply(ConfigurableEnvironment environment, Map<String, Object> credentials) {
		environment.getPropertySources().addFirst(new MapPropertySource("aws-secrets", credentials));
		System.setProperty("spring.datasource.username", String.valueOf(credentials.get("spring.datasource.username")));
		System.setProperty("spring.datasource.password", String.valueOf(credentials.get("spring.datasource.password")));
	}

	static Map<String, Object> credentialsFrom(String secretJson) {
		JsonNode secret = JsonMapper.builder().build().readTree(secretJson);
		String username = firstText(secret, "DB_USER", "username");
		String password = firstText(secret, "DB_PASSWORD", "password");
		if (username == null || password == null) {
			throw new IllegalStateException(
					"Secret " + DB_SECRET_ID + " must contain DB_USER and DB_PASSWORD");
		}

		Map<String, Object> credentials = new HashMap<>();
		credentials.put("DB_USER", username);
		credentials.put("DB_PASSWORD", password);
		credentials.put("spring.datasource.username", username);
		credentials.put("spring.datasource.password", password);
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
