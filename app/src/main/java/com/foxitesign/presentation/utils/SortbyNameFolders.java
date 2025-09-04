package com.foxitesign.presentation.utils;

import java.util.Comparator;

import xyz.core.documents.domain.AllFolder;
import xyz.core.templates.domain.Templates;

public class SortbyNameFolders implements Comparator<AllFolder> {
    private boolean isAsc;

    public SortbyNameFolders(boolean isAsc) {
        this.isAsc = isAsc;
    }

    public int compare(AllFolder a, AllFolder b) {
        if (isAsc)
            return a.getFolderName().toLowerCase().compareTo(b.getFolderName().toLowerCase());
            //return a.fileName.compareTo(b.fileName);
        else
            return b.getFolderName().toLowerCase().compareTo(a.getFolderName().toLowerCase());
        //return b.fileName.compareTo(a.fileName);

    }
} 