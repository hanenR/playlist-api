package fr.natixis.playlist_api.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Locale;

/**
 * Entité représentant song d'une playlist
 * title et artist sont nettoyés (espaces retirés) et le genre est normalisé en minuscules.
 * La durée est exprimée en secondes ; l'année de sortie est facultative.
 */
@Entity
@Table(name = "song")
public class Song {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String artist;

    @Column(nullable = false)
    private String genre;

    @Column(nullable = false)
    private int durationSeconds;

    private Integer releaseYear;

    protected Song() {
        // demandé par JPA
    }

    public Song(String title, String artist, String genre, int durationSeconds, Integer releaseYear) {
        update(title, artist, genre, durationSeconds, releaseYear);
    }

    public void update(String title, String artist, String genre, int durationSeconds, Integer releaseYear) {
        this.title = title.trim();
        this.artist = artist.trim();
        this.genre = genre.trim().toLowerCase(Locale.ROOT);
        this.durationSeconds = durationSeconds;
        this.releaseYear = releaseYear;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public String getGenre() {
        return genre;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }
}
