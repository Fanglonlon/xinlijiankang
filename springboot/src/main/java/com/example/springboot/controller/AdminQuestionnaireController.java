package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.springboot.dto.QuestionItem;
import com.example.springboot.dto.QuestionnaireCreateRequest;
import com.example.springboot.dto.QuestionsBulkCreateRequest;
import com.example.springboot.entity.Question;
import com.example.springboot.entity.Questionnaire;
import com.example.springboot.service.QuestionService;
import com.example.springboot.service.QuestionnaireService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/questionnaires")
public class AdminQuestionnaireController {

    private final QuestionnaireService questionnaireService;
    private final QuestionService questionService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AdminQuestionnaireController(QuestionnaireService questionnaireService, QuestionService questionService) {
        this.questionnaireService = questionnaireService;
        this.questionService = questionService;
    }

    // 列出问卷
    @GetMapping
    public ResponseEntity<List<Questionnaire>> list(@RequestParam(value = "title", required = false) String title,
                                                    @RequestParam(value = "type", required = false) String type) {
        LambdaQueryWrapper<Questionnaire> wrapper = new LambdaQueryWrapper<>();
        if (title != null && !title.trim().isEmpty()) {
            wrapper.like(Questionnaire::getTitle, title.trim());
        }
        if (type != null && !type.trim().isEmpty()) {
            wrapper.eq(Questionnaire::getType, type.trim().toUpperCase());
        }
        List<Questionnaire> list = questionnaireService.list(wrapper.orderByDesc(Questionnaire::getCreatedAt));
        return ResponseEntity.ok(list);
    }

    // 创建问卷
    @PostMapping
    public ResponseEntity<Questionnaire> create(@RequestBody QuestionnaireCreateRequest req) {
        Questionnaire q = new Questionnaire();
        q.setTitle(req.getTitle());
        q.setDescription(req.getDescription());
        q.setType(req.getType() == null ? "OTHER" : req.getType().trim().toUpperCase());
        q.setScoringRules(req.getScoringRules());
        q.setCreatedAt(LocalDateTime.now());
        q.setUpdatedAt(LocalDateTime.now());
        boolean ok = questionnaireService.save(q);
        return ok ? ResponseEntity.ok(q) : ResponseEntity.badRequest().build();
    }

