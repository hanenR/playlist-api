package fr.natixis.playlist_api.recommendation;

import fr.natixis.playlist_api.TestData;
import fr.natixis.playlist_api.domain.Song;
import fr.natixis.playlist_api.mapper.Mappers;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RecommenderTest {

    private final GenreCompatibility compat = new GenreCompatibility(Map.of("rock", List.of("metal")));
    private final Recommender recommender = new Recommender(List.of(
            new GenreMatchRule(), new GenreCompatibilityRule(compat), new ArtistAffinityRule()));

    private final Song r1 = TestData.song(1, "a", "Queen", "rock");
    private final Song r2 = TestData.song(2, "b", "Queen", "Rock");
    private final Song m1 = TestData.song(3, "c", "Other", "metal");
    private final Song p1 = TestData.song(4, "d", "Pop", "pop");

    @Test
    void compatibility() {
        assertThat(compat.areCompatible("ROCK", "metal")).isTrue();
        assertThat(compat.areCompatible("metal", "rock")).isTrue();
        assertThat(compat.areCompatible("rock", "pop")).isFalse();
        assertThat(new GenreCompatibility(null).areCompatible("a", "b")).isFalse();
    }

    @Test
    void profile() {
        PlaylistProfile profile = PlaylistProfile.of(List.of(r1, p1));
        assertThat(profile.size()).isEqualTo(2);
        assertThat(profile.genreShare()).containsEntry("rock", 0.5).containsEntry("pop", 0.5);
        assertThat(profile.artists()).containsExactlyInAnyOrder("queen", "pop");
    }

    @Test
    void recommendRanksAndExplains() {
        List<Recommendation> result = recommender.recommend(List.of(r1), List.of(r1, r2, m1, p1), 10);

        assertThat(result).extracting(r -> r.song().getId()).containsExactly(2L, 3L);
        assertThat(result.get(0).score()).isGreaterThan(result.get(1).score());
        assertThat(result.get(0).reasons()).hasSize(2);
        assertThat(result.get(1).reasons().get(0)).contains("compatible");
    }

    @Test
    void recommendEdgeCases() {
        assertThat(recommender.recommend(List.of(), List.of(r1), 5)).isEmpty();
        assertThat(recommender.recommend(List.of(r1), List.of(r2), 0)).isEmpty();
        assertThat(recommender.recommend(List.of(r1, r2, m1), List.of(p1, r1), 5)).isEmpty();
        assertThat(recommender.recommend(List.of(r1), List.of(r2, m1), 1)).hasSize(1);
    }

    @Test
    void ruleWeightsAndNone() {
        assertThat(new GenreMatchRule().weight()).isEqualTo(0.5);
        assertThat(new GenreCompatibilityRule(compat).weight()).isEqualTo(0.3);
        assertThat(new ArtistAffinityRule().weight()).isEqualTo(0.2);
        assertThat(new ArtistAffinityRule().evaluate(p1, PlaylistProfile.of(List.of(r1)))).isEqualTo(RuleResult.NONE);
    }

    @Test
    void mappers() {
        var response = Mappers.toResponse(TestData.playlist(7, "p", r1, p1));
        assertThat(response.id()).isEqualTo(7L);
        assertThat(response.songCount()).isEqualTo(2);
        assertThat(response.totalDurationSeconds()).isEqualTo(400);
        assertThat(response.songs().get(1).song().title()).isEqualTo("d");
    }
}
