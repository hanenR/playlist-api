package fr.natixis.playlist_api.repository;


import fr.natixis.playlist_api.domain.Playlist;
import fr.natixis.playlist_api.dto.playlist.PlaylistSummary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface PlaylistRepository extends JpaRepository<Playlist, Long> {

    /** Charge la playlist, ses entrées et leurs chansons en UNE seule requête (évite le problème N+1). */
    @EntityGraph(attributePaths = {"entries", "entries.song"})
    Optional<Playlist> findWithEntriesById(Long id);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    /** Résumés paginés avec un COUNT, sans charger aucune entrée. */
    @Query(value = """
            select new fr.natixis.playlist_api.dto.playlist.PlaylistSummary(
                p.id, p.name, p.description, p.createdAt, p.updatedAt, count(e))
            from Playlist p left join p.entries e
            group by p.id, p.name, p.description, p.createdAt, p.updatedAt
            """,
            countQuery = "select count(p) from Playlist p")
    Page<PlaylistSummary> findSummaries(Pageable pageable);
}