    // 更新问卷
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable("id") Long id, @RequestBody QuestionnaireCreateRequest req) {
        Questionnaire existing = questionnaireService.getById(id);
        if (existing == null) return ResponseEntity.notFound().build();
        if (req.getTitle() != null) existing.setTitle(req.getTitle());
        if (req.getDescription() != null) existing.setDescription(req.getDescription());
        if (req.getType() != null) existing.setType(req.getType().trim().toUpperCase());
        if (req.getScoringRules() != null) existing.setScoringRules(req.getScoringRules());
        existing.setUpdatedAt(LocalDateTime.now());
        boolean ok = questionnaireService.updateById(existing);
        return ok ? ResponseEntity.ok(existing) : ResponseEntity.badRequest().build();
    }

    // 删除问卷（questions 表外键ON DELETE CASCADE，数据库负责级联）
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        boolean ok = questionnaireService.removeById(id);
        return ok ? ResponseEntity.ok().build() : ResponseEntity.badRequest().build();
    }

    // 查询问卷下的题目
    @GetMapping("/{id}/questions")
    public ResponseEntity<List<Question>> listQuestions(@PathVariable("id") Long id) {
        List<Question> list = questionService.list(new LambdaQueryWrapper<Question>().eq(Question::getQuestionnaireId, id).orderByAsc(Question::getSequence));
        return ResponseEntity.ok(list);
    }

    // 批量创建题目
    @PostMapping("/{id}/questions")
    public ResponseEntity<?> bulkCreate(@PathVariable("id") Long id, @RequestBody QuestionsBulkCreateRequest req) {
        Questionnaire existing = questionnaireService.getById(id);
        if (existing == null) return ResponseEntity.notFound().build();
        if (req.getItems() == null || req.getItems().isEmpty()) return ResponseEntity.badRequest().build();
        List<Question> toSave = new ArrayList<>();
        for (QuestionItem item : req.getItems()) {
            Question q = new Question();
            q.setQuestionnaireId(id);
            q.setSequence(item.getSequence());
            q.setContent(item.getContent());
            q.setCategory(item.getCategory());
            q.setIsReverse(item.getIsReverse());
            try {
                q.setOptions(item.getOptions() == null ? new ArrayList<>() : item.getOptions());
            } catch (Exception e) {
                q.setOptions(new ArrayList<>());
            }
            toSave.add(q);
        }
        boolean ok = questionService.saveBatch(toSave);
        return ok ? ResponseEntity.ok(toSave.size()) : ResponseEntity.badRequest().build();
    }

    // 更新/删除单题
    @PutMapping("/questions/{qid}")
    public ResponseEntity<?> updateQuestion(@PathVariable("qid") Long qid, @RequestBody QuestionItem item) {
        Question existing = questionService.getById(qid);
        if (existing == null) return ResponseEntity.notFound().build();
        if (item.getSequence() != null) existing.setSequence(item.getSequence());
        if (item.getContent() != null) existing.setContent(item.getContent());
        if (item.getCategory() != null) existing.setCategory(item.getCategory());
        if (item.getIsReverse() != null) existing.setIsReverse(item.getIsReverse());
        if (item.getOptions() != null) {
            existing.setOptions(item.getOptions());
        }
        boolean ok = questionService.updateById(existing);
        return ok ? ResponseEntity.ok(existing) : ResponseEntity.badRequest().build();
    }

    @DeleteMapping("/questions/{qid}")
    public ResponseEntity<?> deleteQuestion(@PathVariable("qid") Long qid) {
        boolean ok = questionService.removeById(qid);
        return ok ? ResponseEntity.ok().build() : ResponseEntity.badRequest().build();
    }

    // 文档上传：支持 CSV 或 JSON
    // CSV 格式：第一行为表头，可为 sequence,content,options；options 以 | 分隔
    // JSON 格式：{"title":"...","type":"PHQ9","description":"...","questions":[{"sequence":1,"content":"...","options":["从不","有时","经常"]}]}
    @PostMapping("/upload")
    public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file,
                                    @RequestParam("title") String title,
                                    @RequestParam(value = "type", required = false) String type,
                                    @RequestParam(value = "description", required = false) String description) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body("文件为空");
        }
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        try {
            Questionnaire q = new Questionnaire();
            q.setTitle(title);
            q.setDescription(description);
            q.setType(type == null ? "OTHER" : type.trim().toUpperCase());
            q.setCreatedAt(LocalDateTime.now());
            q.setUpdatedAt(LocalDateTime.now());
            questionnaireService.save(q);

            List<Question> toSave = new ArrayList<>();
            if (filename.endsWith(".json")) {
                // 按 JSON 解析
                String jsonStr = new String(file.getBytes(), StandardCharsets.UTF_8);
                var node = objectMapper.readTree(jsonStr);
                var arr = node.get("questions");
                if (arr != null && arr.isArray()) {
                    for (var it : arr) {
                        Question qq = new Question();
                        qq.setQuestionnaireId(q.getQuestionnaireId());
                        qq.setSequence(it.get("sequence") == null ? null : it.get("sequence").asInt());
                        qq.setContent(it.get("content").asText());
                        var optsNode = it.get("options");
                        if (optsNode != null && optsNode.isArray()) {
                            qq.setOptions(objectMapper.convertValue(optsNode, List.class));
                        } else {
                            qq.setOptions(new ArrayList<>());
                        }
                        if (it.has("category")) {
                            qq.setCategory(it.get("category").asText());
                        }
                        if (it.has("isReverse")) {
                            qq.setIsReverse(it.get("isReverse").asBoolean());
                        } else if (it.has("reverse")) {
                            qq.setIsReverse(it.get("reverse").asBoolean());
                        }
                        toSave.add(qq);
                    }
                }
            } else {
                // 默认按 CSV 解析（兼容两种格式）
                // 1) 旧格式：sequence,content,options（options 以 | 分隔，至少3列）
                // 2) 新格式：id,type,category,question,option_a,option_b,option_c,option_d,reverse（至少9列）
                BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
                List<String> lines = reader.lines().collect(Collectors.toList());
                if (lines.isEmpty()) {
                    // 空文件，直接返回
                } else {
                    // 预扫描，定位真正的表头（避免像 `type,category` 这类前导行被当作数据）
                    int headerIndex = -1;
                    boolean headerIsNew = false;
                    for (int i = 0; i < lines.size(); i++) {
                        String ln = lines.get(i).trim();
                        if (ln.isEmpty()) continue;
                        String[] hp = ln.split(",");
                        java.util.Map<String, Integer> tmp = new java.util.HashMap<>();
                        for (int j = 0; j < hp.length; j++) tmp.put(hp[j].trim().toLowerCase(), j);
                        boolean maybeNew = tmp.containsKey("question") && (tmp.containsKey("option_a") || tmp.containsKey("optiona"));
                        boolean maybeOld = tmp.containsKey("sequence") && tmp.containsKey("content") && hp.length >= 3;
                        if (maybeNew || maybeOld) {
                            headerIndex = i;
                            headerIsNew = maybeNew;
                            break;
                        }
                        // 如果列数非常少（<3），极大概率不是有效数据行，跳过
                        if (hp.length < 3) {
                            continue;
                        } else {
                            // 看到一个看起来像数据的行但没有识别到表头，继续扫描后续行以避免误判
                            continue;
                        }
                    }

                    // 如果未识别到显式表头，就从第一行开始，但后续也会做列数过滤
                    int start = headerIndex >= 0 ? headerIndex + 1 : 0;

                    // 构建表头映射（如果识别到了）
                    java.util.Map<String, Integer> hmap = new java.util.HashMap<>();
                    if (headerIndex >= 0) {
                        String[] headerParts = lines.get(headerIndex).split(",");
                        for (int hi = 0; hi < headerParts.length; hi++) {
                            hmap.put(headerParts[hi].trim().toLowerCase(), hi);
                        }
                    }

                    boolean newFormat = headerIsNew;

                    for (int i = start; i < lines.size(); i++) {
                        String line = lines.get(i).trim();
                        if (line.isEmpty()) continue;
                        String[] parts = line.split(",");

                        // 按格式所需的最小列数过滤，避免把 `type,category` 之类前导行当做题目
                        if (newFormat) {
                            if (parts.length < 9) continue; // 新格式至少9列
                        } else {
                            if (parts.length < 3) continue; // 旧格式至少3列
                        }

                        // 去除每个字段首尾的引号
                        for (int pi = 0; pi < parts.length; pi++) {
                            String s = parts[pi].trim();
                            if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
                                s = s.substring(1, s.length() - 1);
                            }
                            parts[pi] = s;
                        }

                        Question qq = new Question();
                        qq.setQuestionnaireId(q.getQuestionnaireId());

                        if (newFormat) {
                            // 新格式：优先使用 id 作为 sequence，内容取 question，选项取 A-D
                            Integer sequence = null;
                            try {
                                Integer idx = hmap.get("id");
                                if (idx != null && idx >= 0 && idx < parts.length) {
                                    sequence = Integer.parseInt(parts[idx]);
                                }
                            } catch (Exception ignored) {}
                            if (sequence == null) sequence = i - start + 1;
                            qq.setSequence(sequence);

                            Integer qi = hmap.get("question");
                            if (qi != null && qi >= 0 && qi < parts.length) {
                                qq.setContent(parts[qi]);
                            } else {
                                // 缺少 question 列，跳过该行
                                continue;
                            }

                            java.util.List<String> opts = new java.util.ArrayList<>();
                            String[] optKeys = new String[]{"option_a", "option_b", "option_c", "option_d"};
                            for (String key : optKeys) {
                                Integer oi = hmap.get(key);
                                if (oi != null && oi >= 0 && oi < parts.length) {
                                    String val = parts[oi].trim();
                                    if (!val.isEmpty()) opts.add(val);
                                }
                            }
                            qq.setOptions(opts);

                            // 新增：分类与反向计分
                            Integer ci = hmap.get("category");
                            if (ci != null && ci >= 0 && ci < parts.length) {
                                String cat = parts[ci].trim();
                                if (!cat.isEmpty()) qq.setCategory(cat);
                            }
                            Integer ri = hmap.get("reverse");
                            if (ri != null && ri >= 0 && ri < parts.length) {
                                String rv = parts[ri].trim().toLowerCase();
                                boolean isRev = "1".equals(rv) || "true".equals(rv) || "y".equals(rv) || "yes".equals(rv);
                                qq.setIsReverse(isRev);
                            } else {
                                qq.setIsReverse(false);
                            }
                        } else {
                            // 旧格式兼容：sequence,content,options(| 分隔)
                            try { qq.setSequence(Integer.parseInt(parts[0].trim())); } catch (Exception e) { qq.setSequence(i - start + 1); }
                            qq.setContent(parts[1].trim());
                            String[] opts = parts[2].split("\\|");
                            qq.setOptions(java.util.Arrays.stream(opts).map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList()));
                            qq.setIsReverse(false);
                        }
                        toSave.add(qq);
                    }
                }
            }
            if (!toSave.isEmpty()) {
                questionService.saveBatch(toSave);
            }
            java.util.Map<String, Object> resp = new java.util.HashMap<>();
            resp.put("questionnaireId", q.getQuestionnaireId());
            resp.put("createdQuestions", toSave.size());
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("解析失败: " + e.getMessage());
        }
    }
}