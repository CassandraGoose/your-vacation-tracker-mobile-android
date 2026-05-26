package com.example.vacationtracker.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.util.Date;

@Entity(tableName = "excursion",
        foreignKeys = @ForeignKey(entity = Vacation.class, parentColumns = "vacationID", childColumns = "vacationID", onDelete = ForeignKey.CASCADE))
public class Excursion {

    @Ignore
    public Excursion(String title, int vacationID, Date excursionDate) {
        this.title = title;
        this.vacationID = vacationID;
        this.excursionDate = excursionDate;
    }

    public Excursion() {
    }

    @PrimaryKey(autoGenerate = true)
    private int excursionID;

    private String title;

    private int vacationID;

    private Date excursionDate;

    public int getExcursionID() {
        return excursionID;
    }

    public void setExcursionID(int excursionID) {
        this.excursionID = excursionID;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Date getExcursionDate() {
        return excursionDate;
    }

    public void setExcursionDate(Date excursionDate) {
        this.excursionDate = excursionDate;
    }

    public int getVacationID() {
        return vacationID;
    }

    public void setVacationID(int vacationID) {
        this.vacationID = vacationID;
    }
}
