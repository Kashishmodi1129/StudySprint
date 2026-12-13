package com.studysprint.app.model;

import com.studysprint.app.interfaces.Identifiable;

import java.util.UUID;

/**
 * Represents an enrolled academic subject.
 */
public class Subject implements Identifiable {
    private String id;
    private String name;
    private String code;
    private String professor;
    private int credits;
    private int cardThemeIndex;

    public Subject(String id, String name, String code, String professor, int credits, int cardThemeIndex) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.professor = professor;
        this.credits = credits;
        this.cardThemeIndex = cardThemeIndex;
    }

    /**
     * Overloaded convenience constructor with default credits and theme.
     */
    public Subject(String name, String code, String professor) {
        this("sub_" + UUID.randomUUID().toString().substring(0, 8), name, code, professor, 3, 0);
    }

    @Override
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getProfessor() { return professor; }
    public void setProfessor(String professor) { this.professor = professor; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public int getCardThemeIndex() { return cardThemeIndex; }
    public void setCardThemeIndex(int cardThemeIndex) { this.cardThemeIndex = cardThemeIndex; }
}
