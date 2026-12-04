package fr.natixis.playlist_api.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Agrégat racine représentant une playlist : un nom unique, une description
 * optionnelle et une liste ordonnée de {@link PlaylistEntry} (songs).
 * <p>
 * Toutes les modifications de la liste passent par cette classe, qui maintient
 * les positions contiguës (0..n-1) et met à jour {@code updatedAt}.
 * Le champ {@code version} assure un verrouillage optimiste.
 */
@Entity
@Table(name = "playlist", uniqueConstraints = @UniqueConstraint(name = "uk_playlist_name", columnNames = "name"))
public class Playlist {

    @Getter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Getter
    @Column(nullable = false, length = 100)
    private String name;

    @Getter
    @Column(length = 500)
    private String description;

    @Getter
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Getter
    @Column(nullable = false)
    private Instant updatedAt;

    @Version
    private Long version;

    @Getter
    @OneToMany(mappedBy = "playlist", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    private List<PlaylistEntry> entries = new ArrayList<>();

    protected Playlist() {
        // demandé par JPA
    }

    public Playlist(String name, String description) {
        this.name = name;
        this.description = description;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public void rename(String name, String description) {
        this.name = name;
        this.description = description;
        touch();
    }

    /** Marque l'agrégat comme modifié (incrémente aussi la version du verrou optimiste). */
    public void touch() {
        this.updatedAt = Instant.now();
    }

    public boolean containsSong(Long songId) {
        return entries.stream().anyMatch(e -> e.getSong().getId().equals(songId));
    }

    public int size() {
        return entries.size();
    }

    /** Insère une chanson à {@code position} (0..size) et décale les suivantes. */
    public void insertSong(Song song, int position) {
        entries.add(position, new PlaylistEntry(this, song, position));
        renumber();
        touch();
    }

    /** @return true si la chanson était dans la playlist */
    public boolean removeSong(Long songId) {
        boolean removed = entries.removeIf(e -> e.getSong().getId().equals(songId));
        if (removed) {
            renumber();
            touch();
        }
        return removed;
    }

    /** Déplace une chanson existante vers {@code newPosition} (0..size-1). */
    public void moveSong(Long songId, int newPosition) {
        PlaylistEntry entry = entries.stream()
                .filter(e -> e.getSong().getId().equals(songId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Song " + songId + " is not in the playlist"));
        entries.remove(entry);
        entries.add(newPosition, entry);
        renumber();
        touch();
    }

    /** Applique un ordre complet. {@code songIds} doit être une permutation des ids actuels. */
    public void applyOrder(List<Long> songIds) {
        Map<Long, Integer> newIndex = new HashMap<>();
        for (int i = 0; i < songIds.size(); i++) {
            newIndex.put(songIds.get(i), i);
        }
        entries.sort(Comparator.comparingInt(e -> newIndex.get(e.getSong().getId())));
        renumber();
        touch();
    }

    public List<Song> songsInOrder() {
        return entries.stream().map(PlaylistEntry::getSong).toList();
    }

    private void renumber() {
        for (int i = 0; i < entries.size(); i++) {
            entries.get(i).setPosition(i);
        }
    }

}
