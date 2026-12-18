package com.example.entity;

import java.io.Serializable;

public class Complain implements Serializable {
    private Integer id;
    private Integer userId;
    private Integer goalId;
    private String question;
    private String content;
    private String status;
    private String replay;
    private String comFinally;
    private String whatQuestion;

    public String getWhatQuestion() {
        return whatQuestion;
    }

    public void setWhatQuestion(String whatQuestion) {
        this.whatQuestion = whatQuestion;
    }

    public String getComFinally() {
        return comFinally;
    }

    public void setComFinally(String comFinally) {
        this.comFinally = comFinally;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getGoalId() {
        return goalId;
    }

    public void setGoalId(Integer goalId) {
        this.goalId = goalId;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReplay() {
        return replay;
    }

    public void setReplay(String replay) {
        this.replay = replay;
    }
}
