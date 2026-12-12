package lk.ousl.api.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;

import org.junit.jupiter.api.Test;

class SecretsManagerEnvironmentPostProcessorTest {

	@Test
	void readsDatabaseCredentialsFromSecretJson() {
		Map<String, Object> credentials = SecretsManagerEnvironmentPostProcessor.credentialsFrom(
				"{\"DB_USER\":\"student_user\",\"DB_PASSWORD\":\"secret-value\"}");

		assertEquals("student_user", credentials.get("DB_USER"));
		assertEquals("secret-value", credentials.get("DB_PASSWORD"));
	}

	@Test
	void rejectsSecretWithoutCredentials() {
		assertThrows(IllegalStateException.class,
				() -> SecretsManagerEnvironmentPostProcessor.credentialsFrom("{\"host\":\"localhost\"}"));
	}
}
