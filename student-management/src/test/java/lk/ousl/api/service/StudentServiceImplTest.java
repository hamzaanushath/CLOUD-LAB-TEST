package lk.ousl.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import lk.ousl.api.dto.StudentRequest;
import lk.ousl.api.model.Student;
import lk.ousl.api.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

	@Mock
	private StudentRepository repository;

	@InjectMocks
	private StudentServiceImpl service;

	@Test
	void getStudentsReturnsRepositoryResults() {
		Student student = new Student("Anushath", "Cloud Computing");
		when(repository.findAll()).thenReturn(List.of(student));

		assertEquals(List.of(student), service.getStudents());
	}

	@Test
	void addStudentSavesNameAndCourse() {
		StudentRequest request = new StudentRequest();
		request.setName("Anushath");
		request.setCourse("Cloud Computing");
		when(repository.save(any(Student.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Student saved = service.addStudent(request);

		assertEquals("Anushath", saved.getName());
		assertEquals("Cloud Computing", saved.getCourse());
		verify(repository).save(saved);
	}
}
