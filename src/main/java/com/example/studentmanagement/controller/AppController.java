package com.example.studentmanagement.controller;

import com.example.studentmanagement.entity.Clazz;
import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.entity.Subject;
import com.example.studentmanagement.entity.User;
import com.example.studentmanagement.repository.UserRepository;
import com.example.studentmanagement.service.ClazzService;
import com.example.studentmanagement.service.StudentService;
import com.example.studentmanagement.service.SubjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class AppController {

    private final StudentService studentService;
    private final ClazzService clazzService;
    private final SubjectService subjectService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping({"/", "/students"})
    public String listStudents(Model model, 
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "") String keyword) {
        Page<Student> studentPage;
        if (keyword.isEmpty()) {
            studentPage = studentService.getAll(PageRequest.of(page, 5));
        } else {
            studentPage = studentService.search(keyword, PageRequest.of(page, 5));
        }
        model.addAttribute("students", studentPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", studentPage.getTotalPages());
        model.addAttribute("keyword", keyword);
        return "students/list";
    }

    @GetMapping("/students/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String showCreateStudentForm(Model model) {
        model.addAttribute("classes", clazzService.getAll());
        model.addAttribute("student", new Student());
        model.addAttribute("formAction", "/students");
        model.addAttribute("isCreate", true);
        return "students/form";
    }

    @PostMapping("/students")
    @PreAuthorize("hasRole('ADMIN')")
    public String createStudent(@RequestParam String fullName,
                                @RequestParam String studentCode,
                                @RequestParam String username,
                                @RequestParam String password,
                                @RequestParam(required = false) String email,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) Long clazzId,
                                Model model) {
        if (userRepository.findByUsername(username).isPresent()) {
            model.addAttribute("classes", clazzService.getAll());
            model.addAttribute("student", new Student());
            model.addAttribute("formAction", "/students");
            model.addAttribute("isCreate", true);
            model.addAttribute("error", "Tài khoản đã tồn tại.");
            return "students/form";
        }

        Clazz clazz = clazzId != null ? clazzService.getById(clazzId) : null;
        if (clazz != null && !clazz.hasAvailableSeat()) {
            model.addAttribute("classes", clazzService.getAll());
            model.addAttribute("student", new Student());
            model.addAttribute("formAction", "/students");
            model.addAttribute("isCreate", true);
            model.addAttribute("error", "Lớp học đã đủ sĩ số.");
            return "students/form";
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("ROLE_USER");
        userRepository.save(user);

        Student student = new Student();
        student.setFullName(fullName);
        student.setStudentCode(studentCode);
        student.setEmail(email);
        student.setPhone(phone);
        student.setClazz(clazz);
        student.setUser(user);
        studentService.save(student);
        return "redirect:/students";
    }

    @GetMapping("/students/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String showEditStudentForm(@PathVariable Long id, Model model) {
        Student student = studentService.getById(id);
        if (student == null) {
            return "redirect:/students";
        }
        model.addAttribute("student", student);
        model.addAttribute("classes", clazzService.getAll());
        model.addAttribute("formAction", "/students/" + id);
        model.addAttribute("isCreate", false);
        return "students/form";
    }

    @PostMapping("/students/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateStudent(@PathVariable Long id,
                                @RequestParam String fullName,
                                @RequestParam String studentCode,
                                @RequestParam(required = false) String email,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) Long clazzId,
                                Model model) {
        Student student = studentService.getById(id);
        if (student == null) {
            return "redirect:/students";
        }
        Clazz clazz = clazzId != null ? clazzService.getById(clazzId) : null;
        if (clazz != null && (student.getClazz() == null || !clazz.getId().equals(student.getClazz().getId())) && !clazz.hasAvailableSeat()) {
            model.addAttribute("student", student);
            model.addAttribute("classes", clazzService.getAll());
            model.addAttribute("formAction", "/students/" + id);
            model.addAttribute("isCreate", false);
            model.addAttribute("error", "Lớp học đã đủ sĩ số.");
            return "students/form";
        }
        student.setFullName(fullName);
        student.setStudentCode(studentCode);
        student.setEmail(email);
        student.setPhone(phone);
        student.setClazz(clazz);
        studentService.save(student);
        return "redirect:/students";
    }

    @PostMapping("/students/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteStudent(@PathVariable Long id) {
        studentService.delete(id);
        return "redirect:/students";
    }

    @GetMapping("/classes")
    public String listClasses(Model model) {
        model.addAttribute("classes", clazzService.getAll());
        return "classes/list";
    }

    @GetMapping("/classes/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String showCreateClassForm(Model model) {
        model.addAttribute("clazz", new Clazz());
        model.addAttribute("formAction", "/classes");
        return "classes/form";
    }

    @PostMapping("/classes")
    @PreAuthorize("hasRole('ADMIN')")
    public String createClass(@RequestParam String classCode,
                              @RequestParam String className,
                              @RequestParam(required = false) Integer capacity) {
        Clazz clazz = new Clazz();
        clazz.setClassCode(classCode);
        clazz.setClassName(className);
        clazz.setCapacity(capacity);
        clazzService.save(clazz);
        return "redirect:/classes";
    }

    @GetMapping("/classes/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String showEditClassForm(@PathVariable Long id, Model model) {
        Clazz clazz = clazzService.getById(id);
        if (clazz == null) {
            return "redirect:/classes";
        }
        model.addAttribute("clazz", clazz);
        model.addAttribute("formAction", "/classes/" + id);
        return "classes/form";
    }

    @PostMapping("/classes/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateClass(@PathVariable Long id,
                              @RequestParam String classCode,
                              @RequestParam String className,
                              @RequestParam(required = false) Integer capacity,
                              Model model) {
        Clazz clazz = clazzService.getById(id);
        if (clazz == null) {
            return "redirect:/classes";
        }
        if (capacity != null && capacity > 0 && clazz.getRegisteredCount() > capacity) {
            model.addAttribute("clazz", clazz);
            model.addAttribute("formAction", "/classes/" + id);
            model.addAttribute("error", "Giới hạn sĩ số không được nhỏ hơn số sinh viên đã đăng ký.");
            return "classes/form";
        }
        clazz.setClassCode(classCode);
        clazz.setClassName(className);
        clazz.setCapacity(capacity);
        clazzService.save(clazz);
        return "redirect:/classes";
    }

    @PostMapping("/classes/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteClass(@PathVariable Long id) {
        studentService.unassignClass(id);
        clazzService.delete(id);
        return "redirect:/classes";
    }

    @GetMapping("/class-registration")
    @PreAuthorize("hasRole('USER')")
    public String showClassRegistrationForm(Model model, Authentication authentication) {
        Student student = studentService.findByUserUsername(authentication.getName()).orElse(null);
        model.addAttribute("student", student);
        model.addAttribute("classes", clazzService.getAll());
        model.addAttribute("subjects", subjectService.getAll());
        return "classes/register";
    }

    @PostMapping("/class-registration")
    @PreAuthorize("hasRole('USER')")
    public String registerClass(@RequestParam Long clazzId,
                                @RequestParam Long subjectId,
                                Model model,
                                Authentication authentication) {
        Student student = studentService.findByUserUsername(authentication.getName()).orElse(null);
        if (student == null) {
            model.addAttribute("classes", clazzService.getAll());
            model.addAttribute("subjects", subjectService.getAll());
            model.addAttribute("error", "Tài khoản này chưa được admin gắn với hồ sơ sinh viên.");
            return "classes/register";
        }

        Clazz clazz = clazzService.getById(clazzId);
        Subject subject = subjectService.getById(subjectId);

        if (clazz == null || subject == null) {
            model.addAttribute("classes", clazzService.getAll());
            model.addAttribute("subjects", subjectService.getAll());
            model.addAttribute("error", "Lớp học hoặc môn học không hợp lệ.");
            return "classes/register";
        }

        if ((student.getClazz() == null || !clazz.getId().equals(student.getClazz().getId())) && !clazz.hasAvailableSeat()) {
            model.addAttribute("student", student);
            model.addAttribute("classes", clazzService.getAll());
            model.addAttribute("subjects", subjectService.getAll());
            model.addAttribute("error", "Lớp học đã đủ sĩ số.");
            return "classes/register";
        }

        student.setClazz(clazz);

        List<Subject> subjects = student.getSubjects();
        if (subjects == null) {
            subjects = new ArrayList<>();
        }
        if (subjects.stream().noneMatch(existing -> existing.getId().equals(subject.getId()))) {
            subjects.add(subject);
        }
        student.setSubjects(subjects);
        studentService.save(student);

        model.addAttribute("student", student);
        model.addAttribute("classes", clazzService.getAll());
        model.addAttribute("subjects", subjectService.getAll());
        model.addAttribute("success", "Đăng ký lớp học thành công.");
        return "classes/register";
    }

    @GetMapping("/subjects")
    public String listSubjects(Model model) {
        model.addAttribute("subjects", subjectService.getAll());
        return "subjects/list";
    }

    @GetMapping("/subjects/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String showCreateSubjectForm(Model model) {
        model.addAttribute("subject", new Subject());
        model.addAttribute("classes", clazzService.getAll());
        model.addAttribute("formAction", "/subjects");
        return "subjects/form";
    }

    @PostMapping("/subjects")
    @PreAuthorize("hasRole('ADMIN')")
    public String createSubject(@RequestParam String subjectCode,
                                @RequestParam String subjectName,
                                @RequestParam(required = false) Integer credits,
                                @RequestParam(required = false) Long clazzId) {
        Subject subject = new Subject();
        subject.setSubjectCode(subjectCode);
        subject.setSubjectName(subjectName);
        subject.setCredits(credits);
        subject.setClazz(clazzId != null ? clazzService.getById(clazzId) : null);
        subjectService.save(subject);
        return "redirect:/subjects";
    }

    @GetMapping("/subjects/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String showEditSubjectForm(@PathVariable Long id, Model model) {
        Subject subject = subjectService.getById(id);
        if (subject == null) {
            return "redirect:/subjects";
        }
        model.addAttribute("subject", subject);
        model.addAttribute("classes", clazzService.getAll());
        model.addAttribute("formAction", "/subjects/" + id);
        return "subjects/form";
    }

    @PostMapping("/subjects/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateSubject(@PathVariable Long id,
                                @RequestParam String subjectCode,
                                @RequestParam String subjectName,
                                @RequestParam(required = false) Integer credits,
                                @RequestParam(required = false) Long clazzId) {
        Subject subject = subjectService.getById(id);
        if (subject == null) {
            return "redirect:/subjects";
        }
        subject.setSubjectCode(subjectCode);
        subject.setSubjectName(subjectName);
        subject.setCredits(credits);
        subject.setClazz(clazzId != null ? clazzService.getById(clazzId) : null);
        subjectService.save(subject);
        return "redirect:/subjects";
    }

    @PostMapping("/subjects/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteSubject(@PathVariable Long id) {
        studentService.removeSubject(id);
        subjectService.delete(id);
        return "redirect:/subjects";
    }
}
