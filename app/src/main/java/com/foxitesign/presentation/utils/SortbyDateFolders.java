package com.foxitesign.presentation.utils;

import java.util.Comparator;

import xyz.core.documents.domain.AllFolder;

public class SortbyDateFolders implements Comparator<AllFolder> {
    boolean isAsc = true;

    public SortbyDateFolders(boolean isAsc) {
        this.isAsc = isAsc;
    }

    public int compare(AllFolder a, AllFolder b) {
        if (isAsc)
            return Long.compare(b.getFolderSentDate(), a.getFolderSentDate());
        else
            return Long.compare(a.getFolderSentDate(), b.getFolderSentDate());
    }
} 