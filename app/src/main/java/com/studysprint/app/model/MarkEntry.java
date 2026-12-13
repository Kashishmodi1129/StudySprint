package com.studysprint.app.model;

import com.studysprint.app.interfaces.Identifiable;
import com.studysprint.app.utils.DateUtils;

import java.util.UUID;

/**
 * Represents a recorded mark or assessment score.
 */
public class MarkEntry implements Identifiable {
    private String id;
    private String subject;
    private String assessmentTitle;
    private double scoreObtained;
    private double maxScore;
    private String dateDisplay;

    public MarkEntry(String id, String subject, String assessmentTitle,
                     double scoreObtained, double maxScore, String dateDisplay) {
        this.id = id;
        this.subject = subject;
        this.assessmentTitle = assessmentTitle;
        this.scoreObtained = scoreObtained;
        this.maxScore = maxScore;
        this.dateDisplay = dateDisplay;
    }

    /**
     * Overloaded convenience constructor that defaults dateDisplay to today.
     */
    public MarkEntry(String subject, String assessmentTitle, double scoreObtained, double maxScore) {
        this("mk_" + UUID.randomUUID().toString().substring(0, 8),
                subject, assessmentTitle, scoreObtained, maxScore, DateUtils.getTodayFormattedFull());
    }

    @Override
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getAssessmentTitle() { return assessmentTitle; }
    public void setAssessmentTitle(String assessmentTitle) { this.assessmentTitle = assessmentTitle; }

    public double getScoreObtained() { return scoreObtained; }
    public void setScoreObtained(double scoreObtained) { this.scoreObtained = scoreObtained; }

    public double getMaxScore() { return maxScore; }
    public void setMaxScore(double maxScore) { this.maxScore = maxScore; }

    public String getDateDisplay() { return dateDisplay; }
    public void setDateDisplay(String dateDisplay) { this.dateDisplay = dateDisplay; }

    public int getPercentage() {
        if (maxScore <= 0) return 0;
        return (int) Math.round((scoreObtained / maxScore) * 100.0);
    }
}
