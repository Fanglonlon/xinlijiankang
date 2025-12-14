package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.springboot.entity.Question;
import com.example.springboot.entity.Questionnaire;
import com.example.springboot.service.QuestionService;
import com.example.springboot.service.QuestionnaireService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/questionnaires")
public class QuestionnaireController {

    private final QuestionnaireService questionnaireService;
    private final QuestionService questionService;

    public QuestionnaireController(QuestionnaireService questionnaireService, QuestionService questionService) {
        this.questionnaireService = questionnaireService;
        this.questionService = questionService;
    }

    // 获取所有问卷（支持搜索）
    @GetMapping
    public ResponseEntity<?> getAllQuestionnaires(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String type) {
        QueryWrapper<Questionnaire> queryWrapper = new QueryWrapper<>();
        if (title != null && !title.isEmpty()) {
            queryWrapper.like("title", title);
        }
        if (type != null && !type.isEmpty()) {
            queryWrapper.eq("type", type);
        }
        queryWrapper.orderByDesc("created_at");
        return ResponseEntity.ok(questionnaireService.list(queryWrapper));
    }

    // 获取问卷详情
    @GetMapping("/{id}")
    public ResponseEntity<?> getQuestionnaire(@PathVariable Long id) {
        Questionnaire questionnaire = questionnaireService.getById(id);
        if (questionnaire == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(questionnaire);
    }

    // 获取问卷下的所有问题
    @GetMapping("/{id}/questions")
    public ResponseEntity<?> getQuestions(@PathVariable Long id) {
        QueryWrapper<Question> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("questionnaire_id", id);
        queryWrapper.orderByAsc("sequence");
        return ResponseEntity.ok(questionService.list(queryWrapper));
    }

    // 创建问卷
    @PostMapping
    public ResponseEntity<?> createQuestionnaire(@RequestBody Questionnaire questionnaire) {
        questionnaire.setCreatedAt(LocalDateTime.now());
        questionnaire.setUpdatedAt(LocalDateTime.now());
        boolean saved = questionnaireService.save(questionnaire);
        if (saved) {
            return ResponseEntity.ok(questionnaire);
        }
        return ResponseEntity.badRequest().body("Failed to create questionnaire");
    }

    // 创建问题
    @PostMapping("/{id}/questions")
    public ResponseEntity<?> addQuestion(@PathVariable Long id, @RequestBody Question question) {
        question.setQuestionnaireId(id);
        boolean saved = questionService.save(question);
        if (saved) {
            return ResponseEntity.ok(question);
        }
        return ResponseEntity.badRequest().body("Failed to add question");
    }
    
    // 更新问卷
    @PutMapping("/{id}")
    public ResponseEntity<?> updateQuestionnaire(@PathVariable Long id, @RequestBody Questionnaire questionnaire) {
        questionnaire.setQuestionnaireId(id);
        questionnaire.setUpdatedAt(LocalDateTime.now());
        boolean updated = questionnaireService.updateById(questionnaire);
        if (updated) {
            return ResponseEntity.ok(questionnaire);
        }
        return ResponseEntity.notFound().build();
    }

    // 删除问卷 (会级联删除问题，如果有数据库外键约束)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteQuestionnaire(@PathVariable Long id) {
        boolean removed = questionnaireService.removeById(id);
        if (removed) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
