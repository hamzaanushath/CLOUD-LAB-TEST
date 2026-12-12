package lk.ousl.api.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class StudentTest {

	@Test
	void storesNameAndCourse() {
		Student student = new Student();
		student.setName("Anushath");
		student.setCourse("Cloud Computing");

		assertNull(student.getId());
		assertEquals("Anushath", student.getName());
		assertEquals("Cloud Computing", student.getCourse());
	}
}
