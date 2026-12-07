package lk.ousl.api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import lk.ousl.api.dto.StudentRequest;
import lk.ousl.api.model.Student;
import lk.ousl.api.repository.StudentRepository;

@Service
public class StudentServiceImpl implements StudentService {
	private final StudentRepository repository;

	public StudentServiceImpl(StudentRepository repository) {
		this.repository = repository;
	}

	@Override
	public List<Student> getStudents() {
		return repository.findAll();
	}

	@Override
	public Student addStudent(StudentRequest request) {
		return repository.save(new Student(request.getName(), request.getCourse()));
	}
}
