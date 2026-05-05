package com.conveniencestore.service.PrintDocumentService;

import java.util.List;

public abstract class BaseDocumentMapper<SRC, ITEM> {

    public DocumentData map(SRC source, List<ITEM> items) {
        DocumentData doc = new DocumentData();

        mapHeader(doc, source);
        mapPeople(doc, source);
        mapPartner(doc, source);
        mapItems(doc, items);
        mapSummary(doc, source);
        mapNote(doc, source);

        return doc;
    }

    protected abstract void mapHeader(DocumentData doc, SRC source);
    protected abstract void mapPeople(DocumentData doc, SRC source);
    protected abstract void mapPartner(DocumentData doc, SRC source);
    protected abstract void mapItems(DocumentData doc, List<ITEM> items);
    protected abstract void mapSummary(DocumentData doc, SRC source);
    protected abstract void mapNote(DocumentData doc, SRC source);
}