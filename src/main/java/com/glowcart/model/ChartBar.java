package com.glowcart.model;

import java.math.BigDecimal;

/** One bar of a dashboard chart. The percent sets the length of the bar. */
public class ChartBar {

    private String label;
    private BigDecimal value;
    private int percent;

    public ChartBar(String label, BigDecimal value) {
        this.label = label;
        this.value = value;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public BigDecimal getValue() {
        return value;
    }

    public void setValue(BigDecimal value) {
        this.value = value;
    }

    public int getPercent() {
        return percent;
    }

    public void setPercent(int percent) {
        this.percent = percent;
    }
}
