package com.spring.app.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.Test;

/**
 * Юнит-тесты разбора строки поиска {@link SearchQueryParser}.
 */
class SearchQueryParserTest {

    @Test
    void parsesTitleSubstring() {
        SearchQuery query = SearchQueryParser.parse("фудзияма поездка");

        assertThat(query.titleSubstring()).isEqualTo("фудзияма поездка");
        assertThat(query.tags()).isEmpty();
    }

    @Test
    void parsesTags() {
        SearchQuery query = SearchQueryParser.parse("#java #spring");

        assertThat(query.titleSubstring()).isEmpty();
        assertThat(query.tags()).containsExactlyInAnyOrder("java", "spring");
    }

    @Test
    void parsesMixedTitleAndTags() {
        SearchQuery query = SearchQueryParser.parse("поездка #java горы #spring");

        assertThat(query.titleSubstring()).isEqualTo("поездка горы");
        assertThat(query.tags()).containsExactlyInAnyOrder("java", "spring");
    }

    @Test
    void removesEmptyWords() {
        SearchQuery query = SearchQueryParser.parse("   поездка    #java   ");

        assertThat(query.titleSubstring()).isEqualTo("поездка");
        assertThat(query.tags()).containsExactly("java");
    }

    @Test
    void ignoresStandaloneHash() {
        SearchQuery query = SearchQueryParser.parse("# поездка");

        assertThat(query.titleSubstring()).isEqualTo("поездка");
        assertThat(query.tags()).isEmpty();
    }

    @Test
    void handlesNullAndBlank() {
        assertThat(SearchQueryParser.parse(null).titleSubstring()).isEmpty();
        assertThat(SearchQueryParser.parse(null).tags()).isEqualTo(Set.of());
        assertThat(SearchQueryParser.parse("   ").titleSubstring()).isEmpty();
        assertThat(SearchQueryParser.parse("   ").tags()).isEmpty();
    }
}
