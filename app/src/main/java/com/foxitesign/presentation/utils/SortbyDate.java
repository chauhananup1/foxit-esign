package com.foxitesign.presentation.utils;

import java.util.Comparator;

import xyz.core.templates.domain.Templates;

public class SortbyDate implements Comparator<Templates> {
    boolean isAsc = true;

    public SortbyDate(boolean isAsc) {
        this.isAsc = isAsc;
    }

    public int compare(Templates a, Templates b) {
        if (isAsc)
            return Long.compare(b.getTemplateLastUpdateDate(), a.getTemplateLastUpdateDate());

        else
            return Long.compare(a.getTemplateLastUpdateDate(), b.getTemplateLastUpdateDate());
    }
} 