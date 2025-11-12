package com.quiz.app.service;

import com.quiz.app.dto.StartQuizRequest;
import com.quiz.app.dto.StartQuizResponse;
import com.quiz.app.dto.SubmitQuizRequest;
import com.quiz.app.dto.SubmitQuizResponse;
import com.quiz.app.model.Question;
import com.quiz.app.repo.QuestionRepo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class QuizService {

    private final QuestionRepo questionRepository;

    public QuizService(QuestionRepo questionRepository) {
        this.questionRepository = questionRepository;
    }

    public StartQuizResponse startQuiz(StartQuizRequest request) {
        List<Question> questions = questionRepository.findAll();

        if (request.topic() != null && !request.topic().isEmpty()) {
            questions = questions.stream()
                    .filter(q -> request.topic().equalsIgnoreCase(q.getTopic()))
                    .toList();
        }

        if (request.difficulty() != null) {
            questions = questions.stream()
                    .filter(q -> q.getDifficulty() == request.difficulty())
                    .toList();
        }

        if (request.limit() != null && request.limit() > 0 && request.limit() < questions.size()) {
            questions = questions.subList(0, request.limit());
        }

        List<StartQuizResponse.QuestionDTO> questionDTOs = questions.stream()
                .map(q -> new StartQuizResponse.QuestionDTO(
                        q.getId(),
                        q.getTitle(),
                        q.getDescription(),
                        q.getOptions(),
                        q.getDifficulty(),
                        q.getTopic()
                ))
                .toList();

        return new StartQuizResponse(request.username(), System.currentTimeMillis(), questionDTOs);
    }

    public SubmitQuizResponse submitQuiz(SubmitQuizRequest request) {
        List<SubmitQuizRequest.Answer> answers = request.answers();
        if (answers == null || answers.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one answer must be provided.");
        }

        List<Long> questionIds = answers.stream()
                .map(answer -> {
                    Long questionId = answer.questionId();
                    if (questionId == null) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each answer must include a questionId.");
                    }
                    if (answer.selectedIndex() == null) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each answer must include a selectedIndex.");
                    }
                    return questionId;
                })
                .toList();

        Map<Long, Question> questionLookup = questionRepository.findAllById(questionIds).stream()
                .collect(Collectors.toMap(Question::getId, q -> q, (existing, replacement) -> existing));

        int correct = 0;
        List<SubmitQuizResponse.Result> results = new ArrayList<>();

        for (SubmitQuizRequest.Answer answer : answers) {
            Long questionId = answer.questionId();
            int selectedIndex = answer.selectedIndex();

            Question q = questionLookup.get(questionId);

            if (q == null) {
                results.add(new SubmitQuizResponse.Result(questionId, false, -1, selectedIndex));
                continue;
            }

            int correctIndex = q.getCorrectAnswerIndex();
            boolean isCorrect = (selectedIndex == correctIndex);
            if (isCorrect) {
                correct++;
            }

            results.add(new SubmitQuizResponse.Result(q.getId(), isCorrect, correctIndex, selectedIndex));
        }

        int percentage = results.isEmpty() ? 0 : (correct * 100) / results.size();

        return new SubmitQuizResponse(results.size(), correct, percentage, results);
    }
}
