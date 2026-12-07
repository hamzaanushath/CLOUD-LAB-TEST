package lk.ousl.api.service;

import java.util.List;

import lk.ousl.api.dto.StudentRequest;
import lk.ousl.api.model.Student;

public interface StudentService {
	List<Student> getStudents();

	Student addStudent(StudentRequest request);
}
