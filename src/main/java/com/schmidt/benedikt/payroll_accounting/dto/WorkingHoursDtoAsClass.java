package com.schmidt.benedikt.payroll_accounting.dto;

import java.util.Date;

public class WorkingHoursDtoAsClass {

    private Integer user;
    private Integer employee;
    private Date day;
    private Integer hours;

    public WorkingHoursDtoAsClass() {
    }

    public Integer getUser() {
        return user;
    }

    public void setUser(Integer user) {
        this.user = user;
    }

    public Integer getEmployee() {
        return employee;
    }

    public void setEmployee(Integer employee) {
        this.employee = employee;
    }

    public Date getDay() {
        return day;
    }

    public void setDay(Date day) {
        this.day = day;
    }

    public Integer getHours() {
        return hours;
    }

    public void setHours(Integer hours) {
        this.hours = hours;
    }
}
