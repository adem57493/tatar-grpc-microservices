package com.tatarca.dictionary.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

/**
 * Sözlük Girişi Entity
 * Tatarca-İngilizce kelime verisini temsil eder
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "dictionary_entries")
public class DictionaryEntry {

    @Id
    private String id;

    @TextIndexed(weight = 10)
    @Indexed
    private String word;

    @Indexed
    private String pos; // Part of speech: noun, verb, adj, etc.

    private String lang;

    private String langCode;

    private List<Sense> senses;

    private List<WordForm> forms;

    private String etymologyText;

    private List<HeadTemplate> headTemplates;

    /**
     * Kelime Anlamı
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Sense {
        private String id;
        
        @TextIndexed(weight = 5)
        private List<String> glosses;
        
        private List<String> tags;
        private List<Example> examples;
        private List<Link> links;
        private List<AltOf> altOf;
        private List<Category> categories;
        private List<Related> related;
    }

    /**
     * Örnek Cümle
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Example {
        private String text;
        private String english;
        private String translation;
        private String ref;
        private String type;
    }

    /**
     * Kelime Formu
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WordForm {
        private String form;
        private List<String> tags;
        private String source;
        private String roman;
    }

    /**
     * Link Bilgisi
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Link {
        private String word;
        private String target;
    }

    /**
     * Alternatif Form
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AltOf {
        private String word;
        private String extra;
    }

    /**
     * Kategori
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Category {
        private String name;
        private String kind;
        private String source;
        private String orig;
        private String langcode;
    }

    /**
     * İlişkili Kelime
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Related {
        private String word;
    }

    /**
     * Head Template
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HeadTemplate {
        private String name;
        private Object args;
        private String expansion;
    }
}







