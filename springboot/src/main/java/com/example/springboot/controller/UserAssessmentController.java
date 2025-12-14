package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.UserAnswer;
import com.example.springboot.entity.UserAssessment;
import com.example.springboot.service.UserAnswerService;
import com.example.springboot.service.UserAssessmentService;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/assessments")
public class UserAssessmentController {

    private final UserAssessmentService assessmentService;
    private final UserAnswerService answerService;

    public UserAssessmentController(UserAssessmentService assessmentService, UserAnswerService answerService) {
        this.assessmentService = assessmentService;
        this.answerService = answerService;
    }

    // 获取所有测评记录（管理员用）
    @GetMapping
    public ResponseEntity<?> getAllAssessments(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long questionnaireId) {
        Page<UserAssessment> assessmentPage = new Page<>(page, size);
        QueryWrapper<UserAssessment> queryWrapper = new QueryWrapper<>();
        if (userId != null) {
            queryWrapper.eq("user_id", userId);
        }
        if (questionnaireId != null) {
            queryWrapper.eq("questionnaire_id", questionnaireId);
        }
        queryWrapper.orderByDesc("created_at");
        return ResponseEntity.ok(assessmentService.page(assessmentPage, queryWrapper));
    }

    // 提交测评
    @PostMapping
    @Transactional
    public ResponseEntity<?> submitAssessment(@RequestBody AssessmentSubmissionDto submission) {
        UserAssessment assessment = new UserAssessment();
        assessment.setUserId(submission.getUserId());
        assessment.setQuestionnaireId(submission.getQuestionnaireId());
        assessment.setScore(submission.getTotalScore());
        assessment.setResultDescription(submission.getResultDescription());
        assessment.setCreatedAt(LocalDateTime.now());
        
        boolean savedAssessment = assessmentService.save(assessment);
        if (!savedAssessment) {
            return ResponseEntity.badRequest().body("Failed to save assessment");
        }
        
        if (submission.getAnswers() != null) {
            for (AnswerDto answerDto : submission.getAnswers()) {
                UserAnswer answer = new UserAnswer();
                answer.setAssessmentId(assessment.getAssessmentId());
                answer.setQuestionId(answerDto.getQuestionId());
                answer.setSelectedOption(answerDto.getSelectedOption());
                answer.setScore(answerDto.getScore());
                answerService.save(answer);
            }
        }
        
        return ResponseEntity.ok(assessment);
    }

    // 获取用户的测评历史
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserHistory(@PathVariable Long userId) {
        QueryWrapper<UserAssessment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("created_at");
        return ResponseEntity.ok(assessmentService.list(queryWrapper));
    }


    // 获取单次测评详情（包含答案）
    @GetMapping("/{id}")
    public ResponseEntity<?> getAssessmentDetail(@PathVariable Long id) {
        UserAssessment assessment = assessmentService.getById(id);
        if (assessment == null) {
            return ResponseEntity.notFound().build();
        }
        
        QueryWrapper<UserAnswer> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("assessment_id", id);
        List<UserAnswer> answers = answerService.list(queryWrapper);
        
        return ResponseEntity.ok(new AssessmentDetailDto(assessment, answers));
    }

    @Data
    public static class AssessmentSubmissionDto {
        private Long userId;
        private Long questionnaireId;
        private Integer totalScore;
        private String resultDescription;
        private List<AnswerDto> answers;
    }

    @Data
    public static class AnswerDto {
        private Long questionId;
        private Integer selectedOption;
        private Integer score;
    }
    
    @Data
    public static class AssessmentDetailDto {
        private UserAssessment assessment;
        private List<UserAnswer> answers;
        
        public AssessmentDetailDto(UserAssessment assessment, List<UserAnswer> answers) {
            this.assessment = assessment;
            this.answers = answers;
        }
    }
}
