package com.foxitesign.presentation.utils;

import java.util.Comparator;

import xyz.core.templates.domain.Templates;

public class SortbyName implements Comparator<Templates> {
    private boolean isAsc;

    public SortbyName(boolean isAsc) {
        this.isAsc = isAsc;

    }

    public int compare(Templates a, Templates b) {
        if (isAsc)
            return a.getTemplateName().toLowerCase().compareTo(b.getTemplateName().toLowerCase());

        else
            return b.getTemplateName().toLowerCase().compareTo(a.getTemplateName().toLowerCase());

    }
} 