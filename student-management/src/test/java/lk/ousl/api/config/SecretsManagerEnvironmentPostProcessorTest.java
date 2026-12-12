package lk.ousl.api.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsSessionCredentials;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

class SecretsManagerEnvironmentPostProcessorTest {

	@Test
	void readsDatabaseCredentialsFromSecretJson() {
		Map<String, Object> credentials = SecretsManagerEnvironmentPostProcessor.credentialsFrom(
				"{\"DB_USER\":\"student_user\",\"DB_PASSWORD\":\"secret-value\"}");

		assertEquals("student_user", credentials.get("DB_USER"));
		assertEquals("secret-value", credentials.get("DB_PASSWORD"));
		assertEquals("student_user", credentials.get("spring.datasource.username"));
		assertEquals("secret-value", credentials.get("spring.datasource.password"));
	}

	@Test
	void readsAlternateCredentialNames() {
		Map<String, Object> credentials = SecretsManagerEnvironmentPostProcessor.credentialsFrom(
				"{\"DB_USER\":\" \",\"username\":\"student_user\",\"password\":\"secret-value\"}");

		assertEquals("student_user", credentials.get("DB_USER"));
		assertEquals("secret-value", credentials.get("DB_PASSWORD"));
	}

	@Test
	void readsAwsKeysFromSecretJson() {
		AwsBasicCredentials credentials = (AwsBasicCredentials) SecretsManagerEnvironmentPostProcessor.awsCredentialsFrom(
				"{\"AWS_ACCESS_KEY_ID\":\"AKIAEXAMPLE\",\"AWS_SECRET_ACCESS_KEY\":\"secret-key\"}");

		assertEquals("AKIAEXAMPLE", credentials.accessKeyId());
		assertEquals("secret-key", credentials.secretAccessKey());
	}

	@Test
	void readsTemporaryAwsKeysFromSecretJson() {
		AwsSessionCredentials credentials = (AwsSessionCredentials) SecretsManagerEnvironmentPostProcessor.awsCredentialsFrom(
				"{\"accessKeyId\":\"AKIAEXAMPLE\",\"secretAccessKey\":\"secret-key\",\"sessionToken\":\"token\"}");

		assertEquals("AKIAEXAMPLE", credentials.accessKeyId());
		assertEquals("token", credentials.sessionToken());
	}

	@Test
	void rejectsSecretWithoutAwsKeys() {
		assertThrows(IllegalStateException.class,
				() -> SecretsManagerEnvironmentPostProcessor.awsCredentialsFrom("{\"username\":\"student_user\"}"));
	}

	@Test
	void rejectsSecretWithoutCredentials() {
		assertThrows(IllegalStateException.class,
				() -> SecretsManagerEnvironmentPostProcessor.credentialsFrom("{\"host\":\"localhost\"}"));
	}

	@Test
	void skipsSecretsManagerWhenDisabled() {
		ConfigurableEnvironment environment = new StandardEnvironment();
		environment.getPropertySources().addFirst(
				new MapPropertySource("test", Map.of("aws.secretsmanager.enabled", "false")));

		new SecretsManagerEnvironmentPostProcessor().postProcessEnvironment(environment, new SpringApplication());

		assertNull(environment.getPropertySources().get("aws-secrets"));
	}
}
