package lk.ousl.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import lk.ousl.api.model.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {
}
