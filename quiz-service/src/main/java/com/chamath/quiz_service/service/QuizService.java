package com.chamath.quiz_service.service;

import com.chamath.quiz_service.dao.QuizDao;
import com.chamath.quiz_service.feign.QuizInterface;
import com.chamath.quiz_service.model.QuestionWrapper;
import com.chamath.quiz_service.model.Quiz;
import com.chamath.quiz_service.model.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class QuizService {

    @Autowired
    QuizDao quizDao;

    @Autowired
    QuizInterface quizInterface;

    public ResponseEntity<String> createQuiz(String category, int numQ, String title) {
        List<Integer> questions = quizInterface.getQuestionsForQuiz(category, numQ).getBody();

        Quiz quiz = new Quiz();
        quiz.setTitle(title);
        quiz.setQuestions(questions);
        quizDao.save(quiz);

        return new ResponseEntity<>("Success", HttpStatus.CREATED);

    }

    public ResponseEntity<List<QuestionWrapper>> getQuizQuestions(int id) {
        Optional<Quiz> quiz = quizDao.findById(id);
        List<Integer> questionsIdsFromDb = quiz.get().getQuestions();
        List<QuestionWrapper> questionWrapperList = quizInterface.getQuestionsFromQuizId(questionsIdsFromDb).getBody();
        return new ResponseEntity<>(questionWrapperList, HttpStatus.OK);
    }

    public ResponseEntity<Integer> calculateResults(int id, List<Response> responses) {
        return quizInterface.getScore(responses);
    }
}
