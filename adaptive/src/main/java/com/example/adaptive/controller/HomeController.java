package com.example.adaptive.controller;

import com.example.adaptive.entity.Question;
import com.example.adaptive.entity.Result;
import com.example.adaptive.entity.Student;
import com.example.adaptive.service.QuizService;
import com.example.adaptive.service.ResultService;
import com.example.adaptive.service.StudentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private QuizService quizService;

    @Autowired
    private ResultService resultService;

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/login")
    public String checkLogin(@RequestParam String email,
                             @RequestParam String password,
                             Model model,
                             HttpSession session) {

        Student student = studentService.findByEmail(email);

        if (student != null && student.getPassword().equals(password)) {
            session.setAttribute("studentName", student.getName());
            model.addAttribute("studentName", student.getName());
            return "dashboard";
        } else {
            model.addAttribute("error", "Invalid email or password");
            return "login";
        }
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @PostMapping("/register")
    public String saveRegister(Student student, Model model) {
        Student existing = studentService.findByEmail(student.getEmail());

        if (existing != null) {
            model.addAttribute("error", "Email already exists");
            return "register";
        }

        student.setLevel("BEGINNER");
        studentService.saveStudent(student);

        model.addAttribute("success", "Registration successful. Please login.");
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        model.addAttribute("studentName", session.getAttribute("studentName"));
        return "dashboard";
    }

    @GetMapping("/quiz")
    public String quiz(Model model, HttpSession session) {

        session.setAttribute("score", 0);
        session.setAttribute("wrong", 0);
        session.setAttribute("skipped", 0);
        session.setAttribute("questionNumber", 1);

        List<Long> shown = new ArrayList<>();
        session.setAttribute("shownQuestionIds", shown);

        Question q = quizService.getFirstQuestion(shown);

        if (q != null) {
            shown.add(q.getId());
        }

        model.addAttribute("question", q);
        model.addAttribute("questionNumber", 1);

        return "quiz";
    }

    @PostMapping("/quiz")
    public String submitQuiz(@RequestParam Long questionId,
                             @RequestParam(required = false) String answer,
                             Model model,
                             HttpSession session) {

        Integer scoreObj = (Integer) session.getAttribute("score");
        Integer wrongObj = (Integer) session.getAttribute("wrong");
        Integer skippedObj = (Integer) session.getAttribute("skipped");
        Integer qnObj = (Integer) session.getAttribute("questionNumber");

        int score = scoreObj != null ? scoreObj : 0;
        int wrong = wrongObj != null ? wrongObj : 0;
        int skipped = skippedObj != null ? skippedObj : 0;
        int qn = qnObj != null ? qnObj : 1;

        @SuppressWarnings("unchecked")
        List<Long> shown = (List<Long>) session.getAttribute("shownQuestionIds");

        if (shown == null) {
            shown = new ArrayList<>();
        }

        Question current = quizService.getQuestionById(questionId);

        boolean correct = false;

        if (answer == null || answer.isEmpty()) {
            skipped++;
            model.addAttribute("message", "Skipped → Easier question");
        } else {
            correct = quizService.isCorrectAnswer(questionId, answer);

            if (correct) {
                score++;
                model.addAttribute("message", "Correct → Harder question");
            } else {
                wrong++;
                model.addAttribute("message", "Wrong → Easier question");
            }
        }

        if (qn >= 5) {
            session.setAttribute("score", score);
            session.setAttribute("wrong", wrong);
            session.setAttribute("skipped", skipped);
            return "redirect:/result";
        }

        String nextLevel = quizService.getNextDifficulty(current.getDifficultyLevel(), correct);
        Question nextQ = quizService.getNextQuestion(nextLevel, shown);

        if (nextQ == null) {
            session.setAttribute("score", score);
            session.setAttribute("wrong", wrong);
            session.setAttribute("skipped", skipped);
            return "redirect:/result";
        }

        shown.add(nextQ.getId());

        session.setAttribute("score", score);
        session.setAttribute("wrong", wrong);
        session.setAttribute("skipped", skipped);
        session.setAttribute("questionNumber", qn + 1);
        session.setAttribute("shownQuestionIds", shown);

        model.addAttribute("question", nextQ);
        model.addAttribute("questionNumber", qn + 1);

        return "quiz";
    }

    @GetMapping("/result")
    public String result(HttpSession session, Model model) {

        Integer scoreObj = (Integer) session.getAttribute("score");
        Integer wrongObj = (Integer) session.getAttribute("wrong");
        Integer skippedObj = (Integer) session.getAttribute("skipped");
        String name = (String) session.getAttribute("studentName");

        int score = scoreObj != null ? scoreObj : 0;
        int wrong = wrongObj != null ? wrongObj : 0;
        int skipped = skippedObj != null ? skippedObj : 0;

        if (name == null) {
            name = "Student";
        }

        String level;
        if (score <= 2) {
            level = "Beginner";
        } else if (score <= 4) {
            level = "Intermediate";
        } else {
            level = "Advanced";
        }

        Result r = new Result();
        r.setStudentName(name);
        r.setScore(score);
        r.setWrongAnswers(wrong);
        r.setSkippedQuestions(skipped);
        r.setLevel(level);

        resultService.saveResult(r);

        model.addAttribute("score", score);
        model.addAttribute("wrong", wrong);
        model.addAttribute("skipped", skipped);
        model.addAttribute("level", level);

        return "result";
    }

    @GetMapping("/history")
    public String history(HttpSession session, Model model) {
        String name = (String) session.getAttribute("studentName");
        model.addAttribute("results", resultService.getResultsByStudentName(name));
        return "history";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}